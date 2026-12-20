package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VideoPostDao {
    @Query("SELECT * FROM video_posts ORDER BY createdAtMillis DESC")
    fun observeAllVideos(): Flow<List<VideoPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(post: VideoPostEntity): Long

    @Query("UPDATE video_posts SET isLikedBySelf = :liked, likesCount = :count WHERE id = :id")
    suspend fun updateLike(id: Long, liked: Boolean, count: Int)

    @Query("DELETE FROM video_posts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface VideoCommentDao {
    @Query("SELECT * FROM video_comments ORDER BY createdAtMillis ASC")
    fun observeAllComments(): Flow<List<VideoCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comment: VideoCommentEntity): Long

    @Query("DELETE FROM video_comments WHERE videoId = :videoId")
    suspend fun deleteForVideo(videoId: Long)
}

@Dao
interface StoryItemDao {
    @Query("SELECT * FROM story_items ORDER BY createdAtMillis DESC")
    fun observeAllStories(): Flow<List<StoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(story: StoryItemEntity): Long

    @Query("DELETE FROM story_items WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface FollowDao {
    @Query("SELECT * FROM follow_relations ORDER BY followedAtMillis DESC")
    fun observeAllFollows(): Flow<List<FollowRelationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun follow(relation: FollowRelationEntity)

    @Query("DELETE FROM follow_relations WHERE targetUid = :targetUid")
    suspend fun unfollow(targetUid: String)
}
