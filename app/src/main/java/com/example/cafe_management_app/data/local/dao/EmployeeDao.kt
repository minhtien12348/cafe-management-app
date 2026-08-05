package com.example.cafe_management_app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.cafe_management_app.data.local.entity.EmployeeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {

    @Query("SELECT COUNT(*) FROM Employee")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM Employee")
    suspend fun getCount(): Int

    @Query("SELECT * FROM Employee ORDER BY Name ASC")
    fun observeAll(): Flow<List<EmployeeEntity>>

    @Query("SELECT * FROM Employee WHERE Username = :username LIMIT 1")
    suspend fun getByUsername(username: String): EmployeeEntity?

    @Query("SELECT * FROM Employee WHERE EmployeeID = :employeeId")
    suspend fun getById(employeeId: Int): EmployeeEntity?

    @Query("SELECT COUNT(*) FROM `Order` WHERE EmployeeID = :employeeId")
    suspend fun countOrdersByEmployee(employeeId: Int): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(employee: EmployeeEntity): Long

    @Update
    suspend fun update(employee: EmployeeEntity)

    @Delete
    suspend fun delete(employee: EmployeeEntity)
}
