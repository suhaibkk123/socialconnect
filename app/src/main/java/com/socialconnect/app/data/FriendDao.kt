package com.socialconnect.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FriendDao {
    @Query("SELECT * FROM friends ORDER BY lastMessageTime DESC")
    fun getAllFriends(): Flow<List<Friend>>
    
    @Query("SELECT * FROM friends WHERE id = :friendId")
    suspend fun getFriend(friendId: String): Friend?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFriend(friend: Friend)
    
    @Query("UPDATE friends SET isFriend = 1 WHERE id = :friendId")
    suspend fun acceptFriend(friendId: String)
}
