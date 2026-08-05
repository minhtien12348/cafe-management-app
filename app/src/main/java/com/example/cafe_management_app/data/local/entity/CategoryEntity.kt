package com.example.cafe_management_app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Category")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "CategoryID")
    val categoryId: Int = 0,

    @ColumnInfo(name = "CategoryName")
    val categoryName: String
)
