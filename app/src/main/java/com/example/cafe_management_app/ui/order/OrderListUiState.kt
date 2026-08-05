package com.example.cafe_management_app.ui.order

import com.example.cafe_management_app.util.OrderDateFilter

data class OrderListUiState(
    val selectedFilter: OrderDateFilter = OrderDateFilter.TODAY,
    val filterLabel: String = "Today",
    val items: List<OrderItemUi> = emptyList(),
    val totalRevenue: Double = 0.0
)
