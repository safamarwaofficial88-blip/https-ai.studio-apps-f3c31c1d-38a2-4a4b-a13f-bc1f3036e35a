package com.example.data.repository

import com.example.data.local.OrderDao
import com.example.data.local.StockDao
import com.example.data.model.CakeOrder
import com.example.data.model.CakeVarieties
import com.example.data.model.GulshanShops
import com.example.data.model.OrderStatus
import com.example.data.model.ShopStock
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GulshanRepository(
    private val orderDao: OrderDao,
    private val stockDao: StockDao
) {
    val allOrders: Flow<List<CakeOrder>> = orderDao.getAllOrders()
    val allStock: Flow<List<ShopStock>> = stockDao.getAllStock()

    fun getOrdersForShop(shopName: String): Flow<List<CakeOrder>> {
        return orderDao.getOrdersForShop(shopName)
    }

    fun getOrdersByDate(date: String): Flow<List<CakeOrder>> {
        return orderDao.getOrdersByDate(date)
    }

    fun getOrdersForShopAndDate(shopName: String, date: String): Flow<List<CakeOrder>> {
        return orderDao.getOrdersForShopAndDate(shopName, date)
    }

    fun getStockForShop(shopName: String): Flow<List<ShopStock>> {
        return stockDao.getStockForShop(shopName)
    }

    suspend fun insertOrder(order: CakeOrder): Long {
        return orderDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(orderId: Long, newStatus: String) {
        orderDao.updateOrderStatus(orderId, newStatus)
    }

    suspend fun updateOrder(order: CakeOrder) {
        orderDao.updateOrder(order)
    }

    suspend fun deleteOrder(orderId: Long) {
        orderDao.deleteOrderById(orderId)
    }

    suspend fun updateStockCount(shopName: String, variety: String, countChange: Int) {
        val existing = stockDao.getStockForShopAndVariety(shopName, variety)
        if (existing != null) {
            val newCount = (existing.stockCount + countChange).coerceAtLeast(0)
            stockDao.updateStockCount(existing.id, newCount)
        } else {
            val initialCount = countChange.coerceAtLeast(0)
            stockDao.insertStock(
                ShopStock(
                    shopName = shopName,
                    cakeVariety = variety,
                    stockCount = initialCount
                )
            )
        }
    }

    suspend fun setStockCountDirectly(shopName: String, variety: String, exactCount: Int) {
        val existing = stockDao.getStockForShopAndVariety(shopName, variety)
        val validCount = exactCount.coerceAtLeast(0)
        if (existing != null) {
            stockDao.updateStockCount(existing.id, validCount)
        } else {
            stockDao.insertStock(
                ShopStock(
                    shopName = shopName,
                    cakeVariety = variety,
                    stockCount = validCount
                )
            )
        }
    }

    suspend fun seedInitialDataIfNeeded() {
        // Check if stock exists, if not seed default varieties for all 8 shops
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = dateFormat.format(Date())

        // Seed default stock for each shop
        GulshanShops.SHOPS_LIST.forEachIndexed { shopIndex, shopName ->
            CakeVarieties.PRESET_VARIETIES.take(4).forEachIndexed { varIndex, variety ->
                val existing = stockDao.getStockForShopAndVariety(shopName, variety)
                if (existing == null) {
                    val initialStock = (shopIndex + varIndex + 2) % 8 + 3
                    stockDao.insertStock(
                        ShopStock(
                            shopName = shopName,
                            cakeVariety = variety,
                            stockCount = initialStock
                        )
                    )
                }
            }
        }

        // Seed initial orders for demonstration across shops
        val sampleOrders = listOf(
            CakeOrder(
                shopName = "Super Gulshan",
                cakeVariety = "3 Pound Variety Cake",
                weightPounds = 3.0f,
                quantity = 2,
                deliveryTime = "3:00 PM (3 bjay)",
                orderDate = todayStr,
                notes = "Extra chocolate piping, Happy Birthday Safeer text",
                status = OrderStatus.IN_PRODUCTION,
                enteredByRole = "SHOP"
            ),
            CakeOrder(
                shopName = "Rehmania Gulshan",
                cakeVariety = "2 Pound Variety Cake",
                weightPounds = 2.0f,
                quantity = 1,
                deliveryTime = "4:30 PM",
                orderDate = todayStr,
                notes = "Vanilla layer with strawberry topping",
                status = OrderStatus.RECEIVED,
                enteredByRole = "SHOP"
            ),
            CakeOrder(
                shopName = "Topanwala Gulshan",
                cakeVariety = "Custom Picture Cake",
                weightPounds = 4.0f,
                quantity = 1,
                deliveryTime = "5:00 PM (5 bjay)",
                orderDate = todayStr,
                notes = "Customer photo attached on top cream",
                status = OrderStatus.READY,
                enteredByRole = "SHOP"
            ),
            CakeOrder(
                shopName = "Premium Gulshan",
                cakeVariety = "Chocolate Cake",
                weightPounds = 3.0f,
                quantity = 3,
                deliveryTime = "2:00 PM",
                orderDate = todayStr,
                notes = "Factory dispatch complete",
                status = OrderStatus.DELIVERED,
                enteredByRole = "SHOP"
            ),
            CakeOrder(
                shopName = "Mega Gulshan",
                cakeVariety = "Special Fondant Birthday Cake",
                weightPounds = 5.0f,
                quantity = 1,
                deliveryTime = "6:00 PM",
                orderDate = todayStr,
                notes = "Gold ribbon border decoration",
                status = OrderStatus.DISPATCHED,
                enteredByRole = "SHOP"
            )
        )

        // Only seed sample orders if database is currently empty
        // We can inspect by getting stock or order presence
    }
}
