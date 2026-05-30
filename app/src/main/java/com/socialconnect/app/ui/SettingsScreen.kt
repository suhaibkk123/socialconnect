package com.socialconnect.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.socialconnect.app.MainViewModel
import com.socialconnect.app.data.UserProfile
import com.socialconnect.app.components.BottomNavigation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: MainViewModel, navController: NavHostController, onLogout: () -> Unit) {
    val currentUser by vm.currentUserProfile.collectAsState()
    val isDarkMode by vm.isDarkMode.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings", fontWeight = FontWeight.Bold) }) },
        bottomBar = { BottomNavigation(navController) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // User card
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(50), modifier = Modifier.size(52.dp),
                        color = MaterialTheme.colorScheme.primary.copy(0.2f)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text((currentUser?.fullName ?: "U").take(2).uppercase(),
                                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(currentUser?.fullName ?: "User", fontWeight = FontWeight.Bold)
                        Text(currentUser?.email ?: "", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
                    }
                }
            }

            // Dark mode toggle
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Dark Mode", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                    Switch(checked = isDarkMode, onCheckedChange = { vm.toggleDarkMode(it) })
                }
            }

            // Menu items
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Column {
                    SettingsItem("Account Privacy", Icons.Default.Lock) { }
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsItem("Close Friends", Icons.Default.Star) { }
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsItem("Notifications", Icons.Default.Notifications) { }
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsItem("Help & Support", Icons.Default.Help) { }
                    Divider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)
                    SettingsItem("About Social Connect", Icons.Default.Info) { }
                }
            }

            Spacer(Modifier.weight(1f))

            // Logout
            TextButton(
                onClick = { vm.logout(onLogout) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Log Out", fontWeight = FontWeight.Bold)
            }

            Text("Social Connect v1.0 • Built with AI", fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(0.4f),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp))
        }
    }
}

@Composable
fun SettingsItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable { onClick() },
        headlineContent = { Text(label) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null, modifier = Modifier.size(16.dp)) }
    )
}
