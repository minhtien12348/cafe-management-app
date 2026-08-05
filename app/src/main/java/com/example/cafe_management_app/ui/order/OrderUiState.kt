package com.example.cafe_management_app.ui.order

import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import com.example.cafe_management_app.data.local.entity.MenuEntity

data class OrderLineItemUi(
    val menuId: Int,
    val menuName: String,
    val quantity: Int,
    val unitPrice: Double
) {
    val lineTotal: Double get() = quantity * unitPrice
}

data class OrderItemUi(
    val orderId: Int,
    val employeeName: String,
    val orderTime: Long,
    val status: String,
    val totalPrice: Double,
    val itemCount: Int,
    val detailsSummary: String,
    val customerName: String
)

data class OrderUiState(
    val items: List<OrderItemUi> = emptyList(),
    val employees: List<EmployeeEntity> = emptyList(),
    val menus: List<MenuEntity> = emptyList(),
    val showFormDialog: Boolean = false,
    val editingOrderId: Int? = null,
    val editingOrderTime: Long? = null,
    val selectedEmployeeId: Int? = null,
    val selectedStatus: String = OrderStatus.PENDING,
    val lineItems: List<OrderLineItemUi> = emptyList(),
    val selectedMenuId: Int? = null,
    val addQuantity: String = "1",
    val showDeleteDialog: Boolean = false,
    val orderToDelete: OrderItemUi? = null,
    val errorMessage: String? = null
)
