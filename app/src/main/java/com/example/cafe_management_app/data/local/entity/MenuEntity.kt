package com.example.cafe_management_app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Menu",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["CategoryID"],
            childColumns = ["CategoryID"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("CategoryID")]
)
data class MenuEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "MenuID")
    val menuId: Int = 0,

    @ColumnInfo(name = "CategoryID")
    val categoryId: Int,

    @ColumnInfo(name = "Name")
    val name: String,

    @ColumnInfo(name = "Price")
    val price: Double,

    @ColumnInfo(name = "Description")
    val description: String? = null
)
