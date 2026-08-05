package com.example.cafe_management_app.ui.customer

data class CustomerItemUi(
    val customerId: Int,
    val name: String,
    val phone: String?,
    val email: String?,
    val note: String?,
    val hasPurchased: Boolean = false
)

data class CustomerUiState(
    val items: List<CustomerItemUi> = emptyList(),
    val showFormDialog: Boolean = false,
    val editingCustomerId: Int? = null,
    val formName: String = "",
    val formPhone: String = "",
    val formEmail: String = "",
    val formNote: String = "",
    val showDeleteDialog: Boolean = false,
    val customerToDelete: CustomerItemUi? = null,
    val errorMessage: String? = null,
    val customerNotPurchasedMessage: String? = null,
    val searchQuery: String = "",
    val showSearch: Boolean = false
)
