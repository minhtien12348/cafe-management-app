package com.example.cafe_management_app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Employee",
    indices = [Index(value = ["Username"], unique = true)]
)
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "EmployeeID")
    val employeeId: Int = 0,

    @ColumnInfo(name = "Username")
    val username: String,

    @ColumnInfo(name = "Role")
    val role: String? = null,

    @ColumnInfo(name = "Phone")
    val phone: String? = null,

    @ColumnInfo(name = "Password")
    val password: String,

    @ColumnInfo(name = "Name")
    val name: String
)
