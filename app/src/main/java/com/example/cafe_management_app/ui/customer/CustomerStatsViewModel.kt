package com.example.cafe_management_app.ui.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.CustomerEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CustomerStatsUiState(
    val customer: CustomerEntity? = null,
    val topProducts: List<TopProductItem> = emptyList(),
    val isLoading: Boolean = true
)

data class TopProductItem(
    val menuId: Int,
    val menuName: String,
    val quantity: Int,
    val totalAmount: Double,
    val lastPurchaseDate: Long
)

class CustomerStatsViewModel(
    private val mCustomerId: Int,
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CustomerStatsUiState())
    val uiState: StateFlow<CustomerStatsUiState> = _uiState.asStateFlow()

    init {
        loadCustomerStats()
    }

    private fun loadCustomerStats() {
        repository.observeCustomers()
            .onEach { customers ->
                val customer = customers.find { it.customerId == mCustomerId }
                _uiState.value = _uiState.value.copy(customer = customer)
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            val cid = mCustomerId
            val topProducts = withContext(Dispatchers.IO) {
                val orders = repository.getAllOrders()
                val orderDetails = repository.getAllOrderDetails()

                val customerOrders = orders.filter { order -> order.customerId == cid }

                val productStats = mutableMapOf<Int, ProductStatData>()
                for (order in customerOrders) {
                    val details = orderDetails.filter { detail -> detail.orderId == order.orderId }
                    for (detail in details) {
                        val menu = repository.getMenuById(detail.menuId)
                        if (menu != null) {
                            val existing = productStats[detail.menuId]
                            if (existing != null) {
                                productStats[detail.menuId] = existing.copy(
                                    quantity = existing.quantity + detail.quantity,
                                    totalAmount = existing.totalAmount + (detail.price * detail.quantity),
                                    lastPurchaseDate = maxOf(existing.lastPurchaseDate, order.orderTime)
                                )
                            } else {
                                productStats[detail.menuId] = ProductStatData(
                                    menuId = detail.menuId,
                                    menuName = menu.name,
                                    quantity = detail.quantity,
                                    totalAmount = detail.price * detail.quantity,
                                    lastPurchaseDate = order.orderTime
                                )
                            }
                        }
                    }
                }

                productStats.values
                    .sortedByDescending { it.quantity }
                    .take(3)
                    .map { TopProductItem(it.menuId, it.menuName, it.quantity, it.totalAmount, it.lastPurchaseDate) }
            }

            _uiState.value = _uiState.value.copy(
                topProducts = topProducts,
                isLoading = false
            )
        }
    }
}

data class ProductStatData(
    val menuId: Int,
    val menuName: String,
    val quantity: Int,
    val totalAmount: Double,
    val lastPurchaseDate: Long
)

class CustomerStatsViewModelFactory(
    private val customerId: Int,
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CustomerStatsViewModel::class.java)) {
            return CustomerStatsViewModel(customerId, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
