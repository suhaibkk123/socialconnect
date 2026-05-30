package com.socialconnect.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun BottomNavBar(navController: NavController, current: String) {
    val items = listOf(
        Triple("home", Icons.Default.Home, "Home"),
        Triple("explore", Icons.Default.Search, "Explore"),
        Triple("create", Icons.Default.AddCircle, "Post"),
        Triple("profile", Icons.Default.Person, "Profile"),
        Triple("settings", Icons.Default.Settings, "Settings"),
    )
    NavigationBar {
        items.forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = current == route,
                onClick = { if (current != route) navController.navigate(route) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}
