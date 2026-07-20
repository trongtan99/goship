package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.MapLocation
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun InteractiveVectorMap(
    locations: List<MapLocation>,
    pickup: MapLocation?,
    destination: MapLocation?,
    simulationProgress: Float,
    isSimulating: Boolean,
    vehicleType: String,
    onLocationTapped: (MapLocation) -> Unit,
    modifier: Modifier = Modifier
) {
    // Pulsing animations for active pins and moving driver
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Base colors matching the Slate Teal Theme
    val mapBgColor = Color(0xFF0F172A) // Slate 900
    val waterColor = Color(0xFF1E3A8A).copy(alpha = 0.5f) // Deep transparent blue
    val roadColor = Color(0xFF334155) // Slate 700
    val parkColor = Color(0xFF065F46).copy(alpha = 0.4f) // Forest green
    val routeColor = Color(0xFF06B6D4) // Cyan 500

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(16.dp))
            .background(mapBgColor)
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(16.dp))
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val density = LocalDensity.current

        // Helper functions to translate scale coordinates (0..1000) into actual pixel locations
        fun mapX(x: Float): Float = (x / 1000f) * widthPx
        fun mapY(y: Float): Float = (y / 1000f) * heightPx

        // Background canvas for water bodies, parks, roads and calculated route
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(locations, widthPx, heightPx) {
                    detectTapGestures { offset ->
                        // Convert tap pixels back to 0..1000 scale to find closest landmark
                        val tapX = (offset.x / widthPx) * 1000f
                        val tapY = (offset.y / heightPx) * 1000f

                        var closest: MapLocation? = null
                        var minDist = Float.MAX_VALUE

                        for (loc in locations) {
                            val dist = sqrt((loc.x - tapX).pow(2) + (loc.y - tapY).pow(2))
                            if (dist < minDist) {
                                minDist = dist
                                closest = loc
                            }
                        }

                        // Check if the tap is within a generous hit radius (e.g., 90 coordinate units)
                        if (closest != null && minDist < 90f) {
                            onLocationTapped(closest)
                        }
                    }
                }
        ) {
            // 1. Draw Parks (Green reserves)
            drawRect(
                color = parkColor,
                topLeft = Offset(mapX(260f), mapY(320f)),
                size = androidx.compose.ui.geometry.Size(mapX(150f) - mapX(0f), mapY(100f) - mapY(0f))
            )
            drawCircle(
                color = parkColor,
                radius = mapX(80f),
                center = Offset(mapX(680f), mapY(600f))
            )

            // 2. Draw Lakes (Blue Water areas)
            // Hồ Tây
            drawCircle(
                color = waterColor,
                radius = mapX(110f),
                center = Offset(mapX(420f), mapY(260f))
            )
            // Hồ Hoàn Kiếm
            drawOval(
                color = waterColor,
                topLeft = Offset(mapX(480f), mapY(430f)),
                size = androidx.compose.ui.geometry.Size(mapX(80f), mapY(50f))
            )

            // 3. Draw Roads / Streets Network (Gray-blue grid)
            val roads = listOf(
                // Diagonal main road crossing North-South
                Pair(Offset(mapX(350f), mapY(100f)), Offset(mapX(500f), mapY(450f))),
                Pair(Offset(mapX(500f), mapY(450f)), Offset(mapX(660f), mapY(640f))),
                // Vertical West-side road
                Pair(Offset(mapX(280f), mapY(620f)), Offset(mapX(400f), mapY(480f))),
                Pair(Offset(mapX(400f), mapY(480f)), Offset(mapX(380f), mapY(360f))),
                Pair(Offset(mapX(380f), mapY(360f)), Offset(mapX(420f), mapY(260f))),
                // East ring avenue
                Pair(Offset(mapX(580f), mapY(490f)), Offset(mapX(560f), mapY(310f))),
                Pair(Offset(mapX(560f), mapY(310f)), Offset(mapX(500f), mapY(450f))),
                // Horizontal connects
                Pair(Offset(mapX(380f), mapY(360f)), Offset(mapX(500f), mapY(450f))),
                Pair(Offset(mapX(280f), mapY(620f)), Offset(mapX(660f), mapY(640f)))
            )

            for (road in roads) {
                drawLine(
                    color = roadColor,
                    start = road.first,
                    end = road.second,
                    strokeWidth = 6f
                )
            }

            // 4. Draw Computed Active Route Path (Glow dashed line between Pickup and Destination)
            if (pickup != null && destination != null) {
                val pStart = Offset(mapX(pickup.x), mapY(pickup.y))
                val pEnd = Offset(mapX(destination.x), mapY(destination.y))

                drawLine(
                    color = routeColor,
                    start = pStart,
                    end = pEnd,
                    strokeWidth = 10f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                )

                // Draw solid halo rings under pickup & destination on canvas
                drawCircle(
                    color = Color(0xFF22C55E).copy(alpha = 0.3f),
                    radius = mapX(30f),
                    center = pStart
                )
                drawCircle(
                    color = Color(0xFFEF4444).copy(alpha = 0.3f),
                    radius = mapX(30f),
                    center = pEnd
                )
            }

            // 5. Draw Live Animating Driver Marker
            if (isSimulating && pickup != null && destination != null) {
                val driverX = pickup.x + (destination.x - pickup.x) * simulationProgress
                val driverY = pickup.y + (destination.y - pickup.y) * simulationProgress
                val driverOffset = Offset(mapX(driverX), mapY(driverY))

                // Pulsing driver radar
                drawCircle(
                    color = Color(0xFF14B8A6).copy(alpha = pulseAlpha),
                    radius = mapX(pulseScale),
                    center = driverOffset
                )

                // Driver inner core
                drawCircle(
                    color = Color(0xFF14B8A6),
                    radius = mapX(16f),
                    center = driverOffset
                )
            }
        }

        // 6. Responsive Composables overlay (Pins & text labels at each landmark)
        locations.forEach { loc ->
            val isPickup = pickup?.name == loc.name
            val isDest = destination?.name == loc.name

            // Absolute position on screen matching coordinate offset
            val xOffset = mapX(loc.x)
            val yOffset = mapY(loc.y)

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (xOffset - with(density) { 24.dp.toPx() }).toInt(),
                            y = (yOffset - with(density) { 34.dp.toPx() }).toInt()
                        )
                    }
                    .size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isPickup) {
                    // Floating custom pickup pin
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = "Điểm đón",
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(28.dp)
                    )
                } else if (isDest) {
                    // Floating custom destination pin
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = "Điểm trả",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    // Standard location tiny dot
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(Color(0xFF94A3B8), CircleShape)
                            .border(1.dp, Color(0xFF0F172A), CircleShape)
                    )
                }
            }

            // Text Label below the marker
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (xOffset - with(density) { 60.dp.toPx() }).toInt(),
                            y = (yOffset + with(density) { 10.dp.toPx() }).toInt()
                        )
                    }
                    .width(120.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = loc.name,
                    color = if (isPickup) Color(0xFF22C55E) else if (isDest) Color(0xFFEF4444) else Color(0xFF94A3B8),
                    fontSize = 10.sp,
                    fontWeight = if (isPickup || isDest) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier
                        .background(Color(0xFF0F172A).copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }

        // Overlay Instructions Banner
        Card(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B).copy(alpha = 0.9f)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = null,
                    tint = Color(0xFF06B6D4),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (pickup == null) "Chạm địa danh để đặt Điểm Đón" 
                           else if (destination == null) "Chạm địa danh để đặt Điểm Đến"
                           else "Đã cấu hình xong lộ trình di chuyển!",
                    color = Color(0xFFE2E8F0),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Driver Avatar details overlapping Map on Simulation tracking
        if (isSimulating && pickup != null && destination != null) {
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(0xFF06B6D4), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (vehicleType == "BIKE") Icons.Default.TwoWheeler else Icons.Default.DirectionsCar,
                            contentDescription = "Tài xế",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tài xế đang giao nhận hàng...",
                            color = Color(0xFF06B6D4),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hành trình: ${((1f - simulationProgress) * 5 + 1).toInt()} phút",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF0F172A), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Tốc độ x50",
                            color = Color(0xFF22C55E),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
