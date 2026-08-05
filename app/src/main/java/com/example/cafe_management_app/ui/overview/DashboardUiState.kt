package com.example.cafe_management_app.ui.overview

data class RecentOrderItem(
    val orderId: Int,
    val status: String,
    val totalPrice: Double,
    val orderTime: Long,
    val itemCount: Int,
    val customerName: String
)

data class DashboardUiState(
    val isLoading: Boolean = false,
    val productCount: Int = 0,
    val customerCount: Int = 0,
    val employeeCount: Int = 0,
    val orderCount: Int = 0,
    val todayRevenue: Double = 0.0,
    val recentOrders: List<RecentOrderItem> = emptyList()
)
