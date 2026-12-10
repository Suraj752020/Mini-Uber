package com.example.projectandroid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectandroid.model.RideOption
import com.example.projectandroid.ui.components.RideCard
import com.example.projectandroid.ui.theme.ProjectAndroidTheme
import com.example.projectandroid.ui.theme.UberYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideSelectionScreen(
    onBackClick: () -> Unit,
    onConfirmRide: (RideOption) -> Unit
) {
    val rideOptions = remember {
        listOf(
            RideOption("1", "UberGo", "3 mins away", "₹140", capacity = "4 seats", description = "Affordable, compact rides"),
            RideOption("2", "UberAuto", "2 mins away", "₹85", capacity = "3 seats", description = "No-hassle auto rides"),
            RideOption("3", "UberPremier", "4 mins away", "₹220", capacity = "4 seats", description = "Top-rated sedans & drivers"),
            RideOption("4", "UberXL", "6 mins away", "₹310", capacity = "6 seats", description = "Spacious SUVs for groups")
        )
    }

    var selectedRide by remember { mutableStateOf(rideOptions[0]) }
    var selectedPayment by remember { mutableStateOf("Uber Cash Wallet (₹650)") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose a Ride", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = UberYellow)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Black,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = Color.Black
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Route Card Summary
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF181818)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DESTINATION", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "IGI Airport Terminal 3, New Delhi",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text("Est. distance: ~12.4 km • 25 mins", style = MaterialTheme.typography.bodySmall, color = UberYellow)
                    }
                }
            }

            // Ride Options List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 12.dp)
            ) {
                items(rideOptions) { ride ->
                    RideCard(
                        rideOption = ride,
                        isSelected = selectedRide.id == ride.id,
                        onSelect = { selectedRide = ride }
                    )
                }
            }

            // Payment Selection Bar
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(selectedPayment, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Change", color = UberYellow, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Action Button
            Button(
                onClick = { onConfirmRide(selectedRide) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
            ) {
                Text("Select ${selectedRide.name} • ${selectedRide.price}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RideSelectionScreenPreview() {
    ProjectAndroidTheme {
        RideSelectionScreen(onBackClick = {}, onConfirmRide = {})
    }
}
