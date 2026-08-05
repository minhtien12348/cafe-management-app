package com.example.cafe_management_app.ui.category

data class CategoryItemUi(
    val categoryId: Int,
    val categoryName: String,
    val menuCount: Int
)

data class CategoryUiState(
    val items: List<CategoryItemUi> = emptyList(),
    val showFormDialog: Boolean = false,
    val editingCategoryId: Int? = null,
    val formName: String = "",
    val showDeleteDialog: Boolean = false,
    val categoryToDelete: CategoryItemUi? = null,
    val deleteMenuCount: Int = 0,
    val errorMessage: String? = null
)
