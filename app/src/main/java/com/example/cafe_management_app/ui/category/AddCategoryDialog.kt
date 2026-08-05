package com.example.cafe_management_app.ui.category

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.AlertDialog
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cafe_management_app.R
import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import com.example.cafe_management_app.ui.theme.CoffeePrimary
import com.example.cafe_management_app.ui.theme.ErrorRed
import com.example.cafe_management_app.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun AddCategoryDialog(
    repository: CafeRepository,
    editingCategory: CategoryEntity? = null,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    var name by remember { mutableStateOf(editingCategory?.categoryName ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    val isEdit = editingCategory != null
    val title = if (isEdit) stringResource(R.string.category_edit_title) else stringResource(R.string.category_add_title)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.SemiBold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        errorMessage = null
                    },
                    label = { Text(stringResource(R.string.category_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = errorMessage != null
                )
                errorMessage?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = it,
                        color = ErrorRed,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmedName = name.trim()
                    if (trimmedName.isEmpty()) {
                        errorMessage = "Please enter category name"
                        return@TextButton
                    }

                    coroutineScope.launch {
                        try {
                            if (isEdit && editingCategory != null) {
                                val updatedCategory = editingCategory.copy(categoryName = trimmedName)
                                repository.updateCategory(updatedCategory)
                            } else {
                                repository.insertCategory(CategoryEntity(categoryName = trimmedName))
                            }
                            onSave()
                        } catch (e: Exception) {
                            errorMessage = "Cannot save category"
                        }
                    }
                }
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
