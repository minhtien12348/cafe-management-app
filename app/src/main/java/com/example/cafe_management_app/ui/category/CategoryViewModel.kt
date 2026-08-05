package com.example.cafe_management_app.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CategoryViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        repository.observeCategories().onEach { categories ->
            val items = categories.map { category ->
                CategoryItemUi(
                    categoryId = category.categoryId,
                    categoryName = category.categoryName,
                    menuCount = 0
                )
            }
            _uiState.value = _uiState.value.copy(items = items)
            refreshMenuCounts(items)
        }.launchIn(viewModelScope)
    }

    private fun refreshMenuCounts(items: List<CategoryItemUi>) {
        viewModelScope.launch {
            val withCounts = items.map { item ->
                val count = withContext(Dispatchers.IO) {
                    repository.countMenusInCategory(item.categoryId)
                }
                item.copy(menuCount = count)
            }
            _uiState.value = _uiState.value.copy(items = withCounts)
        }
    }

    fun openAddDialog() {
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingCategoryId = null,
            formName = "",
            errorMessage = null
        )
    }

    fun openEditDialog(item: CategoryItemUi) {
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingCategoryId = item.categoryId,
            formName = item.categoryName,
            errorMessage = null
        )
    }

    fun dismissFormDialog() {
        _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
    }

    fun updateFormName(value: String) {
        _uiState.value = _uiState.value.copy(formName = value)
    }

    fun saveCategory() {
        val state = _uiState.value
        val name = state.formName.trim()

        if (name.isEmpty()) {
            _uiState.value = state.copy(errorMessage = "Please enter category name")
            return
        }

        viewModelScope.launch {
            val category = CategoryEntity(
                categoryId = state.editingCategoryId ?: 0,
                categoryName = name
            )
            withContext(Dispatchers.IO) {
                if (state.editingCategoryId == null) {
                    repository.insertCategory(category)
                } else {
                    repository.updateCategory(category)
                }
            }
            _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
        }
    }

    fun openDeleteDialog(item: CategoryItemUi) {
        viewModelScope.launch {
            val menuCount = withContext(Dispatchers.IO) {
                repository.countMenusInCategory(item.categoryId)
            }
            _uiState.value = _uiState.value.copy(
                showDeleteDialog = true,
                categoryToDelete = item,
                deleteMenuCount = menuCount,
                errorMessage = null
            )
        }
    }

    fun dismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(
            showDeleteDialog = false,
            categoryToDelete = null,
            deleteMenuCount = 0
        )
    }

    fun confirmDelete() {
        val item = _uiState.value.categoryToDelete ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteCategory(
                        CategoryEntity(
                            categoryId = item.categoryId,
                            categoryName = item.categoryName
                        )
                    )
                }
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    categoryToDelete = null,
                    deleteMenuCount = 0,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    categoryToDelete = null,
                    deleteMenuCount = 0,
                    errorMessage = "Cannot delete category"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}

class CategoryViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CategoryViewModel::class.java)) {
            return CategoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
