package com.example.data

import kotlinx.coroutines.flow.Flow

class GroupMemberRepository(private val dao: GroupMemberDao) {
    val members: Flow<List<GroupMemberEntity>> = dao.observeMembers()

    suspend fun joinGroup(
        fullName: String,
        email: String,
        groupName: String,
        role: String,
        interests: List<String>
    ): GroupMemberEntity {
        val entity = GroupMemberEntity(
            fullName = fullName.trim(),
            email = email.trim(),
            groupName = groupName,
            role = role,
            interestsCsv = interests.joinToString(",")
        )
        val newId = dao.insertMember(entity)
        return entity.copy(id = newId)
    }

    suspend fun removeMember(id: Long) {
        dao.deleteMemberById(id)
    }
}
