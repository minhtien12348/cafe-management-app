package com.example.cafe_management_app.ui.product

import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.local.entity.MenuEntity

data class ProductUi(
    val menuId: Int,
    val name: String,
    val price: Double,
    val description: String?,
    val categoryId: Int,
    val categoryName: String
)

data class ProductManagementUiState(
    val products: List<ProductUi> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val showAddCategoryDialog: Boolean = false,
    val editingCategory: CategoryEntity? = null,
    val categoryFormName: String = "",
    val categoryError: String? = null
)

data class ProductDetailUiState(
    val product: ProductUi? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val showEditDialog: Boolean = false,
    val formName: String = "",
    val formPrice: String = "",
    val formDescription: String = "",
    val formCategoryId: Int? = null,
    val formError: String? = null,
    val showDeleteDialog: Boolean = false
)

data class AddProductUiState(
    val categories: List<CategoryEntity> = emptyList(),
    val formName: String = "",
    val formPrice: String = "",
    val formDescription: String = "",
    val selectedCategoryId: Int? = null,
    val errorMessage: String? = null
)
