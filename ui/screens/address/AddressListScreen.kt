package com.nadeem.kfcapp.ui.screens.address

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadeem.kfcapp.data.model.Address
import com.nadeem.kfcapp.ui.theme.KFCRed
import com.nadeem.kfcapp.viewmodel.AddressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressListScreen(
    addressViewModel: AddressViewModel,
    selectMode: Boolean,
    onBack: () -> Unit,
    onAddNew: () -> Unit,
    onEdit: (Int) -> Unit,
    onAddressSelected: (Address) -> Unit
) {
    val addresses by addressViewModel.addresses.collectAsState()
    val selectedId by addressViewModel.selectedAddressId.collectAsState()
    var addressPendingDelete by remember { mutableStateOf<Address?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (selectMode) "Select Address" else "My Addresses",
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
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddNew,
                containerColor = KFCRed,
                contentColor = Color.White,
                icon = { Icon(Icons.Default.Add, null) },
                text = { Text("Add Address") }
            )
        }
    ) { padding ->
        if (addresses.isEmpty()) {
            EmptyState(modifier = Modifier.padding(padding), onAddNew = onAddNew)
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(addresses, key = { it.id }) { address ->
                    AddressCard(
                        address = address,
                        isSelected = selectMode && selectedId == address.id,
                        selectMode = selectMode,
                        onTap = {
                            if (selectMode) {
                                addressViewModel.selectAddress(address.id)
                                onAddressSelected(address)
                            } else {
                                onEdit(address.id)
                            }
                        },
                        onSetDefault = { addressViewModel.setDefault(address) },
                        onDelete = { addressPendingDelete = address }
                    )
                }
            }
        }
    }

    addressPendingDelete?.let { addr ->
        AlertDialog(
            onDismissRequest = { addressPendingDelete = null },
            title = { Text("Delete address?") },
            text = { Text("\"${addr.label}\" will be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    addressViewModel.delete(addr)
                    addressPendingDelete = null
                }) { Text("Delete", color = KFCRed) }
            },
            dismissButton = {
                TextButton(onClick = { addressPendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier, onAddNew: () -> Unit) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.LocationOn,
            null,
            modifier = Modifier.size(72.dp),
            tint = KFCRed.copy(alpha = 0.5f)
        )
        Spacer(Modifier.height(16.dp))
        Text("No saved addresses", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Spacer(Modifier.height(6.dp))
        Text(
            "Add a delivery address to place orders quickly.",
            color = Color.Gray,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onAddNew,
            colors = ButtonDefaults.buttonColors(containerColor = KFCRed)
        ) {
            Icon(Icons.Default.Add, null)
            Spacer(Modifier.width(6.dp))
            Text("Add Address")
        }
    }
}

@Composable
private fun AddressCard(
    address: Address,
    isSelected: Boolean,
    selectMode: Boolean,
    onTap: () -> Unit,
    onSetDefault: () -> Unit,
    onDelete: () -> Unit
) {
    val icon: ImageVector = when (address.label.lowercase()) {
        "home" -> Icons.Default.Home
        "work" -> Icons.Default.Work
        else -> Icons.Default.LocationOn
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) KFCRed.copy(alpha = 0.08f) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = if (isSelected) BorderStroke(2.dp, KFCRed) else null
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(KFCRed.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = KFCRed) }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(address.label, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (address.isDefault) {
                        Spacer(Modifier.width(8.dp))
                        DefaultBadge()
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    address.fullAddress,
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    maxLines = 3
                )

                if (!selectMode) {
                    Spacer(Modifier.height(8.dp))
                    Row {
                        if (!address.isDefault) {
                            TextButton(onClick = onSetDefault, contentPadding = PaddingValues(0.dp)) {
                                Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Set Default", fontSize = 12.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                        }
                        TextButton(onClick = onDelete, contentPadding = PaddingValues(0.dp)) {
                            Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp), tint = KFCRed)
                            Spacer(Modifier.width(4.dp))
                            Text("Delete", fontSize = 12.sp, color = KFCRed)
                        }
                    }
                }
            }

            if (isSelected) {
                Icon(Icons.Default.Check, null, tint = KFCRed)
            }
        }
    }
}

@Composable
private fun DefaultBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(KFCRed)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text("DEFAULT", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}
