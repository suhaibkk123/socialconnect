package com.socialconnect.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.socialconnect.app.MainViewModel
import com.socialconnect.app.components.BottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(vm: MainViewModel, navController: NavHostController) {
    val notifications by vm.notifications.collectAsState()

    LaunchedEffect(Unit) { vm.loadNotifications(); vm.markNotificationsRead() }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back") } })
        },
        bottomBar = { BottomNavigation(navController) }
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No notifications yet", color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(12.dp)) {
                items(notifications) { n ->
                    ListItem(
                        headlineContent = { Text(n.message, fontSize = 14.sp) },
                        leadingContent = {
                            Icon(if (n.type == "like") Icons.Default.Favorite else Icons.Default.ChatBubble,
                                contentDescription = null,
                                tint = if (n.type == "like") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                        },
                        colors = ListItemDefaults.colors(
                            containerColor = if (!n.isRead) MaterialTheme.colorScheme.primary.copy(0.05f)
                            else MaterialTheme.colorScheme.surface)
                    )
                    Divider()
                }
            }
        }
    }
}
