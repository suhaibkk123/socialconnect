package com.socialconnect.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.socialconnect.app.MainViewModel
import com.socialconnect.app.data.UserProfile
import com.socialconnect.app.components.BottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(vm: MainViewModel, navController: NavHostController) {
    val users by vm.allUsers.collectAsState()
    val currentUser by vm.currentUserProfile.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    
    // Recent searches could be managed in VM, but for now we'll use a local list
    var recentSearches by remember { mutableStateOf(listOf<UserProfile>()) }

    LaunchedEffect(Unit) { vm.loadAllUsers() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = { BottomNavigation(navController) }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Search people by name or email...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear")
                        }
                    }
                },
                shape = CircleShape,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            )

            if (searchQuery.isEmpty() && recentSearches.isNotEmpty()) {
                Text(
                    "Recent",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                LazyColumn {
                    items(recentSearches) { user ->
                        UserListItem(user, currentUser, vm, navController) {
                            // Already in recent, maybe move to top?
                        }
                    }
                }
            } else if (searchQuery.isNotEmpty()) {
                val filteredUsers = users.filter { 
                    it.email != currentUser?.email && 
                    (it.fullName.contains(searchQuery, true) || it.email.contains(searchQuery, true)) 
                }

                if (filteredUsers.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                            Text("No users found", color = MaterialTheme.colorScheme.outline)
                        }
                    }
                } else {
                    LazyColumn {
                        items(filteredUsers) { user ->
                            UserListItem(user, currentUser, vm, navController) {
                                if (!recentSearches.contains(user)) {
                                    recentSearches = (listOf(user) + recentSearches).take(5)
                                }
                            }
                        }
                    }
                }
            } else {
                // Suggestions or Empty state
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Search for friends to connect", color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}

@Composable
fun UserListItem(user: UserProfile, currentUser: UserProfile?, vm: MainViewModel, navController: NavHostController, onClick: () -> Unit) {
    val isFollowing = currentUser?.following?.contains(user.email) == true
    
    ListItem(
        modifier = Modifier.clickable { 
            onClick()
            navController.navigate("other_profile/${user.email}") 
        },
        leadingContent = {
            Surface(shape = CircleShape, modifier = Modifier.size(50.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Box(contentAlignment = Alignment.Center) {
                    if (user.avatarUrl.isNotEmpty()) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(user.fullName.take(1).uppercase(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        },
        headlineContent = { Text(user.fullName, fontWeight = FontWeight.SemiBold) },
        supportingContent = { Text(user.email, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
        trailingContent = {
            Button(
                onClick = { vm.toggleFollow(user) },
                colors = if (isFollowing) ButtonDefaults.filledTonalButtonColors() else ButtonDefaults.buttonColors(),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text(if (isFollowing) "Following" else "Follow", fontSize = 12.sp)
            }
        }
    )
}
