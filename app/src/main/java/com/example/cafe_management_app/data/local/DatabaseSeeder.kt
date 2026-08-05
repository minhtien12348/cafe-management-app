package com.example.cafe_management_app.data.local

import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.local.entity.CustomerEntity
import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import com.example.cafe_management_app.data.local.entity.MenuEntity
import com.example.cafe_management_app.data.local.entity.OrderDetailEntity
import com.example.cafe_management_app.data.local.entity.OrderEntity
import java.util.Calendar

object DatabaseSeeder {

    suspend fun seedIfEmpty(database: CafeDatabase) {
        if (database.categoryDao().getCount() > 0) return

        val categoryDao = database.categoryDao()
        val menuDao = database.menuDao()
        val employeeDao = database.employeeDao()
        val customerDao = database.customerDao()
        val orderDao = database.orderDao()
        val orderDetailDao = database.orderDetailDao()

        val coffeeId = categoryDao.insert(CategoryEntity(categoryName = "Cà phê")).toInt()
        val teaId = categoryDao.insert(CategoryEntity(categoryName = "Trà")).toInt()
        val bakeryId = categoryDao.insert(CategoryEntity(categoryName = "Bánh")).toInt()

        val espressoId = menuDao.insert(
            MenuEntity(
                categoryId = coffeeId,
                name = "Espresso",
                price = 25000.0,
                description = "Cà phê đậm đà"
            )
        ).toInt()
        val latteId = menuDao.insert(
            MenuEntity(
                categoryId = coffeeId,
                name = "Cà phê sữa",
                price = 32000.0,
                description = "Béo nhẹ, thơm sữa"
            )
        ).toInt()
        val matchaId = menuDao.insert(
            MenuEntity(
                categoryId = teaId,
                name = "Trà matcha",
                price = 45000.0,
                description = "Matcha Nhật Bản"
            )
        ).toInt()
        val croissantId = menuDao.insert(
            MenuEntity(
                categoryId = bakeryId,
                name = "Croissant bơ",
                price = 28000.0,
                description = "Giòn tan"
            )
        ).toInt()

        val adminId = employeeDao.insert(
            EmployeeEntity(
                username = "admin",
                password = "123456",
                name = "Nguyễn Văn Admin",
                role = "Quản lý",
                phone = "0901234567"
            )
        ).toInt()
        val staffId = employeeDao.insert(
            EmployeeEntity(
                username = "staff01",
                password = "123456",
                name = "Trần Thị Lan",
                role = "Nhân viên",
                phone = "0912345678"
            )
        ).toInt()

        customerDao.insert(
            CustomerEntity(
                name = "Lê Minh Anh",
                phone = "0909111222",
                email = "minhanh@email.com",
                note = "Khách quen"
            )
        )
        customerDao.insert(
            CustomerEntity(
                name = "Phạm Thu Hà",
                phone = "0918222333",
                email = null,
                note = "Thích uống trà matcha"
            )
        )
        customerDao.insert(
            CustomerEntity(
                name = "Hoàng Văn Bình",
                phone = "0927333444",
                email = "bình.hv@email.com",
                note = null
            )
        )

        val now = System.currentTimeMillis()
        val morning = now - 2 * 60 * 60 * 1000
        val noon = now - 45 * 60 * 1000

        val order1Id = orderDao.insert(
            OrderEntity(
                employeeId = staffId,
                orderTime = morning,
                status = "Hoàn thành",
                totalPrice = 57000.0
            )
        ).toInt()
        orderDetailDao.insertAll(
            listOf(
                OrderDetailEntity(orderId = order1Id, menuId = espressoId, quantity = 1, price = 25000.0),
                OrderDetailEntity(orderId = order1Id, menuId = croissantId, quantity = 1, price = 28000.0)
            )
        )

        val order2Id = orderDao.insert(
            OrderEntity(
                employeeId = adminId,
                orderTime = noon,
                status = "Chờ xử lý",
                totalPrice = 77000.0
            )
        ).toInt()
        orderDetailDao.insertAll(
            listOf(
                OrderDetailEntity(orderId = order2Id, menuId = latteId, quantity = 1, price = 32000.0),
                OrderDetailEntity(orderId = order2Id, menuId = matchaId, quantity = 1, price = 45000.0)
            )
        )

        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
            set(Calendar.HOUR_OF_DAY, 14)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val order3Id = orderDao.insert(
            OrderEntity(
                employeeId = staffId,
                orderTime = yesterday,
                status = "Hoàn thành",
                totalPrice = 45000.0
            )
        ).toInt()
        orderDetailDao.insert(
            OrderDetailEntity(orderId = order3Id, menuId = matchaId, quantity = 1, price = 45000.0)
        )
    }
}
