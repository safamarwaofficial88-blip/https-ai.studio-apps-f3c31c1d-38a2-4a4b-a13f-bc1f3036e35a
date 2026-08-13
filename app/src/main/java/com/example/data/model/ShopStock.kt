package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shop_stock")
data class ShopStock(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopName: String,
    val cakeVariety: String,
    val stockCount: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)
