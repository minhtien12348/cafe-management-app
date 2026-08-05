package com.example.cafe_management_app.navigation



import androidx.compose.foundation.layout.padding

import androidx.compose.material.BottomNavigation

import androidx.compose.material.BottomNavigationItem

import androidx.compose.material.Icon

import androidx.compose.material.Scaffold

import androidx.compose.material.Text

import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star

import androidx.compose.material.icons.filled.Home

import androidx.compose.material.icons.filled.ShoppingCart

import androidx.compose.runtime.Composable

import androidx.compose.runtime.collectAsState

import androidx.compose.runtime.getValue

import androidx.compose.runtime.mutableStateOf

import androidx.compose.runtime.remember

import androidx.compose.runtime.setValue

import androidx.compose.ui.Modifier

import androidx.compose.ui.res.stringResource

import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.navigation.NavGraph.Companion.findStartDestination

import androidx.navigation.navArgument

import androidx.navigation.NavType

import androidx.navigation.compose.NavHost

import androidx.navigation.compose.composable

import androidx.navigation.compose.currentBackStackEntryAsState

import androidx.navigation.compose.navigation

import androidx.navigation.compose.rememberNavController

import com.example.cafe_management_app.R

import com.example.cafe_management_app.data.repository.CafeRepository

import com.example.cafe_management_app.ui.category.CategoryScreen

import com.example.cafe_management_app.ui.customer.CustomerScreen

import com.example.cafe_management_app.ui.customer.CustomerStatsScreen

import com.example.cafe_management_app.ui.customer.CustomerViewModel

import com.example.cafe_management_app.ui.customer.CustomerViewModelFactory

import com.example.cafe_management_app.ui.customer.CustomerStatsViewModel

import com.example.cafe_management_app.ui.customer.CustomerStatsViewModelFactory

import com.example.cafe_management_app.ui.category.CategoryViewModel

import com.example.cafe_management_app.ui.category.CategoryViewModelFactory

import com.example.cafe_management_app.ui.employee.EmployeeScreen

import com.example.cafe_management_app.ui.employee.EmployeeViewModel

import com.example.cafe_management_app.ui.employee.EmployeeViewModelFactory

import com.example.cafe_management_app.ui.menu.MenuScreen

import com.example.cafe_management_app.ui.menu.MenuViewModel

import com.example.cafe_management_app.ui.menu.MenuViewModelFactory

import com.example.cafe_management_app.ui.order.OrderListScreen

import com.example.cafe_management_app.ui.order.OrderDetailScreen

import com.example.cafe_management_app.ui.order.OrderListViewModel

import com.example.cafe_management_app.ui.order.OrderListViewModelFactory

import com.example.cafe_management_app.ui.order.OrderDetailViewModel

import com.example.cafe_management_app.ui.order.OrderDetailViewModelFactory

import com.example.cafe_management_app.ui.sales.SalesConfirmScreen

import com.example.cafe_management_app.ui.sales.SalesProductScreen

import com.example.cafe_management_app.ui.sales.SalesViewModel

import com.example.cafe_management_app.ui.sales.SalesViewModelFactory

import com.example.cafe_management_app.ui.overview.DashboardViewModel

import com.example.cafe_management_app.ui.overview.DashboardViewModelFactory

import com.example.cafe_management_app.ui.overview.OverviewScreen

import com.example.cafe_management_app.ui.product.ProductManagementScreen

import com.example.cafe_management_app.ui.product.ProductManagementViewModel

import com.example.cafe_management_app.ui.product.ProductManagementViewModelFactory

import com.example.cafe_management_app.ui.product.ProductDetailScreen

import com.example.cafe_management_app.ui.product.ProductDetailViewModel

import com.example.cafe_management_app.ui.product.ProductDetailViewModelFactory

import com.example.cafe_management_app.ui.product.AddProductScreen

import com.example.cafe_management_app.ui.product.AddProductViewModel

import com.example.cafe_management_app.ui.product.AddProductViewModelFactory

import com.example.cafe_management_app.ui.category.CategoryDetailScreen

import com.example.cafe_management_app.ui.category.AddCategoryDialog

import com.example.cafe_management_app.ui.report.ReportScreen

