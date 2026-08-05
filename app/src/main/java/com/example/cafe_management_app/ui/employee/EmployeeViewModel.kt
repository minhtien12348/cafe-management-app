package com.example.cafe_management_app.ui.employee

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EmployeeViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmployeeUiState())
    val uiState: StateFlow<EmployeeUiState> = _uiState.asStateFlow()

    init {
        repository.observeEmployees().onEach { employees ->
            val items = employees.map { employee ->
                EmployeeItemUi(
                    employeeId = employee.employeeId,
                    username = employee.username,
                    name = employee.name,
                    role = employee.role,
                    phone = employee.phone,
                    orderCount = 0
                )
            }
            _uiState.value = _uiState.value.copy(items = items)
            refreshOrderCounts(items)
        }.launchIn(viewModelScope)
    }

    private fun refreshOrderCounts(items: List<EmployeeItemUi>) {
        viewModelScope.launch {
            val withCounts = items.map { item ->
                val count = withContext(Dispatchers.IO) {
                    repository.countOrdersByEmployee(item.employeeId)
                }
                item.copy(orderCount = count)
            }
            _uiState.value = _uiState.value.copy(items = withCounts)
        }
    }

    fun openAddDialog() {
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingEmployeeId = null,
            formUsername = "",
            formName = "",
            formPassword = "",
            formRole = "",
            formPhone = "",
            errorMessage = null
        )
    }

    fun openEditDialog(item: EmployeeItemUi) {
        viewModelScope.launch {
            val employee = withContext(Dispatchers.IO) {
                repository.getEmployeeById(item.employeeId)
            }
            _uiState.value = _uiState.value.copy(
                showFormDialog = true,
                editingEmployeeId = item.employeeId,
                formUsername = item.username,
                formName = item.name,
                formPassword = employee?.password.orEmpty(),
                formRole = item.role.orEmpty(),
                formPhone = item.phone.orEmpty(),
                errorMessage = null
            )
        }
    }

    fun dismissFormDialog() {
        _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
    }

    fun updateFormUsername(value: String) {
        _uiState.value = _uiState.value.copy(formUsername = value)
    }

    fun updateFormName(value: String) {
        _uiState.value = _uiState.value.copy(formName = value)
    }

    fun updateFormPassword(value: String) {
        _uiState.value = _uiState.value.copy(formPassword = value)
    }

    fun updateFormRole(value: String) {
        _uiState.value = _uiState.value.copy(formRole = value)
    }

    fun updateFormPhone(value: String) {
        _uiState.value = _uiState.value.copy(formPhone = value)
    }

    fun saveEmployee() {
        val state = _uiState.value
        val name = state.formName.trim()

        when {
            name.isEmpty() -> {
                _uiState.value = state.copy(errorMessage = "Please enter full name")
                return
            }
        }

        viewModelScope.launch {
            val isEdit = state.editingEmployeeId != null
            val username: String
            val password: String

            if (isEdit) {
                // Keep existing username and password
                val existingEmployee = withContext(Dispatchers.IO) {
                    repository.getEmployeeById(state.editingEmployeeId!!)
                }
                username = existingEmployee?.username ?: name.lowercase().replace(" ", "") + "123"
                password = existingEmployee?.password ?: "123456"
            } else {
                // Generate username and password from name
                username = name.lowercase().replace(" ", "") + "123"
                password = "123456"
            }

            // Check for duplicate username
            val duplicate = withContext(Dispatchers.IO) {
                repository.getEmployeeByUsername(username)
            }
            val actualUsername = if (duplicate != null && duplicate.employeeId != (state.editingEmployeeId ?: 0)) {
                // Add random suffix if username exists
                name.lowercase().replace(" ", "") + System.currentTimeMillis().toString().takeLast(4)
            } else {
                username
            }

            val role = state.formRole.trim().ifEmpty { null }
            val phone = state.formPhone.trim().ifEmpty { null }

            val employee = EmployeeEntity(
                employeeId = state.editingEmployeeId ?: 0,
                username = actualUsername,
                name = name,
                password = password,
                role = role,
                phone = phone
            )

            try {
                withContext(Dispatchers.IO) {
                    if (state.editingEmployeeId == null) {
                        repository.insertEmployee(employee)
                    } else {
                        repository.updateEmployee(employee)
                    }
                }
                _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
            } catch (e: Exception) {
                _uiState.value = state.copy(errorMessage = "Failed to save employee")
            }
        }
    }

    fun openDeleteDialog(item: EmployeeItemUi) {
        viewModelScope.launch {
            val orderCount = withContext(Dispatchers.IO) {
                repository.countOrdersByEmployee(item.employeeId)
            }
            _uiState.value = _uiState.value.copy(
                showDeleteDialog = true,
                employeeToDelete = item,
                deleteOrderCount = orderCount,
                errorMessage = null
            )
        }
    }

    fun dismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(
            showDeleteDialog = false,
            employeeToDelete = null,
            deleteOrderCount = 0
        )
    }

    fun confirmDelete() {
        val item = _uiState.value.employeeToDelete ?: return

        if (_uiState.value.deleteOrderCount > 0) {
            _uiState.value = _uiState.value.copy(
                showDeleteDialog = false,
                employeeToDelete = null,
                deleteOrderCount = 0,
                errorMessage = "Cannot delete employee with existing orders"
            )
            return
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteEmployee(
                        EmployeeEntity(
                            employeeId = item.employeeId,
                            username = item.username,
                            name = item.name,
                            password = "",
                            role = item.role,
                            phone = item.phone
                        )
                    )
                }
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    employeeToDelete = null,
                    deleteOrderCount = 0,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    employeeToDelete = null,
                    deleteOrderCount = 0,
                    errorMessage = "Cannot delete employee with existing orders"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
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

class EmployeeViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EmployeeViewModel::class.java)) {
            return EmployeeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
