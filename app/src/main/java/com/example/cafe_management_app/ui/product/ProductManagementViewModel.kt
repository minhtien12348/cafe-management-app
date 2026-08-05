package com.example.cafe_management_app.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cafe_management_app.data.local.entity.CategoryEntity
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

class ProductManagementViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductManagementUiState())
    val uiState: StateFlow<ProductManagementUiState> = _uiState.asStateFlow()

    init {
        repository.observeMenuWithCategory().onEach { menus ->
            val products = menus.map { item ->
                ProductUi(
                    menuId = item.menu.menuId,
                    name = item.menu.name,
                    price = item.menu.price,
                    description = item.menu.description,
                    categoryId = item.menu.categoryId,
                    categoryName = item.category.categoryName
                )
            }
            _uiState.value = _uiState.value.copy(products = products)
        }.launchIn(viewModelScope)

        repository.observeCategories().onEach { categories ->
            _uiState.value = _uiState.value.copy(categories = categories)
        }.launchIn(viewModelScope)
    }

    fun showAddCategoryDialog(editingCategory: CategoryEntity? = null) {
        _uiState.value = _uiState.value.copy(
            showAddCategoryDialog = true,
            editingCategory = editingCategory,
            categoryFormName = editingCategory?.categoryName ?: "",
            categoryError = null
        )
    }

    fun dismissCategoryDialog() {
        _uiState.value = _uiState.value.copy(
            showAddCategoryDialog = false,
            editingCategory = null,
            categoryFormName = "",
            categoryError = null
        )
    }

    fun updateCategoryFormName(name: String) {
        _uiState.value = _uiState.value.copy(categoryFormName = name)
    }

    fun saveCategory() {
        val state = _uiState.value
        val name = state.categoryFormName.trim()

        if (name.isEmpty()) {
            _uiState.value = state.copy(categoryError = "Please enter category name")
            return
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    if (state.editingCategory != null) {
                        repository.updateCategory(
                            CategoryEntity(
                                categoryId = state.editingCategory.categoryId,
                                categoryName = name
                            )
                        )
                    } else {
                        repository.insertCategory(CategoryEntity(categoryName = name))
                    }
                }
                dismissCategoryDialog()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(categoryError = "Cannot save category")
            }
        }
    }

    fun deleteCategory(category: CategoryEntity) {
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteCategory(category)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    categoryError = "Cannot delete category with products"
                )
            }
        }
    }
}

class ProductManagementViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductManagementViewModel::class.java)) {
            return ProductManagementViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class ProductDetailViewModel(
    private val repository: CafeRepository,
    private val productId: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    init {
        repository.observeMenuWithCategory().onEach { menus ->
            val product = menus.find { it.menu.menuId == productId }
            product?.let {
                val productUi = ProductUi(
                    menuId = it.menu.menuId,
                    name = it.menu.name,
                    price = it.menu.price,
                    description = it.menu.description,
                    categoryId = it.menu.categoryId,
                    categoryName = it.category.categoryName
                )
                _uiState.value = _uiState.value.copy(product = productUi)
            }
        }.launchIn(viewModelScope)

        repository.observeCategories().onEach { categories ->
            _uiState.value = _uiState.value.copy(categories = categories)
        }.launchIn(viewModelScope)
    }

    fun openEditDialog() {
        val product = _uiState.value.product ?: return
        _uiState.value = _uiState.value.copy(
            showEditDialog = true,
            formName = product.name,
            formPrice = if (product.price % 1.0 == 0.0) product.price.toLong().toString() else product.price.toString(),
            formDescription = product.description ?: "",
            formCategoryId = product.categoryId,
            formError = null
        )
    }

    fun dismissEditDialog() {
        _uiState.value = _uiState.value.copy(showEditDialog = false, formError = null)
    }

    fun updateFormName(name: String) {
        _uiState.value = _uiState.value.copy(formName = name)
    }

    fun updateFormPrice(price: String) {
        _uiState.value = _uiState.value.copy(formPrice = price)
    }

    fun updateFormDescription(desc: String) {
        _uiState.value = _uiState.value.copy(formDescription = desc)
    }

    fun selectCategory(categoryId: Int) {
        _uiState.value = _uiState.value.copy(formCategoryId = categoryId)
    }

    fun saveProduct() {
        val state = _uiState.value
        val name = state.formName.trim()
        val price = state.formPrice.trim().replace(",", ".").toDoubleOrNull()
        val categoryId = state.formCategoryId

        when {
            name.isEmpty() -> {
                _uiState.value = state.copy(formError = "Please enter product name")
                return
            }
            price == null || price <= 0 -> {
                _uiState.value = state.copy(formError = "Price must be greater than 0")
                return
            }
            categoryId == null -> {
                _uiState.value = state.copy(formError = "Please select a category")
                return
            }
        }

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.updateMenu(
                        MenuEntity(
                            menuId = productId,
                            categoryId = categoryId!!,
                            name = name,
                            price = price!!,
                            description = state.formDescription.trim().ifEmpty { null }
                        )
                    )
                }
                dismissEditDialog()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(formError = "Cannot save product")
            }
        }
    }

    fun showDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = true)
    }

    fun dismissDeleteDialog() {
        _uiState.value = _uiState.value.copy(showDeleteDialog = false)
    }

    fun confirmDelete(onDeleted: () -> Unit) {
        val product = _uiState.value.product ?: return
        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.deleteMenu(
                        MenuEntity(
                            menuId = product.menuId,
                            categoryId = product.categoryId,
                            name = product.name,
                            price = product.price,
                            description = product.description
                        )
                    )
                }
                dismissDeleteDialog()
                onDeleted()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    showDeleteDialog = false,
                    formError = "Cannot delete product with existing orders"
                )
            }
        }
    }
}

class ProductDetailViewModelFactory(
    private val repository: CafeRepository,
    private val productId: Int
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProductDetailViewModel::class.java)) {
            return ProductDetailViewModel(repository, productId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class AddProductViewModel(
    private val repository: CafeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddProductUiState())
    val uiState: StateFlow<AddProductUiState> = _uiState.asStateFlow()

    init {
        repository.observeCategories().onEach { categories ->
            val defaultCategory = categories.firstOrNull()?.categoryId
            _uiState.value = _uiState.value.copy(
                categories = categories,
                selectedCategoryId = _uiState.value.selectedCategoryId ?: defaultCategory
            )
        }.launchIn(viewModelScope)
    }

    fun updateFormName(name: String) {
        _uiState.value = _uiState.value.copy(formName = name)
    }

    fun updateFormPrice(price: String) {
        _uiState.value = _uiState.value.copy(formPrice = price)
    }

    fun updateFormDescription(desc: String) {
        _uiState.value = _uiState.value.copy(formDescription = desc)
    }

    fun selectCategory(categoryId: Int) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
    }

    fun saveProduct(onSuccess: () -> Unit) {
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

        viewModelScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    repository.insertMenu(
                        MenuEntity(
                            categoryId = categoryId!!,
                            name = name,
                            price = price!!,
                            description = state.formDescription.trim().ifEmpty { null }
                        )
                    )
                }
                onSuccess()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = "Cannot save product")
            }
        }
    }
}

class AddProductViewModelFactory(
    private val repository: CafeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddProductViewModel::class.java)) {
            return AddProductViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
