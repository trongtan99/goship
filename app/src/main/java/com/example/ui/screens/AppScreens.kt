package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.BookingEntity
import com.example.data.WalletTransactionEntity
import com.example.ui.components.InteractiveVectorMap
import com.example.ui.viewmodel.AppViewModel
import com.example.ui.viewmodel.MapLocation

// --- Helper Utilities for Vietnamese Localization ---
fun formatVnd(amount: Double): String {
    return String.format("%,.0fđ", amount).replace(",", ".")
}

fun formatDateTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm - dd/MM/yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

// --- MAIN HOME DASHBOARD SCREEN ---
@Composable
fun HomeScreen(
    viewModel: AppViewModel,
    onNavigateToBooking: () -> Unit,
    modifier: Modifier = Modifier
) {
    val balance by viewModel.walletBalanceState.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // --- 1. Beautiful Welcome Header ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Xin chào,",
                    color = Color(0xFF94A3B8),
                    fontSize = 14.sp
                )
                Text(
                    text = "Khách hàng GoShip 👋",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            // Smart notifications icon
            IconButton(
                onClick = { },
                modifier = Modifier
                    .background(Color(0xFF1E293B), CircleShape)
                    .size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Thông báo",
                    tint = Color(0xFF06B6D4)
                )
            }
        }

        // --- 2. Premium Wallet Balance Display Card ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0D9488), Color(0xFF0F172A))
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ví GoShip",
                                color = Color(0xFFE2E8F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatVnd(balance),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.testTag("wallet_balance_home")
                        )
                    }
                    Button(
                        onClick = { viewModel.currentTab = "wallet" },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0E7490)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("home_deposit_button")
                    ) {
                        Icon(Icons.Default.AddCard, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Nạp tiền", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // --- 3. Hero Visual Banner (AI Generated image) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .padding(bottom = 20.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_delivery_banner_1784549573187),
                    contentDescription = "GoShip Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Overlay text background
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color(0xCC0F172A))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "Giao hàng Siêu tốc & Đặt xe Giá Rẻ",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ưu đãi đến 50% cho người dùng mới!",
                        color = Color(0xFF22D3EE),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // --- 4. Service Selection Options ---
        Text(
            text = "DỊCH VỤ CỦA CHÚNG TÔI",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Chở người (Ride Hailing)
            Card(
                onClick = {
                    viewModel.activeService = "RIDE"
                    onNavigateToBooking()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
                    .testTag("service_ride_button"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF0F766E).copy(alpha = 0.2f), CircleShape)
                            .size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DirectionsCar,
                            contentDescription = null,
                            tint = Color(0xFF2D3748).copy(alpha = 0f), // placeholder trick
                            modifier = Modifier.size(0.dp)
                        )
                        Icon(
                            imageVector = Icons.Default.TwoWheeler,
                            contentDescription = "Gọi Xe Chở Người",
                            tint = Color(0xFF0D9488),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Chở Người",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Xe máy & Ô tô giá rẻ",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            // Giao Hàng (Parcel Delivery)
            Card(
                onClick = {
                    viewModel.activeService = "DELIVERY"
                    onNavigateToBooking()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp)
                    .testTag("service_delivery_button"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF0369A1).copy(alpha = 0.2f), CircleShape)
                            .size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = "Giao Hàng Nhanh",
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Giao Hàng",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Hàng hóa & Thực phẩm",
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        // --- 5. Interactive Floating Map Dashboard ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "BẢN ĐỒ KHU VỰC HOẠT ĐỘNG",
                color = Color(0xFF94A3B8),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Chạm nhanh",
                color = Color(0xFF06B6D4),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    onNavigateToBooking()
                }
            )
        }

        // Displaying Map with simple static flow on the dashboard
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            InteractiveVectorMap(
                locations = viewModel.locations,
                pickup = viewModel.pickupLocation,
                destination = viewModel.destinationLocation,
                simulationProgress = viewModel.simulationProgress,
                isSimulating = viewModel.simulationState == "SIMULATING",
                vehicleType = viewModel.vehicleType,
                onLocationTapped = { loc ->
                    // Set as pickup, and redirect to booking directly
                    if (viewModel.pickupLocation == null) {
                        viewModel.pickupLocation = loc
                    } else if (viewModel.destinationLocation == null && viewModel.pickupLocation != loc) {
                        viewModel.destinationLocation = loc
                    } else {
                        viewModel.pickupLocation = loc
                        viewModel.destinationLocation = null
                    }
                    onNavigateToBooking()
                }
            )
        }
    }
}


