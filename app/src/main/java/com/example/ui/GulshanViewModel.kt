package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.GulshanDatabase
import com.example.data.model.CakeOrder
import com.example.data.model.GulshanShops
import com.example.data.model.OrderStatus
import com.example.data.model.ShopStock
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.data.repository.GulshanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GulshanViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: GulshanRepository

    init {
        val database = GulshanDatabase.getDatabase(application)
        repository = GulshanRepository(database.orderDao(), database.stockDao())

        viewModelScope.launch {
            repository.seedInitialDataIfNeeded()
            seedSampleOrdersIfEmpty()
        }
    }

    // Auth & Role State (Default Admin login)
    private val _currentUser = MutableStateFlow<UserAccount>(GulshanShops.ADMIN_ACCOUNT)
    val currentUser: StateFlow<UserAccount> = _currentUser.asStateFlow()

    // Selected Shop Filter for Admin / Chef / Supplier
    private val _selectedShopFilter = MutableStateFlow<String?>(null) // null = All Shops
    val selectedShopFilter: StateFlow<String?> = _selectedShopFilter.asStateFlow()

    // Selected Date Filter for Delivery Reports
    private val _selectedReportDate = MutableStateFlow(
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    )
    val selectedReportDate: StateFlow<String> = _selectedReportDate.asStateFlow()

    // Combined Orders StateFlow according to current user role and shop filter
    val visibleOrders: StateFlow<List<CakeOrder>> = combine(
        repository.allOrders,
        _currentUser,
        _selectedShopFilter
    ) { allOrders, user, shopFilter ->
        when (user.role) {
            UserRole.SHOP_WORKER -> {
                allOrders.filter { it.shopName.equals(user.shopName, ignoreCase = true) }
            }
            UserRole.SUPPLIER_VIEWER -> {
                if (user.shopName != null && !user.shopName.startsWith("All")) {
                    allOrders.filter { it.shopName.equals(user.shopName, ignoreCase = true) }
                } else if (shopFilter != null) {
                    allOrders.filter { it.shopName.equals(shopFilter, ignoreCase = true) }
                } else {
                    allOrders
                }
            }
            UserRole.ADMIN, UserRole.CHEF -> {
                if (shopFilter == null) {
                    allOrders
                } else {
                    allOrders.filter { it.shopName.equals(shopFilter, ignoreCase = true) }
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun loginAccount(account: UserAccount) {
        _currentUser.value = account
        if (account.role == UserRole.SHOP_WORKER) {
            _selectedShopFilter.value = account.shopName
        } else {
            _selectedShopFilter.value = null
        }
    }

    fun setSelectedShopFilter(shopName: String?) {
        if (_currentUser.value.role != UserRole.SHOP_WORKER) {
            _selectedShopFilter.value = shopName
        }
    }

    fun setSelectedReportDate(dateStr: String) {
        _selectedReportDate.value = dateStr
    }

    fun createOrder(
        shopName: String,
        cakeVariety: String,
        innerFlavor: String,
        weightPounds: Float,
        quantity: Int,
        deliveryTime: String,
        notes: String,
        imagePath: String?,
        audioPath: String?,
        audioDurationSeconds: Int
    ) {
        val user = _currentUser.value
        val targetShop = if (user.role == UserRole.SHOP_WORKER && user.shopName != null) {
            user.shopName
        } else {
            shopName
        }

        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            val newOrder = CakeOrder(
                shopName = targetShop,
                cakeVariety = cakeVariety,
                innerFlavor = innerFlavor.ifBlank { "Vanilla Flavour" },
                weightPounds = weightPounds,
                quantity = quantity,
                deliveryTime = deliveryTime.ifBlank { "3:00 PM (3 bjay)" },
                orderDate = todayStr,
                notes = notes,
                imagePath = imagePath,
                audioPath = audioPath,
                audioDurationSeconds = audioDurationSeconds,
                status = OrderStatus.RECEIVED,
                enteredByRole = user.role.name
            )
            repository.insertOrder(newOrder)
        }
    }

    fun editOrder(
        orderId: Long,
        shopName: String,
        cakeVariety: String,
        innerFlavor: String,
        weightPounds: Float,
        quantity: Int,
        deliveryTime: String,
        notes: String,
        imagePath: String?,
        audioPath: String?,
        audioDurationSeconds: Int,
        existingStatus: String
    ) {
        if (_currentUser.value.role == UserRole.SUPPLIER_VIEWER) return // Viewer cannot edit
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        viewModelScope.launch {
            val updatedOrder = CakeOrder(
                id = orderId,
                shopName = shopName,
                cakeVariety = cakeVariety,
                innerFlavor = innerFlavor,
                weightPounds = weightPounds,
                quantity = quantity,
                deliveryTime = deliveryTime,
                orderDate = todayStr,
                notes = notes,
                imagePath = imagePath,
                audioPath = audioPath,
                audioDurationSeconds = audioDurationSeconds,
                status = existingStatus,
                enteredByRole = _currentUser.value.role.name
            )
            repository.updateOrder(updatedOrder)
        }
    }

    fun updateOrderStatus(orderId: Long, newStatus: String) {
        if (_currentUser.value.role == UserRole.SUPPLIER_VIEWER) return // Read-only
        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus)
        }
    }

    fun deleteOrder(orderId: Long) {
        if (_currentUser.value.role == UserRole.SUPPLIER_VIEWER) return // Read-only
        viewModelScope.launch {
            repository.deleteOrder(orderId)
        }
    }

    private suspend fun seedSampleOrdersIfEmpty() {
        val currentOrders = repository.allOrders.first()
        if (currentOrders.isEmpty()) {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val sampleList = listOf(
                CakeOrder(
                    shopName = "Super Gulshan",
                    cakeVariety = "Sada Pineapple Cake",
                    innerFlavor = "Vanilla Flavour",
                    weightPounds = 3.0f,
                    quantity = 2,
                    deliveryTime = "3:00 PM (3 bjay)",
                    orderDate = todayStr,
                    notes = "Happy Birthday Safeer, red roses icing",
                    status = OrderStatus.IN_PRODUCTION,
                    enteredByRole = "SHOP_WORKER"
                ),
                CakeOrder(
                    shopName = "Rehmania Gulshan",
                    cakeVariety = "Chocolate Mousse Cake",
                    innerFlavor = "Chocolate Flavour",
                    weightPounds = 2.0f,
                    quantity = 1,
                    deliveryTime = "4:30 PM",
                    orderDate = todayStr,
                    notes = "Extra dark chocolate ganache inside",
                    status = OrderStatus.RECEIVED,
                    enteredByRole = "SHOP_WORKER"
                ),
                CakeOrder(
                    shopName = "Topanwala Gulshan",
                    cakeVariety = "Model Cake",
                    innerFlavor = "Variety Flavour",
                    weightPounds = 4.0f,
                    quantity = 1,
                    deliveryTime = "5:00 PM (5 bjay)",
                    orderDate = todayStr,
                    notes = "Picture attached for print icing",
                    status = OrderStatus.READY,
                    enteredByRole = "SHOP_WORKER"
                ),
                CakeOrder(
                    shopName = "Premium Gulshan",
                    cakeVariety = "Black Forest Cake",
                    innerFlavor = "Cream Only (Sirf Cream)",
                    weightPounds = 3.0f,
                    quantity = 3,
                    deliveryTime = "2:00 PM",
                    orderDate = todayStr,
                    notes = "Inside only cream, no pineapple chunks",
                    status = OrderStatus.DELIVERED,
                    enteredByRole = "SHOP_WORKER"
                ),
                CakeOrder(
                    shopName = "Mega Gulshan",
                    cakeVariety = "Special Cake",
                    innerFlavor = "Mango Flavour",
                    weightPounds = 5.0f,
                    quantity = 1,
                    deliveryTime = "6:00 PM",
                    orderDate = todayStr,
                    notes = "Gold ribbon border decoration",
                    status = OrderStatus.DISPATCHED,
                    enteredByRole = "SHOP_WORKER"
                )
            )
            sampleList.forEach { repository.insertOrder(it) }
        }
    }
}
