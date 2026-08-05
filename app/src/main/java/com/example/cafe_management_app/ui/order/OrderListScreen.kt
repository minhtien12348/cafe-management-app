package com.example.cafe_management_app.ui.order

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cafe_management_app.R
import com.example.cafe_management_app.ui.components.EmptyState
import com.example.cafe_management_app.ui.theme.CoffeePrimary
import com.example.cafe_management_app.ui.theme.CreamSurface
import com.example.cafe_management_app.ui.theme.RevenueGreen
import com.example.cafe_management_app.ui.theme.RevenueGreenLight
import com.example.cafe_management_app.ui.theme.SoftBrownBg
import com.example.cafe_management_app.ui.theme.TextPrimary
import com.example.cafe_management_app.ui.theme.TextSecondary
import com.example.cafe_management_app.util.OrderDateFilter
import java.text.NumberFormat
import java.util.Locale

@Composable
fun OrderListScreen(
    uiState: OrderListUiState,
    onFilterSelected: (OrderDateFilter) -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    titleRes: Int = R.string.nav_orders
) {
    var showFilterMenu by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(titleRes),
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = if (onBack != null) {
                    {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                        }
                    }
                } else {
                    {}
                },
                actions = {
                    Box {
                        IconButton(onClick = { showFilterMenu = true }) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = "Filter",
                                tint = Color.White
                            )
                        }
                        DropdownMenu(
                            expanded = showFilterMenu,
                            onDismissRequest = { showFilterMenu = false }
                        ) {
                            DropdownMenuItem(onClick = {
                                onFilterSelected(OrderDateFilter.ALL)
                                showFilterMenu = false
                            }) {
                                Text(
                                    text = "All",
                                    fontWeight = if (uiState.selectedFilter == OrderDateFilter.ALL) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.selectedFilter == OrderDateFilter.ALL) CoffeePrimary else TextPrimary
                                )
                            }
                            DropdownMenuItem(onClick = {
                                onFilterSelected(OrderDateFilter.TODAY)
                                showFilterMenu = false
                            }) {
                                Text(
                                    text = stringResource(R.string.filter_today),
                                    fontWeight = if (uiState.selectedFilter == OrderDateFilter.TODAY) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.selectedFilter == OrderDateFilter.TODAY) CoffeePrimary else TextPrimary
                                )
                            }
                            DropdownMenuItem(onClick = {
                                onFilterSelected(OrderDateFilter.YESTERDAY)
                                showFilterMenu = false
                            }) {
                                Text(
                                    text = stringResource(R.string.filter_yesterday),
                                    fontWeight = if (uiState.selectedFilter == OrderDateFilter.YESTERDAY) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.selectedFilter == OrderDateFilter.YESTERDAY) CoffeePrimary else TextPrimary
                                )
                            }
                            DropdownMenuItem(onClick = {
                                onFilterSelected(OrderDateFilter.WEEK)
                                showFilterMenu = false
                            }) {
                                Text(
                                    text = stringResource(R.string.filter_week),
                                    fontWeight = if (uiState.selectedFilter == OrderDateFilter.WEEK) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.selectedFilter == OrderDateFilter.WEEK) CoffeePrimary else TextPrimary
                                )
                            }
                            DropdownMenuItem(onClick = {
                                onFilterSelected(OrderDateFilter.MONTH)
                                showFilterMenu = false
                            }) {
                                Text(
                                    text = stringResource(R.string.filter_month),
                                    fontWeight = if (uiState.selectedFilter == OrderDateFilter.MONTH) FontWeight.Bold else FontWeight.Normal,
                                    color = if (uiState.selectedFilter == OrderDateFilter.MONTH) CoffeePrimary else TextPrimary
                                )
                            }
                        }
                    }
                },
                backgroundColor = CoffeePrimary,
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamSurface)
                .padding(padding)
        ) {
            if (uiState.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyState(
                        icon = Icons.Default.Receipt,
                        title = stringResource(R.string.order_list_empty)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(uiState.items, key = { it.orderId }) { item ->
                        OrderListItemCard(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderListItemCard(item: OrderItemUi) {
    val (bgColor, fgColor) = when (item.status) {
        OrderStatus.COMPLETED -> RevenueGreenLight to RevenueGreen
        else -> SoftBrownBg to TextSecondary
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 3.dp,
                shape = RoundedCornerShape(14.dp)
            ),
        shape = RoundedCornerShape(14.dp),
        backgroundColor = CreamSurface
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SoftBrownBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.customerName.take(2).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = CoffeePrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = item.customerName,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        fontSize = 15.sp
                    )
                }
                Text(
                    text = formatCurrency(item.totalPrice),
                    fontWeight = FontWeight.Bold,
                    color = CoffeePrimary,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = formatOrderTime(item.orderTime),
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = stringResource(R.string.order_employee_label, item.employeeName),
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = item.detailsSummary, color = TextPrimary, fontSize = 12.sp, maxLines = 1)
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = bgColor
                ) {
                    Text(
                        text = item.status,
                        color = fgColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }
    }
}

private fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
    return "${formatter.format(amount)} đ"
}

private fun formatOrderTime(timestamp: Long): String {
    return java.text.SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale("vi", "VN"))
        .format(java.util.Date(timestamp))
}
