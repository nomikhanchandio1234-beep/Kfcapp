package com.nadeem.kfcapp.ui.screens.address

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.location.Location
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.rememberCameraPositionState
import com.nadeem.kfcapp.data.model.Address
import com.nadeem.kfcapp.data.remote.GeocodingService
import com.nadeem.kfcapp.ui.theme.KFCRed
import com.nadeem.kfcapp.viewmodel.AddressViewModel
import com.nadeem.kfcapp.viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val DefaultLatLng = LatLng(31.5204, 74.3587) // Lahore

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun AddAddressMapScreen(
    addressViewModel: AddressViewModel,
    authViewModel: AuthViewModel,
    editingAddressId: Int?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentUser by authViewModel.currentUser.collectAsState()

    var label by remember { mutableStateOf("Home") }
    var fullAddress by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var isDefault by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(editingAddressId == null) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(DefaultLatLng, 15f)
    }

    LaunchedEffect(editingAddressId) {
        if (editingAddressId != null) {
            val existing = addressViewModel.addresses.value
                .firstOrNull { it.id == editingAddressId }
            existing?.let {
                label = it.label
                fullAddress = it.fullAddress
                street = it.street
                area = it.area
                city = it.city
                isDefault = it.isDefault
                cameraPositionState.position =
                    CameraPosition.fromLatLngZoom(LatLng(it.latitude, it.longitude), 16f)
            }
            loaded = true
        }
    }

    // Reverse geocode (Google Geocoding API) when the pin stops moving.
    // Overwrites all fields so the user always sees the latest pin's address;
    // user edits made before moving the pin will be replaced.
    LaunchedEffect(cameraPositionState.isMoving, loaded) {
        if (!cameraPositionState.isMoving && loaded) {
            val target = cameraPositionState.position.target
            val parts = GeocodingService.reverseGeocode(target.latitude, target.longitude)
            if (parts != null) {
                fullAddress = parts.fullAddress
                street = parts.street
                area = parts.area
                city = parts.city
            }
        }
    }

    val permissionsState = rememberMultiplePermissionsState(
        listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (editingAddressId == null) "Add Address" else "Edit Address",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = KFCRed,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier
            .padding(padding)
            .fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Map
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPositionState,
                        properties = MapProperties(
                            isMyLocationEnabled = permissionsState.permissions.any { it.status.isGranted }
                        ),
                        uiSettings = MapUiSettings(
                            zoomControlsEnabled = false,
                            myLocationButtonEnabled = false,
                            mapToolbarEnabled = false
                        )
                    )

                    // Center pin overlay (visually fixed; map moves underneath)
                    Icon(
                        Icons.Default.Place,
                        contentDescription = "Selected location",
                        tint = KFCRed,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp)
                            .offset(y = (-24).dp)
                    )

                    FloatingActionButton(
                        onClick = {
                            if (permissionsState.permissions.any { it.status.isGranted }) {
                                scope.launch {
                                    val loc = fetchCurrentLocation(context)
                                    loc?.let {
                                        cameraPositionState.position =
                                            CameraPosition.fromLatLngZoom(LatLng(it.latitude, it.longitude), 17f)
                                    }
                                }
                            } else {
                                permissionsState.launchMultiplePermissionRequest()
                            }
                        },
                        containerColor = Color.White,
                        contentColor = KFCRed,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {
                        Icon(Icons.Default.MyLocation, "Use my location")
                    }
                }

                // Form sheet
                Surface(
                    shadowElevation = 8.dp,
                    color = Color.White,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Text(
                            fullAddress.ifBlank { "Move the map to pin your address" },
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        Spacer(Modifier.height(10.dp))

                        Text("Label", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LabelChip("Home", Icons.Default.Home, label == "Home") { label = "Home" }
                            LabelChip("Work", Icons.Default.Work, label == "Work") { label = "Work" }
                            LabelChip("Other", Icons.Default.LocationOn, label == "Other") { label = "Other" }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = street,
                            onValueChange = { street = it },
                            label = { Text("Street / House #") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = area,
                            onValueChange = { area = it },
                            label = { Text("Area") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("City") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = isDefault,
                                onCheckedChange = { isDefault = it },
                                colors = CheckboxDefaults.colors(checkedColor = KFCRed)
                            )
                            Text("Set as default address", fontSize = 14.sp)
                        }

                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = {
                                val uid = currentUser?.id ?: return@Button
                                val pos = cameraPositionState.position.target
                                val newAddress = Address(
                                    id = editingAddressId ?: 0,
                                    userId = uid,
                                    label = label,
                                    fullAddress = fullAddress.ifBlank {
                                        listOf(street, area, city).filter { it.isNotBlank() }.joinToString(", ")
                                    },
                                    street = street,
                                    area = area,
                                    city = city,
                                    latitude = pos.latitude,
                                    longitude = pos.longitude,
                                    isDefault = isDefault
                                )
                                addressViewModel.save(newAddress) { onSaved() }
                            },
                            enabled = street.isNotBlank() && city.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = KFCRed)
                        ) {
                            Text(
                                if (editingAddressId == null) "Save Address" else "Update Address",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LabelChip(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = { Icon(icon, null, modifier = Modifier.size(16.dp)) },
        label = { Text(text) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = KFCRed,
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White
        )
    )
}

@SuppressLint("MissingPermission")
private suspend fun fetchCurrentLocation(context: android.content.Context): Location? {
    val fineGranted = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_FINE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    val coarseGranted = ContextCompat.checkSelfPermission(
        context, Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!fineGranted && !coarseGranted) return null
    val client = LocationServices.getFusedLocationProviderClient(context)
    return try {
        client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
    } catch (e: Exception) {
        null
    }
}
