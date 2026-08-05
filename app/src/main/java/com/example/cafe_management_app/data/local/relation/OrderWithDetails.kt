package com.example.cafe_management_app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.cafe_management_app.data.local.entity.OrderDetailEntity
import com.example.cafe_management_app.data.local.entity.OrderEntity

data class OrderWithDetails(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "OrderID",
        entityColumn = "OrderID"
    )
    val details: List<OrderDetailEntity>
)
