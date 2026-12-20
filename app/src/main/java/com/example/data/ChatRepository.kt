package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class ChatRepository(
    private val userDao: UserProfileDao,
    private val groupDao: GroupRoomDao,
    private val messageDao: ChatMessageDao,
    private val membershipDao: GroupMembershipDao
) {
    val selfProfile: Flow<UserProfileEntity?> = userDao.observeSelf()
    val people: Flow<List<UserProfileEntity>> = userDao.observeOthers()
    val groups: Flow<List<GroupRoomEntity>> = groupDao.observeGroups()
    val allMessages: Flow<List<ChatMessageEntity>> = messageDao.observeAll()
    val allMemberships: Flow<List<GroupMembershipEntity>> = membershipDao.observeAllMemberships()

    fun observeMessages(threadId: String): Flow<List<ChatMessageEntity>> =
        messageDao.observeThread(threadId)

    suspend fun saveSelfProfile(
        displayName: String,
        handleId: String,
        phoneNumber: String,
        avatarPath: String,
        isPhoneVerified: Boolean = false
    ) {
        val normalizedId = normalizeHandle(handleId)
        userDao.upsert(
            UserProfileEntity(
                uid = SELF_UID,
                displayName = displayName.trim(),
                handleId = normalizedId,
                phoneNumber = phoneNumber.trim(),
                avatarPath = avatarPath,
                isSelf = true,
                isPhoneVerified = isPhoneVerified,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun signOutSelf() {
        val current = userDao.getSelfOnce()
        if (current != null && (current.displayName.isNotBlank() || current.handleId.isNotBlank())) {
            val archiveUid = "acct_${normalizeHandle(current.handleId).ifBlank { UUID.randomUUID().toString().take(8) }}"
            userDao.upsert(
                current.copy(
                    uid = archiveUid,
                    isSelf = false,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
        userDao.deleteSelf()
    }

    suspend fun addOrUpdatePerson(
        existingUid: String? = null,
        displayName: String,
        handleId: String,
        phoneNumber: String,
        avatarPath: String
    ): UserProfileEntity {
        val entity = UserProfileEntity(
            uid = existingUid ?: "user_${UUID.randomUUID().toString().take(8)}",
            displayName = displayName.trim(),
            handleId = normalizeHandle(handleId),
            phoneNumber = phoneNumber.trim(),
            avatarPath = avatarPath,
            isSelf = false,
            updatedAtMillis = System.currentTimeMillis()
        )
        userDao.upsert(entity)
        return entity
    }

    suspend fun removePerson(uid: String) {
        userDao.deleteByUid(uid)
        messageDao.deleteThread(directThreadId(uid))
    }

    suspend fun createGroup(name: String, createdByName: String): GroupRoomEntity {
        val entity = GroupRoomEntity(
            groupId = "grp_${UUID.randomUUID().toString().take(8)}",
            name = name.trim(),
            createdByName = createdByName.trim(),
            createdAtMillis = System.currentTimeMillis()
        )
        groupDao.upsert(entity)
        return entity
    }

    suspend fun updateGroupInfo(groupId: String, name: String, avatarPath: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        groupDao.updateGroupProfile(groupId = groupId, name = trimmed, avatarPath = avatarPath)
    }

    suspend fun removeGroup(groupId: String) {
        groupDao.deleteById(groupId)
        messageDao.deleteThread(groupThreadId(groupId))
        membershipDao.removeAllForGroup(groupId)
    }

    suspend fun addExistingUserToGroup(groupId: String, user: UserProfileEntity) {
        membershipDao.addMember(
            GroupMembershipEntity(
                groupId = groupId,
                memberUid = user.uid,
                memberName = user.displayName,
                memberHandle = user.handleId,
                memberAvatarPath = user.avatarPath,
                memberPhone = user.phoneNumber
            )
        )
    }

    suspend fun addAllPeopleToGroup(groupId: String, users: List<UserProfileEntity>) {
        users.forEach { user ->
            addExistingUserToGroup(groupId, user)
        }
    }

    suspend fun createAndAddPersonToGroup(
        groupId: String,
        displayName: String,
        handleId: String,
        phoneNumber: String,
        avatarPath: String = ""
    ): UserProfileEntity {
        val person = addOrUpdatePerson(
            displayName = displayName,
            handleId = handleId,
            phoneNumber = phoneNumber,
            avatarPath = avatarPath
        )
        addExistingUserToGroup(groupId, person)
        return person
    }

    suspend fun removeMemberFromGroup(groupId: String, memberUid: String) {
        membershipDao.removeMember(groupId, memberUid)
    }

    suspend fun sendTextMessage(threadId: String, senderName: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        messageDao.insert(
            ChatMessageEntity(
                threadId = threadId,
                senderName = senderName,
                isFromSelf = true,
                text = trimmed,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun sendVoiceMessage(
        threadId: String,
        senderName: String,
        filePath: String,
        durationSec: Int
    ) {
        messageDao.insert(
            ChatMessageEntity(
                threadId = threadId,
                senderName = senderName,
                isFromSelf = true,
                voiceFilePath = filePath,
                voiceDurationSec = durationSec.coerceAtLeast(1),
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteMessage(id: Long) {
        messageDao.deleteById(id)
    }

    private fun normalizeHandle(raw: String): String =
        raw.trim().removePrefix("@").replace("\\s+".toRegex(), "_").lowercase()

    companion object {
        const val SELF_UID = "self_profile"
        fun directThreadId(uid: String): String = "dm:$uid"
        fun groupThreadId(groupId: String): String = "group:$groupId"
    }
}