import com.example.cafe_management_app.ui.report.ReportViewModel

import com.example.cafe_management_app.ui.report.ReportViewModelFactory



object Routes {

    const val LOGIN = "login"

    const val HOME = "home"

    const val REPORTS = "reports"

    const val ORDERS_TAB = "orders_tab"

    const val PRODUCT_MANAGEMENT = "product_management"

    const val PRODUCT_DETAIL = "product_detail"

    const val ADD_PRODUCT = "add_product"

    const val CATEGORY_DETAIL = "category_detail"

    const val MENU = "menu"

    const val CATEGORY = "category"

    const val EMPLOYEE = "employee"

    const val CUSTOMER = "customer"

    const val CUSTOMER_STATS = "customer_stats"

    const val SALES_GRAPH = "sales_graph"

    const val SALES_PRODUCTS = "sales_products"

    const val SALES_CONFIRM = "sales_confirm"

    const val SALES_ORDERS = "sales_orders"

    const val ORDER_DETAIL = "order_detail"

}



private val bottomNavRoutes = setOf(

    Routes.HOME,

    Routes.REPORTS,

    Routes.ORDERS_TAB

)



@Composable

fun CafeNavHost(
    repository: CafeRepository,
    onLogout: () -> Unit = {}
) {

    val navController = rememberNavController()

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in bottomNavRoutes



    fun navigateToTab(route: String) {

        navController.navigate(route) {

            popUpTo(navController.graph.findStartDestination().id) {

                saveState = true

            }

            launchSingleTop = true

            restoreState = true

        }

    }



    Scaffold(

        bottomBar = {

            if (showBottomBar) {

                BottomNavigation(backgroundColor = androidx.compose.material.MaterialTheme.colors.surface) {

                    BottomNavigationItem(

                        icon = { Icon(Icons.Default.Home, contentDescription = null) },

                        label = { Text(stringResource(R.string.nav_management)) },

                        selected = currentRoute == Routes.HOME,

                        onClick = { navigateToTab(Routes.HOME) }

                    )

                    BottomNavigationItem(

                        icon = { Icon(Icons.Default.Assessment, contentDescription = null) },

                        label = { Text(stringResource(R.string.nav_reports)) },

                        selected = currentRoute == Routes.REPORTS,

                        onClick = { navigateToTab(Routes.REPORTS) }

                    )

                    BottomNavigationItem(

                        icon = { Icon(Icons.Default.Receipt, contentDescription = null) },

                        label = { Text(stringResource(R.string.nav_orders)) },

                        selected = currentRoute == Routes.ORDERS_TAB,

                        onClick = { navigateToTab(Routes.ORDERS_TAB) }

                    )

                }

            }

        }

    ) { innerPadding ->

        NavHost(

            navController = navController,

            startDestination = Routes.HOME,

            modifier = Modifier.padding(innerPadding)

        ) {

            composable(Routes.HOME) {

                val viewModel: DashboardViewModel = viewModel(

                    factory = DashboardViewModelFactory(repository)

                )

                val uiState by viewModel.uiState.collectAsState()



                OverviewScreen(

                    uiState = uiState,

                    onNavigateToProductManagement = { navController.navigate(Routes.PRODUCT_MANAGEMENT) },

                    onNavigateToCustomer = { navController.navigate(Routes.CUSTOMER) },

                    onNavigateToEmployee = { navController.navigate(Routes.EMPLOYEE) },

                    onNavigateToSales = { navController.navigate(Routes.SALES_GRAPH) },

                    onLogout = onLogout

                )

            }



            navigation(

                route = Routes.SALES_GRAPH,

                startDestination = Routes.SALES_PRODUCTS

            ) {

                composable(Routes.SALES_PRODUCTS) { entry ->
                    val customerId = entry.arguments?.getString("customerId")?.toIntOrNull()

                    val parentEntry = remember(entry) {

                        navController.getBackStackEntry(Routes.SALES_GRAPH)

                    }

                    val viewModel: SalesViewModel = viewModel(

                        parentEntry,

                        factory = SalesViewModelFactory(repository, customerId)

                    )

                    val uiState by viewModel.uiState.collectAsState()



                    SalesProductScreen(

                        uiState = uiState,

                        onBack = { navController.popBackStack() },

                        onOrdersClick = { navController.navigate(Routes.SALES_ORDERS) },

                        onCategorySelect = viewModel::selectCategory,

                        onToggleProduct = viewModel::toggleProduct,

                        onSelectAllVisible = viewModel::selectAllVisible,

                        onDeselectAllVisible = viewModel::deselectAllVisible,

                        onSelectCategory = viewModel::selectAllInCategory,

                        onContinue = {

                            if (viewModel.prepareConfirm()) {

                                navController.navigate(Routes.SALES_CONFIRM)

                            }

                        },

                        onClearError = viewModel::clearError

                    )

                }

                composable(
                    route = "${Routes.SALES_PRODUCTS}/{customerId}"
                ) { entry ->
                    val customerId = entry.arguments?.getString("customerId")?.toIntOrNull()

                    val parentEntry = remember(entry) {

                        navController.getBackStackEntry(Routes.SALES_GRAPH)

                    }

                    val viewModel: SalesViewModel = viewModel(

                        parentEntry,

                        factory = SalesViewModelFactory(repository, customerId)

                    )

                    val uiState by viewModel.uiState.collectAsState()



                    SalesProductScreen(

                        uiState = uiState,

                        onBack = { navController.popBackStack() },

                        onOrdersClick = { navController.navigate(Routes.SALES_ORDERS) },

                        onCategorySelect = viewModel::selectCategory,

                        onToggleProduct = viewModel::toggleProduct,

                        onSelectAllVisible = viewModel::selectAllVisible,

                        onDeselectAllVisible = viewModel::deselectAllVisible,

                        onSelectCategory = viewModel::selectAllInCategory,

                        onContinue = {

                            if (viewModel.prepareConfirm()) {

                                navController.navigate(Routes.SALES_CONFIRM)

                            }

                        },

                        onClearError = viewModel::clearError

                    )

                }



                composable(Routes.SALES_CONFIRM) { entry ->

                    val parentEntry = remember(entry) {

                        navController.getBackStackEntry(Routes.SALES_GRAPH)

                    }

                    val viewModel: SalesViewModel = viewModel(

                        parentEntry,

                        factory = SalesViewModelFactory(repository)

                    )

                    val uiState by viewModel.uiState.collectAsState()



                    SalesConfirmScreen(

                        uiState = uiState,

                        onBack = { navController.popBackStack() },

                        onIncrement = viewModel::incrementQuantity,

                        onDecrement = viewModel::decrementQuantity,

                        onNoteChange = viewModel::updateNote,

                        onPayClick = viewModel::openPaymentDialog,

                        onPaymentMethodSelect = viewModel::selectPaymentMethod,

                        onDismissPayment = viewModel::dismissPaymentDialog,

                        onConfirmPayment = {
                            viewModel.confirmPayment { newOrderId ->
                                navController.navigate("${Routes.ORDER_DETAIL}/$newOrderId")
                            }
                        },

                        onClearError = viewModel::clearError,

                        onEmployeeSelect = viewModel::selectEmployee

                    )

                }



                composable(Routes.SALES_ORDERS) {

                    val viewModel: OrderListViewModel = viewModel(

                        factory = OrderListViewModelFactory(repository)

                    )

                    val uiState by viewModel.uiState.collectAsState()



                    OrderListScreen(

                        uiState = uiState,

                        onFilterSelected = viewModel::selectDateFilter,

                        onBack = { navController.popBackStack() },

                        titleRes = R.string.sales_orders_history_title

                    )

                }

            }



            composable(Routes.REPORTS) {

                val viewModel: ReportViewModel = viewModel(

                    factory = ReportViewModelFactory(repository)

                )

                val uiState by viewModel.uiState.collectAsState()



                ReportScreen(

                    uiState = uiState,

                    onPeriodSelected = viewModel::selectPeriod

                )

            }



            composable(Routes.ORDERS_TAB) {

                val viewModel: OrderListViewModel = viewModel(

                    factory = OrderListViewModelFactory(repository)

                )

                val uiState by viewModel.uiState.collectAsState()



                OrderListScreen(

                    uiState = uiState,

                    onFilterSelected = viewModel::selectDateFilter

                )

            }

            composable("${Routes.ORDER_DETAIL}/{orderId}") { backStackEntry ->
                val orderId = backStackEntry.arguments?.getString("orderId")?.toIntOrNull() ?: return@composable
                OrderDetailScreen(
                    orderId = orderId,
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    onGoHome = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.PRODUCT_MANAGEMENT) {
                val viewModel: ProductManagementViewModel = viewModel(
                    factory = ProductManagementViewModelFactory(repository)
                )
                val uiState by viewModel.uiState.collectAsState()

                var showAddCategoryDialog by remember { mutableStateOf(false) }
                var categoryToEdit by remember { mutableStateOf<com.example.cafe_management_app.data.local.entity.CategoryEntity?>(null) }

                ProductManagementScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    onAddProduct = { navController.navigate(Routes.ADD_PRODUCT) },
                    onProductClick = { productId ->
                        navController.navigate("${Routes.PRODUCT_DETAIL}/$productId")
                    },
                    onAddCategory = { showAddCategoryDialog = true },
                    onCategoryClick = { categoryId ->
                        navController.navigate("${Routes.CATEGORY_DETAIL}/$categoryId")
                    },
                    onEditCategory = { category ->
                        categoryToEdit = category
                        showAddCategoryDialog = true
                    },
                    onDeleteCategory = { /* Handle in CategoryDetailScreen */ },
                    viewModel = viewModel
                )

                if (showAddCategoryDialog) {
                    AddCategoryDialog(
                        repository = repository,
                        editingCategory = categoryToEdit,
                        onDismiss = {
                            showAddCategoryDialog = false
                            categoryToEdit = null
                        },
                        onSave = {
                            showAddCategoryDialog = false
                            categoryToEdit = null
                        }
                    )
                }
            }

            composable("${Routes.PRODUCT_DETAIL}/{productId}") { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("productId")?.toIntOrNull() ?: return@composable
                val viewModel: ProductDetailViewModel = viewModel(
                    factory = ProductDetailViewModelFactory(repository, productId)
                )
                ProductDetailScreen(
                    productId = productId,
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }

            composable(Routes.ADD_PRODUCT) {
                val viewModel: AddProductViewModel = viewModel(
                    factory = AddProductViewModelFactory(repository)
                )
                AddProductScreen(
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    viewModel = viewModel
                )
            }

            composable("${Routes.CATEGORY_DETAIL}/{categoryId}") { backStackEntry ->
                val categoryId = backStackEntry.arguments?.getString("categoryId")?.toIntOrNull() ?: return@composable

                var showEditCategoryDialog by remember { mutableStateOf(false) }
                var showDeleteCategoryDialog by remember { mutableStateOf(false) }

                CategoryDetailScreen(
                    categoryId = categoryId,
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    onEditCategory = { showEditCategoryDialog = true },
                    onDeleteCategory = { showDeleteCategoryDialog = true },
                    onProductClick = { productId ->
                        navController.navigate("${Routes.PRODUCT_DETAIL}/$productId")
                    }
                )

                if (showEditCategoryDialog) {
                    AddCategoryDialog(
                        repository = repository,
                        editingCategory = null,
                        onDismiss = { showEditCategoryDialog = false },
                        onSave = { showEditCategoryDialog = false }
                    )
                }
            }



            composable(Routes.MENU) {

                val viewModel: MenuViewModel = viewModel(

                    factory = MenuViewModelFactory(repository)

                )

                val uiState by viewModel.uiState.collectAsState()



                MenuScreen(

                    uiState = uiState,

                    onBack = { navController.popBackStack() },

                    onAddClick = viewModel::openAddDialog,

                    onEditClick = viewModel::openEditDialog,

                    onDeleteClick = viewModel::openDeleteDialog,

                    onSaveMenu = viewModel::saveMenu,

                    onDismissForm = viewModel::dismissFormDialog,

                    onDismissDelete = viewModel::dismissDeleteDialog,

                    onConfirmDelete = viewModel::confirmDelete,

                    onNameChange = viewModel::updateFormName,

                    onPriceChange = viewModel::updateFormPrice,

                    onDescriptionChange = viewModel::updateFormDescription,

                    onCategorySelect = viewModel::selectCategory,

                    onClearError = viewModel::clearError

                )

            }



            composable(Routes.CATEGORY) {

                val viewModel: CategoryViewModel = viewModel(

                    factory = CategoryViewModelFactory(repository)

                )

                val uiState by viewModel.uiState.collectAsState()



                CategoryScreen(

                    uiState = uiState,

                    onBack = { navController.popBackStack() },

                    onAddClick = viewModel::openAddDialog,

                    onEditClick = viewModel::openEditDialog,

                    onDeleteClick = viewModel::openDeleteDialog,

                    onSaveCategory = viewModel::saveCategory,

                    onDismissForm = viewModel::dismissFormDialog,

                    onConfirmDelete = viewModel::confirmDelete,

                    onDismissDelete = viewModel::dismissDeleteDialog,

                    onNameChange = viewModel::updateFormName,

                    onClearError = viewModel::clearError

                )

            }



            composable(Routes.EMPLOYEE) {

                val viewModel: EmployeeViewModel = viewModel(

                    factory = EmployeeViewModelFactory(repository)

                )

                val uiState by viewModel.uiState.collectAsState()



                EmployeeScreen(

                    uiState = uiState,

                    onBack = { navController.popBackStack() },

                    onAddClick = viewModel::openAddDialog,

                    onEditClick = viewModel::openEditDialog,

                    onDeleteClick = viewModel::openDeleteDialog,

                    onSaveEmployee = viewModel::saveEmployee,

                    onDismissForm = viewModel::dismissFormDialog,

                    onConfirmDelete = viewModel::confirmDelete,

                    onDismissDelete = viewModel::dismissDeleteDialog,

                    onUsernameChange = viewModel::updateFormUsername,

                    onNameChange = viewModel::updateFormName,

                    onPasswordChange = viewModel::updateFormPassword,

                    onRoleChange = viewModel::updateFormRole,

                    onPhoneChange = viewModel::updateFormPhone,

                    onClearError = viewModel::clearError,

                    onToggleSearch = viewModel::toggleSearch,

                    onSearchQueryChange = viewModel::updateSearchQuery

                )

            }



            composable(Routes.CUSTOMER) {

                val viewModel: CustomerViewModel = viewModel(

                    factory = CustomerViewModelFactory(repository)

                )

                val uiState by viewModel.uiState.collectAsState()



                CustomerScreen(

                    uiState = uiState,

                    onBack = { navController.popBackStack() },

                    onAddClick = viewModel::openAddDialog,

                    onEditClick = viewModel::openEditDialog,

                    onDeleteClick = viewModel::openDeleteDialog,

                    onCustomerClick = { customer ->
                        navController.navigate("${Routes.CUSTOMER_STATS}/${customer.customerId}")
                    },

                    onSaveCustomer = viewModel::saveCustomer,

                    onDismissForm = viewModel::dismissFormDialog,

                    onConfirmDelete = viewModel::confirmDelete,

                    onDismissDelete = viewModel::dismissDeleteDialog,

                    onNameChange = viewModel::updateFormName,

                    onPhoneChange = viewModel::updateFormPhone,

                    onEmailChange = viewModel::updateFormEmail,

                    onNoteChange = viewModel::updateFormNote,

                    onClearError = viewModel::clearError,

                    onCustomerNotPurchased = { viewModel.clearCustomerNotPurchasedMessage() },

                    onToggleSearch = viewModel::toggleSearch,

                    onSearchQueryChange = viewModel::updateSearchQuery

                )

            }

            composable("${Routes.CUSTOMER_STATS}/{customerId}") { backStackEntry ->
                val customerId = backStackEntry.arguments?.getString("customerId")?.toIntOrNull() ?: return@composable

                CustomerStatsScreen(
                    customerId = customerId,
                    repository = repository,
                    onBack = { navController.popBackStack() },
                    onAddSale = {
                        navController.navigate("${Routes.SALES_PRODUCTS}/$customerId")
                    }
                )
            }

        }

    }

}

