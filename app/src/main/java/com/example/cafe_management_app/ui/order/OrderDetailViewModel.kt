package com.example.cafe_management_app.ui.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OrderDetailViewModel(
    private val orderId: Int,
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderDetailUiState())
    val uiState: StateFlow<OrderDetailUiState> = _uiState.asStateFlow()

    init {
        loadOrderDetail()
    }

    private fun loadOrderDetail() {
        viewModelScope.launch {
            val orderDetail = withContext(Dispatchers.IO) {
                repository.getOrderWithDetails(orderId)
            }

            if (orderDetail != null) {
                val order = orderDetail.order
                val details = orderDetail.details

                // Get employee name
                val employeeName = withContext(Dispatchers.IO) {
                    repository.getEmployeeById(order.employeeId)?.name ?: ""
                }

                // Get customer name
                val customerName = if (order.customerId != null) {
                    withContext(Dispatchers.IO) {
                        repository.getCustomerById(order.customerId)?.name
                    } ?: "Walk-in customer"
                } else {
                    "Walk-in customer"
                }

                val items = details.map { detail ->
                    OrderItemDetail(
                        menuName = withContext(Dispatchers.IO) {
                            repository.getMenuById(detail.menuId)?.name ?: "Product"
                        },
                        price = detail.price,
                        quantity = detail.quantity,
                        totalPrice = detail.price * detail.quantity
                    )
                }

                val totalItems = details.sumOf { it.quantity }

                _uiState.value = OrderDetailUiState(
                    isLoading = false,
                    orderId = order.orderId,
                    orderTime = order.orderTime,
                    customerName = customerName,
                    employeeName = employeeName,
                    items = items,
                    totalItems = totalItems,
                    totalPrice = order.totalPrice ?: 0.0,
                    note = order.note,
                    paymentMethod = order.paymentMethod,
                    status = order.status
                )
            } else {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}

class OrderDetailViewModelFactory(
    private val orderId: Int,
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OrderDetailViewModel::class.java)) {
            return OrderDetailViewModel(orderId, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
