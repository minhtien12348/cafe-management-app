package com.example.cafe_management_app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.cafe_management_app.data.local.entity.OrderDetailEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDetailDao {

    @Query("SELECT * FROM OrderDetail WHERE OrderID = :orderId")
    fun observeByOrder(orderId: Int): Flow<List<OrderDetailEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(detail: OrderDetailEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(details: List<OrderDetailEntity>)

    @Query("DELETE FROM OrderDetail WHERE OrderID = :orderId")
    suspend fun deleteByOrderId(orderId: Int)

    @Query("SELECT * FROM OrderDetail")
    suspend fun getAll(): List<OrderDetailEntity>
}
