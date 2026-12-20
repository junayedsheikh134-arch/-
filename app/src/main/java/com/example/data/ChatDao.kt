package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE isSelf = 1 LIMIT 1")
    fun observeSelf(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE isSelf = 0 ORDER BY updatedAtMillis DESC")
    fun observeOthers(): Flow<List<UserProfileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE uid = :uid AND isSelf = 0")
    suspend fun deleteByUid(uid: String)

    @Query("SELECT * FROM user_profiles WHERE isSelf = 1 LIMIT 1")
    suspend fun getSelfOnce(): UserProfileEntity?

    @Query("DELETE FROM user_profiles WHERE isSelf = 1")
    suspend fun deleteSelf()
}

@Dao
interface GroupRoomDao {
    @Query("SELECT * FROM group_rooms ORDER BY createdAtMillis DESC")
    fun observeGroups(): Flow<List<GroupRoomEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(group: GroupRoomEntity)

    @Query("UPDATE group_rooms SET name = :name, avatarPath = :avatarPath WHERE groupId = :groupId")
    suspend fun updateGroupProfile(groupId: String, name: String, avatarPath: String)

    @Query("DELETE FROM group_rooms WHERE groupId = :groupId")
    suspend fun deleteById(groupId: String)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY createdAtMillis ASC")
    fun observeThread(threadId: String): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM chat_messages WHERE threadId = :threadId")
    suspend fun deleteThread(threadId: String)
}

@Dao
interface GroupMembershipDao {
    @Query("SELECT * FROM group_memberships ORDER BY addedAtMillis DESC")
    fun observeAllMemberships(): Flow<List<GroupMembershipEntity>>

    @Query("SELECT * FROM group_memberships WHERE groupId = :groupId ORDER BY addedAtMillis DESC")
    fun observeMembersForGroup(groupId: String): Flow<List<GroupMembershipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addMember(membership: GroupMembershipEntity)

    @Query("DELETE FROM group_memberships WHERE groupId = :groupId AND memberUid = :memberUid")
    suspend fun removeMember(groupId: String, memberUid: String)

    @Query("DELETE FROM group_memberships WHERE groupId = :groupId")
    suspend fun removeAllForGroup(groupId: String)
}
