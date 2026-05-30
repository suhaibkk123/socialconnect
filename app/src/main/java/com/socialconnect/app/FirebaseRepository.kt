package com.socialconnect.app

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.socialconnect.app.data.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

class FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val storage = try {
        // Explicitly using your bucket name from google-services.json
        FirebaseStorage.getInstance("gs://social-connect-18601.firebasestorage.app")
    } catch (e: Exception) {
        null
    }

    val currentUser get() = auth.currentUser

    // AUTH
    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    suspend fun register(email: String, password: String, fullName: String) {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: return
        db.collection("users").document(uid).set(
            UserProfile(
                uid = uid,
                fullName = fullName,
                email = email
            )
        ).await()
    }

    fun logout() = auth.signOut()

    suspend fun resetPassword(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    // USER PROFILE
    fun getUserProfileStream(uid: String) = db.collection("users").document(uid)
    fun getUserProfileByEmailStream(email: String) = db.collection("users").whereEqualTo("email", email)

    suspend fun setUserStatus(uid: String, status: String) {
        db.collection("users").document(uid).update(
            mapOf("status" to status, "lastSeen" to System.currentTimeMillis())
        ).await()
    }

    suspend fun getUserProfile(uid: String): UserProfile? {
        val doc = db.collection("users").document(uid).get().await()
        return doc.toObject(UserProfile::class.java)
    }

    suspend fun updateProfile(uid: String, updates: Map<String, Any>) {
        db.collection("users").document(uid).update(updates).await()
    }

    suspend fun getAllUsers(): List<UserProfile> {
        val snapshot = db.collection("users").get().await()
        return snapshot.toObjects(UserProfile::class.java)
    }

    // POSTS
    suspend fun getPosts(): List<Post> {
        return try {
            val snapshot = db.collection("posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get().await()
            snapshot.toObjects(Post::class.java)
        } catch (e: Exception) {
            val snapshot = db.collection("posts")
                .limit(50)
                .get().await()
            snapshot.toObjects(Post::class.java).sortedByDescending { it.createdAt }
        }
    }

    suspend fun getUserPosts(email: String): List<Post> {
        return try {
            val snapshot = db.collection("posts")
                .whereEqualTo("authorEmail", email)
                .get().await()
            snapshot.toObjects(Post::class.java).sortedByDescending { it.createdAt }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun createPost(content: String, imageUrl: String, user: UserProfile) {
        val id = UUID.randomUUID().toString()
        val timestamp = System.currentTimeMillis()
        db.collection("posts").document(id).set(
            Post(
                id = id,
                content = content,
                imageUrl = imageUrl,
                authorName = user.fullName,
                authorEmail = user.email,
                authorAvatar = user.avatarUrl,
                createdAt = timestamp
            )
        ).await()
    }

    // ─── NEW: Edit Post ───────────────────────────────────────────────────────
    /**
     * Allows the post author to update the text content of an existing post.
     * Only the content field is updated; image and metadata remain unchanged.
     */
    suspend fun editPost(postId: String, newContent: String) {
        db.collection("posts").document(postId)
            .update("content", newContent)
            .await()
    }
    // ──────────────────────────────────────────────────────────────────────────

    suspend fun deletePost(postId: String) {
        db.collection("posts").document(postId).delete().await()
        val comments = db.collection("comments").whereEqualTo("postId", postId).get().await()
        comments.documents.forEach { it.reference.delete() }
    }

    suspend fun toggleLike(post: Post, userEmail: String, userName: String, userAvatar: String) {
        val newLikes = if (post.likes.contains(userEmail))
            post.likes.filter { it != userEmail }
        else
            post.likes + userEmail

        db.collection("posts").document(post.id).update(
            mapOf("likes" to newLikes, "likeCount" to newLikes.size)
        ).await()

        if (!post.likes.contains(userEmail) && post.authorEmail != userEmail) {
            createNotification(
                recipientEmail = post.authorEmail,
                senderName = userName,
                senderEmail = userEmail,
                senderAvatar = userAvatar,
                type = "like",
                postId = post.id,
                message = "$userName liked your post"
            )
        }
    }

    // COMMENTS
    suspend fun getComments(postId: String): List<Comment> {
        val snapshot = db.collection("comments")
            .whereEqualTo("postId", postId)
            .get().await()
        return snapshot.toObjects(Comment::class.java).sortedByDescending { it.createdAt }
    }

    suspend fun addComment(postId: String, content: String, user: UserProfile, postAuthorEmail: String) {
        val id = UUID.randomUUID().toString()
        val timestamp = System.currentTimeMillis()
        db.collection("comments").document(id).set(
            Comment(
                id = id,
                postId = postId,
                content = content,
                authorName = user.fullName,
                authorEmail = user.email,
                authorAvatar = user.avatarUrl,
                createdAt = timestamp
            )
        ).await()

        db.collection("posts").document(postId)
            .update("commentCount", com.google.firebase.firestore.FieldValue.increment(1))
            .await()

        if (postAuthorEmail != user.email) {
            createNotification(
                recipientEmail = postAuthorEmail,
                senderName = user.fullName,
                senderEmail = user.email,
                senderAvatar = user.avatarUrl,
                type = "comment",
                postId = postId,
                message = "${user.fullName} commented on your post"
            )
        }
    }

    suspend fun toggleFollow(currentUserEmail: String, targetUser: UserProfile) {
        val targetUid = targetUser.uid
        val currentUserDoc = db.collection("users").whereEqualTo("email", currentUserEmail).get().await().documents.firstOrNull()
        val currentUserUid = currentUserDoc?.id ?: return

        val isFollowing = targetUser.followers.contains(currentUserEmail)

        val newFollowers = if (isFollowing) targetUser.followers - currentUserEmail else targetUser.followers + currentUserEmail
        db.collection("users").document(targetUid).update("followers", newFollowers).await()

        val currentFollowing = (currentUserDoc?.get("following") as? List<String>) ?: emptyList()
        val newFollowing = if (isFollowing) currentFollowing - targetUser.email else currentFollowing + targetUser.email
        db.collection("users").document(currentUserUid).update("following", newFollowing).await()
    }

    // ─── MESSAGING (Real Firebase, replaces the mock implementation) ──────────

    /**
     * Sends a real message to Firestore.
     * We use a consistent chatId so both participants can query the same collection.
     * The chatId is the two emails sorted alphabetically and joined with "_" — this
     * guarantees the same ID no matter who initiates the chat.
     */
    suspend fun sendMessage(senderEmail: String, receiverEmail: String, content: String) {
        val id = UUID.randomUUID().toString()
        val chatId = buildChatId(senderEmail, receiverEmail)
        db.collection("chats").document(chatId)
            .collection("messages").document(id).set(
                Message(
                    id = id,
                    chatId = chatId,
                    senderEmail = senderEmail,
                    receiverEmail = receiverEmail,
                    content = content,
                    isSeen = false,
                    timestamp = System.currentTimeMillis(),
                    createdAt = System.currentTimeMillis()
                )
            ).await()
    }

    /**
     * Returns a real-time Flow of messages between two users, ordered oldest-first.
     * This replaces the old mock list in ChatScreen.
     */
    fun getMessagesFlow(user1: String, user2: String): Flow<List<Message>> = callbackFlow {
        val chatId = buildChatId(user1, user2)
        val listener = db.collection("chats").document(chatId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                val msgs = snapshot?.toObjects(Message::class.java) ?: emptyList()
                trySend(msgs)
            }
        awaitClose { listener.remove() }
    }

    /**
     * Marks all messages from a specific sender as seen.
     * Called when you open a chat so the sender knows their messages were read.
     */
    suspend fun markMessagesAsSeen(senderEmail: String, receiverEmail: String) {
        val chatId = buildChatId(senderEmail, receiverEmail)
        val snapshot = db.collection("chats").document(chatId)
            .collection("messages")
            .whereEqualTo("senderEmail", senderEmail)
            .whereEqualTo("isSeen", false)
            .get().await()

        snapshot.documents.forEach { doc ->
            doc.reference.update("isSeen", true)
        }
    }

    // Legacy method kept for compatibility — now unused, replaced by getMessagesFlow
    fun getMessages(user1: String, user2: String) =
        db.collection("messages")
            .whereIn("senderEmail", listOf(user1, user2))
            .orderBy("createdAt", Query.Direction.ASCENDING)

    /** Builds a deterministic chat room ID from two email addresses. */
    private fun buildChatId(email1: String, email2: String): String {
        return listOf(email1, email2).sorted().joinToString("_")
    }

    // ──────────────────────────────────────────────────────────────────────────

    suspend fun getNotifications(email: String): List<AppNotification> {
        val snapshot = db.collection("notifications")
            .whereEqualTo("recipientEmail", email)
            .get().await()
        return snapshot.toObjects(AppNotification::class.java).sortedByDescending { it.createdAt }
    }

    suspend fun markAllNotificationsRead(email: String) {
        val snapshot = db.collection("notifications")
            .whereEqualTo("recipientEmail", email)
            .whereEqualTo("isRead", false)
            .get().await()
        snapshot.documents.forEach { it.reference.update("isRead", true) }
    }

    private suspend fun createNotification(
        recipientEmail: String, senderName: String, senderEmail: String,
        senderAvatar: String, type: String, postId: String, message: String
    ) {
        val id = UUID.randomUUID().toString()
        val time = System.currentTimeMillis()
        db.collection("notifications").document(id).set(
            AppNotification(
                id = id,
                recipientEmail = recipientEmail,
                senderName = senderName,
                senderEmail = senderEmail,
                senderAvatar = senderAvatar,
                type = type,
                postId = postId,
                message = message,
                isRead = false,
                timestamp = time,
                createdAt = time
            )
        ).await()
    }

    // IMAGE UPLOAD
    suspend fun uploadImage(imageBytes: ByteArray): String {
        val s = storage ?: throw Exception("Firebase Storage not initialized.")
        return try {
            val fileName = "posts/${UUID.randomUUID()}.jpg"
            val ref = s.reference.child(fileName)
            ref.putBytes(imageBytes).await()
            ref.downloadUrl.await().toString()
        } catch (e: Exception) {
            throw Exception("Storage Error: ${e.message}")
        }
    }

    // ─── NEW: Upload Avatar ───────────────────────────────────────────────────
    /**
     * Uploads a profile picture to Firebase Storage under "avatars/" folder
     * and returns the public download URL.
     */
    suspend fun uploadAvatar(uid: String, imageBytes: ByteArray): String {
        val s = storage ?: throw Exception("Firebase Storage not initialized.")
        return try {
            val fileName = "avatars/$uid.jpg"
            val ref = s.reference.child(fileName)
            ref.putBytes(imageBytes).await()
            ref.downloadUrl.await().toString()
        } catch (e: Exception) {
            throw Exception("Avatar upload failed: ${e.message}")
        }
    }
    // ──────────────────────────────────────────────────────────────────────────
}
