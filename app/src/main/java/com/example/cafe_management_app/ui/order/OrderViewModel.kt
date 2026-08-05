package com.example.cafe_management_app.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.OrderDetailEntity
import com.example.cafe_management_app.data.local.entity.OrderEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OrderViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    private var employeeNameMap: Map<Int, String> = emptyMap()
    private var customerNameMap: Map<Int, String> = emptyMap()
    private var latestOrders: List<com.example.cafe_management_app.data.local.relation.OrderWithDetails> =
        emptyList()

    init {
        repository.observeEmployees().onEach { employees ->
            employeeNameMap = employees.associate { it.employeeId to it.name }
            _uiState.value = _uiState.value.copy(employees = employees)
            publishOrderItems()
        }.launchIn(viewModelScope)

        repository.observeCustomers().onEach { customers ->
            customerNameMap = customers.associate { it.customerId to it.name }
            publishOrderItems()
        }.launchIn(viewModelScope)

        repository.observeMenuWithCategory().onEach { menus ->
            _uiState.value = _uiState.value.copy(menus = menus.map { it.menu })
            publishOrderItems()
        }.launchIn(viewModelScope)

        repository.observeOrdersWithDetails().onEach { orders ->
            latestOrders = orders
            publishOrderItems()
        }.launchIn(viewModelScope)
    }

    private fun publishOrderItems() {
        val menus = _uiState.value.menus
        val items = latestOrders.map { orderWithDetails ->
            val employeeName = employeeNameMap[orderWithDetails.order.employeeId] ?: "—"
            val customerName = orderWithDetails.order.customerId?.let { customerId ->
                customerNameMap[customerId]
            } ?: "Walk-in customer"
            val itemCount = orderWithDetails.details.sumOf { it.quantity }
            val summary = orderWithDetails.details.joinToString(", ") { detail ->
                val menuName = menus.find { it.menuId == detail.menuId }?.name
                    ?: "Item #${detail.menuId}"
                "$menuName x${detail.quantity}"
            }
            OrderItemUi(
                orderId = orderWithDetails.order.orderId,
                employeeName = employeeName,
                orderTime = orderWithDetails.order.orderTime,
                status = orderWithDetails.order.status ?: OrderStatus.PENDING,
                totalPrice = orderWithDetails.order.totalPrice ?: 0.0,
                itemCount = itemCount,
                detailsSummary = summary.ifEmpty { "—" },
                customerName = customerName
            )
        }
        _uiState.value = _uiState.value.copy(items = items)
    }

    fun openAddDialog() {
        val defaultEmployee = _uiState.value.employees.firstOrNull()?.employeeId
        val defaultMenu = _uiState.value.menus.firstOrNull()?.menuId
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingOrderId = null,
            editingOrderTime = null,
            selectedEmployeeId = defaultEmployee,
            selectedStatus = OrderStatus.PENDING,
            lineItems = emptyList(),
            selectedMenuId = defaultMenu,
            addQuantity = "1",
            errorMessage = null
        )
    }

    fun openEditDialog(item: OrderItemUi) {
        viewModelScope.launch {
            val orderWithDetails = withContext(Dispatchers.IO) {
                repository.getOrderWithDetails(item.orderId)
            } ?: return@launch

            val lines = orderWithDetails.details.map { detail ->
                val menu = withContext(Dispatchers.IO) {
                    repository.getMenuById(detail.menuId)
                }
                OrderLineItemUi(
                    menuId = detail.menuId,
                    menuName = menu?.name ?: "Món #${detail.menuId}",
                    quantity = detail.quantity,
                    unitPrice = detail.price
                )
            }

            _uiState.value = _uiState.value.copy(
                showFormDialog = true,
                editingOrderId = item.orderId,
                editingOrderTime = orderWithDetails.order.orderTime,
                selectedEmployeeId = orderWithDetails.order.employeeId,
                selectedStatus = orderWithDetails.order.status ?: OrderStatus.PENDING,
                lineItems = lines,
                selectedMenuId = _uiState.value.menus.firstOrNull()?.menuId,
                addQuantity = "1",
                errorMessage = null
            )
        }
    }

    fun dismissFormDialog() {
        _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
    }

    fun selectEmployee(employeeId: Int) {
        _uiState.value = _uiState.value.copy(selectedEmployeeId = employeeId)
    }

    fun selectStatus(status: String) {
        _uiState.value = _uiState.value.copy(selectedStatus = status)
    }

    fun selectMenu(menuId: Int) {
        _uiState.value = _uiState.value.copy(selectedMenuId = menuId)
    }

    fun updateAddQuantity(value: String) {
        _uiState.value = _uiState.value.copy(addQuantity = value)
    }

    fun addLineItem() {
        val state = _uiState.value
        val menuId = state.selectedMenuId
        val menu = state.menus.find { it.menuId == menuId }
        val quantity = state.addQuantity.trim().toIntOrNull()

        when {
            menu == null -> {
                _uiState.value = state.copy(errorMessage = "Please select an item")
                return
            }
            quantity == null || quantity <= 0 -> {
                _uiState.value = state.copy(errorMessage = "Quantity must be greater than 0")
                return
            }
        }

        val validMenu = menu!!
        val validQuantity = quantity!!

        val existing = state.lineItems.find { it.menuId == validMenu.menuId }
        val updatedLines = if (existing != null) {
            state.lineItems.map { line ->
                if (line.menuId == validMenu.menuId) {
                    line.copy(quantity = line.quantity + validQuantity)
                } else {
                    line
                }
            }
        } else {
            state.lineItems + OrderLineItemUi(
                menuId = validMenu.menuId,
                menuName = validMenu.name,
                quantity = validQuantity,
                unitPrice = validMenu.price
            )
        }

        _uiState.value = state.copy(lineItems = updatedLines, errorMessage = null, addQuantity = "1")
    }

    fun removeLineItem(menuId: Int) {
        _uiState.value = _uiState.value.copy(
            lineItems = _uiState.value.lineItems.filter { it.menuId != menuId }
        )
    }

    fun saveOrder() {
        val state = _uiState.value
        val employeeId = state.selectedEmployeeId

        when {
            employeeId == null -> {
                _uiState.value = state.copy(errorMessage = "Please select an employee")
                return
            }
            state.lineItems.isEmpty() -> {
                _uiState.value = state.copy(errorMessage = "Please add at least one item")
                return
            }
        }

        val totalPrice = state.lineItems.sumOf { it.lineTotal }
        val orderTime = state.editingOrderTime ?: System.currentTimeMillis()
        val validEmployeeId = employeeId!!

        viewModelScope.launch {
            val order = OrderEntity(
                orderId = state.editingOrderId ?: 0,
                employeeId = validEmployeeId,
                orderTime = orderTime,
                status = state.selectedStatus,
                totalPrice = totalPrice
            )
            val details = state.lineItems.map { line ->
                OrderDetailEntity(
                    orderId = state.editingOrderId ?: 0,
                    menuId = line.menuId,
                    quantity = line.quantity,
                    price = line.unitPrice
                )
            }

            withContext(Dispatchers.IO) {
                if (state.editingOrderId == null) {
                    repository.createOrderWithDetails(order, details)
                } else {
                    repository.updateOrderWithDetails(order, details)
                }
            }
            _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
        }
    }

    fun openDeleteDialog(item: OrderItemUi) {
        _uiState.value = _uiState.value.copy(
            showDeleteDialog = true,
            orderToDelete = item,
            errorMessage = null
        )
    }

    fun dismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = false, orderToDelete = null)
    }

    fun confirmDelete() {
        val item = _uiState.value.orderToDelete ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteOrder(
                        OrderEntity(
                            orderId = item.orderId,
                            employeeId = 0,
                            orderTime = item.orderTime,
                            status = item.status,
                            totalPrice = item.totalPrice
                        )
                    )
                }
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    orderToDelete = null,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    orderToDelete = null,
                    errorMessage = "Cannot delete order"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

class OrderViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderViewModel::class.java)) {
            return OrderViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
