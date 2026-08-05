package com.example.cafe_management_app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.cafe_management_app.data.local.entity.CustomerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {

    @Query("SELECT COUNT(*) FROM Customer")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM Customer")
    suspend fun getCount(): Int

    @Query("SELECT * FROM Customer ORDER BY Name ASC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM Customer WHERE CustomerID = :customerId")
    suspend fun getById(customerId: Int): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: CustomerEntity): Long

    @Update
    suspend fun update(customer: CustomerEntity)

    @Delete
    suspend fun delete(customer: CustomerEntity)
}
