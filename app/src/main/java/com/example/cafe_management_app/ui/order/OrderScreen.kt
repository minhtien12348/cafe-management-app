package com.example.cafe_management_app.ui.order

import androidx.annotation.StringRes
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AlertDialog
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.RadioButton
import androidx.compose.material.Scaffold
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cafe_management_app.R
import com.example.cafe_management_app.ui.theme.CoffeePrimary
import com.example.cafe_management_app.ui.theme.CreamSurface
import com.example.cafe_management_app.ui.theme.ErrorRed
import com.example.cafe_management_app.ui.theme.RevenueGreen
import com.example.cafe_management_app.ui.theme.RevenueGreenLight
import com.example.cafe_management_app.ui.theme.SoftBrownBg
import com.example.cafe_management_app.ui.theme.TextPrimary
import com.example.cafe_management_app.ui.theme.TextSecondary
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrderScreen(
    uiState: OrderUiState,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (OrderItemUi) -> Unit,
    onDeleteClick: (OrderItemUi) -> Unit,
    onSaveOrder: () -> Unit,
    onDismissForm: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onEmployeeSelect: (Int) -> Unit,
    onStatusSelect: (String) -> Unit,
    onMenuSelect: (Int) -> Unit,
    onAddQuantityChange: (String) -> Unit,
    onAddLineItem: () -> Unit,
    onRemoveLineItem: (Int) -> Unit,
    onClearError: () -> Unit,
    @StringRes titleRes: Int = R.string.order_title,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            onClearError()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(titleRes),
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                backgroundColor = CoffeePrimary,
                contentColor = Color.White
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                backgroundColor = CoffeePrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.order_add))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (uiState.items.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(CreamSurface)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SoftBrownBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = stringResource(R.string.order_empty), color = TextSecondary, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = stringResource(R.string.order_empty_hint), color = TextSecondary, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CreamSurface)
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.items, key = { it.orderId }) { item ->
                    OrderItemCard(
                        item = item,
                        onEdit = { onEditClick(item) },
                        onDelete = { onDeleteClick(item) }
                    )
                }
            }
        }
    }

    if (uiState.showFormDialog) {
        OrderFormDialog(
            uiState = uiState,
            onDismiss = onDismissForm,
            onSave = onSaveOrder,
            onEmployeeSelect = onEmployeeSelect,
            onStatusSelect = onStatusSelect,
            onMenuSelect = onMenuSelect,
            onAddQuantityChange = onAddQuantityChange,
            onAddLineItem = onAddLineItem,
            onRemoveLineItem = onRemoveLineItem
        )
    }

    if (uiState.showDeleteDialog && uiState.orderToDelete != null) {
        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text(stringResource(R.string.order_delete_title), fontWeight = FontWeight.SemiBold) },
            text = {
                Text(
                    stringResource(R.string.order_delete_message, uiState.orderToDelete.orderId),
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirmDelete) {
                    Text(stringResource(R.string.delete), color = ErrorRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDelete) {
                    Text(stringResource(R.string.cancel), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun OrderItemCard(
    item: OrderItemUi,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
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
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(SoftBrownBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${item.orderId}",
                            fontWeight = FontWeight.Bold,
                            color = CoffeePrimary,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.order_label, item.orderId),
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            fontSize = 15.sp
                        )
                        Text(text = formatOrderTime(item.orderTime), color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.order_employee_label, item.employeeName),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = item.detailsSummary, color = TextPrimary, fontSize = 13.sp)
                }
                Text(
                    text = formatCurrency(item.totalPrice),
                    fontWeight = FontWeight.Bold,
                    color = CoffeePrimary,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit), tint = CoffeePrimary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = ErrorRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun OrderFormDialog(
    uiState: OrderUiState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onEmployeeSelect: (Int) -> Unit,
    onStatusSelect: (String) -> Unit,
    onMenuSelect: (Int) -> Unit,
    onAddQuantityChange: (String) -> Unit,
    onAddLineItem: () -> Unit,
    onRemoveLineItem: (Int) -> Unit
) {
    val isEdit = uiState.editingOrderId != null
    val title = if (isEdit) stringResource(R.string.order_edit_title) else stringResource(R.string.order_add_title)
    val formTotal = uiState.lineItems.sumOf { it.lineTotal }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(stringResource(R.string.order_form_employee), fontWeight = FontWeight.Medium, color = TextPrimary)
                if (uiState.employees.isEmpty()) {
                    Text(text = stringResource(R.string.order_no_employee), color = ErrorRed, fontSize = 13.sp)
                } else {
                    uiState.employees.forEach { employee ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEmployeeSelect(employee.employeeId) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.selectedEmployeeId == employee.employeeId,
                                onClick = { onEmployeeSelect(employee.employeeId) }
                            )
                            Text(employee.name, color = TextPrimary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.order_form_status), fontWeight = FontWeight.Medium, color = TextPrimary)
                OrderStatus.ALL.forEach { status ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onStatusSelect(status) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = uiState.selectedStatus == status,
                            onClick = { onStatusSelect(status) }
                        )
                        Text(status, color = TextPrimary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.order_form_items), fontWeight = FontWeight.Medium, color = TextPrimary)

                if (uiState.menus.isEmpty()) {
                    Text(text = stringResource(R.string.order_no_menu), color = ErrorRed, fontSize = 13.sp)
                } else {
                    uiState.menus.forEach { menu ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onMenuSelect(menu.menuId) }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.selectedMenuId == menu.menuId,
                                onClick = { onMenuSelect(menu.menuId) }
                            )
                            Text("${menu.name} — ${formatCurrency(menu.price)}", color = TextPrimary, fontSize = 13.sp)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = uiState.addQuantity,
                            onValueChange = onAddQuantityChange,
                            label = { Text(stringResource(R.string.order_quantity)) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(onClick = onAddLineItem) {
                            Text(stringResource(R.string.order_add_item))
                        }
                    }
                }

                uiState.lineItems.forEach { line ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(line.menuName, fontWeight = FontWeight.Medium, color = TextPrimary, fontSize = 13.sp)
                            Text("${line.quantity} x ${formatCurrency(line.unitPrice)}", color = TextSecondary, fontSize = 12.sp)
                        }
                        Text(formatCurrency(line.lineTotal), color = CoffeePrimary, fontWeight = FontWeight.SemiBold)
                        IconButton(onClick = { onRemoveLineItem(line.menuId) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = ErrorRed, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                if (uiState.lineItems.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = RevenueGreenLight,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.order_total, formatCurrency(formTotal)),
                            fontWeight = FontWeight.Bold,
                            color = RevenueGreen,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                uiState.errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = error, color = ErrorRed, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSave,
                enabled = uiState.employees.isNotEmpty() && uiState.menus.isNotEmpty()
            ) {
                Text(stringResource(R.string.save), color = CoffeePrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = TextSecondary)
            }
        }
    )
}

@Composable
private fun OrderStatusBadge(status: String) {
    val (bg, fg) = when (status) {
        OrderStatus.COMPLETED -> RevenueGreenLight to RevenueGreen
        OrderStatus.CANCELLED -> SoftBrownBg to TextSecondary
        else -> SoftBrownBg to TextSecondary
    }
    Text(
        text = status,
        color = fg,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    )
}

private fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("vi", "VN"))
    return "${formatter.format(amount)} đ"
}

private fun formatOrderTime(timestamp: Long): String {
    return SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale("vi", "VN")).format(Date(timestamp))
}
