package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.CakeOrder
import com.example.data.model.GulshanShops
import com.example.data.model.UserRole
import com.example.ui.GulshanViewModel
import com.example.ui.auth.AccountSwitchDialog
import com.example.ui.dashboard.DashboardScreen
import com.example.ui.orders.OrderDetailDialog
import com.example.ui.orders.OrderEntryScreen
import com.example.ui.reports.DeliveryReportScreen
import com.example.ui.theme.GulshanFactoryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GulshanFactoryTheme {
                GulshanMainApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GulshanMainApp(
    viewModel: GulshanViewModel = viewModel()
) {
    var currentTab by remember { mutableIntStateOf(0) } // 0=Dashboard & Kitchen, 1=Order Entry, 2=Daily Reports
    var selectedOrderForDetail by remember { mutableStateOf<CakeOrder?>(null) }
    var orderToEdit by remember { mutableStateOf<CakeOrder?>(null) }
    var showAccountSwitchDialog by remember { mutableStateOf(false) }

    val currentUser by viewModel.currentUser.collectAsState()
    val visibleOrders by viewModel.visibleOrders.collectAsState()
    val selectedShopFilter by viewModel.selectedShopFilter.collectAsState()
    val selectedReportDate by viewModel.selectedReportDate.collectAsState()

    var shopFilterDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Surface(
                tonalElevation = 3.dp,
                shadowElevation = 2.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cake,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Gulshan Factory / گلشن فیکٹری",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "Real-Time Sales & Cake Dispatch",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        actions = {
                            // Current Active Role & Account Switch Button
                            Surface(
                                onClick = { showAccountSwitchDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .testTag("account_switch_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = when (currentUser.role) {
                                            UserRole.ADMIN -> "👑 Admin"
                                            UserRole.CHEF -> "👨‍🍳 Chef"
                                            UserRole.SHOP_WORKER -> "🏬 ${currentUser.shopName}"
                                            UserRole.SUPPLIER_VIEWER -> "🚚 Supplier"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )

                    // Shop Selector Bar for Admin / Chef / Supplier
                    if (currentUser.role != UserRole.SHOP_WORKER) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Store,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Shop Filter: ",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = selectedShopFilter ?: "All 8 Gulshan Shops",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                Box {
                                    Surface(
                                        onClick = { shopFilterDropdownExpanded = true },
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("shop_filter_dropdown_trigger")
                                    ) {
                                        Text(
                                            text = "Change Shop ▾",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = shopFilterDropdownExpanded,
                                        onDismissRequest = { shopFilterDropdownExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("🌐 All 8 Shops (Global)") },
                                            onClick = {
                                                viewModel.setSelectedShopFilter(null)
                                                shopFilterDropdownExpanded = false
                                            }
                                        )
                                        GulshanShops.SHOPS_LIST.forEach { shopName ->
                                            DropdownMenuItem(
                                                text = { Text("🏬 $shopName") },
                                                onClick = {
                                                    viewModel.setSelectedShopFilter(shopName)
                                                    shopFilterDropdownExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard & Kitchen") },
                    label = { Text("Dashboard") },
                    modifier = Modifier.testTag("nav_tab_dashboard")
                )

                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = {
                        orderToEdit = null
                        currentTab = 1
                    },
                    icon = { Icon(Icons.Default.Add, contentDescription = "Order Entry") },
                    label = { Text("Order Entry") },
                    modifier = Modifier.testTag("nav_tab_order_entry")
                )

                NavigationBarItem(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = "Daily Reports") },
                    label = { Text("Daily Reports") },
                    modifier = Modifier.testTag("nav_tab_reports")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                0 -> DashboardScreen(
                    orders = visibleOrders,
                    currentUser = currentUser,
                    selectedShopFilter = selectedShopFilter,
                    onOrderClick = { selectedOrderForDetail = it },
                    onStatusQuickUpdate = { orderId, newStatus ->
                        viewModel.updateOrderStatus(orderId, newStatus)
                    },
                    onNavigateToNewOrder = {
                        orderToEdit = null
                        currentTab = 1
                    }
                )

                1 -> OrderEntryScreen(
                    currentUser = currentUser,
                    orderToEdit = orderToEdit,
                    onSaveOrder = { shop, variety, innerFlavor, weight, qty, time, notes, img, audio, duration ->
                        if (orderToEdit != null) {
                            viewModel.editOrder(
                                orderId = orderToEdit!!.id,
                                shopName = shop,
                                cakeVariety = variety,
                                innerFlavor = innerFlavor,
                                weightPounds = weight,
                                quantity = qty,
                                deliveryTime = time,
                                notes = notes,
                                imagePath = img,
                                audioPath = audio,
                                audioDurationSeconds = duration,
                                existingStatus = orderToEdit!!.status
                            )
                            orderToEdit = null
                        } else {
                            viewModel.createOrder(
                                shopName = shop,
                                cakeVariety = variety,
                                innerFlavor = innerFlavor,
                                weightPounds = weight,
                                quantity = qty,
                                deliveryTime = time,
                                notes = notes,
                                imagePath = img,
                                audioPath = audio,
                                audioDurationSeconds = duration
                            )
                        }
                        currentTab = 0 // Return to dashboard
                    }
                )

                2 -> DeliveryReportScreen(
                    orders = visibleOrders,
                    currentUser = currentUser,
                    selectedShopFilter = selectedShopFilter,
                    selectedReportDate = selectedReportDate,
                    onDateChange = { dateStr -> viewModel.setSelectedReportDate(dateStr) },
                    onOrderClick = { selectedOrderForDetail = it }
                )
            }
        }
    }

    // Account Switch Dialog
    if (showAccountSwitchDialog) {
        AccountSwitchDialog(
            currentUser = currentUser,
            onDismiss = { showAccountSwitchDialog = false },
            onAccountSelected = { newAccount ->
                viewModel.loginAccount(newAccount)
                showAccountSwitchDialog = false
            }
        )
    }

    // Order Detail & Action Dialog
    selectedOrderForDetail?.let { order ->
        OrderDetailDialog(
            order = order,
            currentUserRole = currentUser.role,
            onDismiss = { selectedOrderForDetail = null },
            onStatusChange = { orderId, newStatus ->
                viewModel.updateOrderStatus(orderId, newStatus)
            },
            onEditClick = { targetOrder ->
                orderToEdit = targetOrder
                selectedOrderForDetail = null
                currentTab = 1 // Switch to Order Entry tab in Edit mode
            },
            onDeleteOrder = { orderId ->
                viewModel.deleteOrder(orderId)
                selectedOrderForDetail = null
            }
        )
    }
}
