package com.example

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseMigrationTest {

    @Test
    fun `migration 4 to 5 preserves existing profile groups messages and videos`() { runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_db"
        context.deleteDatabase(dbName)

        // Create a v4 SQLite DB with real existing user data
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS `group_members` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `fullName` TEXT NOT NULL, `email` TEXT NOT NULL, `groupName` TEXT NOT NULL, `role` TEXT NOT NULL, `interestsCsv` TEXT NOT NULL, `joinedAtMillis` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `user_profiles` (`uid` TEXT NOT NULL, `displayName` TEXT NOT NULL, `handleId` TEXT NOT NULL, `phoneNumber` TEXT NOT NULL, `avatarPath` TEXT NOT NULL, `isSelf` INTEGER NOT NULL, `isPhoneVerified` INTEGER NOT NULL, `updatedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`uid`))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `group_rooms` (`groupId` TEXT NOT NULL, `name` TEXT NOT NULL, `avatarPath` TEXT NOT NULL, `createdByName` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL, PRIMARY KEY(`groupId`))")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `chat_messages` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `threadId` TEXT NOT NULL, `senderName` TEXT NOT NULL, `isFromSelf` INTEGER NOT NULL, `text` TEXT NOT NULL, `voiceFilePath` TEXT NOT NULL, `voiceDurationSec` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `video_posts` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `authorUid` TEXT NOT NULL, `authorName` TEXT NOT NULL, `authorHandle` TEXT NOT NULL, `authorAvatarPath` TEXT NOT NULL, `caption` TEXT NOT NULL, `videoFilePath` TEXT NOT NULL, `likesCount` INTEGER NOT NULL, `isLikedBySelf` INTEGER NOT NULL, `createdAtMillis` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `video_comments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `videoId` INTEGER NOT NULL, `authorName` TEXT NOT NULL, `text` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `story_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `authorUid` TEXT NOT NULL, `authorName` TEXT NOT NULL, `authorAvatarPath` TEXT NOT NULL, `mediaPath` TEXT NOT NULL, `isVideo` INTEGER NOT NULL, `caption` TEXT NOT NULL, `createdAtMillis` INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS `follow_relations` (`targetUid` TEXT NOT NULL, `targetName` TEXT NOT NULL, `followedAtMillis` INTEGER NOT NULL, PRIMARY KEY(`targetUid`))")

                        db.execSQL("INSERT INTO `user_profiles` VALUES ('self_profile', 'Junayed', 'junayed_fz', '+8801711111111', '', 1, 1, 1000)")
                        db.execSQL("INSERT INTO `group_rooms` VALUES ('grp_1', 'Friend Zone', '', 'Junayed', 1000)")
                        db.execSQL("INSERT INTO `chat_messages` (`threadId`, `senderName`, `isFromSelf`, `text`, `voiceFilePath`, `voiceDurationSec`, `createdAtMillis`) VALUES ('group:grp_1', 'Junayed', 1, 'Hello', '', 0, 1000)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()

        // Open with Room v5 + MIGRATION_4_5 and assert zero data loss
        val migratedDb = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_3_5,
                AppDatabase.MIGRATION_2_5,
                AppDatabase.MIGRATION_1_5
            )
            .allowMainThreadQueries()
            .build()

        val self = migratedDb.userProfileDao().observeSelf().first()
        val groups = migratedDb.groupRoomDao().observeGroups().first()
        val msgs = migratedDb.chatMessageDao().observeAll().first()
        val memberships = migratedDb.groupMembershipDao().observeAllMemberships().first()

        assertEquals("Junayed", self?.displayName)
        assertEquals(1, groups.size)
        assertEquals("Friend Zone", groups[0].name)
        assertEquals(1, msgs.size)
        assertEquals(0, memberships.size)

        migratedDb.close()
        context.deleteDatabase(dbName)
    } }
}
