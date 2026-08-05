package com.example.cafe_management_app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.example.cafe_management_app.data.local.entity.CategoryEntity
import com.example.cafe_management_app.data.local.entity.MenuEntity

data class MenuWithCategory(
    @Embedded val menu: MenuEntity,
    @Relation(
        parentColumn = "CategoryID",
        entityColumn = "CategoryID"
    )
    val category: CategoryEntity
)
