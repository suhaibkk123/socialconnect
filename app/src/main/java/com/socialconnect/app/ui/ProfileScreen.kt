package com.socialconnect.app.ui

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.socialconnect.app.MainViewModel
import com.socialconnect.app.data.Post
import com.socialconnect.app.data.UserProfile
import com.socialconnect.app.components.BottomNavigation
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(vm: MainViewModel, navController: NavHostController, targetEmail: String? = null) {
    val currentUserProfile by vm.currentUserProfile.collectAsState()

    var profileUser by remember { mutableStateOf<UserProfile?>(null) }
    val isOwnProfile = targetEmail == null || targetEmail == currentUserProfile?.email

    LaunchedEffect(isOwnProfile, targetEmail, currentUserProfile) {
        if (isOwnProfile) {
            profileUser = currentUserProfile
        } else if (targetEmail != null) {
            vm.repo.getUserProfileByEmailStream(targetEmail).addSnapshotListener { snapshot, _ ->
                profileUser = snapshot?.documents?.firstOrNull()?.toObject(UserProfile::class.java)
            }
        }
    }

    var posts by remember { mutableStateOf<List<Post>>(emptyList()) }
    var isEditing by remember { mutableStateOf(false) }

    LaunchedEffect(profileUser?.email) {
        profileUser?.email?.let { posts = vm.repo.getUserPosts(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(profileUser?.fullName ?: "Profile", fontWeight = FontWeight.ExtraBold) },
                navigationIcon = {
                    if (!isOwnProfile) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { }) { Icon(Icons.Default.AddBox, contentDescription = null) }
                    IconButton(onClick = { navController.navigate("settings") }) { Icon(Icons.Default.Menu, contentDescription = null) }
                }
            )
        },
        bottomBar = { BottomNavigation(navController) }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
            item {
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // ── Avatar ───────────────────────────────────────────
                        Surface(
                            shape = CircleShape,
                            modifier = Modifier.size(86.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outline.copy(0.2f)
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (!profileUser?.avatarUrl.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = profileUser?.avatarUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        (profileUser?.fullName ?: "U").take(1).uppercase(),
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.width(32.dp))

                        // ── Stats ────────────────────────────────────────────
                        Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                            ProfileStat("${posts.size}", "Posts")
                            ProfileStat("${profileUser?.followers?.size ?: 0}", "Followers")
                            ProfileStat("${profileUser?.following?.size ?: 0}", "Following")
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(profileUser?.fullName ?: "User", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    if (!profileUser?.bio.isNullOrEmpty()) {
                        Text(profileUser!!.bio, fontSize = 14.sp)
                    }

                    if (!profileUser?.location.isNullOrEmpty() || !profileUser?.country.isNullOrEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(4.dp))
                            Text("${profileUser?.location}, ${profileUser?.country}", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // ── Action Buttons ───────────────────────────────────────
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isOwnProfile) {
                            Button(
                                onClick = { isEditing = true },
                                modifier = Modifier.weight(1f).height(32.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Edit profile", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { },
                                modifier = Modifier.weight(1f).height(32.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Share profile", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            profileUser?.let { user ->
                                val isFollowing = currentUserProfile?.following?.contains(user.email) == true
                                Button(
                                    onClick = { vm.toggleFollow(user) },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isFollowing) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondary,
                                        contentColor = if (isFollowing) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondary
                                    )
                                ) {
                                    Text(if (isFollowing) "Following" else "Follow", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                // ── Message button (navigates to real chat) ──────
                                Button(
                                    onClick = {
                                        navController.navigate("chat/${user.email}")
                                    },
                                    modifier = Modifier.weight(1f).height(32.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text("Message", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(16.dp))
                Divider(thickness = 0.5.dp)
                Box(Modifier.fillMaxWidth().height(44.dp), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.GridOn, contentDescription = null, modifier = Modifier.size(24.dp))
                }
            }

            if (posts.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        Text("No posts yet", color = MaterialTheme.colorScheme.onSurface.copy(0.4f))
                    }
                }
            } else {
                items(posts.windowed(3, 3, true)) { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { post ->
                            Box(Modifier.weight(1f).aspectRatio(1f).padding(1.dp)) {
                                if (post.imageUrl.isNotEmpty()) {
                                    AsyncImage(model = post.imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                                        Text(post.content.take(10) + "...", fontSize = 10.sp, modifier = Modifier.padding(4.dp))
                                    }
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }

    // ── Edit Profile Dialog ──────────────────────────────────────────────────
    if (isEditing && currentUserProfile != null) {
        EditProfileDialog(
            currentUser = currentUserProfile!!,
            vm = vm,
            onDismiss = { isEditing = false }
        )
    }
}

@Composable
fun ProfileStat(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(0.6f))
    }
}

// ─── UPDATED: EditProfileDialog ────────────────────────────────────────────────
/**
 * UPDATED from the original: now also lets the user change their display name
 * and upload a new profile picture. Previously it only allowed bio, country,
 * and location changes.
 *
 * Changes made:
 * - Added a "Name" text field (fullName)
 * - Added an avatar image picker that shows a preview before saving
 * - Calls vm.updateFullProfile() instead of vm.updateProfile()
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    currentUser: UserProfile,
    vm: MainViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isLoading by vm.isLoading.collectAsState()

    // Form state — pre-filled with existing profile values
    var fullName by remember { mutableStateOf(currentUser.fullName) }
    var bio by remember { mutableStateOf(currentUser.bio) }
    var country by remember { mutableStateOf(currentUser.country) }
    var location by remember { mutableStateOf(currentUser.location) }

    // Selected avatar URI (null = not changed)
    var selectedAvatarUri by remember { mutableStateOf<Uri?>(null) }

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedAvatarUri = uri
    }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text("Edit Profile", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // ── Avatar Picker ────────────────────────────────────────────
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(80.dp)
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            // Show selected image preview OR existing avatar OR initials
                            when {
                                selectedAvatarUri != null -> {
                                    AsyncImage(
                                        model = selectedAvatarUri,
                                        contentDescription = "New avatar preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.clip(CircleShape).fillMaxSize()
                                    )
                                }
                                currentUser.avatarUrl.isNotEmpty() -> {
                                    AsyncImage(
                                        model = currentUser.avatarUrl,
                                        contentDescription = "Current avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.clip(CircleShape).fillMaxSize()
                                    )
                                }
                                else -> {
                                    Text(
                                        currentUser.fullName.take(1).uppercase(),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Camera icon badge at the bottom-right of the avatar
                    Surface(
                        shape = CircleShape,
                        modifier = Modifier
                            .size(26.dp)
                            .align(Alignment.BottomEnd),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = "Change photo",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Text(
                    "Tap avatar to change photo",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(0.5f),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                // ── Form Fields ──────────────────────────────────────────────
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) }
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) }
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Flag, contentDescription = null) }
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("City / Location") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.LocationOn, contentDescription = null) }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Convert selected image URI to raw bytes for upload
                    val avatarBytes: ByteArray? = selectedAvatarUri?.let { uri ->
                        try {
                            val inputStream = context.contentResolver.openInputStream(uri)
                            val originalBitmap = BitmapFactory.decodeStream(inputStream)
                            val outputStream = ByteArrayOutputStream()
                            // Compress to JPEG at 80% quality — keeps size reasonable
                            originalBitmap.compress(
                                android.graphics.Bitmap.CompressFormat.JPEG,
                                80,
                                outputStream
                            )
                            outputStream.toByteArray()
                        } catch (e: Exception) {
                            null // if image processing fails, skip avatar upload
                        }
                    }

                    vm.updateFullProfile(
                        fullName = fullName.trim(),
                        bio = bio.trim(),
                        country = country.trim(),
                        location = location.trim(),
                        avatarBytes = avatarBytes
                    )
                    onDismiss()
                },
                enabled = !isLoading && fullName.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text("Cancel")
            }
        }
    )
}
// ──────────────────────────────────────────────────────────────────────────────
