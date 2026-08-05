package com.example.cafe_management_app.ui.menu

import com.example.cafe_management_app.data.local.entity.CategoryEntity

data class MenuItemUi(
    val menuId: Int,
    val name: String,
    val price: Double,
    val description: String?,
    val categoryId: Int,
    val categoryName: String
)

data class MenuUiState(
    val items: List<MenuItemUi> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val showFormDialog: Boolean = false,
    val editingMenuId: Int? = null,
    val formName: String = "",
    val formPrice: String = "",
    val formDescription: String = "",
    val selectedCategoryId: Int? = null,
    val showDeleteDialog: Boolean = false,
    val menuToDelete: MenuItemUi? = null,
    val errorMessage: String? = null
)
