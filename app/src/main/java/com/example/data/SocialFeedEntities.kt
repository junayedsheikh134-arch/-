package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_posts")
data class VideoPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorUid: String,
    val authorName: String,
    val authorHandle: String,
    val authorAvatarPath: String = "",
    val caption: String = "",
    val videoFilePath: String,
    val likesCount: Int = 0,
    val isLikedBySelf: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "video_comments")
data class VideoCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val videoId: Long,
    val authorName: String,
    val text: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "story_items")
data class StoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val authorUid: String,
    val authorName: String,
    val authorAvatarPath: String = "",
    val mediaPath: String,
    val isVideo: Boolean = false,
    val caption: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "follow_relations")
data class FollowRelationEntity(
    @PrimaryKey val targetUid: String,
    val targetName: String,
    val followedAtMillis: Long = System.currentTimeMillis()
)
