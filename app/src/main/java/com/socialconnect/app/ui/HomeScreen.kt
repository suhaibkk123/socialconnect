package com.socialconnect.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.draw.scale
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.socialconnect.app.MainViewModel
import com.socialconnect.app.data.Post
import com.socialconnect.app.data.Comment
import com.socialconnect.app.data.UserProfile
import com.socialconnect.app.components.BottomNavigation
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material.ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(vm: MainViewModel, navController: NavHostController) {
    val posts by vm.posts.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()
    val currentUser by vm.currentUserProfile.collectAsState()
    var selectedPost by remember { mutableStateOf<Post?>(null) }
    var localComments by remember { mutableStateOf(mapOf<String, List<Comment>>()) }
    val snackbarHostState = remember { SnackbarHostState() }

    val pullRefreshState = rememberPullRefreshState(
        refreshing = isLoading,
        onRefresh = { vm.loadPosts() }
    )

    LaunchedEffect(Unit) { vm.loadPosts() }

    LaunchedEffect(error) {
        error?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Social Connect",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                actions = {
                    IconButton(onClick = { navController.navigate("notifications") }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                    }
                    IconButton(onClick = { navController.navigate("friends") }) {
                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Messages")
                    }
                }
            )
        },
        bottomBar = { BottomNavigation(navController) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).pullRefresh(pullRefreshState)) {
            if (isLoading && posts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    items(posts, key = { it.id }) { post ->
                        InstagramPostCard(
                            post = post,
                            currentUserEmail = currentUser?.email ?: "",
                            navController = navController,
                            vm = vm,
                            onLike = { vm.toggleLike(post) },
                            onComment = { selectedPost = post }
                        )
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = isLoading,
                state = pullRefreshState,
                modifier = Modifier.align(Alignment.TopCenter),
                backgroundColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            )
        }
    }

    selectedPost?.let { post ->
        CommentsBottomSheet(
            post = post, vm = vm, currentUser = currentUser,
            localCommentsMap = localComments,
            onCommentAdded = { newComment: Comment ->
                val current = localComments[post.id] ?: emptyList()
                localComments = localComments + (post.id to (listOf(newComment) + current))
            },
            onDismiss = { selectedPost = null }
        )
    }
}