// --- ACTIVE BOOKING FLOW & SIMULATION SCREEN ---
@Composable
fun BookingFlowScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    var showPickupDropdown by remember { mutableStateOf(false) }
    var showDestDropdown by remember { mutableStateOf(false) }
    var showParcelDropdown by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val balance by viewModel.walletBalanceState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // --- SCENARIO A: Booking Form ---
        if (!viewModel.bookingFlowActive) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                // Section Title with active service toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (viewModel.activeService == "RIDE") "Đặt Xe Chở Người" else "Tạo Đơn Giao Hàng",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    // Toggle service on the fly
                    Row(
                        modifier = Modifier
                            .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (viewModel.activeService == "RIDE") Color(0xFF0D9488) else Color.Transparent)
                                .clickable { viewModel.activeService = "RIDE" }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Xe máy", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (viewModel.activeService == "DELIVERY") Color(0xFF0284C7) else Color.Transparent)
                                .clickable { viewModel.activeService = "DELIVERY" }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Giao hàng", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // --- 1. Embedded map for interactive routing ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .padding(bottom = 16.dp)
                ) {
                    InteractiveVectorMap(
                        locations = viewModel.locations,
                        pickup = viewModel.pickupLocation,
                        destination = viewModel.destinationLocation,
                        simulationProgress = viewModel.simulationProgress,
                        isSimulating = false,
                        vehicleType = viewModel.vehicleType,
                        onLocationTapped = { loc ->
                            if (viewModel.pickupLocation == null) {
                                viewModel.pickupLocation = loc
                            } else if (viewModel.destinationLocation == null) {
                                if (viewModel.pickupLocation != loc) {
                                    viewModel.destinationLocation = loc
                                }
                            } else {
                                viewModel.pickupLocation = loc
                                viewModel.destinationLocation = null
                            }
                        }
                    )
                }
            }

            // --- 2. Pickup and Destination drop-downs ---
            item {
                // Pickup Select Button
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    onClick = { showPickupDropdown = true }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MyLocation, contentDescription = null, tint = Color(0xFF22C55E))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Điểm Đón", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(
                                text = viewModel.pickupLocation?.name ?: "Chọn điểm xuất phát trên bản đồ...",
                                color = if (viewModel.pickupLocation != null) Color.White else Color(0xFF64748B),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Dropdown popup
                DropdownMenu(
                    expanded = showPickupDropdown,
                    onDismissRequest = { showPickupDropdown = false },
                    modifier = Modifier.background(Color(0xFF1E293B))
                ) {
                    viewModel.locations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc.name, color = Color.White) },
                            onClick = {
                                viewModel.pickupLocation = loc
                                showPickupDropdown = false
                            }
                        )
                    }
                }

                // Destination Select Button
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .border(1.dp, Color(0xFF334155), RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    onClick = { showDestDropdown = true }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Điểm Đến", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text(
                                text = viewModel.destinationLocation?.name ?: "Chọn điểm kết thúc trên bản đồ...",
                                color = if (viewModel.destinationLocation != null) Color.White else Color(0xFF64748B),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Dropdown popup
                DropdownMenu(
                    expanded = showDestDropdown,
                    onDismissRequest = { showDestDropdown = false },
                    modifier = Modifier.background(Color(0xFF1E293B))
                ) {
                    viewModel.locations.forEach { loc ->
                        DropdownMenuItem(
                            text = { Text(loc.name, color = Color.White) },
                            onClick = {
                                viewModel.destinationLocation = loc
                                showDestDropdown = false
                            }
                        )
                    }
                }
            }

            // --- 3. DELIVERY SPECIFIC INPUT FIELDS ---
            if (viewModel.activeService == "DELIVERY") {
                item {
                    Text(
                        text = "THÔNG TIN GIAO NHẬN HÀNG",
                        color = Color(0xFF06B6D4),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Sender name
                    OutlinedTextField(
                        value = viewModel.senderName,
                        onValueChange = { viewModel.senderName = it },
                        label = { Text("Người gửi (Tên & SĐT)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("sender_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4)
                        ),
                        singleLine = true
                    )

                    // Receiver Name
                    OutlinedTextField(
                        value = viewModel.receiverName,
                        onValueChange = { viewModel.receiverName = it },
                        label = { Text("Người nhận (Tên)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("receiver_name_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4)
                        ),
                        singleLine = true
                    )

                    // Receiver Phone
                    OutlinedTextField(
                        value = viewModel.receiverPhone,
                        onValueChange = { viewModel.receiverPhone = it },
                        label = { Text("SĐT Người nhận") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("receiver_phone_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4)
                        ),
                        singleLine = true
                    )

                    // Parcel Type drop-down selector
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(4.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        onClick = { showParcelDropdown = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Loại hàng hóa", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                Text(
                                    text = when (viewModel.parcelType) {
                                        "FOOD" -> "Thức ăn & Thực phẩm"
                                        "DOCUMENTS" -> "Tài liệu & Giấy tờ"
                                        "CLOTHES" -> "Quần áo & Đồ dùng"
                                        "ELECTRONICS" -> "Thiết bị Điện tử"
                                        else -> "Hàng hóa khác"
                                    },
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color.White)
                        }
                    }

                    // Dropdown for parcel
                    DropdownMenu(
                        expanded = showParcelDropdown,
                        onDismissRequest = { showParcelDropdown = false },
                        modifier = Modifier.background(Color(0xFF1E293B))
                    ) {
                        listOf("FOOD", "DOCUMENTS", "CLOTHES", "ELECTRONICS", "OTHER").forEach { type ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = when (type) {
                                            "FOOD" -> "Thức ăn & Thực phẩm"
                                            "DOCUMENTS" -> "Tài liệu & Giấy tờ"
                                            "CLOTHES" -> "Quần áo & Đồ dùng"
                                            "ELECTRONICS" -> "Thiết bị Điện tử"
                                            else -> "Hàng hóa khác"
                                        },
                                        color = Color.White
                                    )
                                },
                                onClick = {
                                    viewModel.parcelType = type
                                    showParcelDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // --- 4. VEHICLE OPTIONS SELECTION ---
            item {
                Text(
                    text = "CHỌN PHƯƠNG TIỆN DI CHUYỂN",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Render option row cards
                listOf(
                    Triple("BIKE", "GoShip Bike (Xe máy)", if (viewModel.activeService == "RIDE") "Tiết kiệm, nhanh chóng" else "Giao hàng bằng xe máy"),
                    Triple("CAR", "GoShip Car 4 chỗ", if (viewModel.activeService == "RIDE") "Thoải mái, tránh mưa" else "Giao hàng cồng kềnh bằng ô tô"),
                    Triple("PREMIUM", "GoShip Premium 7 chỗ", "Xe sang, không gian rộng rãi")
                ).forEach { (vType, title, desc) ->
                    val isSelected = viewModel.vehicleType == vType
                    val cost = if (viewModel.pickupLocation != null && viewModel.destinationLocation != null) {
                        val distance = viewModel.computedDistanceKm
                        val base = when (vType) {
                            "BIKE" -> 15000.0
                            "CAR" -> 30000.0
                            "PREMIUM" -> 50000.0
                            else -> 15000.0
                        }
                        val perKm = when (vType) {
                            "BIKE" -> 4000.0
                            "CAR" -> 11000.0
                            "PREMIUM" -> 16000.0
                            else -> 4000.0
                        }
                        base + (distance * perKm)
                    } else 0.0

                    Card(
                        onClick = { viewModel.vehicleType = vType },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .border(
                                1.5.dp,
                                if (isSelected) Color(0xFF06B6D4) else Color(0xFF334155),
                                RoundedCornerShape(12.dp)
                            )
                            .testTag("vehicle_${vType.lowercase()}_card"),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFF1E293B) else Color(0xFF0F172A)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        if (isSelected) Color(0xFF06B6D4).copy(alpha = 0.2f) else Color(0xFF1E293B),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (vType) {
                                        "BIKE" -> Icons.Default.TwoWheeler
                                        else -> Icons.Default.DirectionsCar
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFF06B6D4) else Color(0xFF94A3B8)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(desc, color = Color(0xFF94A3B8), fontSize = 11.sp)
                            }
                            if (cost > 0.0) {
                                Text(
                                    text = formatVnd(cost),
                                    color = if (isSelected) Color(0xFF06B6D4) else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // --- 5. PAYMENT METHOD SELECTION ---
            item {
                Text(
                    text = "CHỌN PHƯƠNG THỨC THANH TOÁN",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Pair("WALLET", "Ví GoShip"),
                        Pair("CARD", "Thẻ VISA"),
                        Pair("CASH", "Tiền mặt")
                    ).forEach { (pMethod, label) ->
                        val isSelected = viewModel.paymentMethod == pMethod
                        Card(
                            onClick = { viewModel.paymentMethod = pMethod },
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    1.dp,
                                    if (isSelected) Color(0xFF06B6D4) else Color(0xFF334155),
                                    RoundedCornerShape(8.dp)
                                )
                                .testTag("payment_${pMethod.lowercase()}_button"),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) Color(0xFF1E293B) else Color(0xFF0F172A)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(vertical = 10.dp, horizontal = 4.dp)
                                    .fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = when (pMethod) {
                                        "WALLET" -> Icons.Default.AccountBalanceWallet
                                        "CARD" -> Icons.Default.CreditCard
                                        else -> Icons.Default.Payments
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFF06B6D4) else Color(0xFF94A3B8),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = label,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // --- 6. COST SUMMARY CARD & BOOK BUTTON ---
            item {
                val isFormValid = viewModel.pickupLocation != null && 
                                  viewModel.destinationLocation != null &&
                                  (viewModel.activeService == "RIDE" || (viewModel.senderName.isNotEmpty() && viewModel.receiverName.isNotEmpty() && viewModel.receiverPhone.isNotEmpty()))

                if (viewModel.pickupLocation != null && viewModel.destinationLocation != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Khoảng cách di chuyển:", color = Color(0xFF94A3B8), fontSize = 13.sp)
                                Text(
                                    text = String.format("%.2f km", viewModel.computedDistanceKm),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Phí giao dịch:", color = Color(0xFF94A3B8), fontSize = 13.sp)
                                Text(
                                    text = formatVnd(viewModel.computedPriceVnd),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFF334155))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("TỔNG CHI PHÍ:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    text = formatVnd(viewModel.computedPriceVnd),
                                    color = Color(0xFF22D3EE),
                                    fontWeight = FontWeight.Black,
                                    fontSize = 20.sp
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        viewModel.confirmAndBook {
                            // Insufficient balance trigger callback is handled by showInsufficientBalanceAlert state
                        }
                    },
                    enabled = isFormValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .padding(bottom = 16.dp)
                        .testTag("book_now_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (viewModel.activeService == "RIDE") Color(0xFF0D9488) else Color(0xFF0284C7)
                    )
                ) {
                    Text(
                        text = if (!isFormValid) "Vui lòng nhập đủ lộ trình & thông tin" 
                               else if (viewModel.paymentMethod == "WALLET" && balance < viewModel.computedPriceVnd) "Ví không đủ số dư - Cần nạp tiền"
                               else "Xác nhận & Đặt Đơn ngay",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // --- SCENARIO B: ACTIVE TRACKING SIMULATION VIEW ---
        else {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Theo Dõi Hành Trình Đơn Hàng",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF0284C7).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (viewModel.simulationState == "SIMULATING") "Đang di chuyển" else "Đã đến nơi",
                            color = if (viewModel.simulationState == "SIMULATING") Color(0xFF0284C7) else Color(0xFF22C55E),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Map displaying routing animation
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .padding(bottom = 16.dp)
                ) {
                    InteractiveVectorMap(
                        locations = viewModel.locations,
                        pickup = viewModel.pickupLocation,
                        destination = viewModel.destinationLocation,
                        simulationProgress = viewModel.simulationProgress,
                        isSimulating = true,
                        vehicleType = viewModel.vehicleType,
                        onLocationTapped = {}
                    )
                }
            }

            // Driver detail card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFF334155), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = viewModel.activeDriverName,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Phương tiện: ${if (viewModel.vehicleType == "BIKE") "Xe máy" else "Ô tô"} • ${viewModel.activeDriverVehicleNo}",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 12.sp
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("5.0", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFF334155))

                        Row(modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.TripOrigin, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Đón: ${viewModel.pickupLocation?.name}",
                                color = Color(0xFFE2E8F0),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Trả: ${viewModel.destinationLocation?.name}",
                                color = Color(0xFFE2E8F0),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Simulation linear progress indicator
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.dp, Color(0xFF334155))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (viewModel.simulationState == "SIMULATING") "Tài xế đang vận chuyển..." else "Đã hoàn thành chuyến đi!",
                                color = Color(0xFFE2E8F0),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${(viewModel.simulationProgress * 100).toInt()}%",
                                color = Color(0xFF06B6D4),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { viewModel.simulationProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(0xFF06B6D4),
                            trackColor = Color(0xFF334155)
                        )
                    }
                }
            }

            // Cancel Button (Only if simulating)
            if (viewModel.simulationState == "SIMULATING") {
                item {
                    Button(
                        onClick = { viewModel.cancelActiveBooking() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("cancel_booking_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Icon(Icons.Default.Cancel, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hủy Chuyến đi (Hoàn ví 100%)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }

    // --- DIALOG FOR DRIVER RATING ON ARRIVAL ---
    if (viewModel.ratingDialogId != null) {
        var userRating by remember { mutableIntStateOf(5) }
        Dialog(onDismissRequest = { viewModel.submitRating(viewModel.ratingDialogId!!, userRating) }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFF22C55E).copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(36.dp))
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Đã Đến Điểm Hẹn!",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cảm ơn bạn đã lựa chọn dịch vụ của GoShip & Ride. Vui lòng để lại đánh giá cho tài xế ${viewModel.activeDriverName}.",
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Star Selector
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { star ->
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = if (star <= userRating) Color(0xFFF59E0B) else Color(0xFF475569),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { userRating = star }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.submitRating(viewModel.ratingDialogId!!, userRating) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("submit_rating_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                    ) {
                        Text("Hoàn thành & Gửi", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    // --- POPUP ALERT FOR INSUFFICIENT BALANCE ---
    if (viewModel.showInsufficientBalanceAlert) {
        AlertDialog(
            onDismissRequest = { viewModel.showInsufficientBalanceAlert = false },
            title = { Text("Số Dư Ví Không Đủ", color = Color.White) },
            text = { Text("Số dư trong ví điện tử GoShip hiện tại nhỏ hơn chi phí chuyến đi. Hãy nạp thêm tiền để tiếp tục trải nghiệm dịch vụ.", color = Color(0xFF94A3B8)) },
            containerColor = Color(0xFF1E293B),
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.showInsufficientBalanceAlert = false
                        viewModel.currentTab = "wallet" // Redirect to wallet deposit
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                ) {
                    Text("Nạp tiền ngay", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showInsufficientBalanceAlert = false }) {
                    Text("Hủy", color = Color(0xFF64748B))
                }
            }
        )
    }
}


// --- BOOKING HISTORY SCREEN ---
@Composable
fun HistoryScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val bookings by viewModel.bookingsState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Lịch Sử Đặt Đơn",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (bookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = null,
                        tint = Color(0xFF475569),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Bạn chưa có chuyến đi nào!", color = Color(0xFF64748B), fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(bookings, key = { it.id }) { booking ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("booking_history_item_${booking.id}"),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        border = BorderStroke(1.dp, Color(0xFF334155))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Top Row: Status and Type tag
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (booking.type == "RIDE") Color(0xFF0D9488).copy(alpha = 0.2f) else Color(0xFF0284C7).copy(alpha = 0.2f),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (booking.type == "RIDE") "Đặt xe" else "Giao hàng",
                                            color = if (booking.type == "RIDE") Color(0xFF0D9488) else Color(0xFF0284C7),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = formatDateTime(booking.timestamp),
                                        color = Color(0xFF64748B),
                                        fontSize = 11.sp
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .background(
                                            when (booking.status) {
                                                "COMPLETED" -> Color(0xFF22C55E).copy(alpha = 0.2f)
                                                "CANCELLED" -> Color(0xFFEF4444).copy(alpha = 0.2f)
                                                else -> Color(0xFFEAB308).copy(alpha = 0.2f)
                                            },
                                            RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = when (booking.status) {
                                            "COMPLETED" -> "Thành công"
                                            "CANCELLED" -> "Đã Hủy"
                                            else -> "Đang chạy"
                                        },
                                        color = when (booking.status) {
                                            "COMPLETED" -> Color(0xFF22C55E)
                                            "CANCELLED" -> Color(0xFFEF4444)
                                            else -> Color(0xFFEAB308)
                                        },
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFF334155))

                            // Route Display
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TripOrigin, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(booking.pickupLocation, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(booking.destinationLocation, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            // Delivery specific details
                            if (booking.type == "DELIVERY") {
                                Spacer(modifier = Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF0F172A), RoundedCornerShape(4.dp))
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "Người nhận: ${booking.receiverName} (${booking.receiverPhone}) • Hàng: ${booking.parcelType} (${booking.parcelWeight}kg)",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Divider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFF334155))

                            // Driver detail + Cost
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("Tài xế: ${booking.driverName}", color = Color(0xFFE2E8F0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("BKS: ${booking.driverVehicleNo}", color = Color(0xFF64748B), fontSize = 10.sp)
                                }
                                Text(
                                    text = formatVnd(booking.price),
                                    color = Color(0xFF22D3EE),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            // Bottom actions row: Delete and Rating
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Star Rating Display
                                Row {
                                    val currentRating = booking.rating
                                    if (currentRating != null && currentRating > 0) {
                                        (1..5).forEach { star ->
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = if (star <= currentRating) Color(0xFFF59E0B) else Color(0xFF475569),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else if (booking.status == "COMPLETED") {
                                        TextButton(
                                            onClick = { viewModel.ratingDialogId = booking.id },
                                            contentPadding = PaddingValues(0.dp),
                                            modifier = Modifier.height(24.dp)
                                        ) {
                                            Text("Đánh giá tài xế", color = Color(0xFF22D3EE), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }

                                // Delete History button
                                IconButton(
                                    onClick = { viewModel.deleteBookingHistory(booking.id) },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Xóa lịch sử",
                                        tint = Color(0xFFEF4444).copy(alpha = 0.6f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- SECURE WALLET & ONLINE PAYMENT SYSTEM SCREEN ---
@Composable
fun WalletScreen(
    viewModel: AppViewModel,
    modifier: Modifier = Modifier
) {
    val balance by viewModel.walletBalanceState.collectAsState()
    val transactions by viewModel.transactionsState.collectAsState()

    var showDepositDialog by remember { mutableStateOf(false) }
    var showAddCardDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Ví GoShip & Thanh Toán",
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Wallet Balance Container with neon gradients
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))
                        )
                    )
                    .border(1.dp, Color(0xFF0284C7), RoundedCornerShape(16.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Text("SỐ DƯ KHẢ DỤNG", color = Color(0xFF38BDF8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatVnd(balance),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.testTag("wallet_screen_balance")
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showDepositDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("wallet_deposit_button"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nạp Ví", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Button(
                            onClick = { showAddCardDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("wallet_add_card_button"),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Liên kết Thẻ", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // --- LINKED CARDS LISTING ---
        Text(
            text = "THẺ LIÊN KẾT ĐÃ LƯU",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            viewModel.savedCards.forEach { (no, holder) ->
                Card(
                    modifier = Modifier
                        .width(180.dp)
                        .height(100.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    border = BorderStroke(1.dp, Color(0xFF334155))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CreditCard, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(24.dp))
                            Text("CREDIT", color = Color(0xFF64748B), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(text = no, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(text = holder, color = Color(0xFF94A3B8), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        // --- TRANSACTION HISTORY LISTING ---
        Text(
            text = "LỊCH SỬ GIAO DỊCH",
            color = Color(0xFF94A3B8),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Không có ghi nhận giao dịch nào!", color = Color(0xFF64748B), fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(transactions, key = { it.id }) { tx ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                        border = BorderStroke(1.dp, Color(0xFF1E293B))
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            if (tx.type == "DEPOSIT") Color(0xFF22C55E).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (tx.type == "DEPOSIT") Icons.Default.Add else Icons.Default.Remove,
                                        contentDescription = null,
                                        tint = if (tx.type == "DEPOSIT") Color(0xFF22C55E) else Color(0xFFEF4444)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = tx.description,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = formatDateTime(tx.timestamp),
                                        color = Color(0xFF64748B),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${if (tx.type == "DEPOSIT") "+" else "-"}${formatVnd(tx.amount)}",
                                color = if (tx.type == "DEPOSIT") Color(0xFF22C55E) else Color(0xFFEF4444),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }

    // --- DEPOSIT WALLET DIALOG (With simulated SMS OTP checkout) ---
    if (showDepositDialog) {
        var depositAmount by remember { mutableStateOf("100000") }
        var isOtpScreen by remember { mutableStateOf(false) }
        var otpCode by remember { mutableStateOf("") }
        var isSuccessScreen by remember { mutableStateOf(false) }

        Dialog(onDismissRequest = { showDepositDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Phase 1: Input Amount
                if (!isOtpScreen && !isSuccessScreen) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Nạp Tiền Vào Ví GoShip", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = depositAmount,
                            onValueChange = { depositAmount = it },
                            label = { Text("Số tiền nạp (VND)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("deposit_amount_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF06B6D4)
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        // Preset buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("50000", "100000", "200000", "500000").forEach { preset ->
                                Card(
                                    onClick = { depositAmount = preset },
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (depositAmount == preset) Color(0xFF0284C7) else Color(0xFF0F172A)
                                    )
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 8.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                        Text(formatVnd(preset.toDoubleOrNull() ?: 0.0), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TextButton(onClick = { showDepositDialog = false }, modifier = Modifier.weight(1f)) {
                                Text("Hủy", color = Color(0xFF64748B))
                            }
                            Button(
                                onClick = { isOtpScreen = true },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .testTag("deposit_confirm_step1"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                            ) {
                                Text("Tiếp tục", color = Color.White)
                            }
                        }
                    }
                }
                // Phase 2: OTP Verification Mock
                else if (isOtpScreen && !isSuccessScreen) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color(0xFF06B6D4), modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Xác Thực Thanh Toán (OTP)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Mã OTP bảo mật được gửi đến SĐT của bạn. Nhập bất kỳ mã số để giả lập xác minh ngân hàng trực tuyến.", color = Color(0xFF94A3B8), fontSize = 12.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { otpCode = it },
                            label = { Text("Nhập Mã OTP (6 chữ số)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_input_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF06B6D4)
                            )
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                val amount = depositAmount.toDoubleOrNull() ?: 100000.0
                                viewModel.depositWallet(amount, "Thẻ VISA liên kết")
                                isOtpScreen = false
                                isSuccessScreen = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("otp_verify_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E))
                        ) {
                            Text("Xác minh & Thanh toán", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                // Phase 3: Deposit Completed Success
                else {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(Color(0xFF22C55E).copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF22C55E), modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Nạp Ví Thành Công!", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tài khoản GoShip của bạn đã được cộng thêm +${formatVnd(depositAmount.toDoubleOrNull() ?: 100000.0)} từ ngân hàng trực tuyến liên kết.",
                            color = Color(0xFF94A3B8),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                showDepositDialog = false
                                isSuccessScreen = false
                                otpCode = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("deposit_success_close"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Text("Đóng", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    // --- ADD CREDIT CARD DIALOG ---
    if (showAddCardDialog) {
        var cardNo by remember { mutableStateOf("") }
        var cardHolder by remember { mutableStateOf("") }
        var expiry by remember { mutableStateOf("") }
        var cvv by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddCardDialog = false }) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Liên Kết Thẻ Tín Dụng Mới", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Card Number
                    OutlinedTextField(
                        value = cardNo,
                        onValueChange = { cardNo = it },
                        label = { Text("Số thẻ (16 chữ số)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("card_no_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4)
                        )
                    )

                    // Card Holder
                    OutlinedTextField(
                        value = cardHolder,
                        onValueChange = { cardHolder = it },
                        label = { Text("Họ tên chủ thẻ (KHÔNG DẤU)") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("card_holder_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFF06B6D4)
                        )
                    )

                    // Expiry and CVV inline row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = expiry,
                            onValueChange = { expiry = it },
                            label = { Text("MM/YY") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_expiry_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF06B6D4)
                            )
                        )
                        OutlinedTextField(
                            value = cvv,
                            onValueChange = { cvv = it },
                            label = { Text("CVV") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("card_cvv_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = Color(0xFF06B6D4)
                            )
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(onClick = { showAddCardDialog = false }, modifier = Modifier.weight(1f)) {
                            Text("Hủy", color = Color(0xFF64748B))
                        }
                        Button(
                            onClick = {
                                if (cardNo.isNotEmpty() && cardHolder.isNotEmpty()) {
                                    viewModel.addCreditCard(cardNo, cardHolder)
                                    showAddCardDialog = false
                                }
                            },
                            enabled = cardNo.isNotEmpty() && cardHolder.isNotEmpty(),
                            modifier = Modifier
                                .weight(1.5f)
                                .testTag("card_save_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
                        ) {
                            Text("Lưu & Liên kết", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
