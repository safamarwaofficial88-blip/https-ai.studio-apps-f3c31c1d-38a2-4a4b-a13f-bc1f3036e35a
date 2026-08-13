package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.ShopStock
import kotlinx.coroutines.flow.Flow

@Dao
interface StockDao {
    @Query("SELECT * FROM shop_stock ORDER BY shopName ASC, cakeVariety ASC")
    fun getAllStock(): Flow<List<ShopStock>>

    @Query("SELECT * FROM shop_stock WHERE shopName = :shopName ORDER BY cakeVariety ASC")
    fun getStockForShop(shopName: String): Flow<List<ShopStock>>

    @Query("SELECT * FROM shop_stock WHERE shopName = :shopName AND cakeVariety = :variety LIMIT 1")
    suspend fun getStockForShopAndVariety(shopName: String, variety: String): ShopStock?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: ShopStock): Long

    @Update
    suspend fun updateStock(stock: ShopStock)

    @Query("UPDATE shop_stock SET stockCount = :count, lastUpdated = :timestamp WHERE id = :id")
    suspend fun updateStockCount(id: Long, count: Int, timestamp: Long = System.currentTimeMillis())
}
