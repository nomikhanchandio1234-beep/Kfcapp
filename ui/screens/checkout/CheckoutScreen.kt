package com.nadeem.kfcapp.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import com.nadeem.kfcapp.ui.theme.KFCRed
import com.nadeem.kfcapp.viewmodel.AddressViewModel
import com.nadeem.kfcapp.viewmodel.AuthViewModel
import com.nadeem.kfcapp.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    cartViewModel: CartViewModel,
    authViewModel: AuthViewModel,
    addressViewModel: AddressViewModel,
    onBack: () -> Unit,
    onChangeAddress: () -> Unit,
    onAddAddress: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val addresses by addressViewModel.addresses.collectAsState()
    val selectedAddressId by addressViewModel.selectedAddressId.collectAsState()
    val selectedAddress = remember(addresses, selectedAddressId) {
        addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.firstOrNull { it.isDefault }
    }

    var name by remember(currentUser) { mutableStateOf(currentUser?.name ?: "") }
    var phone by remember(currentUser) { mutableStateOf(currentUser?.phone ?: "") }
    var paymentMethod by remember { mutableStateOf("Cash on Delivery") }

    val total by cartViewModel.totalPrice.collectAsState()
    val deliveryFee = if (total > 999) 0.0 else 99.0
    val grandTotal = total + deliveryFee

    val isValid = name.isNotBlank() && phone.length >= 10 && selectedAddress != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout", fontWeight = FontWeight.Bold) },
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
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Amount", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(
                            "Rs. ${grandTotal.toInt()}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = KFCRed
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            cartViewModel.clearCart()
                            onOrderPlaced()
                        },
                        enabled = isValid,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KFCRed)
                    ) {
                        Text(
                            "Place Order",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SectionTitle("Delivery Address")
            Spacer(Modifier.height(8.dp))

            if (addresses.isEmpty()) {
                AddAddressCard(onClick = onAddAddress)
            } else {
                SelectedAddressCard(
                    label = selectedAddress?.label ?: "Select Address",
                    fullAddress = selectedAddress?.fullAddress ?: "Tap to choose a saved address",
                    hasSelection = selectedAddress != null,
                    onClick = onChangeAddress
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionTitle("Contact")
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter { c -> c.isDigit() } },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
            )

            Spacer(Modifier.height(24.dp))
            SectionTitle("Payment Method")
            Spacer(Modifier.height(8.dp))
            PaymentOption("Cash on Delivery", paymentMethod) { paymentMethod = it }
            PaymentOption("Credit / Debit Card", paymentMethod) { paymentMethod = it }
            PaymentOption("EasyPaisa / JazzCash", paymentMethod) { paymentMethod = it }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 17.sp)
}

@Composable
private fun SelectedAddressCard(
    label: String,
    fullAddress: String,
    hasSelection: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(KFCRed.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Default.LocationOn, null, tint = KFCRed) }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (hasSelection) label else "Choose Address",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    fullAddress,
                    fontSize = 12.sp,
                    color = Color.Gray,
                    maxLines = 2
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Color.Gray)
        }
    }
}

@Composable
private fun AddAddressCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = KFCRed.copy(alpha = 0.05f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Add, null, tint = KFCRed)
            Spacer(Modifier.width(8.dp))
            Text(
                "Add Delivery Address",
                fontWeight = FontWeight.SemiBold,
                color = KFCRed
            )
        }
    }
}

@Composable
private fun PaymentOption(
    label: String,
    selected: String,
    onSelect: (String) -> Unit
) {
    val isSelected = selected == label
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) KFCRed.copy(alpha = 0.08f) else Color.Transparent)
            .selectable(selected = isSelected, onClick = { onSelect(label) })
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelected,
            onClick = { onSelect(label) },
            colors = RadioButtonDefaults.colors(selectedColor = KFCRed)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, fontSize = 15.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal)
    }
}
