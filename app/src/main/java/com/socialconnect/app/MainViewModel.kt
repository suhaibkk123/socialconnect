package com.socialconnect.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.socialconnect.app.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    val repo = FirebaseRepository()

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts

    private val _currentUserProfile = MutableStateFlow<UserProfile?>(null)
    val currentUserProfile: StateFlow<UserProfile?> = _currentUserProfile

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode

    fun toggleDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    private val _allUsers = MutableStateFlow<List<UserProfile>>(emptyList())
    val allUsers: StateFlow<List<UserProfile>> = _allUsers

    fun loadAllUsers() = viewModelScope.launch {
        try {
            val users = repo.getAllUsers()
            if (users.isEmpty()) {
                _allUsers.value = listOf(
                    UserProfile(uid = "1", fullName = "Sarah Wilson", email = "sarah@example.com", avatarUrl = "https://images.unsplash.com/photo-1494790108755-2616b612b786?w=150", bio = "Adventure seeker & photographer 📸"),
                    UserProfile(uid = "2", fullName = "Alex Johnson", email = "alex@example.com", avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150", bio = "Tech enthusiast | Coffee lover ☕"),
                    UserProfile(uid = "3", fullName = "Emma Davis", email = "emma@example.com", avatarUrl = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=150", bio = "Graphic Designer | Art Lover 🎨"),
                    UserProfile(uid = "4", fullName = "Chris Miller", email = "chris@example.com", avatarUrl = "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150", bio = "Fitness freak | Traveler ✈️"),
                    UserProfile(uid = "5", fullName = "Olivia Taylor", email = "olivia@example.com", avatarUrl = "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150", bio = "Foodie | Blogger 🍕")
                )
            } else {
                _allUsers.value = users
            }
        } catch (e: Exception) {
            _error.value = "Failed to load users: ${e.message}"
        }
    }

    fun toggleFollow(targetUser: UserProfile) = viewModelScope.launch {
        val currentUser = _currentUserProfile.value ?: return@launch
        try {
            repo.toggleFollow(currentUser.email, targetUser)
            loadCurrentUser()
            loadAllUsers()
        } catch (e: Exception) {
            _error.value = e.message
        }
    }

    fun sendMessage(receiverEmail: String, content: String) = viewModelScope.launch {
        val sender = _currentUserProfile.value ?: return@launch
        try {
            repo.sendMessage(sender.email, receiverEmail, content)
        } catch (e: Exception) {
            _error.value = e.message
        }
    }

    fun loadCurrentUser() = viewModelScope.launch {
        val uid = repo.currentUser?.uid ?: return@launch
        repo.getUserProfileStream(uid).addSnapshotListener { snapshot, _ ->
            val profile = snapshot?.toObject(UserProfile::class.java)
            if (profile != _currentUserProfile.value) {
                _currentUserProfile.value = profile
                loadPosts()
            }
        }
    }

    fun loadPosts() = viewModelScope.launch {
        _isLoading.value = true
        try {
            val remotePosts = repo.getPosts()
            if (remotePosts.isEmpty()) {
                val samplePosts = listOf(
                    Post(id = "sample_1", content = "Beautiful sunset at the beach! 🌅", authorName = "Traveler Sarah", imageUrl = "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?q=80&w=1000", likes = List(125) { "user$it@example.com" }, likeCount = 125, commentCount = 12, createdAt = System.currentTimeMillis() - 3600000),
                    Post(id = "sample_2", content = "Working on some new designs today. 🎨", authorName = "Emma Creative", imageUrl = "https://images.unsplash.com/photo-1558655146-d09347e92766?q=80&w=1000", likes = List(89) { "user$it@example.com" }, likeCount = 89, commentCount = 5, createdAt = System.currentTimeMillis() - 7200000),
                    Post(id = "sample_3", content = "Best coffee in town! ☕", authorName = "Alex Foodie", imageUrl = "https://images.unsplash.com/photo-1495474472287-4d71bcdd2085?q=80&w=1000", likes = List(210) { "user$it@example.com" }, likeCount = 210, commentCount = 18, createdAt = System.currentTimeMillis() - 10800000)
                )
                _posts.value = samplePosts
            } else {
                _posts.value = remotePosts.sortedByDescending { it.createdAt }
            }
        } catch (e: Exception) {
            _error.value = "Failed to load feed: ${e.message}"
        }
        _isLoading.value = false
    }

    fun toggleLike(post: Post) = viewModelScope.launch {
        val user = _currentUserProfile.value ?: return@launch
        val currentPosts = _posts.value.toMutableList()
        val index = currentPosts.indexOfFirst { it.id == post.id }
        if (index != -1) {
            val p = currentPosts[index]
            val newLikes = if (p.likes.contains(user.email))
                p.likes.filter { it != user.email }
            else
                p.likes + user.email
            currentPosts[index] = p.copy(likes = newLikes)
            _posts.value = currentPosts
        }
        try {
            if (!post.id.startsWith("sample_")) {
                repo.toggleLike(post, user.email, user.fullName, user.avatarUrl)
            }
        } catch (e: Exception) {
            _error.value = "Failed to like post: ${e.message}"
            loadPosts()
        }
    }

    fun createPost(content: String, imageBytes: ByteArray?) = viewModelScope.launch {
        val user = _currentUserProfile.value ?: return@launch
        _isLoading.value = true
        try {
            val imageUrl = if (imageBytes != null) repo.uploadImage(imageBytes) else ""
            repo.createPost(content, imageUrl, user)
            loadPosts()
        } catch (e: Exception) {
            _error.value = "Upload failed: ${e.message}"
        }
        _isLoading.value = false
    }

    // ─── NEW: Edit Post ───────────────────────────────────────────────────────
    /**
     * Updates only the text content of an existing post in Firestore,
     * then applies an optimistic local update so the UI reflects the change
     * immediately without waiting for a full reload.
     */
    fun editPost(postId: String, newContent: String) = viewModelScope.launch {
        // Optimistic UI update — user sees the change instantly
        val currentPosts = _posts.value.toMutableList()
        val index = currentPosts.indexOfFirst { it.id == postId }
        if (index != -1) {
            currentPosts[index] = currentPosts[index].copy(content = newContent)
            _posts.value = currentPosts
        }
        try {
            if (!postId.startsWith("sample_")) {
                repo.editPost(postId, newContent)
            }
        } catch (e: Exception) {
            _error.value = "Failed to edit post: ${e.message}"
            loadPosts() // revert on failure
        }
    }
    // ──────────────────────────────────────────────────────────────────────────

    fun deletePost(postId: String) = viewModelScope.launch {
        try {
            if (postId.startsWith("sample_")) {
                _posts.value = _posts.value.filter { it.id != postId }
            } else {
                repo.deletePost(postId)
                loadPosts()
            }
        } catch (e: Exception) {
            _error.value = "Failed to delete post: ${e.message}"
        }
    }

    // ─── UPDATED: updateProfile now supports name + avatar ────────────────────
    /**
     * Original method kept for backward compatibility.
     * Updates bio, country and location in Firestore.
     */
    fun updateProfile(bio: String, country: String, location: String) = viewModelScope.launch {
        val uid = repo.currentUser?.uid ?: return@launch
        _isLoading.value = true
        try {
            repo.updateProfile(uid, mapOf("bio" to bio, "country" to country, "location" to location))
            loadCurrentUser()
        } catch (e: Exception) {
            _error.value = e.message
        }
        _isLoading.value = false
    }

    /**
     * NEW: Full profile update that also supports changing the display name
     * and uploading a new profile picture.
     *
     * @param fullName  The user's display name.
     * @param bio       Short bio text.
     * @param country   Country string.
     * @param location  City / location string.
     * @param avatarBytes Raw JPEG bytes of the new avatar, or null if unchanged.
     */
    fun updateFullProfile(
        fullName: String,
        bio: String,
        country: String,
        location: String,
        avatarBytes: ByteArray?
    ) = viewModelScope.launch {
        val uid = repo.currentUser?.uid ?: return@launch
        _isLoading.value = true
        try {
            val updates = mutableMapOf<String, Any>(
                "fullName" to fullName,
                "bio" to bio,
                "country" to country,
                "location" to location
            )
            // Upload avatar first if a new image was selected
            if (avatarBytes != null) {
                val avatarUrl = repo.uploadAvatar(uid, avatarBytes)
                updates["avatarUrl"] = avatarUrl
            }
            repo.updateProfile(uid, updates)
            loadCurrentUser()
        } catch (e: Exception) {
            _error.value = "Profile update failed: ${e.message}"
        }
        _isLoading.value = false
    }
    // ──────────────────────────────────────────────────────────────────────────

    fun markNotificationsRead() = viewModelScope.launch {
        val email = _currentUserProfile.value?.email ?: return@launch
        repo.markAllNotificationsRead(email)
        loadNotifications()
    }

    fun loadNotifications() = viewModelScope.launch {
        val email = _currentUserProfile.value?.email ?: return@launch
        _notifications.value = repo.getNotifications(email)
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) = viewModelScope.launch {
        _isLoading.value = true
        _error.value = null
        try {
            repo.login(email, password)
            loadCurrentUser()
            repo.currentUser?.uid?.let { repo.setUserStatus(it, "online") }
            onSuccess()
        } catch (e: Exception) {
            _error.value = e.message
        }
        _isLoading.value = false
    }

    fun register(email: String, password: String, fullName: String, onSuccess: () -> Unit) = viewModelScope.launch {
        _isLoading.value = true
        _error.value = null
        try {
            repo.register(email, password, fullName)
            loadCurrentUser()
            onSuccess()
        } catch (e: Exception) {
            _error.value = e.message
        }
        _isLoading.value = false
    }

    fun logout(onLogout: () -> Unit) {
        val uid = repo.currentUser?.uid
        viewModelScope.launch {
            uid?.let { repo.setUserStatus(it, "offline") }
            repo.logout()
            _currentUserProfile.value = null
            onLogout()
        }
    }

    fun resetPassword(email: String, onSuccess: () -> Unit) = viewModelScope.launch {
        _isLoading.value = true
        try {
            repo.resetPassword(email)
            onSuccess()
        } catch (e: Exception) {
            _error.value = e.message
        }
        _isLoading.value = false
    }
}
