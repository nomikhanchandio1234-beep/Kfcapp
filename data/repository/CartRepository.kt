package com.nadeem.kfcapp.data.repository

import com.nadeem.kfcapp.data.local.CartDao
import com.nadeem.kfcapp.data.model.CartItem
import com.nadeem.kfcapp.data.model.MenuItem
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartDao: CartDao) {

    fun getAllItems(): Flow<List<CartItem>> = cartDao.getAllItems()

    suspend fun addToCart(menuItem: MenuItem, quantity: Int = 1) {
        val existing = cartDao.getItemById(menuItem.id)
        val newQty = (existing?.quantity ?: 0) + quantity
        cartDao.insertOrUpdate(
            CartItem(
                id = menuItem.id,
                name = menuItem.name,
                price = menuItem.price,
                imageUrl = menuItem.imageUrl,
                quantity = newQty
            )
        )
    }

    suspend fun updateQuantity(item: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteById(item.id)
        } else {
            cartDao.insertOrUpdate(item.copy(quantity = newQuantity))
        }
    }

    suspend fun removeItem(id: Int) = cartDao.deleteById(id)

    suspend fun clearCart() = cartDao.clearAll()
}
