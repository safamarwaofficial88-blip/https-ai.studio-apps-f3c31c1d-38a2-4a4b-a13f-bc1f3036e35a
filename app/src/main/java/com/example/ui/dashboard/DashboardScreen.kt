package com.example.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CakeOrder
import com.example.data.model.OrderStatus
import com.example.data.model.UserAccount
import com.example.data.model.UserRole

@Composable
fun DashboardScreen(
    orders: List<CakeOrder>,
    currentUser: UserAccount,
    selectedShopFilter: String?,
    onOrderClick: (CakeOrder) -> Unit,
    onStatusQuickUpdate: (orderId: Long, newStatus: String) -> Unit,
    onNavigateToNewOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 0 = Kitchen Chef View, 1 = Supplier Dispatch View, 2 = All Active Orders
    var selectedWorkModeTab by remember(currentUser.role) {
        mutableIntStateOf(
            when (currentUser.role) {
                UserRole.CHEF -> 0
                UserRole.SUPPLIER_VIEWER -> 1
                else -> 2
            }
        )
    }
    var selectedStatusFilter by remember { mutableStateOf<String?>(null) }

    val activeOrders = orders.filter { it.status != OrderStatus.CANCELLED }
    val totalOrdersCount = orders.size
    val kitchenPendingCount = activeOrders.count { it.status == OrderStatus.RECEIVED || it.status == OrderStatus.IN_PRODUCTION }
    val preparedDoneCount = activeOrders.count { it.status == OrderStatus.READY }
    val dispatchedOrDelivered = activeOrders.count { it.status == OrderStatus.DISPATCHED || it.status == OrderStatus.DELIVERED }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Factory Hero Header Banner
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_factory_banner_1786581985925),
                            contentDescription = "Gulshan Factory Banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.2f),
                                            Color.Black.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(14.dp)
                        ) {
                            Text(
                                text = "GULSHAN CAKE FACTORY PRODUCTION",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (currentUser.role) {
                                    UserRole.SHOP_WORKER -> "🏬 ${currentUser.shopName} Order Console"
                                    UserRole.SUPPLIER_VIEWER -> "🚚 ${currentUser.shopName ?: "All Shops"} Delivery Viewer"
                                    UserRole.CHEF -> "👨‍🍳 Cake Chef Kitchen Baking Console"
                                    UserRole.ADMIN -> if (selectedShopFilter != null) "🏬 $selectedShopFilter Console" else "🏭 Factory Manager Console"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Real-time KPI Stats Grid
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatCard(
                        title = "To Bake (بیکنگ)",
                        value = "$kitchenPendingCount",
                        subtitle = "Pending Chef",
                        icon = Icons.Default.Kitchen,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )

                    StatCard(
                        title = "Prepared (بنا ہوا)",
                        value = "$preparedDoneCount",
                        subtitle = "Chef Ticked ✅",
                        icon = Icons.Default.CheckCircle,
                        containerColor = Color(0xFFD1FAE5),
                        modifier = Modifier.weight(1f)
                    )

                    StatCard(
                        title = "Dispatched",
                        value = "$dispatchedOrDelivered",
                        subtitle = "In Delivery",
                        icon = Icons.Default.LocalShipping,
                        containerColor = Color(0xFFEDE9FE),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // WORKFLOW MODE SELECTOR TABS
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                    ) {
                        Surface(
                            onClick = { selectedWorkModeTab = 0 },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedWorkModeTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_chef_kitchen")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Icon(
                                    Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = if (selectedWorkModeTab == 0) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "👨‍🍳 Chef ($kitchenPendingCount)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedWorkModeTab == 0) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = { selectedWorkModeTab = 1 },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedWorkModeTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_supplier_dispatch")
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Icon(
                                    Icons.Default.LocalShipping,
                                    contentDescription = null,
                                    tint = if (selectedWorkModeTab == 1) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "🚚 Supplier ($preparedDoneCount)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedWorkModeTab == 1) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            onClick = { selectedWorkModeTab = 2 },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selectedWorkModeTab == 2) MaterialTheme.colorScheme.primary else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tab_all_orders")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = "📋 All ($totalOrdersCount)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selectedWorkModeTab == 2) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // TAB 0: CHEF KITCHEN BAKER LIST
            if (selectedWorkModeTab == 0) {
                val kitchenOrders = activeOrders.filter {
                    it.status == OrderStatus.RECEIVED || it.status == OrderStatus.IN_PRODUCTION
                }

                item {
                    Text(
                        text = "👨‍🍳 Kitchen Baking Queue / کاریگر کی لسٹ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (kitchenOrders.isEmpty()) {
                    item {
                        EmptyListCard(message = "All cakes prepared! Kitchen queue is clear. 👍")
                    }
                } else {
                    items(kitchenOrders, key = { it.id }) { order ->
                        ChefKitchenOrderCard(
                            order = order,
                            isChefOrAdmin = currentUser.role == UserRole.CHEF || currentUser.role == UserRole.ADMIN,
                            onClick = { onOrderClick(order) },
                            onStartBaking = { onStatusQuickUpdate(order.id, OrderStatus.IN_PRODUCTION) },
                            onMarkReady = { onStatusQuickUpdate(order.id, OrderStatus.READY) }
                        )
                    }
                }
            }

            // TAB 1: SUPPLIER DISPATCH SCHEDULE
            else if (selectedWorkModeTab == 1) {
                val dispatchOrders = activeOrders.filter {
                    it.status == OrderStatus.READY || it.status == OrderStatus.DISPATCHED
                }

                item {
                    Text(
                        text = "🚚 Supplier & Delivery Van Schedule (Cakes Ticked ✅)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                if (dispatchOrders.isEmpty()) {
                    item {
                        EmptyListCard(message = "No prepared cakes waiting for supplier delivery currently.")
                    }
                } else {
                    items(dispatchOrders, key = { it.id }) { order ->
                        SupplierDispatchOrderCard(
                            order = order,
                            isReadOnly = currentUser.role == UserRole.SUPPLIER_VIEWER,
                            onClick = { onOrderClick(order) },
                            onDispatchVan = { onStatusQuickUpdate(order.id, OrderStatus.DISPATCHED) },
                            onMarkDelivered = { onStatusQuickUpdate(order.id, OrderStatus.DELIVERED) }
                        )
                    }
                }
            }

            // TAB 2: ALL ACTIVE ORDERS LIST
            else {
                item {
                    Column {
                        Text(
                            text = "📋 All Cake Orders Record",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedStatusFilter == null,
                                    onClick = { selectedStatusFilter = null },
                                    label = { Text("All (${orders.size})") }
                                )
                            }

                            items(OrderStatus.ALL_STATUSES) { statusKey ->
                                val count = orders.count { it.status == statusKey }
                                FilterChip(
                                    selected = selectedStatusFilter == statusKey,
                                    onClick = {
                                        selectedStatusFilter = if (selectedStatusFilter == statusKey) null else statusKey
                                    },
                                    label = { Text("${OrderStatus.getDisplayName(statusKey)} ($count)") }
                                )
                            }
                        }
                    }
                }

                val filteredOrders = orders.filter { order ->
                    if (selectedStatusFilter == null) true
                    else order.status == selectedStatusFilter
                }

                if (filteredOrders.isEmpty()) {
                    item {
                        EmptyListCard(message = "No cake orders found for selected filter")
                    }
                } else {
                    items(filteredOrders, key = { it.id }) { order ->
                        CakeOrderItemCard(
                            order = order,
                            currentUserRole = currentUser.role,
                            onClick = { onOrderClick(order) },
                            onCancelOrder = { onStatusQuickUpdate(order.id, OrderStatus.CANCELLED) }
                        )
                    }
                }
            }
        }

        // Floating Action Button to Add Order (For Shop Workers & Admin)
        if (currentUser.role == UserRole.ADMIN || currentUser.role == UserRole.SHOP_WORKER) {
            FloatingActionButton(
                onClick = onNavigateToNewOrder,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .testTag("fab_add_order")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add New Cake Order", modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun ChefKitchenOrderCard(
    order: CakeOrder,
    isChefOrAdmin: Boolean,
    onClick: () -> Unit,
    onStartBaking: () -> Unit,
    onMarkReady: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chef_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(order.shopName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("⏰ Needed by: ${order.deliveryTime}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (order.status == OrderStatus.IN_PRODUCTION) Color(0xFFFEF3C7) else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (order.status == OrderStatus.IN_PRODUCTION) "🔥 Baking Now" else "📥 Received",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = order.cakeVariety,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "🧁 Inner Flavour: ${order.innerFlavor}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("⚖️ Weight: ${order.weightPounds} lb", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Text("📦 Quantity: ${order.quantity} pcs", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }

            if (!order.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "✍️ Cake Text / Notes: ${order.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isChefOrAdmin) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (order.status == OrderStatus.RECEIVED) {
                        Button(
                            onClick = onStartBaking,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_start_baking_${order.id}")
                        ) {
                            Text("🔥 Start Baking", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Button(
                        onClick = onMarkReady,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_mark_ready_${order.id}")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark Done / Ready (تیار ✅)", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun SupplierDispatchOrderCard(
    order: CakeOrder,
    isReadOnly: Boolean,
    onClick: () -> Unit,
    onDispatchVan: () -> Unit,
    onMarkDelivered: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("supplier_card_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFD1FAE5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("🏬 ${order.shopName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                        Text("⏰ Delivery Time: ${order.deliveryTime}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFD1FAE5)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "بنا ہوا ہے (Ready ✅)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF047857)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${order.cakeVariety} (${order.weightPounds} lb x ${order.quantity})",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Inner Flavour: ${order.innerFlavor}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!isReadOnly) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (order.status == OrderStatus.READY) {
                        Button(
                            onClick = onDispatchVan,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_load_van_${order.id}")
                        ) {
                            Text("🚚 Load in Van", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Button(
                        onClick = onMarkDelivered,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_delivered_${order.id}")
                    ) {
                        Text("🏢 Delivered to Shop", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyListCard(message: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Cake,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.Black
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.Black.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun CakeOrderItemCard(
    order: CakeOrder,
    currentUserRole: UserRole,
    onClick: () -> Unit,
    onCancelOrder: () -> Unit
) {
    val isPrepared = OrderStatus.isPrepared(order.status)
    val isCancelled = order.status == OrderStatus.CANCELLED

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("order_item_${order.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPrepared) Color(0xFFD1FAE5)
                                else if (isCancelled) Color(0xFFFEE2E2)
                                else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPrepared) Icons.Default.CheckCircle else if (isCancelled) Icons.Default.Cancel else Icons.Default.Cake,
                            contentDescription = null,
                            tint = if (isPrepared) Color(0xFF059669) else if (isCancelled) Color(0xFFEF4444) else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = order.shopName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Target Time: ${order.deliveryTime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Status Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when (order.status) {
                        OrderStatus.RECEIVED -> Color(0xFF2563EB)
                        OrderStatus.IN_PRODUCTION -> Color(0xFFD97706)
                        OrderStatus.READY -> Color(0xFF059669)
                        OrderStatus.DISPATCHED -> Color(0xFF7C3AED)
                        OrderStatus.DELIVERED -> Color(0xFF15803D)
                        OrderStatus.CANCELLED -> Color(0xFFDC2626)
                        else -> MaterialTheme.colorScheme.primary
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isPrepared) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Prepared Tick", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = OrderStatus.getDisplayName(order.status),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = order.cakeVariety,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text(
                    text = "🧁 Inner: ${order.innerFlavor}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "⚖️ ${order.weightPounds} lb",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "📦 Qty: ${order.quantity}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }

            if (!order.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "💬 ${order.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            // Lock / Cancellation Info Footer
            Spacer(modifier = Modifier.height(8.dp))
            if (isPrepared) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFECFDF5),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "بنا ہوا ہے (Prepared by Chef) - Cannot be cancelled",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF047857),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else if (!isCancelled && (currentUserRole == UserRole.ADMIN || currentUserRole == UserRole.SHOP_WORKER)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onCancelOrder,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("quick_cancel_btn_${order.id}")
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancel Order (کینسل)", style = MaterialTheme.typography.labelSmall, color = Color(0xFFDC2626))
                    }
                }
            }
        }
    }
}
