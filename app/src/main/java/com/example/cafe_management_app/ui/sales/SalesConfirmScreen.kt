package com.example.cafe_management_app.ui.sales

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
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.RadioButton
import androidx.compose.material.Scaffold
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cafe_management_app.R
import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import com.example.cafe_management_app.ui.order.OrderLineItemUi
import com.example.cafe_management_app.ui.theme.CoffeePrimary
import com.example.cafe_management_app.ui.theme.CreamSurface
import com.example.cafe_management_app.ui.theme.ErrorRed
import com.example.cafe_management_app.ui.theme.RevenueGreen
import com.example.cafe_management_app.ui.theme.RevenueGreenLight
import com.example.cafe_management_app.ui.theme.SoftBrownBg
import com.example.cafe_management_app.ui.theme.StatEmployee
import com.example.cafe_management_app.ui.theme.TextPrimary
import com.example.cafe_management_app.ui.theme.TextSecondary
import com.example.cafe_management_app.util.formatCurrency

@Composable
fun SalesConfirmScreen(
    uiState: SalesUiState,
    onBack: () -> Unit,
    onIncrement: (Int) -> Unit,
    onDecrement: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onPayClick: () -> Unit,
    onPaymentMethodSelect: (String) -> Unit,
    onDismissPayment: () -> Unit,
    onConfirmPayment: () -> Unit,
    onClearError: () -> Unit,
    onEmployeeSelect: (Int) -> Unit,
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
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.sales_confirm_title),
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
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            Surface(
                modifier = Modifier.shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                ),
                color = CreamSurface,
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
            ) {
                Button(
                    onClick = onPayClick,
                    enabled = uiState.lineItems.isNotEmpty() && !uiState.isSaving,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = CoffeePrimary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sales_pay),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(CreamSurface)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EmployeeDropdown(
                    employees = uiState.employees,
                    selectedEmployeeId = uiState.selectedEmployeeId,
                    onEmployeeSelect = onEmployeeSelect
                )
            }

            items(uiState.lineItems, key = { it.menuId }) { line ->
                ConfirmLineItem(
                    line = line,
                    onIncrement = { onIncrement(line.menuId) },
                    onDecrement = { onDecrement(line.menuId) }
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 3.dp,
                            shape = RoundedCornerShape(14.dp)
                        ),
                    shape = RoundedCornerShape(14.dp),
                    backgroundColor = RevenueGreenLight
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SummaryRow(
                            label = stringResource(R.string.sales_total_items),
                            value = uiState.confirmTotalItems.toString()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SummaryRow(
                            label = stringResource(R.string.sales_total_amount),
                            value = formatCurrency(uiState.confirmTotalPrice),
                            valueBold = true
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.orderNote,
                    onValueChange = onNoteChange,
                    label = { Text(stringResource(R.string.sales_note_optional)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }
        }
    }

    if (uiState.showPaymentDialog) {
        PaymentMethodDialog(
            selectedMethod = uiState.selectedPaymentMethod,
            isSaving = uiState.isSaving,
            onMethodSelect = onPaymentMethodSelect,
            onDismiss = onDismissPayment,
            onConfirm = onConfirmPayment
        )
    }
}

@Composable
private fun EmployeeDropdown(
    employees: List<EmployeeEntity>,
    selectedEmployeeId: Int?,
    onEmployeeSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedEmployee = employees.find { it.employeeId == selectedEmployeeId }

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
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(StatEmployee.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = StatEmployee,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.assigned_staff),
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftBrownBg)
                        .clickable { expanded = true }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedEmployee?.name ?: stringResource(R.string.select_employee),
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = null,
                        tint = TextSecondary
                    )
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    employees.forEach { employee ->
                        DropdownMenuItem(onClick = {
                            onEmployeeSelect(employee.employeeId)
                            expanded = false
                        }) {
                            Text(
                                text = employee.name,
                                fontWeight = if (employee.employeeId == selectedEmployeeId)
                                    FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmLineItem(
    line: OrderLineItemUi,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(line.menuName, fontWeight = FontWeight.SemiBold, color = TextPrimary, fontSize = 15.sp)
                Text(
                    text = formatCurrency(line.unitPrice),
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = SoftBrownBg
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(4.dp)) {
                    IconButton(onClick = onDecrement, modifier = Modifier.size(32.dp)) {
                        Text("−", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = CoffeePrimary)
                    }
                    Text(
                        text = line.quantity.toString(),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(32.dp),
                        fontSize = 16.sp,
                        color = TextPrimary
                    )
                    IconButton(onClick = onIncrement, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.sales_increase), tint = CoffeePrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = formatCurrency(line.lineTotal),
                fontWeight = FontWeight.Bold,
                color = CoffeePrimary,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextSecondary, fontSize = 14.sp)
        Text(
            text = value,
            fontWeight = if (valueBold) FontWeight.Bold else FontWeight.Normal,
            color = if (valueBold) RevenueGreen else TextPrimary,
            fontSize = if (valueBold) 18.sp else 14.sp
        )
    }
}

@Composable
private fun PaymentMethodDialog(
    selectedMethod: String,
    isSaving: Boolean,
    onMethodSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(stringResource(R.string.sales_payment_title), fontWeight = FontWeight.SemiBold) },
        text = {
            Column {
                PaymentMethod.ALL.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMethodSelect(method) }
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedMethod == method,
                            onClick = { onMethodSelect(method) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = method, color = TextPrimary)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Divider()
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isSaving) {
                Text(stringResource(R.string.sales_confirm_payment), color = CoffeePrimary, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text(stringResource(R.string.cancel), color = TextSecondary)
            }
        }
    )
}
