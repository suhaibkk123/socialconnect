package com.socialconnect.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// POST
@Entity(tableName = "posts")
data class Post(
    @PrimaryKey val id: String = "",
    val content: String = "",
    val imageUrl: String = "",
    val authorName: String = "",
    val authorEmail: String = "",
    val authorAvatar: String = "",
    val likes: List<String> = emptyList(),
    val likeCount: Int = 0,
    val commentCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

// COMMENT
@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey val id: String = "",
    val postId: String = "",
    val content: String = "",
    val authorName: String = "",
    val authorEmail: String = "",
    val authorAvatar: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// FRIEND
@Entity(tableName = "friends")
data class Friend(
    @PrimaryKey val id: String,
    val username: String,
    val profilePic: String,
    val status: String,
    val isFriend: Boolean = false,
    val lastMessage: String = "",
    val lastMessageTime: Long = 0L
)

// MESSAGE
@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val id: String = "",
    val chatId: String = "", // Added back for compatibility with MessageDao
    val senderEmail: String = "",
    val receiverEmail: String = "",
    val content: String = "",
    val isSeen: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis() // Added field for Firestore mapping
)

// USER PROFILE
@Entity(tableName = "users")
data class UserProfile(
    @PrimaryKey val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val avatarUrl: String = "",
    val bio: String = "",
    val country: String = "",
    val location: String = "",
    val status: String = "offline", // "online" or "offline"
    val lastSeen: Long = System.currentTimeMillis(),
    val followers: List<String> = emptyList(),
    val following: List<String> = emptyList()
)

// NOTIFICATION
@Entity(tableName = "notifications")
data class AppNotification(
    @PrimaryKey val id: String = "",
    val recipientEmail: String = "",
    val senderName: String = "",
    val senderEmail: String = "",
    val senderAvatar: String = "",
    val type: String = "",
    val postId: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis() // Added field for Firestore mapping
)

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }
}
