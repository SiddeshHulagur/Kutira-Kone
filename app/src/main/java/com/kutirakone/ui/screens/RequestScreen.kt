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
import com.kutirakone.ui.components.CoilImage
import com.kutirakone.ui.components.ExchangeBadge
import com.kutirakone.ui.components.ShimmerBrush
import com.kutirakone.ui.theme.EcoDarkGreen
import com.kutirakone.ui.theme.EcoOffWhite
import com.kutirakone.viewmodel.RequestViewModel
import com.kutirakone.viewmodel.ScrapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestScreen(
    scrapId: String,
    scrapViewModel: ScrapViewModel,
    requestViewModel: RequestViewModel,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val scrap = scrapViewModel.getScrapById(scrapId)
    var message by remember { mutableStateOf("") }
    var offeredMaterial by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Send Request", fontWeight = FontWeight.ExtraBold, color = EcoDarkGreen) },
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
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        CoilImage(
                            url = scrap.imageUrl,
                            modifier = Modifier
                                .size(80.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Text(scrap.title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = EcoDarkGreen)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                                ExchangeBadge(scrap.scrapType)
                                if (scrap.scrapType == "Paid") {
                                    Text("₹${scrap.price}", fontWeight = FontWeight.Bold, color = EcoDarkGreen)
                                }
                            }
                            Text("${scrap.material} \u2022 ${scrap.size}", color = Color.Gray, fontSize = 12.sp)
                            Text("Owner: ${scrap.ownerName}", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Dynamic Info based on Type
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        when (scrap.scrapType) {
                            "Free" -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CardGiftcard, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("This item is available for free.", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                }
                            }
                            "Swap" -> {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Color(0xFFE65100), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Owner is looking for: ${scrap.wantedMaterial}", fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("What material would you like to offer?", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = EcoDarkGreen)
                                    OutlinedTextField(
                                        value = offeredMaterial,
                                        onValueChange = { offeredMaterial = it },
                                        placeholder = { Text("e.g. 2 meters of Blue Denim") },
                                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = EcoDarkGreen,
                                            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                                        )
                                    )
                                }
                            }
                            "Paid" -> {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.CurrencyRupee, contentDescription = null, tint = Color(0xFF1976D2), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Community Price: ₹${scrap.price}", fontWeight = FontWeight.Bold, color = Color(0xFF1976D2))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Payment will be handled directly with the owner upon approval.", fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                Text(
                    "Message to Owner",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = EcoDarkGreen
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    placeholder = { Text("Why are you interested in this fabric?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = EcoDarkGreen,
                        unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Gray),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (message.isNotEmpty()) {
                                if (scrap.scrapType == "Swap" && offeredMaterial.isEmpty()) {
                                    android.widget.Toast.makeText(context, "Please specify what you're offering", android.widget.Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                isSending = true
                                requestViewModel.sendRequest(scrap, message, offeredMaterial) { success ->
                                    isSending = false
                                    if (success) {
                                        android.widget.Toast.makeText(context, "Request sent!", android.widget.Toast.LENGTH_SHORT).show()
                                        onSuccess()
                                    } else {
                                        android.widget.Toast.makeText(context, "Failed to send request", android.widget.Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else {
                                android.widget.Toast.makeText(context, "Please enter a message", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EcoDarkGreen),
                        enabled = !isSending,
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            val buttonText = when(scrap.scrapType) {
                                "Paid" -> "Buy Scrap"
                                "Swap" -> "Propose Swap"
                                else -> "Send Request"
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(buttonText, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
