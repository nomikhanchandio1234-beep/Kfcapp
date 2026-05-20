package com.nadeem.kfcapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nadeem.kfcapp.data.model.CartItem
import com.nadeem.kfcapp.data.model.MenuItem
import com.nadeem.kfcapp.data.repository.CartRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CartViewModel(private val repository: CartRepository) : ViewModel() {

    val cartItems: StateFlow<List<CartItem>> = repository.getAllItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalPrice: StateFlow<Double> = repository.getAllItems()
        .map { items -> items.sumOf { it.price * it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val itemCount: StateFlow<Int> = repository.getAllItems()
        .map { items -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun addToCart(menuItem: MenuItem, quantity: Int = 1) {
        viewModelScope.launch { repository.addToCart(menuItem, quantity) }
    }

    fun increment(item: CartItem) {
        viewModelScope.launch { repository.updateQuantity(item, item.quantity + 1) }
    }

    fun decrement(item: CartItem) {
        viewModelScope.launch { repository.updateQuantity(item, item.quantity - 1) }
    }

    fun remove(item: CartItem) {
        viewModelScope.launch { repository.removeItem(item.id) }
    }

    fun clearCart() {
        viewModelScope.launch { repository.clearCart() }
    }

    class Factory(private val repository: CartRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CartViewModel(repository) as T
        }
    }
}
