package com.example.cafe_management_app.ui.sales

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.OrderDetailEntity
import com.example.cafe_management_app.data.local.entity.OrderEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import com.example.cafe_management_app.ui.order.OrderLineItemUi
import com.example.cafe_management_app.ui.order.OrderStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SalesViewModel(
    private val repository: CafeRepository,
    private val preSelectedCustomerId: Int? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalesUiState(
        customerId = preSelectedCustomerId
    ))
    val uiState: StateFlow<SalesUiState> = _uiState.asStateFlow()

    init {
        repository.observeMenuWithCategory().onEach { menus ->
            val products = menus.map { item ->
                SalesProductUi(
                    menuId = item.menu.menuId,
                    name = item.menu.name,
                    price = item.menu.price,
                    categoryId = item.menu.categoryId,
                    categoryName = item.category.categoryName
                )
            }
            _uiState.value = _uiState.value.copy(products = products)
        }.launchIn(viewModelScope)

        repository.observeCategories().onEach { categories ->
            _uiState.value = _uiState.value.copy(categories = categories)
        }.launchIn(viewModelScope)

        repository.observeEmployees().onEach { employees ->
            _uiState.value = _uiState.value.copy(employees = employees)
            // Auto-select first employee if none selected
            if (_uiState.value.selectedEmployeeId == null && employees.isNotEmpty()) {
                _uiState.value = _uiState.value.copy(selectedEmployeeId = employees.first().employeeId)
            }
        }.launchIn(viewModelScope)

        // Load customer name if customerId is set
        preSelectedCustomerId?.let { customerId ->
            viewModelScope.launch {
                val customerName = withContext(Dispatchers.IO) {
                    repository.getCustomerById(customerId)?.name
                }
                _uiState.value = _uiState.value.copy(customerName = customerName)
            }
        }
    }

    fun selectCategory(categoryId: Int?) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
    }

    fun toggleProduct(menuId: Int) {
        val state = _uiState.value
        val updated = if (menuId in state.selectedProductIds) {
            state.selectedProductIds - menuId
        } else {
            state.selectedProductIds + menuId
        }
        _uiState.value = state.copy(selectedProductIds = updated)
    }

    fun selectAllVisible() {
        val state = _uiState.value
        val visibleIds = state.filteredProducts.map { it.menuId }.toSet()
        _uiState.value = state.copy(
            selectedProductIds = state.selectedProductIds + visibleIds
        )
    }

    fun deselectAllVisible() {
        val state = _uiState.value
        val visibleIds = state.filteredProducts.map { it.menuId }.toSet()
        _uiState.value = state.copy(
            selectedProductIds = state.selectedProductIds - visibleIds
        )
    }

    fun selectAllInCategory(categoryId: Int) {
        val state = _uiState.value
        val categoryIds = state.products
            .filter { it.categoryId == categoryId }
            .map { it.menuId }
            .toSet()
        _uiState.value = state.copy(
            selectedProductIds = state.selectedProductIds + categoryIds,
            selectedCategoryId = categoryId
        )
    }

    fun prepareConfirm(): Boolean {
        val state = _uiState.value
        if (state.selectedProductIds.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Please select at least one product")
            return false
        }

        val lines = state.products
            .filter { it.menuId in state.selectedProductIds }
            .map { product ->
                OrderLineItemUi(
                    menuId = product.menuId,
                    menuName = product.name,
                    quantity = 1,
                    unitPrice = product.price
                )
            }

        _uiState.value = state.copy(
            lineItems = lines,
            orderNote = "",
            errorMessage = null
        )
        return true
    }

    fun updateNote(note: String) {
        _uiState.value = _uiState.value.copy(orderNote = note)
    }

    fun incrementQuantity(menuId: Int) {
        _uiState.value = _uiState.value.copy(
            lineItems = _uiState.value.lineItems.map { line ->
                if (line.menuId == menuId) line.copy(quantity = line.quantity + 1) else line
            }
        )
    }

    fun decrementQuantity(menuId: Int) {
        val updated = _uiState.value.lineItems.mapNotNull { line ->
            when {
                line.menuId != menuId -> line
                line.quantity > 1 -> line.copy(quantity = line.quantity - 1)
                else -> null
            }
        }
        _uiState.value = _uiState.value.copy(lineItems = updated)
    }

    fun selectEmployee(employeeId: Int) {
        _uiState.value = _uiState.value.copy(selectedEmployeeId = employeeId)
    }

    fun openPaymentDialog() {
        val state = _uiState.value
        if (state.lineItems.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "No items in cart")
            return
        }
        if (state.selectedEmployeeId == null) {
            _uiState.value = state.copy(errorMessage = "Please select assigned staff")
            return
        }
        _uiState.value = state.copy(
            showPaymentDialog = true,
            selectedPaymentMethod = PaymentMethod.CASH,
            errorMessage = null
        )
    }

    fun dismissPaymentDialog() {
        _uiState.value = _uiState.value.copy(showPaymentDialog = false)
    }

    fun selectPaymentMethod(method: String) {
        _uiState.value = _uiState.value.copy(selectedPaymentMethod = method)
    }

    fun confirmPayment(onSuccess: (Int) -> Unit) {
        val state = _uiState.value
        if (state.lineItems.isEmpty() || state.isSaving) return

        val employeeId = state.selectedEmployeeId
        if (employeeId == null) {
            _uiState.value = state.copy(errorMessage = "Please select assigned staff")
            return
        }

        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, errorMessage = null)
            try {
                val totalPrice = state.lineItems.sumOf { it.lineTotal }
                val note = state.orderNote.trim().ifEmpty { null }
                val order = OrderEntity(
                    employeeId = employeeId,
                    customerId = state.customerId,
                    orderTime = System.currentTimeMillis(),
                    status = OrderStatus.COMPLETED,
                    totalPrice = totalPrice,
                    note = note,
                    paymentMethod = state.selectedPaymentMethod
                )
                val details = state.lineItems.map { line ->
                    OrderDetailEntity(
                        orderId = 0,
                        menuId = line.menuId,
                        quantity = line.quantity,
                        price = line.unitPrice
                    )
                }

                val orderId = withContext(Dispatchers.IO) {
                    repository.createOrderWithDetails(order, details)
                }

                resetAfterSale()
                onSuccess(orderId.toInt())
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    showPaymentDialog = false,
                    errorMessage = "Cannot save order"
                )
            }
        }
    }

    fun resetAfterSale() {
        val currentCustomerId = _uiState.value.customerId
        val currentCustomerName = _uiState.value.customerName
        val currentEmployees = _uiState.value.employees
        val currentSelectedEmployeeId = _uiState.value.selectedEmployeeId
        _uiState.value = SalesUiState(
            products = _uiState.value.products,
            categories = _uiState.value.categories,
            employees = currentEmployees,
            selectedEmployeeId = currentSelectedEmployeeId,
            customerId = currentCustomerId,
            customerName = currentCustomerName
        )
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

class SalesViewModelFactory(
    private val repository: CafeRepository,
    private val preSelectedCustomerId: Int? = null
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SalesViewModel::class.java)) {
            return SalesViewModel(repository, preSelectedCustomerId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
