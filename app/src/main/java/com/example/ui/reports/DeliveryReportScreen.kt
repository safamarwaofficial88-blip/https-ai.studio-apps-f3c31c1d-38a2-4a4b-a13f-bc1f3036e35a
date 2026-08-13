package com.example.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.CakeOrder
import com.example.data.model.GulshanShops
import com.example.data.model.OrderStatus
import com.example.data.model.UserAccount
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DeliveryReportScreen(
    orders: List<CakeOrder>,
    currentUser: UserAccount,
    selectedShopFilter: String?,
    selectedReportDate: String,
    onDateChange: (String) -> Unit,
    onOrderClick: (CakeOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPrintPreviewDialog by remember { mutableStateOf(false) }

    val dateFilteredOrders = orders.filter { it.orderDate == selectedReportDate }

    val reportOrders = if (currentUser.role == com.example.data.model.UserRole.SHOP_WORKER) {
        dateFilteredOrders.filter { it.shopName.equals(currentUser.shopName, ignoreCase = true) }
    } else if (selectedShopFilter != null) {
        dateFilteredOrders.filter { it.shopName.equals(selectedShopFilter, ignoreCase = true) }
    } else {
        dateFilteredOrders
    }

    val totalReportOrders = reportOrders.size
    val totalReportPounds = reportOrders.sumOf { (it.weightPounds * it.quantity).toDouble() }
    val deliveredCount = reportOrders.count { it.status == OrderStatus.DELIVERED }
    val pendingDeliveryCount = totalReportOrders - deliveredCount

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Report Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Assessment, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Daily Delivery Report / ڈلیوری رپورٹ",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "Gulshan Factory Dispatch Manifest",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Button(
                            onClick = { showPrintPreviewDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("print_report_button")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Summary", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Date Filter Row
        item {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Date: $selectedReportDate",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                        Button(
                            onClick = { onDateChange(todayStr) },
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Today", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Summary Statistics Cards
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Orders", style = MaterialTheme.typography.labelSmall)
                        Text("$totalReportOrders orders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("%.1f pounds total".format(totalReportPounds), style = MaterialTheme.typography.labelSmall)
                    }
                }

                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Delivered", style = MaterialTheme.typography.labelSmall)
                        Text("$deliveredCount delivered", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF065F46))
                        Text("$pendingDeliveryCount pending", style = MaterialTheme.typography.labelSmall, color = Color(0xFF065F46))
                    }
                }
            }
        }

        // Detailed Delivery Items Grouped by Shop or Time
        item {
            Text(
                text = "📦 Factory Delivery Manifest Items",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (reportOrders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No delivery entries recorded for $selectedReportDate", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else {
            items(reportOrders, key = { it.id }) { order ->
                DeliveryReportItemCard(
                    order = order,
                    onClick = { onOrderClick(order) }
                )
            }
        }
    }

    // Print / Export Summary Dialog
    if (showPrintPreviewDialog) {
        AlertDialog(
            onDismissRequest = { showPrintPreviewDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Print, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Factory Dispatch Summary Manifest", style = MaterialTheme.typography.titleMedium)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("GULSHAN FACTORY DISPATCH MANIFEST", fontWeight = FontWeight.ExtraBold, style = MaterialTheme.typography.titleSmall)
                    Text("Date: $selectedReportDate | Total Orders: $totalReportOrders", style = MaterialTheme.typography.bodySmall)
                    Text("Total Weight: %.1f Pounds".format(totalReportPounds), style = MaterialTheme.typography.bodySmall)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                    GulshanShops.SHOPS_LIST.forEach { shop ->
                        val shopOrders = reportOrders.filter { it.shopName.equals(shop, ignoreCase = true) }
                        if (shopOrders.isNotEmpty()) {
                            Text("🏬 $shop (${shopOrders.size} orders):", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                            shopOrders.forEach { ord ->
                                Text("   • ${ord.cakeVariety} (${ord.weightPounds}lb x${ord.quantity}) @ ${ord.deliveryTime} [${ord.status}]", style = MaterialTheme.typography.labelSmall)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showPrintPreviewDialog = false }) {
                    Text("Done / Close")
                }
            }
        )
    }
}

@Composable
private fun DeliveryReportItemCard(
    order: CakeOrder,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = order.shopName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "@ ${order.deliveryTime}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "${order.cakeVariety} (${order.weightPounds} lb x ${order.quantity})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                if (!order.notes.isNullOrBlank()) {
                    Text(
                        text = "Notes: ${order.notes}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when (order.status) {
                    OrderStatus.DELIVERED -> Color(0xFF059669)
                    OrderStatus.DISPATCHED -> Color(0xFF8B5CF6)
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
            ) {
                Text(
                    text = order.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (order.status == OrderStatus.DELIVERED || order.status == OrderStatus.DISPATCHED) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}
