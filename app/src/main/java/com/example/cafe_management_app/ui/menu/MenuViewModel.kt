package com.example.cafe_management_app.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.MenuEntity
import com.example.cafe_management_app.data.repository.CafeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MenuViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        repository.observeMenuWithCategory().onEach { menus ->
            val items = menus.map { item ->
                MenuItemUi(
                    menuId = item.menu.menuId,
                    name = item.menu.name,
                    price = item.menu.price,
                    description = item.menu.description,
                    categoryId = item.menu.categoryId,
                    categoryName = item.category.categoryName
                )
            }
            _uiState.value = _uiState.value.copy(items = items)
        }.launchIn(viewModelScope)

        repository.observeCategories().onEach { categories ->
            _uiState.value = _uiState.value.copy(categories = categories)
        }.launchIn(viewModelScope)
    }

    fun openAddDialog() {
        val defaultCategoryId = _uiState.value.categories.firstOrNull()?.categoryId
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingMenuId = null,
            formName = "",
            formPrice = "",
            formDescription = "",
            selectedCategoryId = defaultCategoryId,
            errorMessage = null
        )
    }

    fun openEditDialog(item: MenuItemUi) {
        _uiState.value = _uiState.value.copy(
            showFormDialog = true,
            editingMenuId = item.menuId,
            formName = item.name,
            formPrice = formatPriceInput(item.price),
            formDescription = item.description.orEmpty(),
            selectedCategoryId = item.categoryId,
            errorMessage = null
        )
    }

    fun dismissFormDialog() {
        _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
    }

    fun updateFormName(value: String) {
        _uiState.value = _uiState.value.copy(formName = value)
    }

    fun updateFormPrice(value: String) {
        _uiState.value = _uiState.value.copy(formPrice = value)
    }

    fun updateFormDescription(value: String) {
        _uiState.value = _uiState.value.copy(formDescription = value)
    }

    fun selectCategory(categoryId: Int) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
    }

    fun saveMenu() {
        val state = _uiState.value
        val name = state.formName.trim()
        val price = state.formPrice.trim().replace(",", ".").toDoubleOrNull()
        val categoryId = state.selectedCategoryId

        when {
            name.isEmpty() -> {
                _uiState.value = state.copy(errorMessage = "Please enter product name")
                return
            }
            price == null || price <= 0 -> {
                _uiState.value = state.copy(errorMessage = "Price must be greater than 0")
                return
            }
            categoryId == null -> {
                _uiState.value = state.copy(errorMessage = "Please select a category")
                return
            }
        }

        val validCategoryId = categoryId!!
        val validPrice = price!!

        viewModelScope.launch {
            val menu = MenuEntity(
                menuId = state.editingMenuId ?: 0,
                categoryId = validCategoryId,
                name = name,
                price = validPrice,
                description = state.formDescription.trim().ifEmpty { null }
            )
            withContext(Dispatchers.IO) {
                if (state.editingMenuId == null) {
                    repository.insertMenu(menu)
                } else {
                    repository.updateMenu(menu)
                }
            }
            _uiState.value = _uiState.value.copy(showFormDialog = false, errorMessage = null)
        }
    }

    fun openDeleteDialog(item: MenuItemUi) {
        _uiState.value = _uiState.value.copy(
            showDeleteDialog = true,
            menuToDelete = item,
            errorMessage = null
        )
    }

    fun dismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = false, menuToDelete = null)
    }

    fun confirmDelete() {
        val item = _uiState.value.menuToDelete ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteMenu(
                        MenuEntity(
                            menuId = item.menuId,
                            categoryId = item.categoryId,
                            name = item.name,
                            price = item.price,
                            description = item.description
                        )
                    )
                }
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    menuToDelete = null,
                    errorMessage = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    menuToDelete = null,
                    errorMessage = "Cannot delete product with existing orders"
                )
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    private fun formatPriceInput(price: Double): String {
        return if (price % 1.0 == 0.0) price.toLong().toString() else price.toString()
    }
}

class MenuViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MenuViewModel::class.java)) {
            return MenuViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
