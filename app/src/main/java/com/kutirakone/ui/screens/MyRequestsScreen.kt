package com.kutirakone.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.kutirakone.data.model.SwapRequest
import com.kutirakone.ui.components.CoilImage
import com.kutirakone.ui.components.ExchangeBadge
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.ui.theme.EcoOffWhite
import com.kutirakone.viewmodel.RequestViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRequestsScreen(
    requestViewModel: RequestViewModel,
    onBack: () -> Unit
) {
    val requests by requestViewModel.mySentRequests.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Sent Requests", fontWeight = FontWeight.Bold, color = EcoDarkGreen) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null, tint = EcoDarkGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EcoOffWhite)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(EcoOffWhite)
        ) {
            if (requests.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("You haven't sent any requests yet.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(requests) { request ->
                        SentRequestCard(request)
                    }
                }
            }
        }
    }
}

@Composable
fun SentRequestCard(request: SwapRequest) {
    val statusColor = when (request.status) {
        "accepted" -> Color(0xFF2E7D32)
        "rejected" -> Color.Red
        "completed" -> EcoDarkGreen
        else -> Color(0xFFE65100)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CoilImage(
                    url = request.scrapImage,
                    modifier = Modifier
                        .size(70.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(request.scrapName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = EcoDarkGreen)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExchangeBadge(request.exchangeType)
                        Surface(
                            color = statusColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                request.status.uppercase(),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = statusColor
                            )
                        }
                    }
                }
            }
            
            if (request.exchangeType == "Swap" && request.offeredMaterial.isNotEmpty()) {
                Surface(
                    color = Color(0xFFF1F8E9),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(top = 12.dp).fillMaxWidth()
                ) {
                    Text(
                        "Offering: ${request.offeredMaterial}",
                        modifier = Modifier.padding(10.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text("Your message:", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Text(
                request.message,
                modifier = Modifier.padding(top = 4.dp),
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            if (request.status == "accepted") {
                Button(
                    onClick = { /* Demo: Open chat or map */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EcoDarkGreen),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Arrange Pickup", fontWeight = FontWeight.Bold)
                }
            } else if (request.status == "rejected") {
                OutlinedButton(
                    onClick = { /* Demo: Find similar */ },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EcoDarkGreen)
                ) {
                    Text("Find Similar Fabric", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
