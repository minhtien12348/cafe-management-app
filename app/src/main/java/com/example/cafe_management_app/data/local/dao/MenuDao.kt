package com.example.cafe_management_app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.cafe_management_app.data.local.entity.MenuEntity
import com.example.cafe_management_app.data.local.relation.MenuWithCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface MenuDao {

    @Query("SELECT COUNT(*) FROM Menu")
    fun observeCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM Menu ORDER BY Name ASC")
    fun observeAllWithCategory(): Flow<List<MenuWithCategory>>

    @Query("SELECT * FROM Menu WHERE CategoryID = :categoryId ORDER BY Name ASC")
    fun observeByCategory(categoryId: Int): Flow<List<MenuEntity>>

    @Query("SELECT * FROM Menu WHERE MenuID = :menuId")
    suspend fun getById(menuId: Int): MenuEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(menu: MenuEntity): Long

    @Update
    suspend fun update(menu: MenuEntity)

    @Delete
    suspend fun delete(menu: MenuEntity)
}
