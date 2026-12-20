package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        GroupMemberEntity::class,
        UserProfileEntity::class,
        GroupRoomEntity::class,
        ChatMessageEntity::class,
        GroupMembershipEntity::class,
        VideoPostEntity::class,
        VideoCommentEntity::class,
        StoryItemEntity::class,
        FollowRelationEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun groupMemberDao(): GroupMemberDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun groupRoomDao(): GroupRoomDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun groupMembershipDao(): GroupMembershipDao
    abstract fun videoPostDao(): VideoPostDao
    abstract fun videoCommentDao(): VideoCommentDao
    abstract fun storyItemDao(): StoryItemDao
    abstract fun followDao(): FollowDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "group_app_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
