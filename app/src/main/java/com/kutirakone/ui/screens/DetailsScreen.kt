package com.kutirakone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.kutirakone.ui.components.CoilImage
import com.kutirakone.ui.components.ExchangeBadge
import com.kutirakone.ui.components.PremiumBadge
import com.kutirakone.ui.components.ShimmerBrush
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.ui.theme.EcoOffWhite
import com.kutirakone.viewmodel.MainViewModel
import com.kutirakone.viewmodel.ScrapViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    scrapId: String,
    scrapViewModel: ScrapViewModel,
    mainViewModel: MainViewModel,
    onRequestClick: () -> Unit,
    onBack: () -> Unit
) {
    val scrap = scrapViewModel.getScrapById(scrapId)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scrap Details", fontWeight = FontWeight.ExtraBold, color = EcoDarkGreen) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = EcoDarkGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EcoOffWhite)
            )
        }
    ) { padding ->
        if (scrap == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Scrap not found", fontWeight = FontWeight.Bold, color = Color.Gray)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(EcoOffWhite)
                    .verticalScroll(rememberScrollState())
            ) {
                CoilImage(
                    url = scrap.imageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                )

                Column(
                    modifier = Modifier
                        .offset(y = (-30).dp)
                        .fillMaxWidth()
                        .background(
                            color = EcoOffWhite,
                            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
                        )
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            scrap.title,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EcoDarkGreen
                        )
                        if (scrap.scrapType == "Paid") {
                            Text(
                                "₹${scrap.price}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = EcoDarkGreen
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ExchangeBadge(scrap.scrapType)
                        PremiumBadge(scrap.material, Color(0xFFE8F5E9), Color(0xFF2E7D32))
                        PremiumBadge(scrap.size, Color(0xFFE3F2FD), Color(0xFF1976D2))
                    }

                    if (scrap.scrapType == "Swap" && scrap.wantedMaterial.isNotEmpty()) {
                        Surface(
                            color = Color(0xFFFFF3E0),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(bottom = 12.dp).fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Color(0xFFE65100))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Looking for: ${scrap.wantedMaterial}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE65100)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "${String.format(Locale.getDefault(), "%.1f", scrap.distance)} km away \u2022 Posted by ${scrap.ownerName}",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), color = Color.LightGray.copy(alpha = 0.5f))

                    Text(
                        "Description",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EcoDarkGreen
                    )
                    Text(
                        scrap.description,
                        modifier = Modifier.padding(top = 8.dp),
                        fontSize = 16.sp,
                        color = Color.DarkGray,
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "Exchange Information",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EcoDarkGreen
                    )
                    Surface(
                        modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            val (exchangeDesc, exchangeImg) = when (scrap.scrapType) {
                                "Free" -> "This contributor is giving away the material for free to reduce textile waste. Perfect for community reuse." to "https://images.unsplash.com/photo-1549465220-1a8b9238cd48?w=300"
                                "Swap" -> "This contributor prefers exchanging this material for another fabric type. Exchange scraps with nearby creators." to "https://images.unsplash.com/photo-1512413316925-fd4793431817?w=300"
                                "Paid" -> "This contributor is selling this scrap at an affordable community price. Affordable leftover materials from local boutiques." to "https://images.unsplash.com/photo-1580519542036-c47de6196ba5?w=300"
                                else -> "" to ""
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(exchangeDesc, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)
                            }
                            if (exchangeImg.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(12.dp))
                                CoilImage(
                                    url = exchangeImg,
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(10.dp))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        "Owner Information",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = EcoDarkGreen
                    )
                    Card(
                        modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(48.dp),
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xFFE8F5E9)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = EcoDarkGreen)
                                }
                            }
                            Column(modifier = Modifier.padding(start = 12.dp)) {
                                Text(scrap.ownerName, fontWeight = FontWeight.Bold, color = EcoDarkGreen)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFFFB300))
                                    Text(" 4.8 \u2022 Top Eco Contributor", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // DIY Ideas for this scrap
                    Surface(
                        color = Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("DIY Idea", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            }
                            Text(
                                "This ${scrap.material.lowercase()} scrap would be perfect for making ${if(scrap.material == "Silk") "fancy hair ties or small pouches" else "patchwork quilts or face masks"}.",
                                fontSize = 14.sp,
                                color = Color.DarkGray,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))

                    val buttonText = when (scrap.scrapType) {
                        "Paid" -> "Buy Scrap"
                        "Swap" -> "Propose Swap"
                        else -> "Request Free Scrap"
                    }
                    Button(
                        onClick = onRequestClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EcoDarkGreen),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text(buttonText, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}
