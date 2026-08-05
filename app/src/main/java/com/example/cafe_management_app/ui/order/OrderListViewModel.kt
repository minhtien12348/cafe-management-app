package com.example.cafe_management_app.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.repository.CafeRepository
import com.example.cafe_management_app.util.DatePeriodUtils
import com.example.cafe_management_app.util.OrderDateFilter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class OrderListViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderListUiState())
    val uiState: StateFlow<OrderListUiState> = _uiState.asStateFlow()

    private var employeeNameMap: Map<Int, String> = emptyMap()
    private var customerNameMap: Map<Int, String> = emptyMap()
    private var latestOrders: List<com.example.cafe_management_app.data.local.relation.OrderWithDetails> =
        emptyList()
    private var menusCache: List<com.example.cafe_management_app.data.local.entity.MenuEntity> =
        emptyList()

    init {
        repository.observeEmployees().onEach { employees ->
            employeeNameMap = employees.associate { it.employeeId to it.name }
            publishOrders()
        }.launchIn(viewModelScope)

        repository.observeCustomers().onEach { customers ->
            customerNameMap = customers.associate { it.customerId to it.name }
            publishOrders()
        }.launchIn(viewModelScope)

        repository.observeMenuWithCategory().onEach { menus ->
            menusCache = menus.map { it.menu }
            publishOrders()
        }.launchIn(viewModelScope)

        repository.observeOrdersWithDetails().onEach { orders ->
            latestOrders = orders
            publishOrders()
        }.launchIn(viewModelScope)
    }

    fun selectDateFilter(filter: OrderDateFilter) {
        _uiState.value = _uiState.value.copy(
            selectedFilter = filter,
            filterLabel = filterLabel(filter)
        )
        publishOrders()
    }

    private fun publishOrders() {
        val filter = _uiState.value.selectedFilter
        val (start, end) = DatePeriodUtils.orderFilterRange(filter)

        val filtered = latestOrders.filter { orderWithDetails ->
            val time = orderWithDetails.order.orderTime
            if (start == null || end == null) true
            else time in start until end
        }

        val items = filtered.map { orderWithDetails ->
            val summary = orderWithDetails.details.joinToString(", ") { detail ->
                val menuName = menusCache.find { it.menuId == detail.menuId }?.name
                    ?: "SP #${detail.menuId}"
                "$menuName x${detail.quantity}"
            }
            val customerName = orderWithDetails.order.customerId?.let { customerId ->
                customerNameMap[customerId]
            } ?: "Walk-in customer"
            OrderItemUi(
                orderId = orderWithDetails.order.orderId,
                employeeName = employeeNameMap[orderWithDetails.order.employeeId] ?: "—",
                orderTime = orderWithDetails.order.orderTime,
                status = orderWithDetails.order.status ?: OrderStatus.PENDING,
                totalPrice = orderWithDetails.order.totalPrice ?: 0.0,
                itemCount = orderWithDetails.details.sumOf { it.quantity },
                detailsSummary = summary.ifEmpty { "—" },
                customerName = customerName
            )
        }

        val soldRevenue = filtered
            .filter { it.order.status == OrderStatus.COMPLETED }
            .sumOf { it.order.totalPrice ?: 0.0 }

        _uiState.value = _uiState.value.copy(
            items = items,
            totalRevenue = soldRevenue,
            filterLabel = filterLabel(filter)
        )
    }

    private fun filterLabel(filter: OrderDateFilter): String {
        return when (filter) {
            OrderDateFilter.TODAY -> "Today"
            OrderDateFilter.YESTERDAY -> "Yesterday"
            OrderDateFilter.WEEK -> "Last 7 days"
            OrderDateFilter.MONTH -> "This month"
            OrderDateFilter.ALL -> "All"
        }
    }
}

class OrderListViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderListViewModel::class.java)) {
            return OrderListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
