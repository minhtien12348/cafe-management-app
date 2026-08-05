package com.example.cafe_management_app.ui.employee

data class EmployeeItemUi(
    val employeeId: Int,
    val username: String,
    val name: String,
    val role: String?,
    val phone: String?,
    val orderCount: Int
)

data class EmployeeUiState(
    val items: List<EmployeeItemUi> = emptyList(),
    val showFormDialog: Boolean = false,
    val editingEmployeeId: Int? = null,
    val formUsername: String = "",
    val formName: String = "",
    val formPassword: String = "",
    val formRole: String = "",
    val formPhone: String = "",
    val showDeleteDialog: Boolean = false,
    val employeeToDelete: EmployeeItemUi? = null,
    val deleteOrderCount: Int = 0,
    val errorMessage: String? = null,
    val searchQuery: String = "",
    val showSearch: Boolean = false
)
