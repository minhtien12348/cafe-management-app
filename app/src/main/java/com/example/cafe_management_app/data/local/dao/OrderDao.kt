package com.example.cafe_management_app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.cafe_management_app.data.local.entity.OrderEntity
import com.example.cafe_management_app.data.local.relation.OrderWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {

    @Query("SELECT COUNT(*) FROM `Order`")
    fun observeCount(): Flow<Int>

    @Query(
        """
        SELECT COALESCE(SUM(TotalPrice), 0.0) FROM `Order`
        WHERE OrderTime >= :dayStartMillis AND Status = 'Completed'
        """
    )
    fun observeTodayRevenue(dayStartMillis: Long): Flow<Double>

    @Query("SELECT COUNT(*) FROM `Order` WHERE Status = 'Pending'")
    fun observePendingCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM `Order` ORDER BY OrderTime DESC")
    fun observeAllWithDetails(): Flow<List<OrderWithDetails>>

    @Transaction
    @Query("SELECT * FROM `Order` WHERE OrderID = :orderId")
    suspend fun getWithDetails(orderId: Int): OrderWithDetails?

    @Query("SELECT * FROM `Order` WHERE EmployeeID = :employeeId ORDER BY OrderTime DESC")
    fun observeByEmployee(employeeId: Int): Flow<List<OrderEntity>>

    @Query("SELECT * FROM `Order`")
    suspend fun getAll(): List<OrderEntity>

    @Query("DELETE FROM `Order` WHERE Status != 'Completed'")
    suspend fun deleteNonCompletedOrders()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(order: OrderEntity): Long

    @Update
    suspend fun update(order: OrderEntity)

    @Delete
    suspend fun delete(order: OrderEntity)
}
