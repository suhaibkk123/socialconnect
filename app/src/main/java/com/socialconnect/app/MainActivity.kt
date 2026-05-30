package com.socialconnect.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.socialconnect.app.ui.*
import com.socialconnect.app.screens.*
import com.socialconnect.app.ui.theme.SocialConnectTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: MainViewModel = viewModel()
            val isDarkMode by vm.isDarkMode.collectAsState()
            
            SocialConnectTheme(darkTheme = isDarkMode) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    SocialConnectApp(vm)
                }
            }
        }
    }
}

@Composable
fun SocialConnectApp(vm: MainViewModel) {
    val navController = rememberNavController()

    LaunchedEffect(Unit) {
        if (vm.repo.currentUser != null) {
            vm.loadCurrentUser()
            vm.loadPosts()
        }
    }

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(navController)
        }
        composable("login") {
            com.socialconnect.app.screens.LoginScreen(navController, vm)
        }
        composable("register") {
            SignUpScreen(navController, vm)
        }
        composable("forgot_password") {
            ForgotPasswordScreen(navController, vm)
        }
        composable("home") {
            HomeScreen(vm, navController)
        }
        composable("notifications") {
            NotificationsScreen(vm, navController)
        }
        composable("explore") {
            ExploreScreen(vm, navController)
        }
        composable("profile") {
            ProfileScreen(vm, navController)
        }
        composable("other_profile/{email}") { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email")
            ProfileScreen(vm, navController, targetEmail = email)
        }
        composable("settings") {
            SettingsScreen(vm, navController) {
                navController.navigate("login") { popUpTo("home") { inclusive = true } }
            }
        }
        composable("create") {
            CreatePostScreen(vm, navController)
        }
        composable("friends") { FriendsScreen(navController, vm) }
        composable("chat/{friendId}") { backStackEntry ->
            val friendId = backStackEntry.arguments?.getString("friendId") ?: ""
            com.socialconnect.app.screens.ChatScreen(navController, friendId, vm)
        }
        composable("friend_requests") { FriendRequestsScreen(navController) }
    }
}
