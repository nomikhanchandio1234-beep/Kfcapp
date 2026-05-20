package com.nadeem.kfcapp

import android.app.Application
import com.nadeem.kfcapp.data.local.AppDatabase
import com.nadeem.kfcapp.data.repository.AddressRepository
import com.nadeem.kfcapp.data.repository.CartRepository
import com.nadeem.kfcapp.data.repository.UserRepository

class KFCApplication : Application() {
    val database by lazy { AppDatabase.getDatabase(this) }
    val cartRepository by lazy { CartRepository(database.cartDao()) }
    val userRepository by lazy { UserRepository(database.userDao(), this) }
    val addressRepository by lazy { AddressRepository(database.addressDao()) }
}