@Composable
fun InstagramPostCard(
    post: Post,
    currentUserEmail: String,
    navController: NavController,
    vm: MainViewModel,
    onLike: () -> Unit,
    onComment: () -> Unit
) {
    val isLiked = post.likes.contains(currentUserEmail)
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }

    // ─── Edit Post State ───────────────────────────────────────────────────────
    // Controls whether the edit dialog is shown for this post
    var showEditDialog by remember { mutableStateOf(false) }
    // ──────────────────────────────────────────────────────────────────────────

    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {

        // ── Post Header Row ──────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .fillMaxWidth()
                .clickable {
                    if (post.authorEmail.isNotEmpty()) {
                        navController.navigate("other_profile/${post.authorEmail}")
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                modifier = Modifier.size(34.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (post.authorAvatar.isNotEmpty()) {
                        AsyncImage(
                            model = post.authorAvatar,
                            contentDescription = null,
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            (post.authorName.ifEmpty { "U" }).take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(Modifier.width(10.dp))
            Column {
                Text(post.authorName, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
            }
            Spacer(Modifier.weight(1f))

            // ── Three-dot menu ─────────────────────────────────────────────
            Box {
                IconButton(onClick = { showMenu = true }, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.MoreVert, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {

                    // Show Edit & Delete only for the post author
                    if (post.authorEmail == currentUserEmail) {

                        // ── Edit option (NEW) ──────────────────────────────
                        DropdownMenuItem(
                            text = { Text("Edit Post") },
                            onClick = {
                                showMenu = false
                                showEditDialog = true   // open the edit dialog
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Edit, contentDescription = null)
                            }
                        )

                        // ── Delete option ──────────────────────────────────
                        DropdownMenuItem(
                            text = { Text("Delete Post", color = Color.Red) },
                            onClick = {
                                showMenu = false
                                vm.deletePost(post.id)
                            },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red)
                            }
                        )
                    }

                    DropdownMenuItem(
                        text = { Text("Report") },
                        onClick = { showMenu = false }
                    )
                }
            }
            // ──────────────────────────────────────────────────────────────
        }

        // ── Post Image ───────────────────────────────────────────────────────
        if (post.imageUrl.isNotEmpty()) {
            AsyncImage(
                model = post.imageUrl,
                contentDescription = null,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(post.content, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // ── Action Buttons ───────────────────────────────────────────────────
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val scale by animateFloatAsState(
                targetValue = if (isLiked) 1.2f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "like_scale"
            )
            IconButton(onClick = onLike) {
                Icon(
                    if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) Color.Red else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp).scale(scale)
                )
            }
            IconButton(onClick = onComment) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comment", modifier = Modifier.size(24.dp))
            }
            IconButton(onClick = {
                val sendIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    putExtra(Intent.EXTRA_TEXT, "${post.authorName}: ${post.content}")
                    type = "text/plain"
                }
                context.startActivity(Intent.createChooser(sendIntent, null))
            }) {
                Icon(Icons.Outlined.Send, contentDescription = "Share", modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { }) {
                Icon(Icons.Default.BookmarkBorder, contentDescription = "Save", modifier = Modifier.size(26.dp))
            }
        }

        // ── Likes Count ──────────────────────────────────────────────────────
        val displayLikes = if (post.likes.isNotEmpty()) post.likes.size else post.likeCount
        if (displayLikes > 0) {
            Text(
                "$displayLikes likes",
                modifier = Modifier.padding(horizontal = 14.dp),
                fontWeight = FontWeight.Bold,
                fontSize = 13.5.sp
            )
        }

        // ── Caption ──────────────────────────────────────────────────────────
        if (post.content.isNotEmpty() && post.imageUrl.isNotEmpty()) {
            Text(
                buildAnnotatedString {
                    withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("${post.authorName} ")
                    }
                    append(post.content)
                },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                fontSize = 13.5.sp,
                lineHeight = 18.sp
            )
        }

        // ── Comments Count ───────────────────────────────────────────────────
        if (post.commentCount > 0) {
            Text(
                "View all ${post.commentCount} comments",
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(0.5f),
                fontSize = 13.5.sp
            )
        }

        // ── Timestamp ────────────────────────────────────────────────────────
        Text(
            text = formatTimeAgo(post.createdAt),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
            color = MaterialTheme.colorScheme.onSurface.copy(0.4f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Light
        )

        Spacer(Modifier.height(8.dp))
        Divider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
    }

    // ─── Edit Post Dialog (NEW) ────────────────────────────────────────────────
    // This dialog appears when the user taps "Edit Post" from the three-dot menu.
    // It pre-fills the current content so the user can modify it and save.
    if (showEditDialog) {
        EditPostDialog(
            currentContent = post.content,
            onDismiss = { showEditDialog = false },
            onSave = { newContent ->
                vm.editPost(post.id, newContent)
                showEditDialog = false
            }
        )
    }
    // ──────────────────────────────────────────────────────────────────────────
}

// ─── NEW: Edit Post Dialog ─────────────────────────────────────────────────────
/**
 * A simple AlertDialog that lets the user modify their post text.
 * Shows the current content pre-filled in a multi-line text field.
 * Save button is disabled if the text is blank or unchanged.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPostDialog(
    currentContent: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var editedText by remember { mutableStateOf(currentContent) }
    val hasChanges = editedText.isNotBlank() && editedText != currentContent

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Edit Post", fontWeight = FontWeight.Bold)
        },
        text = {
            OutlinedTextField(
                value = editedText,
                onValueChange = { editedText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp),
                placeholder = { Text("What's on your mind?") },
                maxLines = 8,
                shape = RoundedCornerShape(12.dp)
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(editedText.trim()) },
                enabled = hasChanges
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
// ──────────────────────────────────────────────────────────────────────────────

fun formatTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60000 -> "Just now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> "${diff / 3600000}h ago"
        else -> "${diff / 86400000}d ago"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    post: Post,
    vm: MainViewModel,
    currentUser: UserProfile?,
    localCommentsMap: Map<String, List<Comment>>,
    onCommentAdded: (Comment) -> Unit,
    onDismiss: () -> Unit
) {
    var comments by remember { mutableStateOf(listOf<Comment>()) }
    var commentText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(post.id) {
        comments = vm.repo.getComments(post.id)
        isLoading = false
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        val currentLocalComments = localCommentsMap[post.id] ?: emptyList()
        val allComments = (currentLocalComments + comments)
            .distinctBy { it.id }
            .sortedByDescending { it.createdAt }

        Column(modifier = Modifier.padding(16.dp).fillMaxWidth().navigationBarsPadding()) {
            Text("Comments", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))

            if (isLoading && allComments.isEmpty()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else if (allComments.isEmpty()) {
                Text("No comments yet. Be the first!", color = MaterialTheme.colorScheme.onSurface.copy(0.5f))
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(allComments) { c ->
                        Row {
                            Surface(
                                shape = CircleShape, modifier = Modifier.size(32.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(c.authorName.take(1).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(c.authorName, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                Text(c.content, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Add a comment...") },
                    shape = RoundedCornerShape(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = {
                    if (commentText.isNotBlank() && currentUser != null) {
                        val newComment = Comment(
                            id = java.util.UUID.randomUUID().toString(),
                            postId = post.id,
                            content = commentText,
                            authorName = currentUser.fullName,
                            authorEmail = currentUser.email,
                            authorAvatar = currentUser.avatarUrl,
                            createdAt = System.currentTimeMillis()
                        )
                        onCommentAdded(newComment)
                        scope.launch {
                            vm.repo.addComment(post.id, commentText, currentUser, post.authorEmail)
                        }
                        commentText = ""
                    }
                }) {
                    Icon(Icons.Default.Send, contentDescription = "Send Comment", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
