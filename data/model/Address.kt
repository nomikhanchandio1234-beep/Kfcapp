package com.nadeem.kfcapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "addresses")
data class Address(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val label: String,
    val fullAddress: String,
    val street: String,
    val area: String,
    val city: String,
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false
)
