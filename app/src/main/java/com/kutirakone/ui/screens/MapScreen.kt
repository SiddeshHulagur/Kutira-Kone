package com.kutirakone.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kutirakone.data.model.Scrap
import com.kutirakone.ui.components.CoilImage
import com.kutirakone.ui.components.ExchangeBadge
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.viewmodel.ScrapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    viewModel: ScrapViewModel,
    onScrapClick: (String) -> Unit
) {
    val scraps by viewModel.filteredScraps.collectAsState()
    var selectedScrap by remember { mutableStateOf<Scrap?>(null) }
    val density = LocalDensity.current

    // Center coordinates for Bangalore for the fake map
    val centerLat = 12.9716
    val centerLon = 77.5946

    Box(modifier = Modifier.fillMaxSize()) {
        // Fake Map Background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF1F8E9))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = with(density) { 60.dp.toPx() } // Finer grid
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(Color.White, start = androidx.compose.ui.geometry.Offset(x.toFloat(), 0f), end = androidx.compose.ui.geometry.Offset(x.toFloat(), size.height), strokeWidth = 1f)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(Color.White, start = androidx.compose.ui.geometry.Offset(0f, y.toFloat()), end = androidx.compose.ui.geometry.Offset(size.width, y.toFloat()), strokeWidth = 1f)
                }

                val radius = with(density) { 320.dp.toPx() } 
                drawCircle(
                    color = Color(0xFF2E7D32).copy(alpha = 0.08f),
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = Color(0xFF2E7D32).copy(alpha = 0.3f),
                    radius = radius,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f))
                )
                
                // Add a "Bangalore Eco-Center" marker on canvas
                drawCircle(
                    color = Color.Blue.copy(alpha = 0.8f),
                    radius = 16f,
                    center = center
                )
                drawCircle(
                    color = Color.Blue.copy(alpha = 0.2f),
                    radius = 32f,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                )
            }
        }

        // Animated Markers
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            scraps.forEach { scrap ->
                if (scrap.latitude != 0.0 && scrap.longitude != 0.0) {
                    val latDiff = scrap.latitude - centerLat
                    val lonDiff = scrap.longitude - centerLon
                    
                    // Adjust scaling to fit within the visible 320dp radius
                    // 0.045 lat diff is roughly 5km
                    val yOffset = -(latDiff * (320.0 / 0.045)).dp
                    val xOffset = (lonDiff * (320.0 / 0.045)).dp
                    
                    MapMarker(
                        modifier = Modifier.offset(x = xOffset, y = yOffset),
                        isSelected = selectedScrap?.id == scrap.id,
                        onClick = { selectedScrap = scrap }
                    )
                }
            }
        }

        // Top Search/Filter & Distance Info
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = EcoDarkGreen)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Bangalore Eco-Center", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = EcoDarkGreen)
                        Text("Strict 5 km radius enforcement active", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Bottom Preview Card with Smooth Entry
        AnimatedVisibility(
            visible = selectedScrap != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
        ) {
            if (selectedScrap != null) {
                MapScrapPreview(
                    scrap = selectedScrap!!,
                    onViewClick = { onScrapClick(selectedScrap!!.id) },
                    onDismiss = { selectedScrap = null }
                )
            }
        }
    }
}

@Composable
fun MapMarker(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "marker")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = modifier
            .size(40.dp)
            .scale(if (isSelected) 1.5f else scale)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = null,
            tint = if (isSelected) Color.Red else EcoDarkGreen,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun MapScrapPreview(scrap: Scrap, onViewClick: () -> Unit, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            CoilImage(
                url = scrap.imageUrl,
                modifier = Modifier
                    .width(130.dp)
                    .fillMaxHeight()
            )
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(scrap.title, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, maxLines = 1, color = EcoDarkGreen)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                        ExchangeBadge(scrap.scrapType)
                        if (scrap.scrapType == "Paid") {
                            Text("₹${scrap.price}", fontWeight = FontWeight.Bold, color = EcoDarkGreen, fontSize = 14.sp)
                        }
                    }
                }
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) {
                        Text("Dismiss", color = Color.Gray)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onViewClick,
                        colors = ButtonDefaults.buttonColors(containerColor = EcoDarkGreen),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)
                    ) {
                        Text("View", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
