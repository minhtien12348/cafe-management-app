package com.example.cafe_management_app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Order",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeEntity::class,
            parentColumns = ["EmployeeID"],
            childColumns = ["EmployeeID"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["CustomerID"],
            childColumns = ["CustomerID"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("EmployeeID"), Index("CustomerID")]
)
data class OrderEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "OrderID")
    val orderId: Int = 0,

    @ColumnInfo(name = "EmployeeID")
    val employeeId: Int,

    @ColumnInfo(name = "CustomerID")
    val customerId: Int? = null,

    @ColumnInfo(name = "OrderTime")
    val orderTime: Long,

    @ColumnInfo(name = "Status")
    val status: String? = null,

    @ColumnInfo(name = "TotalPrice")
    val totalPrice: Double? = null,

    @ColumnInfo(name = "Note")
    val note: String? = null,

    @ColumnInfo(name = "PaymentMethod")
    val paymentMethod: String? = null
)
