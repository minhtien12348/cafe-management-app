package com.example.cafe_management_app.ui.order

object OrderStatus {
    const val PENDING = "Pending"
    const val COMPLETED = "Completed"
    const val CANCELLED = "Cancelled"

    val ALL = listOf(PENDING, COMPLETED, CANCELLED)
}
