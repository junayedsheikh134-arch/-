package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val uid: String,
    val displayName: String,
    val handleId: String,
    val phoneNumber: String = "",
    val avatarPath: String = "",
    val isSelf: Boolean = false,
    val isPhoneVerified: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "group_rooms")
data class GroupRoomEntity(
    @PrimaryKey val groupId: String,
    val name: String,
    val avatarPath: String = "",
    val createdByName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val threadId: String,
    val senderName: String,
    val isFromSelf: Boolean,
    val text: String = "",
    val voiceFilePath: String = "",
    val voiceDurationSec: Int = 0,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val isVoice: Boolean
        get() = voiceFilePath.isNotBlank()
}

@Entity(
    tableName = "group_memberships",
    primaryKeys = ["groupId", "memberUid"]
)
data class GroupMembershipEntity(
    val groupId: String,
    val memberUid: String,
    val memberName: String,
    val memberHandle: String,
    val memberAvatarPath: String = "",
    val memberPhone: String = "",
    val addedAtMillis: Long = System.currentTimeMillis()
)
