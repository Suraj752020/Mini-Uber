package com.example.projectandroid.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectandroid.model.RideOption
import com.example.projectandroid.ui.components.RideCard
import com.example.projectandroid.ui.theme.ProjectAndroidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideSelectionScreen(
    onBackClick: () -> Unit,
    onConfirmRide: (RideOption) -> Unit
) {
    val rideOptions = listOf(
        RideOption("1", "UberGo", "3 mins away", "₹120"),
        RideOption("2", "UberX", "5 mins away", "₹180"),
        RideOption("3", "UberXL", "7 mins away", "₹250"),
        RideOption("4", "UberBlack", "4 mins away", "₹450")
    )
    
    var selectedRide by remember { mutableStateOf(rideOptions[0]) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose a Ride") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Destination:", style = MaterialTheme.typography.labelSmall)
                    Text(
                        "India Gate, New Delhi",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(rideOptions) { ride ->
                    RideCard(
                        rideOption = ride,
                        isSelected = selectedRide.id == ride.id,
                        onSelect = { selectedRide = ride }
                    )
                }
            }

            Button(
                onClick = { onConfirmRide(selectedRide) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .height(56.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Confirm ${selectedRide.name}", style = MaterialTheme.typography.titleMedium)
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
