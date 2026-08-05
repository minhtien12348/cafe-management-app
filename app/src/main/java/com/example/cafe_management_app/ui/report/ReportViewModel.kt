package com.example.cafe_management_app.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.repository.CafeRepository
import com.example.cafe_management_app.ui.order.OrderStatus
import com.example.cafe_management_app.util.DatePeriodUtils
import com.example.cafe_management_app.util.ReportPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class ReportViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    private var latestOrders: List<com.example.cafe_management_app.data.local.relation.OrderWithDetails> =
        emptyList()

    init {
        repository.observeOrdersWithDetails().onEach { orders ->
            latestOrders = orders
            recalculate()
        }.launchIn(viewModelScope)
    }

    fun selectPeriod(period: ReportPeriod) {
        _uiState.value = _uiState.value.copy(
            selectedPeriod = period,
            periodLabel = DatePeriodUtils.periodLabel(period)
        )
        recalculate()
    }

    private fun recalculate() {
        val period = _uiState.value.selectedPeriod
        val (start, end) = DatePeriodUtils.periodRange(period)

        val inRange = latestOrders.filter { it.order.orderTime in start until end }
        val revenue = inRange.sumOf { it.order.totalPrice ?: 0.0 }
        val completed = inRange.count { it.order.status == OrderStatus.COMPLETED }

        _uiState.value = _uiState.value.copy(
            totalRevenue = revenue,
            totalOrderCount = inRange.size,
            completedOrderCount = completed,
            periodLabel = DatePeriodUtils.periodLabel(period)
        )
    }
}

class ReportViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ReportViewModel::class.java)) {
            return ReportViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
