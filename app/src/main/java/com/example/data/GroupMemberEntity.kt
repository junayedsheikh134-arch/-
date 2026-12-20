package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "group_members")
data class GroupMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val fullName: String,
    val email: String,
    val groupName: String,
    val role: String,
    val interestsCsv: String,
    val joinedAtMillis: Long = System.currentTimeMillis()
) {
    val interests: List<String>
        get() = if (interestsCsv.isBlank()) emptyList() else interestsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
