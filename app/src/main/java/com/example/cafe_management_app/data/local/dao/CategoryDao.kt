package com.example.cafe_management_app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.cafe_management_app.data.local.entity.CategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Query("SELECT COUNT(*) FROM Category")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM Category")
    suspend fun getCount(): Int

    @Query("SELECT * FROM Category ORDER BY CategoryName ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM Category WHERE CategoryID = :categoryId")
    suspend fun getById(categoryId: Int): CategoryEntity?

    @Query("SELECT COUNT(*) FROM Menu WHERE CategoryID = :categoryId")
    suspend fun countMenusInCategory(categoryId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)
}
