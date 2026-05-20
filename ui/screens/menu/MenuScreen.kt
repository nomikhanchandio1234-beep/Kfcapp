package com.nadeem.kfcapp.ui.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nadeem.kfcapp.data.model.MenuItem
import com.nadeem.kfcapp.data.repository.MenuRepository
import com.nadeem.kfcapp.ui.theme.KFCRed
import com.nadeem.kfcapp.viewmodel.AddressViewModel
import com.nadeem.kfcapp.viewmodel.AuthViewModel
import com.nadeem.kfcapp.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    cartViewModel: CartViewModel,
    authViewModel: AuthViewModel,
    addressViewModel: AddressViewModel,
    onItemClick: (Int) -> Unit,
    onCartClick: () -> Unit,
    onLoginClick: () -> Unit,
    onMyAddressesClick: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("all") }
    var profileMenuOpen by remember { mutableStateOf(false) }
    val itemCount by cartViewModel.itemCount.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val addresses by addressViewModel.addresses.collectAsState()
    val defaultAddress = remember(addresses) {
        addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()
    }
    val items = remember(selectedCategory) {
        MenuRepository.getItemsByCategory(selectedCategory)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val locationLine = when {
                        currentUser == null -> "Sign in to set delivery address"
                        defaultAddress != null -> listOf(defaultAddress!!.area, defaultAddress!!.city)
                            .filter { it.isNotBlank() }
                            .joinToString(", ")
                            .ifBlank { defaultAddress!!.label }
                        else -> "Add a delivery address"
                    }
                    val titleClickable = currentUser != null
                    Column(
                        modifier = if (titleClickable) {
                            Modifier.clickable { onMyAddressesClick() }
                        } else {
                            Modifier.clickable { onLoginClick() }
                        }
                    ) {
                        Text("KFC", fontWeight = FontWeight.Black, fontSize = 22.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocationOn,
                                null,
                                modifier = Modifier.size(12.dp),
                                tint = Color.White
                            )
                            Spacer(Modifier.width(2.dp))
                            Text(
                                locationLine,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 200.dp)
                            )
                            Icon(
                                Icons.Default.ArrowDropDown,
                                null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = KFCRed,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                actions = {
                    Box {
                        IconButton(onClick = {
                            if (currentUser == null) onLoginClick() else profileMenuOpen = true
                        }) {
                            Icon(Icons.Default.Person, "Account")
                        }
                        DropdownMenu(
                            expanded = profileMenuOpen,
                            onDismissRequest = { profileMenuOpen = false }
                        ) {
                            currentUser?.let { user ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(user.name, fontWeight = FontWeight.SemiBold)
                                            Text(user.email, fontSize = 12.sp, color = Color.Gray)
                                        }
                                    },
                                    onClick = { profileMenuOpen = false },
                                    enabled = false
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("My Addresses") },
                                    leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                                    onClick = {
                                        profileMenuOpen = false
                                        onMyAddressesClick()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Logout") },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, null) },
                                    onClick = {
                                        authViewModel.logout()
                                        profileMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                    Box {
                        IconButton(onClick = onCartClick) {
                            Icon(Icons.Default.ShoppingCart, "Cart")
                        }
                        if (itemCount > 0) {
                            Badge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 6.dp),
                                containerColor = Color(0xFFFDB913),
                                contentColor = Color.Black
                            ) {
                                Text("$itemCount", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Hero banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(KFCRed)
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        "Hot & Crispy",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp
                    )
                    Text(
                        "Free delivery on orders above Rs. 999",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MenuRepository.categories) { category ->
                    val selected = selectedCategory == category.id
                    FilterChip(
                        selected = selected,
                        onClick = { selectedCategory = category.id },
                        label = { Text("${category.icon}  ${category.name}") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KFCRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Grid of items
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items) { item ->
                    MenuItemCard(
                        item = item,
                        onClick = { onItemClick(item.id) },
                        onAdd = { cartViewModel.addToCart(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun MenuItemCard(item: MenuItem, onClick: () -> Unit, onAdd: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column {
            AsyncImage(
                model = item.imageUrl,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = item.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    minLines = 2
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rs. ${item.price.toInt()}",
                        color = KFCRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Button(
                        onClick = onAdd,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = KFCRed)
                    ) {
                        Text("Add", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
