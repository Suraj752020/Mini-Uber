package com.example.projectandroid.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectandroid.model.RentalVehicle
import com.example.projectandroid.ui.theme.ProjectAndroidTheme
import com.example.projectandroid.ui.theme.UberYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentalConfirmationScreen(
    vehicleId: String,
    onBackClick: () -> Unit,
    onConfirmClick: () -> Unit
) {
    // Mock fetching vehicle by ID (In a real app, this would come from a ViewModel)
    val vehicle = remember {
        listOf(
            RentalVehicle("1", "Honda Activa 6G", "Bike", "₹399/day", "Automatic", "2 Seats", 4.8f, "1.2 km away"),
            RentalVehicle("2", "Royal Enfield Classic", "Bike", "₹899/day", "Manual", "2 Seats", 4.9f, "2.5 km away"),
            RentalVehicle("3", "Maruti Swift", "Car", "₹1,499/day", "Manual", "5 Seats", 4.7f, "0.8 km away"),
            RentalVehicle("4", "Hyundai Creta", "Car", "₹2,499/day", "Automatic", "5 Seats", 4.9f, "3.1 km away"),
            RentalVehicle("5", "TVS Jupiter", "Bike", "₹349/day", "Automatic", "2 Seats", 4.5f, "1.5 km away"),
            RentalVehicle("6", "Mahindra Thar", "Car", "₹3,999/day", "Manual", "4 Seats", 4.8f, "4.0 km away")
        ).find { it.id == vehicleId } ?: RentalVehicle("1", "Honda Activa 6G", "Bike", "₹399/day", "Automatic", "2 Seats", 4.8f, "1.2 km away")
    }

    var selectedDays by remember { mutableIntStateOf(1) }
    
    // Parse base rate (e.g., "₹399/day" -> 399)
    val baseRate = vehicle.dailyRate.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
    val totalAmount = baseRate * selectedDays
    val securityDeposit = if (vehicle.type == "Car") 3000 else 1000
    val grandTotal = totalAmount + securityDeposit

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Confirm Booking", fontWeight = FontWeight.Bold) },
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
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Vehicle Details Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = UberYellow.copy(alpha = 0.15f),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (vehicle.type == "Car") Icons.Default.DirectionsCar else Icons.Default.TwoWheeler,
                                    contentDescription = null,
                                    tint = UberYellow,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = vehicle.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${vehicle.transmission} • ${vehicle.seats} • ${vehicle.type}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.Gray
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Pickup Location", color = Color.Gray, fontSize = 12.sp)
                            Text("Mini Uber Hub (${vehicle.distanceAway})", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Duration Selector
            Text("Select Duration", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { if (selectedDays > 1) selectedDays-- },
                        modifier = Modifier.background(Color(0xFF222222), CircleShape).size(36.dp)
                    ) {
                        Text("-", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    Text(
                        text = "$selectedDays ${if (selectedDays == 1) "Day" else "Days"}",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                    
                    IconButton(
                        onClick = { if (selectedDays < 30) selectedDays++ },
                        modifier = Modifier.background(Color(0xFF222222), CircleShape).size(36.dp)
                    ) {
                        Text("+", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                Text(
                    text = "₹$totalAmount",
                    color = UberYellow,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Fare Breakdown
            Text("Payment Summary", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Rental Fare ($selectedDays Days)", color = Color.Gray)
                        Text("₹$totalAmount", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Refundable Security Deposit", color = Color.Gray)
                        Text("₹$securityDeposit", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Total Payable", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("₹$grandTotal", color = UberYellow, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Payment Method
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Uber Cash Wallet", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Change", color = UberYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Spacer(modifier = Modifier.weight(1f))

            // Requirements Notice
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Original Driving License and ID proof required at the time of vehicle pickup.",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }

            // Confirm Button
            Button(
                onClick = onConfirmClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
            ) {
                Text("Pay ₹$grandTotal & Book", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RentalConfirmationScreenPreview() {
    ProjectAndroidTheme {
        RentalConfirmationScreen(vehicleId = "1", onBackClick = {}, onConfirmClick = {})
    }
}
