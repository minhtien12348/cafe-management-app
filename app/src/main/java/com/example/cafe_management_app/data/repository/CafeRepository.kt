package com.example.cafe_management_app.data.repository

import com.example.cafe_management_app.data.local.CafeDatabase
import com.example.cafe_management_app.data.local.DatabaseSeeder
import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.local.entity.CustomerEntity
import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import com.example.cafe_management_app.data.local.entity.MenuEntity
import com.example.cafe_management_app.data.local.entity.OrderDetailEntity
import com.example.cafe_management_app.data.local.entity.OrderEntity
import com.example.cafe_management_app.data.local.relation.MenuWithCategory
import com.example.cafe_management_app.data.local.relation.OrderWithDetails
import kotlinx.coroutines.flow.Flow

class CafeRepository(private val database: CafeDatabase) {

    private val categoryDao = database.categoryDao()
    private val menuDao = database.menuDao()
    private val employeeDao = database.employeeDao()
    private val customerDao = database.customerDao()
    private val orderDao = database.orderDao()
    private val orderDetailDao = database.orderDetailDao()

    suspend fun seedIfEmpty() = DatabaseSeeder.seedIfEmpty(database)

    fun observeCategoryCount() = categoryDao.observeCount()
    fun observeMenuCount() = menuDao.observeCount()
    fun observeCustomerCount() = customerDao.observeCount()
    fun observeEmployeeCount() = employeeDao.observeCount()
    fun observeOrderCount() = orderDao.observeCount()
    fun observeTodayRevenue(dayStartMillis: Long) = orderDao.observeTodayRevenue(dayStartMillis)
    fun observePendingOrderCount() = orderDao.observePendingCount()

    // Category
    fun observeCategories(): Flow<List<CategoryEntity>> = categoryDao.observeAll()
    suspend fun insertCategory(category: CategoryEntity) = categoryDao.insert(category)
    suspend fun updateCategory(category: CategoryEntity) = categoryDao.update(category)
    suspend fun deleteCategory(category: CategoryEntity) = categoryDao.delete(category)

    suspend fun countMenusInCategory(categoryId: Int): Int =
        categoryDao.countMenusInCategory(categoryId)

    // Menu
    fun observeMenuWithCategory(): Flow<List<MenuWithCategory>> = menuDao.observeAllWithCategory()
    fun observeMenuByCategory(categoryId: Int): Flow<List<MenuEntity>> =
        menuDao.observeByCategory(categoryId)
    suspend fun insertMenu(menu: MenuEntity) = menuDao.insert(menu)
    suspend fun updateMenu(menu: MenuEntity) = menuDao.update(menu)
    suspend fun deleteMenu(menu: MenuEntity) = menuDao.delete(menu)

    // Employee
    fun observeEmployees(): Flow<List<EmployeeEntity>> = employeeDao.observeAll()
    suspend fun getEmployeeByUsername(username: String): EmployeeEntity? =
        employeeDao.getByUsername(username)

    suspend fun getEmployeeById(employeeId: Int): EmployeeEntity? =
        employeeDao.getById(employeeId)
    suspend fun insertEmployee(employee: EmployeeEntity) = employeeDao.insert(employee)
    suspend fun updateEmployee(employee: EmployeeEntity) = employeeDao.update(employee)
    suspend fun deleteEmployee(employee: EmployeeEntity) = employeeDao.delete(employee)

    suspend fun countOrdersByEmployee(employeeId: Int): Int =
        employeeDao.countOrdersByEmployee(employeeId)

    // Customer
    fun observeCustomers(): Flow<List<CustomerEntity>> = customerDao.observeAll()
    suspend fun getCustomerById(customerId: Int): CustomerEntity? = customerDao.getById(customerId)
    suspend fun insertCustomer(customer: CustomerEntity) = customerDao.insert(customer)
    suspend fun updateCustomer(customer: CustomerEntity) = customerDao.update(customer)
    suspend fun deleteCustomer(customer: CustomerEntity) = customerDao.delete(customer)

    // Order
    fun observeOrdersWithDetails(): Flow<List<OrderWithDetails>> = orderDao.observeAllWithDetails()
    fun observeOrdersByEmployee(employeeId: Int): Flow<List<OrderEntity>> =
        orderDao.observeByEmployee(employeeId)
    suspend fun getAllOrders(): List<OrderEntity> = orderDao.getAll()
    suspend fun getAllOrderDetails(): List<OrderDetailEntity> = orderDetailDao.getAll()
    suspend fun insertOrder(order: OrderEntity): Long = orderDao.insert(order)
    suspend fun updateOrder(order: OrderEntity) = orderDao.update(order)
    suspend fun insertOrderDetails(details: List<OrderDetailEntity>) =
        orderDetailDao.insertAll(details)

    suspend fun getMenuById(menuId: Int): MenuEntity? = menuDao.getById(menuId)

    suspend fun getOrderWithDetails(orderId: Int): OrderWithDetails? =
        orderDao.getWithDetails(orderId)

    suspend fun createOrderWithDetails(
        order: OrderEntity,
        details: List<OrderDetailEntity>
    ): Long {
        val orderId = orderDao.insert(order)
        val detailsWithOrderId = details.map { it.copy(orderId = orderId.toInt()) }
        orderDetailDao.insertAll(detailsWithOrderId)
        return orderId
    }

    suspend fun updateOrderWithDetails(
        order: OrderEntity,
        details: List<OrderDetailEntity>
    ) {
        orderDao.update(order)
        orderDetailDao.deleteByOrderId(order.orderId)
        orderDetailDao.insertAll(details.map { it.copy(orderId = order.orderId) })
    }

    suspend fun deleteOrder(order: OrderEntity) = orderDao.delete(order)
    suspend fun deleteNonCompletedOrders() = orderDao.deleteNonCompletedOrders()
}
