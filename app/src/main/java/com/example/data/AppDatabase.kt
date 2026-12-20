package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
        private const val CREATE_GROUP_MEMBERS_SQL =
            "CREATE TABLE IF NOT EXISTS `group_members` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fullName` TEXT NOT NULL, `email` TEXT NOT NULL, `groupName` TEXT NOT NULL, `role` TEXT NOT NULL, `interestsCsv` TEXT NOT NULL, `joinedAtMillis` INTEGER NOT NULL)"
        private const val CREATE_USER_PROFILES_SQL =
            "CREATE TABLE IF NOT EXISTS `user_profiles` (`uid` TEXT NOT NULL, `displayName` TEXT NOT NULL, `handleId` TEXT NOT NULL, `phoneNumber` TEXT NOT NULL, `avatarPath` TEXT NOT NULL, `isSelf` INTEGER NOT NULL, `isPhoneVerified` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`uid`))"
        private const val CREATE_GROUP_ROOMS_SQL =
            "CREATE TABLE IF NOT EXISTS `group_rooms` (`groupId` TEXT NOT NULL, `name` TEXT NOT NULL, `avatarPath` TEXT NOT NULL, `createdByName` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`groupId`))"
        private const val CREATE_CHAT_MESSAGES_SQL =
            "CREATE TABLE IF NOT EXISTS `chat_messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `threadId` TEXT NOT NULL, `senderName` TEXT NOT NULL, `isFromSelf` INTEGER NOT NULL, `text` TEXT NOT NULL, `voiceFilePath` TEXT NOT NULL, `voiceDurationSec` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL)"
        private const val CREATE_GROUP_MEMBERSHIPS_SQL =
            "CREATE TABLE IF NOT EXISTS `group_memberships` (`groupId` TEXT NOT NULL, `memberUid` TEXT NOT NULL, `memberName` TEXT NOT NULL, `memberHandle` TEXT NOT NULL, `memberAvatarPath` TEXT NOT NULL, `memberPhone` TEXT NOT NULL, `addedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`groupId`, `memberUid`))"
        private const val CREATE_VIDEO_POSTS_SQL =
            "CREATE TABLE IF NOT EXISTS `video_posts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `authorUid` TEXT NOT NULL, `authorName` TEXT NOT NULL, `authorHandle` TEXT NOT NULL, `authorAvatarPath` TEXT NOT NULL, `caption` TEXT NOT NULL, `videoFilePath` TEXT NOT NULL, `likesCount` INTEGER NOT NULL, `isLikedBySelf` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL)"
        private const val CREATE_VIDEO_COMMENTS_SQL =
            "CREATE TABLE IF NOT EXISTS `video_comments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoId` INTEGER NOT NULL, `authorName` TEXT NOT NULL, `text` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL)"
        private const val CREATE_STORY_ITEMS_SQL =
            "CREATE TABLE IF NOT EXISTS `story_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `authorUid` TEXT NOT NULL, `authorName` TEXT NOT NULL, `authorAvatarPath` TEXT NOT NULL, `mediaPath` TEXT NOT NULL, `isVideo` INTEGER NOT NULL, `caption` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL)"
        private const val CREATE_FOLLOW_RELATIONS_SQL =
            "CREATE TABLE IF NOT EXISTS `follow_relations` (`targetUid` TEXT NOT NULL, `targetName` TEXT NOT NULL, `followedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`targetUid`))"

        private fun ensureAllTables(db: SupportSQLiteDatabase) {
            db.execSQL(CREATE_GROUP_MEMBERS_SQL)
            db.execSQL(CREATE_USER_PROFILES_SQL)
            db.execSQL(CREATE_GROUP_ROOMS_SQL)
            db.execSQL(CREATE_CHAT_MESSAGES_SQL)
            db.execSQL(CREATE_GROUP_MEMBERSHIPS_SQL)
            db.execSQL(CREATE_VIDEO_POSTS_SQL)
            db.execSQL(CREATE_VIDEO_COMMENTS_SQL)
            db.execSQL(CREATE_STORY_ITEMS_SQL)
            db.execSQL(CREATE_FOLLOW_RELATIONS_SQL)
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(CREATE_GROUP_MEMBERSHIPS_SQL)
            }
        }

        val MIGRATION_3_5 = object : Migration(3, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureAllTables(db)
            }
        }

        val MIGRATION_2_5 = object : Migration(2, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureAllTables(db)
            }
        }

        val MIGRATION_1_5 = object : Migration(1, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureAllTables(db)
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "group_app_database"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_3_5, MIGRATION_2_5, MIGRATION_1_5)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
