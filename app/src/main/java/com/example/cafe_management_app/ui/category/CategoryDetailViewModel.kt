package com.example.cafe_management_app.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.local.relation.MenuWithCategory
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CategoryDetailUiState(
    val category: CategoryEntity? = null,
    val products: List<MenuWithCategory> = emptyList(),
    val showSearch: Boolean = false,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class CategoryDetailViewModel(
    private val categoryId: Int,
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryDetailUiState())
    val uiState: StateFlow<CategoryDetailUiState> = _uiState.asStateFlow()

    init {
        loadCategory()
    }

    private fun loadCategory() {
        viewModelScope.launch {
            repository.observeCategories().onEach { categories ->
                val category = categories.find { it.categoryId == categoryId }
                _uiState.value = _uiState.value.copy(category = category)
            }.launchIn(viewModelScope)
        }

        viewModelScope.launch {
            repository.observeMenuWithCategory().onEach { allProducts ->
                val categoryProducts = allProducts.filter {
                    it.menu.categoryId == categoryId
                }
                _uiState.value = _uiState.value.copy(products = categoryProducts)
            }.launchIn(viewModelScope)
        }
    }

    fun toggleSearch() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            showSearch = !currentState.showSearch,
            searchQuery = if (currentState.showSearch) "" else currentState.searchQuery
        )
    }

    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    fun deleteCategory() {
        val category = _uiState.value.category ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteCategory(category)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Cannot delete category"
                )
            }
        }
    }
}

class CategoryDetailViewModelFactory(
    private val categoryId: Int,
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CategoryDetailViewModel::class.java)) {
            return CategoryDetailViewModel(categoryId, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
