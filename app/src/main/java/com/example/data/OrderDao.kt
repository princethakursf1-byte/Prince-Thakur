package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE buyerEmail = :buyerEmail ORDER BY timestamp DESC")
    fun getOrdersByBuyer(buyerEmail: String): Flow<List<Order>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order)

    @Update
    suspend fun updateOrder(order: Order)

    @Query("UPDATE orders SET status = :status, riderName = :riderName, riderContact = :riderContact WHERE id = :id")
    suspend fun updateOrderStatusAndRider(id: Int, status: String, riderName: String, riderContact: String)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrderById(id: Int)

    @Query("DELETE FROM orders")
    suspend fun clearAllOrders()
}
