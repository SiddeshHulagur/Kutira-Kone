package com.kutirakone.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.kutirakone.data.model.Scrap
import com.kutirakone.data.model.SwapRequest
import com.kutirakone.ui.components.CoilImage
import com.kutirakone.ui.components.EmptyStateView
import com.kutirakone.ui.components.ExchangeBadge
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.ui.theme.EcoOffWhite
import com.kutirakone.viewmodel.MainViewModel
import com.kutirakone.viewmodel.RequestViewModel
import com.kutirakone.viewmodel.ScrapViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    mainViewModel: MainViewModel,
    scrapViewModel: ScrapViewModel,
    requestViewModel: RequestViewModel,
    onScrapClick: (String) -> Unit,
    onNavigateToUpload: () -> Unit,
    onNavigateToMyRequests: () -> Unit
) {
    val user by mainViewModel.currentUser.collectAsState()
    val myUploads by scrapViewModel.myUploads.collectAsState()
    val incomingRequests by requestViewModel.incomingRequests.collectAsState()
    
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.ExtraBold, color = EcoDarkGreen) },
                actions = {
                    TextButton(onClick = onNavigateToMyRequests) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(20.dp), tint = EcoDarkGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sent", color = EcoDarkGreen, fontWeight = FontWeight.Bold)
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
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Header
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (user?.imageUrl?.isNotEmpty() == true) {
                            CoilImage(
                                url = user?.imageUrl,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(60.dp), tint = EcoDarkGreen)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(user?.name ?: "Loading...", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = EcoDarkGreen)
                    Surface(
                        color = Color(0xFFE8F5E9),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(top = 8.dp)
                    ) {
                        Text(
                            "Zero Waste Contributor",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2E7D32)
                        )
                    }
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatItem(label = "Uploads", value = user?.uploadsCount?.toString() ?: "0", icon = Icons.Default.CloudUpload)
                        StatItem(label = "Reused", value = user?.reusedWeight ?: "0kg", icon = Icons.Default.Recycling)
                        StatItem(label = "Swaps", value = user?.swapsCount?.toString() ?: "0", icon = Icons.Default.SwapHoriz)
                        StatItem(label = "Karma", value = user?.karmaPoints?.toString() ?: "0", icon = Icons.Default.AutoAwesome)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Community Impact Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color(0xFFF1F8E9),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Eco, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sustainability Impact", fontWeight = FontWeight.ExtraBold, color = Color(0xFF2E7D32), fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("You've diverted ${user?.reusedWeight ?: "0kg"} of textile waste from landfills and completed ${user?.swapsCount ?: "0"} successful exchanges this month.", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                CoilImage(
                                    url = "https://images.unsplash.com/photo-1532187863486-abf9d3ef7f9e?w=400",
                                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp))
                                )
                            }
                            
                            LinearProgressIndicator(
                                progress = { 0.7f },
                                modifier = Modifier.fillMaxWidth().padding(top = 16.dp).clip(CircleShape),
                                color = Color(0xFF2E7D32),
                                trackColor = Color.White
                            )
                            Text("Karma Points earned through successful exchanges and contributions.", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }

            // Tabs
            PrimaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                contentColor = EcoDarkGreen,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(selectedTab),
                        color = EcoDarkGreen,
                        height = 3.dp
                    )
                },
                divider = {}
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }) {
                    Text("My Uploads", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.Bold)
                }
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }) {
                    BadgedBox(
                        modifier = Modifier.padding(16.dp),
                        badge = {
                            if (incomingRequests.isNotEmpty()) {
                                Badge(containerColor = Color.Red) { Text(incomingRequests.size.toString(), color = Color.White) }
                            }
                        }
                    ) {
                        Text("Requests", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Animated Tab Content
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { width -> width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> -width } + fadeOut()
                    } else {
                        slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                slideOutHorizontally { width -> width } + fadeOut()
                    }.using(SizeTransform(clip = false))
                },
                label = "tabTransition"
            ) { targetTab ->
                if (targetTab == 0) {
                    MyUploadsList(myUploads, scrapViewModel, onScrapClick)
                } else {
                    IncomingRequestsList(incomingRequests, requestViewModel)
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = EcoDarkGreen.copy(alpha = 0.7f))
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = EcoDarkGreen)
        Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun MyUploadsList(scraps: List<Scrap>, viewModel: ScrapViewModel, onScrapClick: (String) -> Unit) {
    if (scraps.isEmpty()) {
        EmptyStateView(
            icon = Icons.Default.Inventory,
            message = "No active uploads yet.\nUpload fabric scraps to help local creators!"
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            scraps.forEach { scrap ->
                ScrapCard(
                    scrap = scrap, 
                    onClick = { onScrapClick(scrap.id) },
                    onDeleteClick = { viewModel.deleteScrap(scrap.id) }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun IncomingRequestsList(requests: List<SwapRequest>, viewModel: RequestViewModel) {
    if (requests.isEmpty()) {
        EmptyStateView(
            icon = Icons.Default.MarkEmailRead,
            message = "No active requests yet.\nYour uploads will appear here when others are interested!"
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            requests.forEach { request ->
                IncomingRequestCard(request, viewModel)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun IncomingRequestCard(request: SwapRequest, viewModel: RequestViewModel) {
    val context = androidx.compose.ui.platform.LocalContext.current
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
                        .size(50.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Column(modifier = Modifier.padding(start = 12.dp)) {
                    Text(request.scrapName, fontWeight = FontWeight.Bold, color = EcoDarkGreen)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExchangeBadge(request.exchangeType)
                        Text("From: ${request.requesterName}", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
            
            if (request.exchangeType == "Swap" && request.offeredMaterial.isNotEmpty()) {
                Surface(
                    color = Color(0xFFFFF3E0),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(top = 12.dp).fillMaxWidth()
                ) {
                    Text(
                        "Offer: ${request.offeredMaterial}",
                        modifier = Modifier.padding(10.dp),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            Text("Message:", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Surface(
                color = EcoOffWhite,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text(
                    request.message,
                    modifier = Modifier.padding(12.dp),
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }

            if (request.status == "pending") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = { 
                            viewModel.updateStatus(request.id, "rejected")
                            android.widget.Toast.makeText(context, "Request rejected", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { 
                            viewModel.updateStatus(request.id, "accepted")
                            android.widget.Toast.makeText(context, "Request accepted!", android.widget.Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Accept", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                val statusColor = if (request.status == "accepted") Color(0xFF2E7D32) else Color.Red
                Surface(
                    color = statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(
                        "STATUS: ${request.status.uppercase()}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = statusColor
                    )
                }
            }
        }
    }
}
