package com.example.ui.orders

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import com.example.data.model.CakeOrder
import com.example.data.model.CakeVarieties
import com.example.data.model.GulshanShops
import com.example.data.model.InnerFlavors
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.CakeImagePickerCard
import com.example.ui.components.VoiceRecorderCard

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrderEntryScreen(
    currentUser: UserAccount,
    orderToEdit: CakeOrder? = null,
    onSaveOrder: (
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
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    // Form States (Pre-fill if editing)
    var selectedShop by remember(orderToEdit) {
        mutableStateOf(orderToEdit?.shopName ?: (currentUser.shopName ?: GulshanShops.SHOPS_LIST.first()))
    }
    var selectedVariety by remember(orderToEdit) {
        mutableStateOf(orderToEdit?.cakeVariety ?: CakeVarieties.PRESET_VARIETIES.first())
    }
    var customVarietyText by remember(orderToEdit) { mutableStateOf("") }

    var selectedInnerFlavor by remember(orderToEdit) {
        mutableStateOf(orderToEdit?.innerFlavor ?: InnerFlavors.PRESET_FLAVORS.first())
    }
    var customInnerFlavorText by remember(orderToEdit) { mutableStateOf("") }

    var weightPounds by remember(orderToEdit) { mutableFloatStateOf(orderToEdit?.weightPounds ?: 3.0f) }
    var quantity by remember(orderToEdit) { mutableIntStateOf(orderToEdit?.quantity ?: 1) }
    var deliveryTime by remember(orderToEdit) { mutableStateOf(orderToEdit?.deliveryTime ?: "3:00 PM (3 bjay)") }
    var notesText by remember(orderToEdit) { mutableStateOf(orderToEdit?.notes ?: "") }

    var imagePath by remember(orderToEdit) { mutableStateOf<String?>(orderToEdit?.imagePath) }
    var audioPath by remember(orderToEdit) { mutableStateOf<String?>(orderToEdit?.audioPath) }
    var audioDuration by remember(orderToEdit) { mutableIntStateOf(orderToEdit?.audioDurationSeconds ?: 0) }

    var shopDropdownExpanded by remember { mutableStateOf(false) }
    var showSuccessToast by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Title Header
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Cake, contentDescription = null, tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (orderToEdit != null) "Edit Cake Order #${orderToEdit.id} / ترمیم کریں" else "New Cake Order Entry / نیا کیک آرڈر",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Gulshan Factory Operations & Production System",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // 1. Shop Selection
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Store, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "1. Select Shop / دکان کا نام",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (currentUser.role == UserRole.SHOP_WORKER) {
                        OutlinedTextField(
                            value = selectedShop,
                            onValueChange = {},
                            enabled = false,
                            label = { Text("Shop Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        ExposedDropdownMenuBox(
                            expanded = shopDropdownExpanded,
                            onExpandedChange = { shopDropdownExpanded = !shopDropdownExpanded },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = selectedShop,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Shop Name") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = shopDropdownExpanded) },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                                    .testTag("shop_dropdown")
                            )

                            ExposedDropdownMenu(
                                expanded = shopDropdownExpanded,
                                onDismissRequest = { shopDropdownExpanded = false }
                            ) {
                                GulshanShops.SHOPS_LIST.forEach { shopName ->
                                    DropdownMenuItem(
                                        text = { Text(shopName) },
                                        onClick = {
                                            selectedShop = shopName
                                            shopDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Cake Variety Selection (Exact preset list as requested)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "2. Cake Variety Name / کیک کا نام",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CakeVarieties.PRESET_VARIETIES.forEach { variety ->
                            val isSelected = selectedVariety == variety
                            Surface(
                                onClick = { selectedVariety = variety },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.testTag("variety_chip_$variety")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = variety,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (selectedVariety == "Custom / Other Cake") {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = customVarietyText,
                            onValueChange = { customVarietyText = it },
                            label = { Text("Specify Custom Cake Name") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_variety_input")
                        )
                    }
                }
            }
        }

        // 3. Inner Cake Flavor / Sponge Selection (NEW REQUESTED FEATURE!)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "3. Inner Cake Flavour / کیک کے اندر کا فلیور",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Specify inner sponge & cream filling for factory bakers",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        InnerFlavors.PRESET_FLAVORS.forEach { flavorOption ->
                            val isSelected = selectedInnerFlavor == flavorOption
                            Surface(
                                onClick = { selectedInnerFlavor = flavorOption },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.testTag("inner_flavor_chip_$flavorOption")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = flavorOption,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    if (selectedInnerFlavor == "Custom Inner Flavour") {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = customInnerFlavorText,
                            onValueChange = { customInnerFlavorText = it },
                            label = { Text("Specify Custom Inner Flavour (e.g., Pineapple + Crunch)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_inner_flavor_input")
                        )
                    }
                }
            }
        }

        // 4. Weight (Pounds) & Quantity
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "4. Weight (Pounds) & Quantity / وزن اور تعداد",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Weight (Pounds): ${weightPounds} lb",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(1.5f, 2.0f, 3.0f, 4.0f, 5.0f).forEach { lbs ->
                            val isSelected = weightPounds == lbs
                            Surface(
                                onClick = { weightPounds = lbs },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("weight_btn_${lbs}lb")
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${lbs.toString().removeSuffix(".0")} lb",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quantity Stepper
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Quantity (تعداد): $quantity",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity-- },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .testTag("decrement_qty_button")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease")
                            }

                            Text(
                                text = "$quantity",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            IconButton(
                                onClick = { quantity++ },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                                    .testTag("increment_qty_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase")
                            }
                        }
                    }
                }
            }
        }

        // 5. Target Delivery Time
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccessTime, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "5. Required Delivery Time / ڈلیوری کا وقت",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        listOf(
                            "2:00 PM (2 bjay)",
                            "3:00 PM (3 bjay)",
                            "4:00 PM (4 bjay)",
                            "5:00 PM (5 bjay)",
                            "6:00 PM (6 bjay)",
                            "8:00 PM (8 bjay)"
                        ).forEach { timeOption ->
                            val isSelected = deliveryTime == timeOption
                            Surface(
                                onClick = { deliveryTime = timeOption },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.testTag("time_chip_$timeOption")
                            ) {
                                Text(
                                    text = timeOption,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = deliveryTime,
                        onValueChange = { deliveryTime = it },
                        label = { Text("Custom Delivery Time (e.g., 3:30 bjay)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_time_input")
                    )
                }
            }
        }

        // 6. Image Attachment
        item {
            CakeImagePickerCard(
                selectedImagePath = imagePath,
                onImageSelected = { imagePath = it }
            )
        }

        // 7. Voice Recording
        item {
            VoiceRecorderCard(
                recordedAudioPath = audioPath,
                onAudioRecorded = { path, duration ->
                    audioPath = path
                    audioDuration = duration
                }
            )
        }

        // 8. Typed Notes / Cake Text Instructions
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "8. Typed Notes / کیک پر تحریر",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notesText,
                        onValueChange = { notesText = it },
                        placeholder = { Text("e.g. Write 'Happy Birthday Safeer' in red cream icing...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("notes_input")
                    )
                }
            }
        }

        // Submit Button
        item {
            Button(
                onClick = {
                    val finalVariety = if (selectedVariety == "Custom / Other Cake") {
                        if (customVarietyText.isNotBlank()) customVarietyText else selectedVariety
                    } else {
                        selectedVariety
                    }

                    val finalInnerFlavor = if (selectedInnerFlavor == "Custom Inner Flavour") {
                        if (customInnerFlavorText.isNotBlank()) customInnerFlavorText else selectedInnerFlavor
                    } else {
                        selectedInnerFlavor
                    }

                    onSaveOrder(
                        selectedShop,
                        finalVariety,
                        finalInnerFlavor,
                        weightPounds,
                        quantity,
                        deliveryTime,
                        notesText,
                        imagePath,
                        audioPath,
                        audioDuration
                    )
                    showSuccessToast = true
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_order_button")
            ) {
                Icon(Icons.Default.Cake, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (orderToEdit != null) "UPDATE CAKE ORDER / آرڈر اپڈیٹ کریں" else "SAVE CAKE ORDER / آرڈر محفوظ کریں",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (showSuccessToast) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFD1FAE5)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "✔ Order processed successfully! Real-time dashboard updated.",
                        color = Color(0xFF065F46),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}
