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
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.projectandroid.ui.theme.ProjectAndroidTheme
import com.example.projectandroid.ui.theme.UberBlack
import com.example.projectandroid.ui.theme.UberYellow
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.util.*
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val fusedLocationClient: FusedLocationProviderClient = remember { 
        LocationServices.getFusedLocationProviderClient(context) 
    }
    
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
    }

    val defaultLocation = GeoPoint(28.6139, 77.2090)
    
    var pickupLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var destinationLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var pickupAddress by remember { mutableStateOf("Fetching current location...") }
    var destinationAddress by remember { mutableStateOf("Tap on map to set drop point") }
    var isSelectingDestination by remember { mutableStateOf(true) }
    
    val nearbyCars = remember(pickupLocation) {
        pickupLocation?.let { center ->
            List(5) {
                GeoPoint(
                    center.latitude + Random.nextDouble(-0.008, 0.008),
                    center.longitude + Random.nextDouble(-0.008, 0.008)
                )
            }
        } ?: emptyList()
    }

    var showInitialLoader by remember { mutableStateOf(true) }
    val mapView = remember { MapView(context) }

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
            if (isPickup) pickupAddress = address else destinationAddress = address
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            fetchCurrentLocation(context, fusedLocationClient) { geoPoint ->
                pickupLocation = geoPoint
                mapView.controller.setZoom(15.0)
                mapView.controller.animateTo(geoPoint)
                updateLocationAddress(geoPoint, true)
            }
        }
    }

    LaunchedEffect(Unit) {
        delay(1000)
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) 
            == PackageManager.PERMISSION_GRANTED) {
            fetchCurrentLocation(context, fusedLocationClient) { geoPoint ->
                pickupLocation = geoPoint
                mapView.controller.setZoom(15.0)
                mapView.controller.animateTo(geoPoint)
                updateLocationAddress(geoPoint, true)
                showInitialLoader = false
            }
        } else {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION))
            showInitialLoader = false
        }
    }

    LaunchedEffect(pickupLocation, destinationLocation) {
        if (pickupLocation != null && destinationLocation != null) {
            scope.launch {
                delay(500)
                val points = listOf(pickupLocation!!, destinationLocation!!)
                mapView.zoomToBoundingBox(org.osmdroid.util.BoundingBox.fromGeoPoints(points), true, 200)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = {
                mapView.apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    zoomController.setVisibility(org.osmdroid.views.CustomZoomButtonsController.Visibility.NEVER)
                    controller.setZoom(12.0)
                    controller.setCenter(defaultLocation)
                }
            },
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

                pickupLocation?.let {
                    val marker = Marker(view)
                    marker.position = it
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.title = "Pickup Point"
                    view.overlays.add(marker)
                }

                destinationLocation?.let {
                    val marker = Marker(view)
                    marker.position = it
                    marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    marker.title = "Destination"
                    view.overlays.add(marker)
                }

                nearbyCars.forEach { carPos ->
                    val carMarker = Marker(view)
                    carMarker.position = carPos
                    carMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                    carMarker.alpha = 0.6f
                    carMarker.title = "Available Ride"
                    view.overlays.add(carMarker)
                }

                if (pickupLocation != null && destinationLocation != null) {
                    val line = Polyline()
                    line.setPoints(listOf(pickupLocation, destinationLocation))
                    line.outlinePaint.color = android.graphics.Color.BLACK
                    line.outlinePaint.strokeWidth = 10f
                    view.overlays.add(line)
                }
                view.invalidate()
            }
        )

        Row(
            modifier = Modifier.statusBarsPadding().padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FloatingActionButton(
                onClick = onProfileClick,
                containerColor = Color.Black,
                contentColor = UberYellow,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Person, contentDescription = "Profile")
            }

            Surface(
                shape = RoundedCornerShape(24.dp), 
                shadowElevation = 8.dp, 
                color = Color.Black.copy(alpha = 0.9f)
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    FilterChip(
                        selected = !isSelectingDestination,
                        onClick = { isSelectingDestination = false },
                        label = { Text("Pickup") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UberYellow, 
                            selectedLabelColor = Color.Black,
                            labelColor = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    FilterChip(
                        selected = isSelectingDestination,
                        onClick = { isSelectingDestination = true },
                        label = { Text("Drop Off") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = UberYellow, 
                            selectedLabelColor = Color.Black,
                            labelColor = Color.White
                        )
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = {
                fetchCurrentLocation(context, fusedLocationClient) { geoPoint ->
                    mapView.controller.animateTo(geoPoint)
                    pickupLocation = geoPoint
                    updateLocationAddress(geoPoint, true)
                }
            },
            containerColor = Color.Black,
            contentColor = UberYellow,
            shape = CircleShape,
            modifier = Modifier.align(Alignment.CenterEnd).padding(bottom = 300.dp, end = 16.dp).size(48.dp)
        ) {
            Icon(Icons.Default.MyLocation, contentDescription = "My Location")
        }

        Card(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                LocationInfoRow("FROM", pickupAddress, UberYellow)
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(modifier = Modifier.padding(horizontal = 12.dp), color = Color.DarkGray)
                Spacer(modifier = Modifier.height(12.dp))
                LocationInfoRow("TO", destinationAddress, Color.Red, destinationLocation == null)
                
                if (pickupLocation != null && destinationLocation != null) {
                    val distance = calculateDistance(pickupLocation!!, destinationLocation!!)
                    Text(
                        text = "Distance: ${String.format(Locale.US, "%.2f", distance)} km",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Yellow.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 12.dp, start = 24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onSearchClick,
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    enabled = destinationLocation != null,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UberYellow,
                        disabledContainerColor = Color.DarkGray
                    )
                ) {
                    Text(
                        if (destinationLocation == null) "Select Drop Off" else "Confirm Ride", 
                        fontSize = 18.sp, 
                        fontWeight = FontWeight.ExtraBold,
                        color = if (destinationLocation == null) Color.Gray else Color.Black
                    )
                }
            }
        }
        
        AnimatedVisibility(visible = showInitialLoader, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Black, Color(0xFF1A1A1A))
                        )
                    ), 
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = UberYellow, strokeWidth = 4.dp)
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        "Locating you...", 
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 2.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationInfoRow(label: String, address: String, dotColor: Color, isPlaceholder: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(modifier = Modifier.size(12.dp), shape = CircleShape, color = dotColor) {}
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(
                text = address, 
                style = MaterialTheme.typography.bodyLarge, 
                fontWeight = FontWeight.Bold, 
                color = if (isPlaceholder) Color.Gray else Color.White, 
                maxLines = 1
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
            val thoroughfare = address.thoroughfare ?: address.featureName ?: "Unnamed Road"
            val locality = address.locality ?: address.adminArea ?: ""
            "$thoroughfare, $locality"
        } else "Custom Location"
    } catch (e: Exception) {
        "Pinned Location"
    }
}

private fun fetchCurrentLocation(context: Context, client: FusedLocationProviderClient, onLocationFound: (GeoPoint) -> Unit) {
    if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
        client.lastLocation.addOnSuccessListener { location ->
            location?.let { onLocationFound(GeoPoint(it.latitude, it.longitude)) }
        }
    }
}

private fun calculateDistance(start: GeoPoint, end: GeoPoint): Float {
    val results = FloatArray(1)
    android.location.Location.distanceBetween(start.latitude, start.longitude, end.latitude, end.longitude, results)
    return results[0] / 1000
}

@Preview(showBackground = true)
@Composable
fun MapScreenPreview() {
    ProjectAndroidTheme {
        MapScreen(onSearchClick = {}, onProfileClick = {})
    }
}
