package com.example.cafe_management_app.ui.sales

import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import com.example.cafe_management_app.ui.order.OrderLineItemUi

data class SalesProductUi(
    val menuId: Int,
    val name: String,
    val price: Double,
    val categoryId: Int,
    val categoryName: String
)

data class SalesUiState(
    val products: List<SalesProductUi> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val employees: List<EmployeeEntity> = emptyList(),
    val selectedEmployeeId: Int? = null,
    val selectedCategoryId: Int? = null,
    val selectedProductIds: Set<Int> = emptySet(),
    val lineItems: List<OrderLineItemUi> = emptyList(),
    val orderNote: String = "",
    val showPaymentDialog: Boolean = false,
    val selectedPaymentMethod: String = PaymentMethod.CASH,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val customerId: Int? = null,
    val customerName: String? = null
) {
    val filteredProducts: List<SalesProductUi>
        get() = if (selectedCategoryId == null) {
            products
        } else {
            products.filter { it.categoryId == selectedCategoryId }
        }

    val selectionTotal: Double
        get() = products
            .filter { it.menuId in selectedProductIds }
            .sumOf { it.price }

    val confirmTotalItems: Int
        get() = lineItems.sumOf { it.quantity }

    val confirmTotalPrice: Double
        get() = lineItems.sumOf { it.lineTotal }

    val selectedEmployeeName: String?
        get() = employees.find { it.employeeId == selectedEmployeeId }?.name
}
