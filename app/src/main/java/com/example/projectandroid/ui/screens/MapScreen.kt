package com.example.projectandroid.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.projectandroid.ui.theme.ProjectAndroidTheme
import com.example.projectandroid.ui.theme.UberYellow
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.util.*
import kotlin.math.roundToInt
import kotlin.random.Random

data class QuickLocation(
    val name: String,
    val address: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val geoPoint: GeoPoint
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onRentalClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    val fusedLocationClient: FusedLocationProviderClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // Default reference location (New Delhi)
    val defaultLocation = remember { GeoPoint(28.6139, 77.2090) }

    // Preset Quick Destinations in Delhi NCR
    val quickLocations = remember {
        listOf(
            QuickLocation("✈️ IGI Airport", "Terminal 3, New Delhi", Icons.Default.FlightTakeoff, GeoPoint(28.5562, 77.1000)),
            QuickLocation("🏠 Connaught Place", "Inner Circle, New Delhi", Icons.Default.Home, GeoPoint(28.6315, 77.2167)),
            QuickLocation("🏢 Cyber Hub", "DLF Cyber City, Gurugram", Icons.Default.Work, GeoPoint(28.4950, 77.0895)),
            QuickLocation("🚂 Railway Stn", "Paharganj, New Delhi", Icons.Default.Train, GeoPoint(28.6430, 77.2194)),
            QuickLocation("🛍️ Select Citywalk", "Saket, New Delhi", Icons.Default.ShoppingBag, GeoPoint(28.5285, 77.2193))
        )
    }

    var pickupLocation by remember { mutableStateOf<GeoPoint?>(defaultLocation) }
    var destinationLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var pickupAddress by remember { mutableStateOf("Connaught Place, New Delhi") }
    var destinationAddress by remember { mutableStateOf("Tap map or select quick spot") }
    var isSelectingDestination by remember { mutableStateOf(true) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var showInitialLoader by remember { mutableStateOf(true) }

    // Configure osmdroid before MapView creation
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        Configuration.getInstance().load(context, context.getSharedPreferences("osmdroid_pref", Context.MODE_PRIVATE))
    }

    val mapView = remember {
        MapView(context).apply {
            // Using CartoDB Dark Matter tiles for a highly professional, "real" dark map look
            // This avoids the ugly inverted colors (like yellow water) of the previous hack.
            val cartoDarkSource = org.osmdroid.tileprovider.tilesource.XYTileSource(
                "CartoDark",
                1, 20, 256, ".png",
                arrayOf(
                    "https://a.basemaps.cartocdn.com/dark_all/",
                    "https://b.basemaps.cartocdn.com/dark_all/",
                    "https://c.basemaps.cartocdn.com/dark_all/",
                    "https://d.basemaps.cartocdn.com/dark_all/"
                )
            )
            setTileSource(cartoDarkSource)
            setMultiTouchControls(true)
            zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(15.5) // slightly closer zoom for better street view
            controller.setCenter(defaultLocation)
            
            // Adding a slight color tint to map elements to make it blend perfectly with the UI
            val colorMatrix = android.graphics.ColorMatrix().apply {
                setSaturation(0.8f) // Deepen colors slightly
            }
            overlayManager.tilesOverlay.setColorFilter(android.graphics.ColorMatrixColorFilter(colorMatrix))
        }
    }

    val nearbyCars = remember(pickupLocation) {
        pickupLocation?.let { center ->
            List(6) {
                GeoPoint(
                    center.latitude + Random.nextDouble(-0.009, 0.009),
                    center.longitude + Random.nextDouble(-0.009, 0.009)
                )
            }
        } ?: emptyList()
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    fun updateLocationAddress(geoPoint: GeoPoint, isPickup: Boolean) {
        scope.launch {
            val address = getAddressFromGeoPoint(context, geoPoint)
            if (isPickup) {
                pickupAddress = address
            } else {
                destinationAddress = address
            }
        }
    }

    fun centerAndZoomBoth() {
        if (pickupLocation != null && destinationLocation != null) {
            val points = listOf(pickupLocation!!, destinationLocation!!)
            try {
                val box = BoundingBox.fromGeoPoints(points)
                mapView.zoomToBoundingBox(box, true, 180)
            } catch (e: Exception) {
                mapView.controller.animateTo(destinationLocation!!)
            }
        }
    }

    fun handleLocationUpdate(geoPoint: GeoPoint) {
        pickupLocation = geoPoint
        mapView.controller.setZoom(15.0)
        mapView.controller.animateTo(geoPoint)
        updateLocationAddress(geoPoint, true)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            fetchCurrentLocation(context, fusedLocationClient) { geoPoint ->
                handleLocationUpdate(geoPoint)
            }
        }
        showInitialLoader = false
    }

    LaunchedEffect(Unit) {
        delay(800)
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchCurrentLocation(context, fusedLocationClient) { geoPoint ->
                handleLocationUpdate(geoPoint)
            }
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
        // Guarantee initial loader turns off
        delay(400)
        showInitialLoader = false
    }

    LaunchedEffect(pickupLocation, destinationLocation) {
        if (pickupLocation != null && destinationLocation != null) {
            delay(300)
            centerAndZoomBoth()
        }
    }

    val calculatedDistance = remember(pickupLocation, destinationLocation) {
        if (pickupLocation != null && destinationLocation != null) {
            calculateDistance(pickupLocation!!, destinationLocation!!)
        } else null
    }

    val estimatedPrice = remember(calculatedDistance) {
        calculatedDistance?.let { dist ->
            val base = 50.0
            val perKm = 14.0
            (base + (dist * perKm)).roundToInt()
        }
    }

    val estimatedTimeMinutes = remember(calculatedDistance) {
        calculatedDistance?.let { dist ->
            (dist * 3 + 4).roundToInt()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Map View Interop
        AndroidView(
            factory = { mapView },
            modifier = Modifier.fillMaxSize(),
            update = { view ->
                view.overlays.clear()
                val eventsOverlay = MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                        if (isSelectingDestination) {
                            destinationLocation = p
                            updateLocationAddress(p, false)
                        } else {
                            pickupLocation = p
                            updateLocationAddress(p, true)
                        }
                        return true
                    }
                    override fun longPressHelper(p: GeoPoint): Boolean = false
                })
                view.overlays.add(eventsOverlay)

                // Pickup Marker
                pickupLocation?.let {
                    val marker = Marker(view).apply {
                        position = it
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        title = "Pickup: $pickupAddress"
                        snippet = "Your pickup point"
                        // Custom Marker Icon (Dot)
                        val drawable = ContextCompat.getDrawable(context, android.R.drawable.presence_online)
                        drawable?.setTint(android.graphics.Color.parseColor("#4CAF50"))
                        icon = drawable
                    }
                    view.overlays.add(marker)
                }

                // Destination Marker
                destinationLocation?.let {
                    val marker = Marker(view).apply {
                        position = it
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        title = "Destination: $destinationAddress"
                        snippet = "Drop off location"
                        // Custom Marker Icon
                        val drawable = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_myplaces)
                        drawable?.setTint(android.graphics.Color.parseColor("#FFD700"))
                        icon = drawable
                    }
                    view.overlays.add(marker)
                }

                // Nearby Cabs
                nearbyCars.forEach { carPos ->
                    val carMarker = Marker(view).apply {
                        position = carPos
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        alpha = 1.0f
                        title = "Available Cab"
                        // Using a much better system icon that actually looks like a vehicle
                        val drawable = ContextCompat.getDrawable(context, android.R.drawable.ic_dialog_map)
                        drawable?.setTint(android.graphics.Color.WHITE)
                        // Make cars slightly smaller to look realistic on the map scale
                        val scaledDrawable = android.graphics.drawable.ScaleDrawable(drawable, android.view.Gravity.CENTER, 0.5f, 0.5f).drawable
                        icon = scaledDrawable ?: drawable
                    }
                    view.overlays.add(carMarker)
                }

                // Route Line
                if (pickupLocation != null && destinationLocation != null) {
                    val line = Polyline().apply {
                        setPoints(listOf(pickupLocation, destinationLocation))
                        outlinePaint.color = android.graphics.Color.parseColor("#FFD700") // Uber Yellow Route
                        outlinePaint.strokeWidth = 14f
                        outlinePaint.strokeCap = android.graphics.Paint.Cap.ROUND
                        outlinePaint.strokeJoin = android.graphics.Paint.Join.ROUND
                    }
                    view.overlays.add(line)
                }
                view.invalidate()
            }
        )

        // Top Bar Header
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Profile Button
                IconButton(
                    onClick = onProfileClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Person, contentDescription = "Profile", tint = UberYellow)
                }

                // Rentals Button
                IconButton(
                    onClick = onRentalClick,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Key, contentDescription = "Self Drive Rentals", tint = Color.White)
                }

                // Selection Mode Chips
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    shadowElevation = 8.dp,
                    color = Color.Black.copy(alpha = 0.85f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        FilterChip(
                            selected = !isSelectingDestination,
                            onClick = { isSelectingDestination = false },
                            label = { Text("Pickup", fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UberYellow,
                                selectedLabelColor = Color.Black,
                                containerColor = Color.Transparent,
                                labelColor = Color.White
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        FilterChip(
                            selected = isSelectingDestination,
                            onClick = { isSelectingDestination = true },
                            label = { Text("Drop Off", fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = UberYellow,
                                selectedLabelColor = Color.Black,
                                containerColor = Color.Transparent,
                                labelColor = Color.White
                            )
                        )
                    }
                }

                // Search Dialog Launcher
                IconButton(
                    onClick = { showSearchDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Search, contentDescription = "Search Location", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick Destinations Carousel
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(quickLocations) { quick ->
                    Surface(
                        onClick = {
                            destinationLocation = quick.geoPoint
                            destinationAddress = quick.address
                            isSelectingDestination = true
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.85f),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (destinationAddress == quick.address) UberYellow else Color.White.copy(alpha = 0.2f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(quick.icon, contentDescription = null, tint = UberYellow, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = quick.name,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // Action Floating Buttons (Side Column)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp, bottom = 260.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Clear Route Button
            if (destinationLocation != null) {
                FloatingActionButton(
                    onClick = {
                        destinationLocation = null
                        destinationAddress = "Tap map or select quick spot"
                    },
                    containerColor = Color.Black.copy(alpha = 0.85f),
                    contentColor = Color.Red,
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear Route")
                }
            }

            // My Location FAB
            FloatingActionButton(
                onClick = {
                    fetchCurrentLocation(context, fusedLocationClient) { geoPoint ->
                        pickupLocation = geoPoint
                        mapView.controller.setZoom(15.0)
                        mapView.controller.animateTo(geoPoint)
                        updateLocationAddress(geoPoint, true)
                    }
                },
                containerColor = Color.Black,
                contentColor = UberYellow,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "My Location")
            }
        }

        // Bottom Booking & Route Card
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                // Location Details Block
                LocationInfoRow("PICKUP", pickupAddress, Color(0xFF4CAF50))
                
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = Color.DarkGray)
                Spacer(modifier = Modifier.height(10.dp))
                
                LocationInfoRow(
                    "DESTINATION",
                    destinationAddress,
                    if (destinationLocation == null) Color.Gray else Color(0xFFFF5252),
                    destinationLocation == null
                )

                // Route Estimate Summary (Distance, Time, Fare)
                AnimatedVisibility(visible = calculatedDistance != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Route, contentDescription = null, tint = UberYellow, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${String.format(Locale.US, "%.1f", calculatedDistance ?: 0f)} km",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "~${estimatedTimeMinutes ?: 0} mins",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Est. ₹${estimatedPrice ?: 0}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = UberYellow,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Confirm Action Button
                Button(
                    onClick = onSearchClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    enabled = destinationLocation != null,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UberYellow,
                        disabledContainerColor = Color(0xFF2A2A2A)
                    )
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (destinationLocation == null) "Select Drop Location" else "Choose Ride Options",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (destinationLocation == null) Color.Gray else Color.Black
                        )
                        if (destinationLocation != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.Black)
                        }
                    }
                }
            }
        }

        // Search Location Dialog
        if (showSearchDialog) {
            AlertDialog(
                onDismissRequest = { showSearchDialog = false },
                containerColor = Color(0xFF1E1E1E),
                title = {
                    Text("Search Destination", color = Color.White, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Type location e.g. Airport, Mall") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = UberYellow) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = Color.Gray)
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = UberYellow,
                                unfocusedBorderColor = Color.Gray
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Popular Locations:", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(8.dp))

                        val filteredList = quickLocations.filter {
                            searchQuery.isEmpty() || it.name.contains(searchQuery, ignoreCase = true) || it.address.contains(searchQuery, ignoreCase = true)
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            filteredList.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            destinationLocation = item.geoPoint
                                            destinationAddress = item.address
                                            isSelectingDestination = true
                                            showSearchDialog = false
                                        }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(item.icon, contentDescription = null, tint = UberYellow, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(item.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                        Text(item.address, color = Color.Gray, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showSearchDialog = false }) {
                        Text("Cancel", color = UberYellow)
                    }
                }
            )
        }

        // Initial Loading Overlay
        AnimatedVisibility(visible = showInitialLoader, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Black, Color(0xFF141414))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = UberYellow, strokeWidth = 3.dp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Setting up interactive map...",
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationInfoRow(
    label: String,
    address: String,
    dotColor: Color,
    isPlaceholder: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(10.dp), shape = CircleShape, color = dotColor) {}
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontSize = 10.sp)
            Text(
                text = address,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = if (isPlaceholder) Color.Gray else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private suspend fun getAddressFromGeoPoint(context: Context, geoPoint: GeoPoint): String = withContext(Dispatchers.IO) {
    try {
        val geocoder = Geocoder(context, Locale.getDefault())
        val addresses = geocoder.getFromLocation(geoPoint.latitude, geoPoint.longitude, 1)
        if (!addresses.isNullOrEmpty()) {
            val address = addresses[0]
            val line = address.getAddressLine(0)
            if (!line.isNullOrEmpty()) {
                val parts = line.split(",")
                if (parts.size >= 2) {
                    "${parts[0].trim()}, ${parts[1].trim()}"
                } else line
            } else {
                val locality = address.locality ?: address.subAdminArea ?: "New Delhi"
                val feature = address.featureName ?: "Selected Spot"
                "$feature, $locality"
            }
        } else "Selected Map Spot"
    } catch (e: Exception) {
        "Map Location (${String.format(Locale.US, "%.3f", geoPoint.latitude)}, ${String.format(Locale.US, "%.3f", geoPoint.longitude)})"
    }
}

private fun fetchCurrentLocation(
    context: Context,
    client: FusedLocationProviderClient,
    onLocationFound: (GeoPoint) -> Unit
) {
    val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
    val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    if (fine || coarse) {
        try {
            client.lastLocation.addOnSuccessListener { location ->
                if (location != null) {
                    onLocationFound(GeoPoint(location.latitude, location.longitude))
                } else {
                    // Fallback to default GeoPoint if lastLocation is null
                    onLocationFound(GeoPoint(28.6139, 77.2090))
                }
            }.addOnFailureListener {
                onLocationFound(GeoPoint(28.6139, 77.2090))
            }
        } catch (e: Exception) {
            onLocationFound(GeoPoint(28.6139, 77.2090))
        }
    } else {
        onLocationFound(GeoPoint(28.6139, 77.2090))
    }
}

private fun calculateDistance(start: GeoPoint, end: GeoPoint): Float {
    val results = FloatArray(1)
    android.location.Location.distanceBetween(start.latitude, start.longitude, end.latitude, end.longitude, results)
    return results[0] / 1000f
}

@Preview(showBackground = true)
@Composable
fun MapScreenPreview() {
    ProjectAndroidTheme {
        MapScreen(onSearchClick = {}, onProfileClick = {}, onRentalClick = {})
    }
}
