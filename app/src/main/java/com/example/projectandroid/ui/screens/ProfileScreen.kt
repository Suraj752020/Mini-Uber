package com.example.projectandroid.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectandroid.model.RecentTrip
import com.example.projectandroid.model.SavedPlace
import com.example.projectandroid.model.UserProfile
import com.example.projectandroid.ui.theme.ProjectAndroidTheme
import com.example.projectandroid.ui.theme.UberYellow
import java.util.Locale

data class PaymentMethodItem(
    val name: String,
    val detail: String,
    val icon: ImageVector,
    val isPrimary: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(onBackClick: () -> Unit) {
    // Editable User Profile State
    var profile by remember {
        mutableStateOf(
            UserProfile(
                name = "Suraj Sharma",
                email = "suraj.sharma@example.com",
                phone = "+91 98765 43210",
                rating = 4.92f,
                totalRides = 48,
                walletBalance = 650.00,
                rewardsPoints = 1280,
                memberTier = "Gold Member"
            )
        )
    }

    // Interactive States & Dialogs
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var showAddPlaceDialog by remember { mutableStateOf(false) }
    var showAddPaymentDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showEmergencyContactDialog by remember { mutableStateOf(false) }
    var selectedTripForDetail by remember { mutableStateOf<RecentTrip?>(null) }
    var emergencyContact by remember { mutableStateOf("+91 98765 00000") }

    // Toggle Preferences States
    var rideNotifications by remember { mutableStateOf(true) }
    var shareTripSafety by remember { mutableStateOf(true) }
    var pinVerification by remember { mutableStateOf(false) }

    // Saved Places List State
    val savedPlaces = remember {
        mutableStateListOf(
            SavedPlace("1", "Home", "Connaught Place, New Delhi", "home", 28.6315, 77.2167),
            SavedPlace("2", "Work", "Cyber City, Sector 24, Gurugram", "work", 28.4950, 77.0895),
            SavedPlace("3", "Favorite Mall", "Select Citywalk, Saket, New Delhi", "favorite", 28.5285, 77.2193)
        )
    }

    // Dynamic Payment Methods List
    val paymentMethods = remember {
        mutableStateListOf(
            PaymentMethodItem("Uber Cash Wallet", "Balance: ₹${String.format(Locale.US, "%.0f", profile.walletBalance)}", Icons.Default.AccountBalanceWallet, isPrimary = true),
            PaymentMethodItem("Google Pay / UPI", "suraj.sharma@upi", Icons.Default.QrCode),
            PaymentMethodItem("HDFC Credit Card", "•••• 4242", Icons.Default.CreditCard)
        )
    }

    // Recent Trips History
    val recentTrips = remember {
        listOf(
            RecentTrip("T-101", "IGI Airport Terminal 3", "2 Dec 2026", "₹420", "Completed", "Rajesh Kumar", "UberGo"),
            RecentTrip("T-102", "DLF Cyber Hub", "28 Nov 2026", "₹280", "Completed", "Amit Singh", "UberXL"),
            RecentTrip("T-103", "Connaught Place Inner Circle", "20 Nov 2026", "₹150", "Completed", "Vikas Verma", "UberGo")
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account & Profile", fontWeight = FontWeight.Bold) },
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
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header User Profile Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.12f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(UberYellow, Color(0xFFFF8C00))
                                    )
                                )
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(54.dp),
                                tint = UberYellow
                            )
                        }

                        // Edit Badge Button
                        IconButton(
                            onClick = { showEditProfileDialog = true },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(UberYellow)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Profile", tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = profile.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )

                    Text(
                        text = profile.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Text(
                        text = profile.phone,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Tier & Rating Chips Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssistChip(
                            onClick = { },
                            label = { Text(profile.memberTier, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            leadingIcon = { Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp)) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = UberYellow)
                        )

                        AssistChip(
                            onClick = { },
                            label = { Text("⭐ ${profile.rating}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF2C2C2C))
                        )

                        AssistChip(
                            onClick = { },
                            label = { Text("✓ Verified", color = Color(0xFF4CAF50), fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF1B381E))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Stats & Wallet Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Wallet Stat Card
                StatCard(
                    title = "Wallet",
                    value = "₹${String.format(Locale.US, "%.0f", profile.walletBalance)}",
                    icon = Icons.Default.AccountBalanceWallet,
                    iconColor = UberYellow,
                    modifier = Modifier.weight(1f),
                    onClick = { showAddMoneyDialog = true }
                )

                // Rides Stat Card
                StatCard(
                    title = "Trips",
                    value = "${profile.totalRides}",
                    icon = Icons.Default.DirectionsCar,
                    iconColor = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )

                // Rewards Stat Card
                StatCard(
                    title = "Points",
                    value = "${profile.rewardsPoints}",
                    icon = Icons.Default.Star,
                    iconColor = Color(0xFFFF9800),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Saved Places Section
            SectionHeader("Saved Places", actionText = "+ Add Place", onActionClick = { showAddPlaceDialog = true })
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616))
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    savedPlaces.forEachIndexed { index, place ->
                        val icon = when (place.iconType) {
                            "home" -> Icons.Default.Home
                            "work" -> Icons.Default.Work
                            else -> Icons.Default.Favorite
                        }
                        SavedPlaceRow(
                            title = place.title,
                            address = place.address,
                            icon = icon
                        )
                        if (index < savedPlaces.size - 1) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Recent Trips Activity Section
            SectionHeader("Recent Rides", actionText = "Tap for receipt")
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    recentTrips.forEachIndexed { index, trip ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedTripForDetail = trip }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF262626),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(trip.destination, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${trip.date} • ${trip.rideType} • Driver: ${trip.driverName}", color = Color.Gray, fontSize = 12.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(trip.fare, color = UberYellow, fontWeight = FontWeight.ExtraBold)
                                Text(trip.status, color = Color(0xFF4CAF50), fontSize = 11.sp)
                            }
                        }
                        if (index < recentTrips.size - 1) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 6.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Payment Methods Section
            SectionHeader("Payment Methods", actionText = "+ Add Method", onActionClick = { showAddPaymentDialog = true })
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616))
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    paymentMethods.forEachIndexed { index, item ->
                        PaymentRow(item.name, item.detail, item.icon, isPrimary = item.isPrimary)
                        if (index < paymentMethods.size - 1) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Preferences & Safety Toggles
            SectionHeader("Preferences & Safety")
            Spacer(modifier = Modifier.height(10.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF161616))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    ToggleSettingRow(
                        title = "Ride Notifications",
                        subtitle = "Receive live SMS & push alerts for driver updates",
                        icon = Icons.Default.Notifications,
                        checked = rideNotifications,
                        onCheckedChange = { rideNotifications = it }
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 10.dp))
                    ToggleSettingRow(
                        title = "Share Live Trip",
                        subtitle = "Auto-share location with ($emergencyContact)",
                        icon = Icons.Default.Security,
                        checked = shareTripSafety,
                        onCheckedChange = {
                            shareTripSafety = it
                            if (it) showEmergencyContactDialog = true
                        }
                    )
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 10.dp))
                    ToggleSettingRow(
                        title = "PIN Verification",
                        subtitle = "Require a 4-digit PIN before ride starts",
                        icon = Icons.Default.Lock,
                        checked = pinVerification,
                        onCheckedChange = { pinVerification = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Logout Button
            Button(
                onClick = { showLogoutDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF330B0B))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = Color(0xFFFF5252))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Logout Account", color = Color(0xFFFF5252), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Trip Detail / Receipt Dialog
        selectedTripForDetail?.let { trip ->
            AlertDialog(
                onDismissRequest = { selectedTripForDetail = null },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Trip Receipt (${trip.id})", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Destination:", color = Color.Gray, fontSize = 12.sp)
                        Text(trip.destination, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Date & Time:", color = Color.Gray, fontSize = 13.sp)
                            Text(trip.date, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ride Option:", color = Color.Gray, fontSize = 13.sp)
                            Text(trip.rideType, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Driver Name:", color = Color.Gray, fontSize = 13.sp)
                            Text(trip.driverName, color = UberYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Fare Paid:", color = Color.Gray, fontSize = 13.sp)
                            Text(trip.fare, color = UberYellow, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Status:", color = Color.Gray, fontSize = 13.sp)
                            Text(trip.status, color = Color(0xFF4CAF50), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { selectedTripForDetail = null },
                        colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
                    ) {
                        Text("Close Receipt", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        // Add Payment Method Dialog
        if (showAddPaymentDialog) {
            var newMethodName by remember { mutableStateOf("") }
            var newMethodDetail by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAddPaymentDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Add Payment Method", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = newMethodName,
                            onValueChange = { newMethodName = it },
                            label = { Text("Method Name (e.g. Paytm / Card / UPI)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                        OutlinedTextField(
                            value = newMethodDetail,
                            onValueChange = { newMethodDetail = it },
                            label = { Text("VPA / Card Info (e.g. user@paytm)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newMethodName.isNotBlank() && newMethodDetail.isNotBlank()) {
                                paymentMethods.add(
                                    PaymentMethodItem(newMethodName, newMethodDetail, Icons.Default.Payment)
                                )
                            }
                            showAddPaymentDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
                    ) {
                        Text("Save Method", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddPaymentDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        // Emergency Contact Dialog
        if (showEmergencyContactDialog) {
            var contactInput by remember { mutableStateOf(emergencyContact) }

            AlertDialog(
                onDismissRequest = { showEmergencyContactDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Emergency Safety Contact", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Your live GPS tracking will be shared with this contact during every trip.", color = Color.Gray, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = contactInput,
                            onValueChange = { contactInput = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (contactInput.isNotBlank()) emergencyContact = contactInput
                            showEmergencyContactDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
                    ) {
                        Text("Save Contact", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEmergencyContactDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        // Edit Profile Dialog
        if (showEditProfileDialog) {
            var tempName by remember { mutableStateOf(profile.name) }
            var tempEmail by remember { mutableStateOf(profile.email) }
            var tempPhone by remember { mutableStateOf(profile.phone) }

            AlertDialog(
                onDismissRequest = { showEditProfileDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Edit Profile Details", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = tempName,
                            onValueChange = { tempName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                        OutlinedTextField(
                            value = tempEmail,
                            onValueChange = { tempEmail = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                        OutlinedTextField(
                            value = tempPhone,
                            onValueChange = { tempPhone = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            profile = profile.copy(name = tempName, email = tempEmail, phone = tempPhone)
                            showEditProfileDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
                    ) {
                        Text("Save Changes", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditProfileDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        // Add Money Dialog
        if (showAddMoneyDialog) {
            var addAmountText by remember { mutableStateOf("500") }

            AlertDialog(
                onDismissRequest = { showAddMoneyDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Add Money to Wallet", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Current Balance: ₹${String.format(Locale.US, "%.2f", profile.walletBalance)}", color = Color.Gray)
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = addAmountText,
                            onValueChange = { addAmountText = it },
                            label = { Text("Enter Amount (₹)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("100", "200", "500", "1000").forEach { preset ->
                                FilterChip(
                                    selected = addAmountText == preset,
                                    onClick = { addAmountText = preset },
                                    label = { Text("₹$preset") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = UberYellow,
                                        selectedLabelColor = Color.Black,
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val added = addAmountText.toDoubleOrNull() ?: 0.0
                            profile = profile.copy(walletBalance = profile.walletBalance + added)
                            showAddMoneyDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
                    ) {
                        Text("Add Funds", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddMoneyDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        // Add Place Dialog
        if (showAddPlaceDialog) {
            var newTitle by remember { mutableStateOf("") }
            var newAddress by remember { mutableStateOf("") }

            AlertDialog(
                onDismissRequest = { showAddPlaceDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Add New Saved Place", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Title (e.g. Gym, Friend's House)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                        OutlinedTextField(
                            value = newAddress,
                            onValueChange = { newAddress = it },
                            label = { Text("Address / Location") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newTitle.isNotBlank() && newAddress.isNotBlank()) {
                                savedPlaces.add(
                                    SavedPlace(
                                        id = System.currentTimeMillis().toString(),
                                        title = newTitle,
                                        address = newAddress,
                                        iconType = "favorite",
                                        lat = 28.6139,
                                        lng = 77.2090
                                    )
                                )
                            }
                            showAddPlaceDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = UberYellow)
                    ) {
                        Text("Save Place", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddPlaceDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }

        // Logout Confirmation Dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = { Text("Logout?", color = Color.White, fontWeight = FontWeight.Bold) },
                text = { Text("Are you sure you want to log out of your account?", color = Color.Gray) },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            onBackClick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Logout", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Cancel", color = Color.Gray)
                    }
                }
            )
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF161616)),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Text(title, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SectionHeader(title: String, actionText: String? = null, onActionClick: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick, contentPadding = PaddingValues(0.dp)) {
                Text(actionText, color = UberYellow, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SavedPlaceRow(title: String, address: String, icon: ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF262626),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(address, color = Color.Gray, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(14.dp))
    }
}

@Composable
private fun PaymentRow(title: String, subtitle: String, icon: ImageVector, isPrimary: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF262626),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        if (isPrimary) {
            SuggestionChip(
                onClick = { },
                label = { Text("Primary", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold) },
                colors = SuggestionChipDefaults.suggestionChipColors(containerColor = UberYellow)
            )
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF262626),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = UberYellow,
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color(0xFF333333)
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProjectAndroidTheme {
        ProfileScreen(onBackClick = {})
    }
}
