package com.socialconnect.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.socialconnect.app.data.Friend

@Composable
fun FriendRequestsScreen(navController: NavHostController) {
    val requests by remember { mutableStateOf(generateFriendRequests()) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Friend Requests",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(requests) { request ->
                FriendRequestItem(request)
            }
        }
    }
}

@Composable
fun FriendRequestItem(friend: Friend) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Profile pic placeholder
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = friend.username,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${friend.username} sent you a friend request",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Row {
                TextButton(onClick = { /* Accept friend */ }) {
                    Text("Accept")
                }
                TextButton(onClick = { /* Decline */ }) {
                    Text("Decline")
                }
            }
        }
    }
}

fun generateFriendRequests(): List<Friend> {
    return listOf(
        Friend("4", "alex_dev", "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=100", "online", false),
        Friend("5", "lisa_travel", "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=100", "offline", false)
    )
}
