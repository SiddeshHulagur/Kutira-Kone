package com.kutirakone.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import coil.compose.AsyncImage
import com.kutirakone.data.model.Scrap
import com.kutirakone.data.model.SwapRequest
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.ui.theme.EcoLightGreen
import com.kutirakone.ui.theme.EcoTextLight

@Composable
fun RequestCard(
    request: SwapRequest,
    onAccept: () -> Unit = {},
    onReject: () -> Unit = {},
    showActions: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = request.scrapImage,
                contentDescription = null,
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = request.scrapName, fontWeight = FontWeight.Bold)
                Text(text = "From: ${request.requesterName}", fontSize = 12.sp, color = EcoTextLight)
                Badge(
                    containerColor = when (request.status) {
                        "accepted" -> Color(0xFFC8E6C9)
                        "rejected" -> Color(0xFFFFCDD2)
                        "completed" -> Color(0xFFBBDEFB)
                        else -> Color(0xFFFFF9C4)
                    }
                ) {
                    Text(text = request.status.uppercase(), fontSize = 10.sp)
                }
            }
            if (showActions && request.status == "pending") {
                Row {
                    IconButton(onClick = onReject) {
                        Text("X", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = onAccept) {
                        Text("✓", color = EcoDarkGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipGroup(
    items: List<String>,
    selectedItem: String,
    onItemSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            FilterChip(
                selected = selectedItem == item,
                onClick = { onItemSelected(item) },
                label = { Text(item) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = EcoDarkGreen,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}
