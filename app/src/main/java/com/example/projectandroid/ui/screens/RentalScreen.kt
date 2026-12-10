package com.example.projectandroid.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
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
fun RentalScreen(
    onBackClick: () -> Unit,
    onBookClick: (RentalVehicle) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Cars", "Bikes"

    val rentalVehicles = remember {
        listOf(
            RentalVehicle("1", "Honda Activa 6G", "Bike", "₹399/day", "Automatic", "2 Seats", 4.8f, "1.2 km away"),
            RentalVehicle("2", "Royal Enfield Classic", "Bike", "₹899/day", "Manual", "2 Seats", 4.9f, "2.5 km away"),
            RentalVehicle("3", "Maruti Swift", "Car", "₹1,499/day", "Manual", "5 Seats", 4.7f, "0.8 km away"),
            RentalVehicle("4", "Hyundai Creta", "Car", "₹2,499/day", "Automatic", "5 Seats", 4.9f, "3.1 km away"),
            RentalVehicle("5", "TVS Jupiter", "Bike", "₹349/day", "Automatic", "2 Seats", 4.5f, "1.5 km away"),
            RentalVehicle("6", "Mahindra Thar", "Car", "₹3,999/day", "Manual", "4 Seats", 4.8f, "4.0 km away")
        )
    }

    val filteredVehicles = remember(selectedFilter, rentalVehicles) {
        if (selectedFilter == "All") rentalVehicles
        else rentalVehicles.filter { it.type == selectedFilter.dropLast(1) } // drop 's' to match type
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Self-Drive Rentals", fontWeight = FontWeight.Bold) },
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
            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Cars", "Bikes").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UberYellow,
                            selectedLabelColor = Color.Black,
                            containerColor = Color(0xFF161616),
                            labelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == filter,
                            borderColor = Color.Transparent,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }

            // Vehicle List
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredVehicles) { vehicle ->
                    RentalVehicleCard(
                        vehicle = vehicle,
                        onBookClick = { onBookClick(vehicle) }
                    )
                }
            }
        }
    }
}

@Composable
fun RentalVehicleCard(vehicle: RentalVehicle, onBookClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (vehicle.type == "Car") Icons.Default.DirectionsCar else Icons.Default.TwoWheeler,
                        contentDescription = vehicle.type,
                        tint = UberYellow,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = vehicle.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = UberYellow, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "${vehicle.rating}", color = Color.Gray, fontSize = 12.sp)
                            Text(text = " • ${vehicle.distanceAway}", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
                Text(
                    text = vehicle.dailyRate,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = UberYellow
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = vehicle.transmission, color = Color.White, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = vehicle.seats, color = Color.White, fontSize = 13.sp)
                    }
                }
                
                Button(
                    onClick = onBookClick,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = UberYellow),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text("Book Now", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RentalScreenPreview() {
    ProjectAndroidTheme {
        RentalScreen(onBackClick = {}, onBookClick = {})
    }
}