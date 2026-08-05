package com.example.cafe_management_app.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.CustomerEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CustomerViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomerUiState())
    val uiState: StateFlow<CustomerUiState> = _uiState.asStateFlow()

    init {
        loadCustomers()
    }

    private fun loadCustomers() {
        repository.observeCustomers().onEach { customers ->
            viewModelScope.launch {
                val allOrders = withContext(Dispatchers.IO) {
                    repository.getAllOrders()
                }
                val customerIdsWithOrders = allOrders.mapNotNull { it.customerId }.toSet()

                val items = customers.map { customer ->
                    CustomerItemUi(
                        customerId = customer.customerId,
                        name = customer.name,
                        phone = customer.phone,
                        email = customer.email,
                        note = customer.note,
                        hasPurchased = customer.customerId in customerIdsWithOrders
                    )
                }
                _uiState.value = _uiState.value.copy(items = items)
            }
        }.launchIn(viewModelScope)
    }

    fun openAddDialog() {
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingCustomerId = null,
            formName = "",
            formPhone = "",
            formEmail = "",
            formNote = "",
            errorMessage = null
        )
    }

    fun openEditDialog(item: CustomerItemUi) {
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingCustomerId = item.customerId,
            formName = item.name,
            formPhone = item.phone.orEmpty(),
            formEmail = item.email.orEmpty(),
            formNote = item.note.orEmpty(),
            errorMessage = null
        )
    }

    fun dismissFormDialog() {
        _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
    }

    fun updateFormName(value: String) {
        _uiState.value = _uiState.value.copy(formName = value)
    }

    fun updateFormPhone(value: String) {
        _uiState.value = _uiState.value.copy(formPhone = value)
    }

    fun updateFormEmail(value: String) {
        _uiState.value = _uiState.value.copy(formEmail = value)
    }

    fun updateFormNote(value: String) {
        _uiState.value = _uiState.value.copy(formNote = value)
    }

    fun saveCustomer() {
        val state = _uiState.value
        val name = state.formName.trim()

        if (name.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Please enter customer name")
            return
        }

        viewModelScope.launch {
            val customer = CustomerEntity(
                customerId = state.editingCustomerId ?: 0,
                name = name,
                phone = state.formPhone.trim().ifEmpty { null },
                email = state.formEmail.trim().ifEmpty { null },
                note = state.formNote.trim().ifEmpty { null }
            )
            withContext(Dispatchers.IO) {
                if (state.editingCustomerId == null) {
                    repository.insertCustomer(customer)
                } else {
                    repository.updateCustomer(customer)
                }
            }
            _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
        }
    }

    fun openDeleteDialog(item: CustomerItemUi) {
        _uiState.value = _uiState.value.copy(
            showDeleteDialog = true,
            customerToDelete = item,
            errorMessage = null
        )
    }

    fun dismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = false, customerToDelete = null)
    }

    fun confirmDelete() {
        val item = _uiState.value.customerToDelete ?: return
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                repository.deleteCustomer(
                    CustomerEntity(
                        customerId = item.customerId,
                        name = item.name,
                        phone = item.phone,
                        email = item.email,
                        note = item.note
                    )
                )
            }
            _uiState.value = _uiState.value.copy(
                showDeleteDialog = false,
                customerToDelete = null,
                errorMessage = null
            )
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun clearCustomerNotPurchasedMessage() {
        _uiState.value = _uiState.value.copy(customerNotPurchasedMessage = null)
    }

    fun onCustomerClicked(item: CustomerItemUi): Boolean {
        return if (item.hasPurchased) {
            true
        } else {
            _uiState.value = _uiState.value.copy(
                customerNotPurchasedMessage = "Customer has not purchased any products"
            )
            false
        }
    }

    fun toggleSearch() {
        val currentState = _uiState.value.showSearch
        _uiState.value = _uiState.value.copy(
            showSearch = !currentState,
            searchQuery = if (currentState) "" else _uiState.value.searchQuery
        )
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }
}

class CustomerViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CustomerViewModel::class.java)) {
            return CustomerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
