package com.example.cafe_management_app.ui.employee

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.AlertDialog
import androidx.compose.material.Card
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.SnackbarHost
import androidx.compose.material.SnackbarHostState
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.TopAppBar
import androidx.compose.material.Surface
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cafe_management_app.R
import com.example.cafe_management_app.ui.components.EmptyState
import com.example.cafe_management_app.ui.theme.CoffeePrimary
import com.example.cafe_management_app.ui.theme.CreamSurface
import com.example.cafe_management_app.ui.theme.ErrorRed
import com.example.cafe_management_app.ui.theme.SoftBrownBg
import com.example.cafe_management_app.ui.theme.StatEmployee
import com.example.cafe_management_app.ui.theme.TextPrimary
import com.example.cafe_management_app.ui.theme.TextSecondary

@Composable
fun EmployeeScreen(
    uiState: EmployeeUiState,
    onBack: () -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (EmployeeItemUi) -> Unit,
    onDeleteClick: (EmployeeItemUi) -> Unit,
    onSaveEmployee: () -> Unit,
    onDismissForm: () -> Unit,
    onConfirmDelete: () -> Unit,
    onDismissDelete: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRoleChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onClearError: () -> Unit,
    onToggleSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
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
            Column {
                Surface(
                    color = CoffeePrimary,
                    elevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = stringResource(R.string.back),
                                tint = Color.White
                            )
                        }
                        Text(
                            text = stringResource(R.string.employee_title),
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            fontSize = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = onToggleSearch) {
                            Icon(
                                Icons.Default.Search,
                                contentDescription = stringResource(R.string.search),
                                tint = Color.White
                            )
                        }
                    }
                }
                if (uiState.showSearch) {
                    Surface(
                        color = SoftBrownBg,
                        elevation = 2.dp
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.search_employee_name),
                                    color = TextSecondary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = stringResource(R.string.search),
                                    tint = TextSecondary
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            singleLine = true,
                            colors = TextFieldDefaults.outlinedTextFieldColors(
                                focusedBorderColor = CoffeePrimary,
                                unfocusedBorderColor = TextSecondary.copy(alpha = 0.3f),
                                textColor = TextPrimary,
                                cursorColor = CoffeePrimary
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                backgroundColor = CoffeePrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.employee_add))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        val filteredItems = uiState.items.filter { item ->
            uiState.searchQuery.isEmpty() ||
                item.name.contains(uiState.searchQuery, ignoreCase = true) ||
                item.username.contains(uiState.searchQuery, ignoreCase = true) ||
                item.role?.contains(uiState.searchQuery, ignoreCase = true) == true
        }

        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(CreamSurface),
                contentAlignment = Alignment.Center
            ) {
                EmptyState(
                    icon = Icons.Default.Person,
                    title = stringResource(R.string.employee_empty),
                    subtitle = stringResource(R.string.employee_empty_hint)
                )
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
                items(filteredItems, key = { it.employeeId }) { item ->
                    EmployeeItemCard(
                        item = item,
                        onEdit = { onEditClick(item) },
                        onDelete = { onDeleteClick(item) }
                    )
                }
            }
        }
    }

    if (uiState.showFormDialog) {
        EmployeeFormDialog(
            uiState = uiState,
            onDismiss = onDismissForm,
            onSave = onSaveEmployee,
            onUsernameChange = onUsernameChange,
            onNameChange = onNameChange,
            onPasswordChange = onPasswordChange,
            onRoleChange = onRoleChange,
            onPhoneChange = onPhoneChange
        )
    }

    if (uiState.showDeleteDialog && uiState.employeeToDelete != null) {
        val message = if (uiState.deleteOrderCount > 0) {
            stringResource(R.string.employee_delete_with_orders, uiState.employeeToDelete.name, uiState.deleteOrderCount)
        } else {
            stringResource(R.string.employee_delete_message, uiState.employeeToDelete.name)
        }

        AlertDialog(
            onDismissRequest = onDismissDelete,
            title = { Text(stringResource(R.string.employee_delete_title), fontWeight = FontWeight.SemiBold) },
            text = { Text(message, fontSize = 14.sp) },
            confirmButton = {
                TextButton(
                    onClick = onConfirmDelete,
                    enabled = uiState.deleteOrderCount == 0
                ) {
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
private fun EmployeeItemCard(
    item: EmployeeItemUi,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(StatEmployee.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = StatEmployee,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.employee_username_label, item.username),
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                item.role?.let { role ->
                    if (role.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.employee_role_label, role),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                item.phone?.let { phone ->
                    if (phone.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.employee_phone_label, phone),
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.employee_order_count, item.orderCount),
                    color = CoffeePrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit), tint = CoffeePrimary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = ErrorRed)
            }
        }
    }
}

@Composable
private fun EmployeeFormDialog(
    uiState: EmployeeUiState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRoleChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit
) {
    val isEdit = uiState.editingEmployeeId != null
    val title = if (isEdit) stringResource(R.string.employee_edit_title) else stringResource(R.string.employee_add_title)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = uiState.formName,
                    onValueChange = onNameChange,
                    label = { Text(stringResource(R.string.employee_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = uiState.formRole,
                    onValueChange = onRoleChange,
                    label = { Text(stringResource(R.string.employee_role)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = uiState.formPhone,
                    onValueChange = onPhoneChange,
                    label = { Text(stringResource(R.string.employee_phone)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                uiState.errorMessage?.let { error ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(text = error, color = ErrorRed, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave) {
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
