package com.example.cafe_management_app.ui.order

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val orderId: Int = 0,
    val orderTime: Long = 0L,
    val customerName: String = "Walk-in customer",
    val employeeName: String = "",
    val items: List<OrderItemDetail> = emptyList(),
    val totalItems: Int = 0,
    val totalPrice: Double = 0.0,
    val note: String? = null,
    val paymentMethod: String? = null,
    val status: String? = null
)

data class OrderItemDetail(
    val menuName: String,
    val price: Double,
    val quantity: Int,
    val totalPrice: Double
)
