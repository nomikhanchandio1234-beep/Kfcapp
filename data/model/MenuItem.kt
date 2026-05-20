package com.nadeem.kfcapp.data.model

data class MenuItem(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String
)

data class Category(
    val id: String,
    val name: String,
    val icon: String
)
