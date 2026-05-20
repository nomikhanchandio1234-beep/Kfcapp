package com.nadeem.kfcapp.data.repository

import com.nadeem.kfcapp.data.model.Category
import com.nadeem.kfcapp.data.model.MenuItem

object MenuRepository {

    val categories = listOf(
        Category("all", "All", "🍴"),
        Category("chicken", "Chicken", "🍗"),
        Category("burgers", "Burgers", "🍔"),
        Category("sides", "Sides", "🍟"),
        Category("drinks", "Drinks", "🥤"),
        Category("desserts", "Desserts", "🍦")
    )

    private val menuItems = listOf(
        // Chicken
        MenuItem(1, "Original Recipe Bucket (8 pcs)", "8 pieces of our signature Original Recipe chicken with 11 herbs and spices.", 1899.0,
            "https://images.unsplash.com/photo-1626645738196-c2a7c87a8f58?w=600", "chicken"),
        MenuItem(2, "Hot & Crispy Bucket (8 pcs)", "Spicy, crunchy bucket of golden Hot & Crispy chicken pieces.", 1999.0,
            "https://images.unsplash.com/photo-1567620832903-9fc6debc209f?w=600", "chicken"),
        MenuItem(3, "Hot Wings (10 pcs)", "10 fiery hot wings tossed in our signature sauce.", 999.0,
            "https://images.unsplash.com/photo-1608039755401-742074f0548d?w=600", "chicken"),
        MenuItem(4, "Chicken Strips (5 pcs)", "Tender, juicy chicken strips with dipping sauce.", 749.0,
            "https://images.unsplash.com/photo-1562967914-608f82629710?w=600", "chicken"),

        // Burgers
        MenuItem(5, "Zinger Burger", "Crispy chicken fillet with lettuce and mayo in a soft sesame bun.", 549.0,
            "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600", "burgers"),
        MenuItem(6, "Mighty Zinger", "Double the fillet, double the heat. The mightiest zinger.", 749.0,
            "https://images.unsplash.com/photo-1571091718767-18b5b1457add?w=600", "burgers"),
        MenuItem(7, "Tower Burger", "Zinger fillet stacked with hash brown, cheese, and BBQ sauce.", 699.0,
            "https://images.unsplash.com/photo-1572802419224-296b0aeee0d9?w=600", "burgers"),
        MenuItem(8, "Chicken & Cheese Burger", "Classic chicken patty with melted cheese.", 449.0,
            "https://images.unsplash.com/photo-1606131731446-5568d87113aa?w=600", "burgers"),

        // Sides
        MenuItem(9, "Fries (Large)", "Golden, crispy fries seasoned to perfection.", 249.0,
            "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=600", "sides"),
        MenuItem(10, "Coleslaw", "Fresh, creamy coleslaw side.", 199.0,
            "https://images.unsplash.com/photo-1625938145744-533e82c2d49b?w=600", "sides"),
        MenuItem(11, "Mashed Potatoes", "Creamy mashed potatoes with gravy.", 229.0,
            "https://images.unsplash.com/photo-1518977676601-b53f82aba655?w=600", "sides"),
        MenuItem(12, "Cheesy Fries", "Loaded fries with melted cheese sauce.", 349.0,
            "https://images.unsplash.com/photo-1623238913973-21e45cced554?w=600", "sides"),

        // Drinks
        MenuItem(13, "Pepsi (Large)", "Chilled large Pepsi.", 149.0,
            "https://images.unsplash.com/photo-1629203851122-3726ecdf080e?w=600", "drinks"),
        MenuItem(14, "7UP (Large)", "Refreshing large 7UP.", 149.0,
            "https://images.unsplash.com/photo-1581636625402-29b2a704ef13?w=600", "drinks"),
        MenuItem(15, "Mountain Dew", "Bold, citrus-charged Mountain Dew.", 149.0,
            "https://images.unsplash.com/photo-1625772299848-391b6a87d7b3?w=600", "drinks"),
        MenuItem(16, "Mineral Water", "500ml bottled mineral water.", 99.0,
            "https://images.unsplash.com/photo-1560847468-5eef0e8d9b0c?w=600", "drinks"),

        // Desserts
        MenuItem(17, "Krushers Chocolate", "Frozen chocolate Krusher with chunks.", 299.0,
            "https://images.unsplash.com/photo-1577805947697-89e18249d767?w=600", "desserts"),
        MenuItem(18, "Soft Serve Cone", "Classic vanilla soft serve cone.", 99.0,
            "https://images.unsplash.com/photo-1497034825429-c343d7c6a68f?w=600", "desserts"),
        MenuItem(19, "Chocolate Brownie", "Warm chocolate brownie with rich fudge.", 249.0,
            "https://images.unsplash.com/photo-1606313564200-e75d5e30476c?w=600", "desserts"),
        MenuItem(20, "Krushers Strawberry", "Frozen strawberry Krusher with real fruit.", 299.0,
            "https://images.unsplash.com/photo-1488900128323-21503983a07e?w=600", "desserts")
    )

    fun getAllItems(): List<MenuItem> = menuItems

    fun getItemsByCategory(categoryId: String): List<MenuItem> {
        return if (categoryId == "all") menuItems
        else menuItems.filter { it.category == categoryId }
    }

    fun getItemById(id: Int): MenuItem? = menuItems.firstOrNull { it.id == id }
}
