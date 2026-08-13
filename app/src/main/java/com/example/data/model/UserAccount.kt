package com.example.data.model

enum class UserRole {
    ADMIN,           // Factory Admin (All shops order entry, account manager)
    SHOP_WORKER,     // Shop Worker (Order Entry & Order View for specific shop)
    CHEF,            // Cake Chef / کاریگر (Sees all orders, marks cakes as Prepared/Done with ✅ tick)
    SUPPLIER_VIEWER  // Supplier / Delivery Driver (Read-only view for shop deliveries & ticks)
}

data class UserAccount(
    val username: String,
    val role: UserRole,
    val shopName: String? = null,
    val displayName: String = "",
    val pinCode: String = "1234"
)

object GulshanShops {
    val SHOPS_LIST = listOf(
        "Super Gulshan",
        "Rehmania Gulshan",
        "Topanwala Gulshan",
        "Premium Gulshan",
        "New Gulshan",
        "Best Gulshan",
        "New Super Gulshan",
        "Mega Gulshan"
    )

    // Pre-configured Accounts for convenience
    val ADMIN_ACCOUNT = UserAccount(
        username = "admin",
        role = UserRole.ADMIN,
        shopName = "Factory Admin",
        displayName = "👑 Factory Admin",
        pinCode = "8888"
    )

    val CHEF_ACCOUNT = UserAccount(
        username = "chef",
        role = UserRole.CHEF,
        shopName = "Cake Chef (کاریگر)",
        displayName = "👨‍🍳 Cake Chef (کاریگر)",
        pinCode = "5555"
    )

    val GLOBAL_SUPPLIER_ACCOUNT = UserAccount(
        username = "supplier_all",
        role = UserRole.SUPPLIER_VIEWER,
        shopName = "All Shops Supplier",
        displayName = "🚚 All Shops Supplier (ڈرائیور)",
        pinCode = "0000"
    )

    // Worker Accounts (1 for each shop)
    val SHOP_WORKER_ACCOUNTS = SHOPS_LIST.map { shop ->
        val userTag = shop.lowercase().replace(" ", "_")
        UserAccount(
            username = "${userTag}_worker",
            role = UserRole.SHOP_WORKER,
            shopName = shop,
            displayName = "🏬 $shop (Worker)",
            pinCode = "1234"
        )
    }

    // Supplier Viewer Accounts (1 for each shop)
    val SHOP_SUPPLIER_ACCOUNTS = SHOPS_LIST.map { shop ->
        val userTag = shop.lowercase().replace(" ", "_")
        UserAccount(
            username = "${userTag}_supplier",
            role = UserRole.SUPPLIER_VIEWER,
            shopName = shop,
            displayName = "📦 $shop (Supplier Viewer)",
            pinCode = "0000"
        )
    }

    val ALL_ACCOUNTS = listOf(
        ADMIN_ACCOUNT,
        CHEF_ACCOUNT,
        GLOBAL_SUPPLIER_ACCOUNT
    ) + SHOP_WORKER_ACCOUNTS + SHOP_SUPPLIER_ACCOUNTS
}
