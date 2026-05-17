package com.kutirakone.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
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
import com.kutirakone.data.model.Scrap
import com.kutirakone.ui.components.CoilImage
import com.kutirakone.ui.components.EmptyStateView
import com.kutirakone.ui.components.ExchangeBadge
import com.kutirakone.ui.components.PremiumBadge
import com.kutirakone.ui.components.ShimmerBrush
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.ui.theme.EcoOffWhite
import com.kutirakone.viewmodel.ScrapViewModel
import java.util.Locale

data class DIYIdea(val title: String, val description: String, val materials: String, val imageUrl: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ScrapViewModel,
    onScrapClick: (String) -> Unit,
    onRequestClick: (String) -> Unit
) {
    val scraps by viewModel.filteredScraps.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedMaterial by viewModel.selectedMaterial.collectAsState()
    
    var selectedDIYIdea by remember { mutableStateOf<DIYIdea?>(null) }
    
    val materials = listOf("All", "Cotton", "Silk", "Wool", "Linen", "Denim")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            "Kutira-Kone",
                            color = EcoDarkGreen,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = EcoDarkGreen)
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = EcoDarkGreen)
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
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search for specific fabrics...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent
                    )
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    "Nearby Scraps",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = EcoDarkGreen
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Showing items within 5 km", fontSize = 12.sp, color = Color.Gray)
                }
            }

            LazyRow(
                modifier = Modifier.padding(vertical = 16.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(materials) { material ->
                    FilterChip(
                        selected = selectedMaterial == material,
                        onClick = { viewModel.onMaterialSelected(material) },
                        label = { Text(material) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EcoDarkGreen,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Color.Gray
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedMaterial == material,
                            borderColor = Color.Transparent,
                            selectedBorderColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = FilterChipDefaults.filterChipElevation(elevation = 2.dp)
                    )
                }
            }

            // DIY Ideas Section
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(
                    "DIY Ideas for Scraps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EcoDarkGreen
                )
                LazyRow(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val diyIdeas = listOf(
                        DIYIdea("Patchwork Quilt", "Small cotton scraps can be stitched together to create colorful quilts.", "Cotton, Linen", "https://images.unsplash.com/photo-1579349607512-42173166b579?w=800"),
                        DIYIdea("Face Masks", "Cotton scraps can be reused to create reusable cloth masks.", "Cotton", "https://images.unsplash.com/photo-1586942593568-29361efcd571?w=800"),
                        DIYIdea("Utility Pouches", "Leftover denim and linen scraps can be converted into utility pouches.", "Denim, Linen, Silk", "https://images.unsplash.com/photo-1606760227091-3dd870d97f1d?w=800"),
                        DIYIdea("Doll Clothes", "Small silk and wool remnants are perfect for doll outfits.", "Silk, Wool", "https://images.unsplash.com/photo-1558270104-61c028a31e84?w=800"),
                        DIYIdea("Hair Ties", "Silk strips make excellent gentle-on-hair scrunchies.", "Silk", "https://images.unsplash.com/photo-1601612628452-9e99ced43524?w=800"),
                        DIYIdea("Pencil Cases", "Sturdy denim or linen pieces can be reused for school supplies.", "Denim, Linen", "https://images.unsplash.com/photo-1546410531-bb4caa6b424d?w=800"),
                        DIYIdea("Cushion Covers", "Large silk or cotton scraps are great for decorative covers.", "Silk, Cotton", "https://images.unsplash.com/photo-1584132967334-10e028bd69f7?w=800")
                    )
                    items(diyIdeas) { idea ->
                        SuggestionChip(
                            onClick = { selectedDIYIdea = idea },
                            label = { Text(idea.title, fontSize = 12.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color.White, labelColor = EcoDarkGreen)
                        )
                    }
                }
            }

            if (selectedDIYIdea != null) {
                AlertDialog(
                    onDismissRequest = { selectedDIYIdea = null },
                    title = { Text(selectedDIYIdea!!.title, fontWeight = FontWeight.Bold, color = EcoDarkGreen) },
                    text = {
                        Column {
                            SubcomposeAsyncImage(
                                model = selectedDIYIdea!!.imageUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop,
                                loading = { Box(modifier = Modifier.fillMaxSize().background(ShimmerBrush())) }
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(selectedDIYIdea!!.description, color = Color.DarkGray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Suggested Materials: ${selectedDIYIdea!!.materials}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = EcoDarkGreen)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { selectedDIYIdea = null }) {
                            Text("Got it!", color = EcoDarkGreen, fontWeight = FontWeight.Bold)
                        }
                    },
                    containerColor = Color.White,
                    shape = RoundedCornerShape(24.dp)
                )
            }

            if (scraps.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Default.SearchOff,
                    message = "No scraps found within 5km.\nTry a different search or filter!",
                    modifier = Modifier.height(300.dp)
                )
            } else {
                scraps.forEach { scrap ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        ScrapCard(
                            scrap = scrap, 
                            onClick = { onScrapClick(scrap.id) },
                            onRequestClick = { onRequestClick(scrap.id) }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun ScrapCard(
    scrap: Scrap, 
    onClick: () -> Unit,
    onRequestClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box {
                CoilImage(
                    url = scrap.imageUrl,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                Surface(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.TopEnd),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.9f),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = EcoDarkGreen)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f km away", scrap.distance),
                            fontSize = 11.sp, // Slightly increased for visibility
                            fontWeight = FontWeight.ExtraBold,
                            color = EcoDarkGreen
                        )
                    }
                }

                if (onDeleteClick != null) {
                    IconButton(
                        onClick = onDeleteClick,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(Color.White.copy(alpha = 0.8f), CircleShape)
                            .size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = Color.Red,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        scrap.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EcoDarkGreen
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (scrap.scrapType == "Paid" && scrap.price.isNotEmpty()) {
                            Text(
                                "₹${scrap.price}",
                                fontWeight = FontWeight.ExtraBold,
                                color = EcoDarkGreen,
                                fontSize = 16.sp
                            )
                        }
                        ExchangeBadge(type = scrap.scrapType)
                    }
                }
                
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PremiumBadge(
                        text = scrap.material,
                        containerColor = Color(0xFFF1F8E9),
                        contentColor = Color(0xFF2E7D32)
                    )
                    PremiumBadge(
                        text = scrap.size,
                        containerColor = Color(0xFFE8EAF6),
                        contentColor = Color(0xFF3F51B5)
                    )
                }
                
                Text(
                    scrap.description,
                    modifier = Modifier.padding(top = 8.dp),
                    fontSize = 13.sp,
                    color = Color.Gray,
                    maxLines = 2,
                    lineHeight = 18.sp
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EcoDarkGreen),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EcoDarkGreen)
                    ) {
                        Text("Details", fontWeight = FontWeight.Bold)
                    }
                    
                    if (onRequestClick != null) {
                        val buttonText = when (scrap.scrapType) {
                            "Paid" -> "Buy Scrap"
                            "Swap" -> "Propose Swap"
                            else -> "Request Free Scrap"
                        }
                        Button(
                            onClick = onRequestClick,
                            modifier = Modifier.weight(1.2f),
                            colors = ButtonDefaults.buttonColors(containerColor = EcoDarkGreen),
                            shape = RoundedCornerShape(14.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
