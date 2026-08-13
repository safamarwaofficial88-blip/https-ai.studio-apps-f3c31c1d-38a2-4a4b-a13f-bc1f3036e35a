package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CakeOrder
import kotlinx.coroutines.flow.Flow

@Dao
interface OrderDao {
    @Query("SELECT * FROM cake_orders ORDER BY id DESC")
    fun getAllOrders(): Flow<List<CakeOrder>>

    @Query("SELECT * FROM cake_orders WHERE shopName = :shopName ORDER BY id DESC")
    fun getOrdersForShop(shopName: String): Flow<List<CakeOrder>>

    @Query("SELECT * FROM cake_orders WHERE orderDate = :date ORDER BY id DESC")
    fun getOrdersByDate(date: String): Flow<List<CakeOrder>>

    @Query("SELECT * FROM cake_orders WHERE shopName = :shopName AND orderDate = :date ORDER BY id DESC")
    fun getOrdersForShopAndDate(shopName: String, date: String): Flow<List<CakeOrder>>

    @Query("SELECT * FROM cake_orders WHERE id = :id LIMIT 1")
    suspend fun getOrderById(id: Long): CakeOrder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: CakeOrder): Long

    @Update
    suspend fun updateOrder(order: CakeOrder)

    @Query("UPDATE cake_orders SET status = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: Long, status: String)

    @Query("DELETE FROM cake_orders WHERE id = :id")
    suspend fun deleteOrderById(id: Long)
}
