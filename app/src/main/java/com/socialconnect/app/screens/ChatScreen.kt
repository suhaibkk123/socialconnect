package com.socialconnect.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.socialconnect.app.MainViewModel
import com.socialconnect.app.data.Message
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * REPLACED: This ChatScreen now uses real Firebase Firestore for messages
 * instead of the previous hardcoded/mock data approach.
 *
 * Key changes from the old implementation:
 * - Messages are loaded via a real-time Firestore listener (getMessagesFlow)
 * - Sending a message writes to Firestore via repo.sendMessage
 * - The chat partner's profile is fetched from Firestore by their email
 * - Messages are marked as "seen" when you open the chat
 *
 * How to reach this screen: navigate("chat/{receiverEmail}")
 * The receiverEmail is the chat partner's Firebase email address.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    navController: NavHostController,
    receiverEmail: String,           // This is the email of the person you're chatting with
    vm: MainViewModel
) {
    val currentUser by vm.currentUserProfile.collectAsState()
    val senderEmail = currentUser?.email ?: return

    // Real-time messages from Firestore
    val messages by vm.repo.getMessagesFlow(senderEmail, receiverEmail)
        .collectAsState(initial = emptyList())

    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Fetch the chat partner's profile so we can show their name and avatar
    var partnerName by remember { mutableStateOf(receiverEmail) }
    var partnerAvatar by remember { mutableStateOf("") }
    var partnerStatus by remember { mutableStateOf("") }

    LaunchedEffect(receiverEmail) {
        // Look up the partner's profile from Firestore
        vm.repo.getUserProfileByEmailStream(receiverEmail)
            .addSnapshotListener { snapshot, _ ->
                val profile = snapshot?.documents?.firstOrNull()?.toObject(
                    com.socialconnect.app.data.UserProfile::class.java
                )
                if (profile != null) {
                    partnerName = profile.fullName.ifBlank { receiverEmail }
                    partnerAvatar = profile.avatarUrl
                    partnerStatus = profile.status
                }
            }

        // Mark the partner's messages as seen when you open the chat
        try {
            vm.repo.markMessagesAsSeen(
                senderEmail = receiverEmail,   // messages sent by them
                receiverEmail = senderEmail    // received by you
            )
        } catch (_: Exception) { /* non-critical, continue */ }
    }

    // Auto-scroll to the latest message whenever a new message arrives
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Chat Header ──────────────────────────────────────────────────────
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Spacer(Modifier.width(4.dp))

                // Partner avatar
                Surface(
                    shape = CircleShape,
                    modifier = Modifier.size(40.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    if (partnerAvatar.isNotEmpty()) {
                        AsyncImage(
                            model = partnerAvatar,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.clip(CircleShape)
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                partnerName.take(1).uppercase(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = partnerName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (partnerStatus.isNotEmpty()) {
                        Text(
                            text = if (partnerStatus == "online") "Online" else "Offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (partnerStatus == "online")
                                Color(0xFF4CAF50)
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // ── Messages List ────────────────────────────────────────────────────
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "No messages yet",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.4f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Say hello to $partnerName! 👋",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(0.3f)
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
            ) {
                items(
                    items = messages,
                    key = { it.id }
                ) { message ->
                    RealChatBubble(
                        message = message,
                        isOwnMessage = message.senderEmail == senderEmail
                    )
                }
            }
        }

        // ── Message Input ────────────────────────────────────────────────────
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(28.dp),
                    placeholder = { Text("Type a message...") },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    )
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        val trimmed = messageText.trim()
                        if (trimmed.isNotBlank()) {
                            val textToSend = trimmed
                            messageText = "" // clear input immediately for snappy UX
                            scope.launch {
                                try {
                                    vm.repo.sendMessage(
                                        senderEmail = senderEmail,
                                        receiverEmail = receiverEmail,
                                        content = textToSend
                                    )
                                } catch (e: Exception) {
                                    // Show error without crashing
                                    messageText = textToSend // restore text if send failed
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                ) {
                    Icon(
                        Icons.Default.Send,
                        contentDescription = "Send",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

// ─── Chat Bubble ──────────────────────────────────────────────────────────────
/**
 * Renders a single message bubble.
 * Your own messages appear on the right in the primary color.
 * The partner's messages appear on the left in a neutral surface color.
 */
@Composable
fun RealChatBubble(message: Message, isOwnMessage: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isOwnMessage) Arrangement.End else Arrangement.Start
    ) {
        Card(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .padding(vertical = 2.dp),
            shape = if (isOwnMessage)
                RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
            else
                RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isOwnMessage)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isOwnMessage) Color.White else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = formatChatTime(message.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = MaterialTheme.typography.bodySmall.fontSize,
                        color = if (isOwnMessage)
                            Color.White.copy(alpha = 0.7f)
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    // Show a small "seen" tick for your own messages
                    if (isOwnMessage && message.isSeen) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "✓✓",
                            fontSize = MaterialTheme.typography.labelSmall.fontSize,
                            color = Color.White.copy(0.9f)
                        )
                    }
                }
            }
        }
    }
}
// ──────────────────────────────────────────────────────────────────────────────

fun formatChatTime(time: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(time))
}
