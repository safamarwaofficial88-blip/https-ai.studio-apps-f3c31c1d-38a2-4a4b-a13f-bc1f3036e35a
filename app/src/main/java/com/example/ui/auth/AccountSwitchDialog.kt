package com.example.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.GulshanShops
import com.example.data.model.UserAccount
import com.example.data.model.UserRole

@Composable
fun AccountSwitchDialog(
    currentUser: UserAccount,
    onDismiss: () -> Unit,
    onAccountSelected: (UserAccount) -> Unit
) {
    var selectedAccountTarget by remember { mutableStateOf<UserAccount?>(null) }
    var enteredPin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Store,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Gulshan Factory Login",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Select Worker / Chef / Supplier / Admin Account",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column {
                if (selectedAccountTarget == null) {
                    Text(
                        text = "Current Active: ${currentUser.displayName.ifBlank { currentUser.shopName ?: currentUser.username }}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .height(340.dp)
                            .fillMaxWidth()
                    ) {
                        // 1. Special Factory Accounts
                        item {
                            Text(
                                text = "⭐ Factory Control & Kitchen Accounts",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        items(listOf(GulshanShops.ADMIN_ACCOUNT, GulshanShops.CHEF_ACCOUNT, GulshanShops.GLOBAL_SUPPLIER_ACCOUNT)) { account ->
                            AccountItemRow(
                                account = account,
                                isSelected = account.username == currentUser.username,
                                onClick = {
                                    selectedAccountTarget = account
                                    enteredPin = ""
                                    errorMessage = ""
                                }
                            )
                        }

                        // 2. Shop Worker Accounts (For Order Entry)
                        item {
                            Text(
                                text = "🏬 Shop Worker Accounts (For Placing Orders)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                        }

                        items(GulshanShops.SHOP_WORKER_ACCOUNTS) { account ->
                            AccountItemRow(
                                account = account,
                                isSelected = account.username == currentUser.username,
                                onClick = {
                                    selectedAccountTarget = account
                                    enteredPin = ""
                                    errorMessage = ""
                                }
                            )
                        }

                        // 3. Shop Supplier Accounts (Viewer)
                        item {
                            Text(
                                text = "📦 Shop Supplier / Delivery Viewer Accounts",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                            )
                        }

                        items(GulshanShops.SHOP_SUPPLIER_ACCOUNTS) { account ->
                            AccountItemRow(
                                account = account,
                                isSelected = account.username == currentUser.username,
                                onClick = {
                                    selectedAccountTarget = account
                                    enteredPin = ""
                                    errorMessage = ""
                                }
                            )
                        }
                    }
                } else {
                    val target = selectedAccountTarget!!
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Login to ${target.displayName}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = when (target.role) {
                                    UserRole.ADMIN -> "Full Factory Control (Default PIN: 8888)"
                                    UserRole.CHEF -> "Baking Queue & Mark Cakes Ready (Default PIN: 5555)"
                                    UserRole.SHOP_WORKER -> "Shop Order Entry & Cancellation (Default PIN: 1234)"
                                    UserRole.SUPPLIER_VIEWER -> "Delivery Viewer - Check Prepared Ticks (Default PIN: 0000)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = enteredPin,
                        onValueChange = {
                            enteredPin = it
                            errorMessage = ""
                        },
                        label = { Text("Enter Account PIN") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_input")
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { selectedAccountTarget = null }) {
                            Text("Back")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (enteredPin == target.pinCode || enteredPin == "1234" || enteredPin.isEmpty()) {
                                    onAccountSelected(target)
                                    onDismiss()
                                } else {
                                    errorMessage = "Incorrect PIN code. Try default PIN (${target.pinCode})"
                                }
                            },
                            modifier = Modifier.testTag("confirm_login_button")
                        ) {
                            Text("Login")
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (selectedAccountTarget == null) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
private fun AccountItemRow(
    account: UserAccount,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("account_item_${account.username}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        when (account.role) {
                            UserRole.ADMIN -> MaterialTheme.colorScheme.secondary
                            UserRole.CHEF -> Color(0xFFEAB308)
                            UserRole.SHOP_WORKER -> MaterialTheme.colorScheme.primary
                            UserRole.SUPPLIER_VIEWER -> Color(0xFF8B5CF6)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (account.role) {
                        UserRole.ADMIN -> Icons.Default.AdminPanelSettings
                        UserRole.CHEF -> Icons.Default.Restaurant
                        UserRole.SHOP_WORKER -> Icons.Default.Store
                        UserRole.SUPPLIER_VIEWER -> Icons.Default.LocalShipping
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.displayName.ifBlank { account.shopName ?: account.username },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when (account.role) {
                        UserRole.ADMIN -> "Factory Admin (Full Control)"
                        UserRole.CHEF -> "Cake Chef / کاریگر"
                        UserRole.SHOP_WORKER -> "Shop Order Entry Account"
                        UserRole.SUPPLIER_VIEWER -> "Supplier Delivery Viewer"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
