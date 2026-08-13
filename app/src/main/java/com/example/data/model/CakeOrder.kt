package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

object OrderStatus {
    const val RECEIVED = "RECEIVED"           // Order Entered / Shuru
    const val IN_PRODUCTION = "IN_PRODUCTION" // Factory Baking / Taiyari
    const val READY = "READY"                 // Ready at Factory (بنا ہوا ہے ✅)
    const val DISPATCHED = "DISPATCHED"       // On Way / Delivery Par Hai
    const val DELIVERED = "DELIVERED"         // Delivered to Shop / Pohanch Gaya
    const val CANCELLED = "CANCELLED"         // Order Cancelled / منسوخ

    val ALL_STATUSES = listOf(RECEIVED, IN_PRODUCTION, READY, DISPATCHED, DELIVERED, CANCELLED)

    fun getDisplayName(status: String): String {
        return when (status) {
            RECEIVED -> "Order Received (دریافت)"
            IN_PRODUCTION -> "In Baking (تاریاری)"
            READY -> "Prepared / Ready (بنا ہوا ہے ✅)"
            DISPATCHED -> "Dispatched (ڈلیوری پر)"
            DELIVERED -> "Delivered to Shop (پہنچ گیا)"
            CANCELLED -> "Cancelled (منسوخ ❌)"
            else -> status
        }
    }

    fun isPrepared(status: String): Boolean {
        return status == READY || status == DISPATCHED || status == DELIVERED
    }
}

object CakeVarieties {
    val PRESET_VARIETIES = listOf(
        "Sada Pineapple Cake",
        "Variety Cake",
        "Model Cake",
        "Chocolate Mousse Cake",
        "Black Forest Cake",
        "Brownie Cake",
        "Red Velvet Cake",
        "Special Cake",
        "Custom / Other Cake"
    )
}

object InnerFlavors {
    val PRESET_FLAVORS = listOf(
        "Vanilla Flavour",
        "Chocolate Flavour",
        "Variety Flavour",
        "Mango Flavour",
        "Cream Only (Sirf Cream)",
        "Custom Inner Flavour"
    )
}

@Entity(tableName = "cake_orders")
data class CakeOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopName: String,
    val cakeVariety: String,
    val innerFlavor: String = "Vanilla Flavour",
    val weightPounds: Float = 3.0f,
    val quantity: Int = 1,
    val deliveryTime: String, // e.g. "3:00 PM" / "3 bjay"
    val orderDate: String,    // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = "",
    val imagePath: String? = null,
    val audioPath: String? = null,
    val audioDurationSeconds: Int = 0,
    val status: String = OrderStatus.RECEIVED,
    val enteredByRole: String = "SHOP_WORKER"
)
