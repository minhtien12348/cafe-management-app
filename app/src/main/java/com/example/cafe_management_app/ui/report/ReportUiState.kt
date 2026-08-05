package com.example.cafe_management_app.ui.report

import com.example.cafe_management_app.util.ReportPeriod

data class ReportUiState(
    val selectedPeriod: ReportPeriod = ReportPeriod.DAY,
    val periodLabel: String = "Today",
    val totalRevenue: Double = 0.0,
    val totalOrderCount: Int = 0,
    val completedOrderCount: Int = 0
)
