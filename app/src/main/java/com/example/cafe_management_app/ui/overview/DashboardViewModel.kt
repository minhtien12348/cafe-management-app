package com.example.cafe_management_app.ui.overview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.Calendar

class DashboardViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeDashboard()
        viewModelScope.launch(Dispatchers.IO) {
            repository.seedIfEmpty()
            repository.deleteNonCompletedOrders()
        }
    }

    private fun observeDashboard() {
        val dayStart = startOfTodayMillis()

        repository.observeMenuCount().onEach { count ->
            _uiState.value = _uiState.value.copy(productCount = count)
        }.launchIn(viewModelScope)

        repository.observeCustomerCount().onEach { count ->
            _uiState.value = _uiState.value.copy(customerCount = count)
        }.launchIn(viewModelScope)

        repository.observeEmployeeCount().onEach { count ->
            _uiState.value = _uiState.value.copy(employeeCount = count)
        }.launchIn(viewModelScope)

        repository.observeOrderCount().onEach { count ->
            _uiState.value = _uiState.value.copy(orderCount = count)
        }.launchIn(viewModelScope)

        repository.observeTodayRevenue(dayStart).onEach { revenue ->
            _uiState.value = _uiState.value.copy(todayRevenue = revenue)
        }.launchIn(viewModelScope)

        repository.observeOrdersWithDetails().onEach { orders ->
            val recent = orders.take(5).map { orderWithDetails ->
                val customerName = orderWithDetails.order.customerId?.let { customerId ->
                    repository.getCustomerById(customerId)?.name
                } ?: "Walk-in customer"
                RecentOrderItem(
                    orderId = orderWithDetails.order.orderId,
                    status = orderWithDetails.order.status ?: "—",
                    totalPrice = orderWithDetails.order.totalPrice ?: 0.0,
                    orderTime = orderWithDetails.order.orderTime,
                    itemCount = orderWithDetails.details.sumOf { detail -> detail.quantity },
                    customerName = customerName
                )
            }
            _uiState.value = _uiState.value.copy(recentOrders = recent)
        }.launchIn(viewModelScope)
    }

    private fun startOfTodayMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

class DashboardViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
