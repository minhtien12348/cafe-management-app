package com.example.cafe_management_app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.cafe_management_app.data.local.dao.CategoryDao
import com.example.cafe_management_app.data.local.dao.CustomerDao
import com.example.cafe_management_app.data.local.dao.EmployeeDao
import com.example.cafe_management_app.data.local.dao.MenuDao
import com.example.cafe_management_app.data.local.dao.OrderDao
import com.example.cafe_management_app.data.local.dao.OrderDetailDao
import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.local.entity.CustomerEntity
import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import com.example.cafe_management_app.data.local.entity.MenuEntity
import com.example.cafe_management_app.data.local.entity.OrderDetailEntity
import com.example.cafe_management_app.data.local.entity.OrderEntity

@Database(
    entities = [
        CategoryEntity::class,
        MenuEntity::class,
        EmployeeEntity::class,
        CustomerEntity::class,
        OrderEntity::class,
        OrderDetailEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class CafeDatabase : RoomDatabase() {

    abstract fun categoryDao(): CategoryDao
    abstract fun menuDao(): MenuDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun customerDao(): CustomerDao
    abstract fun orderDao(): OrderDao
    abstract fun orderDetailDao(): OrderDetailDao

    companion object {
        @Volatile
        private var INSTANCE: CafeDatabase? = null

        fun getInstance(context: Context): CafeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CafeDatabase::class.java,
                    "cafe_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
