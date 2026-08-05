package com.example.cafe_management_app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "OrderDetail",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["OrderID"],
            childColumns = ["OrderID"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MenuEntity::class,
            parentColumns = ["MenuID"],
            childColumns = ["MenuID"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [Index("OrderID"), Index("MenuID")]
)
data class OrderDetailEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "OrderDetailID")
    val orderDetailId: Int = 0,

    @ColumnInfo(name = "OrderID")
    val orderId: Int,

    @ColumnInfo(name = "MenuID")
    val menuId: Int,

    @ColumnInfo(name = "Quantity")
    val quantity: Int,

    @ColumnInfo(name = "Price")
    val price: Double
)
