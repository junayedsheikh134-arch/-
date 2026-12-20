package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ChatMessageEntity
import com.example.data.ChatRepository
import com.example.data.GroupMembershipEntity
import com.example.data.GroupRoomEntity
import com.example.data.UserProfileEntity
import com.example.util.AvatarStorage
import com.example.util.LocalDemoOtpService
import com.example.util.OtpChallenge
import com.example.util.PhoneOtpService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface ActiveChat {
    val threadId: String
    val title: String
    val subtitle: String
    val avatarPath: String
    val phoneNumber: String

    data class Direct(val user: UserProfileEntity) : ActiveChat {
        override val threadId: String = ChatRepository.directThreadId(user.uid)
        override val title: String = user.displayName
        override val subtitle: String = "@${user.handleId}"
        override val avatarPath: String = user.avatarPath
        override val phoneNumber: String = user.phoneNumber
    }

    data class Group(val group: GroupRoomEntity) : ActiveChat {
        override val threadId: String = ChatRepository.groupThreadId(group.groupId)
        override val title: String = group.name
        override val subtitle: String = "গ্রুপ চ্যাট"
        override val avatarPath: String = group.avatarPath
        override val phoneNumber: String = ""
    }
}

data class ActiveCall(
    val displayName: String,
    val handleOrLabel: String,
    val avatarPath: String,
    val phoneNumber: String
)

class SocialViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val repository = ChatRepository(
        userDao = db.userProfileDao(),
        groupDao = db.groupRoomDao(),
        messageDao = db.chatMessageDao(),
        membershipDao = db.groupMembershipDao()
    )

    private val otpService: PhoneOtpService = LocalDemoOtpService()

    val selfProfile: StateFlow<UserProfileEntity?> = repository.selfProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _activeOtpChallenge = MutableStateFlow<OtpChallenge?>(null)
    val activeOtpChallenge: StateFlow<OtpChallenge?> = _activeOtpChallenge.asStateFlow()

    val people: StateFlow<List<UserProfileEntity>> = repository.people
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groups: StateFlow<List<GroupRoomEntity>> = repository.groups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMemberships: StateFlow<List<GroupMembershipEntity>> = repository.allMemberships
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMessages: StateFlow<List<ChatMessageEntity>> = repository.allMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchVisible = MutableStateFlow(false)
    val isSearchVisible: StateFlow<Boolean> = _isSearchVisible.asStateFlow()

    private val _activeChat = MutableStateFlow<ActiveChat?>(null)
    val activeChat: StateFlow<ActiveChat?> = _activeChat.asStateFlow()

    private val _activeCall = MutableStateFlow<ActiveCall?>(null)
    val activeCall: StateFlow<ActiveCall?> = _activeCall.asStateFlow()

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val activeMessages: StateFlow<List<ChatMessageEntity>> = _activeChat
        .flatMapLatest { chat ->
            if (chat == null) flowOf(emptyList()) else repository.observeMessages(chat.threadId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchVisible(visible: Boolean) {
        _isSearchVisible.value = visible
        if (!visible) _searchQuery.value = ""
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun openDirectChat(user: UserProfileEntity) {
        _activeChat.value = ActiveChat.Direct(user)
    }

    fun openGroupChat(group: GroupRoomEntity) {
        _activeChat.value = ActiveChat.Group(group)
    }

    fun closeChat() {
        _activeChat.value = null
    }

    fun startCallForUser(user: UserProfileEntity) {
        _activeCall.value = ActiveCall(
            displayName = user.displayName,
            handleOrLabel = "@${user.handleId}",
            avatarPath = user.avatarPath,
            phoneNumber = user.phoneNumber
        )
    }

    fun startCallForGroup(group: GroupRoomEntity) {
        _activeCall.value = ActiveCall(
            displayName = group.name,
            handleOrLabel = "গ্রুপ কল",
            avatarPath = group.avatarPath,
            phoneNumber = ""
        )
    }

    fun endCall() {
        _activeCall.value = null
    }

    suspend fun copyPickedAvatar(uri: Uri): String? =
        AvatarStorage.saveAvatarFromUri(getApplication(), uri)

    fun requestPhoneOtp(fullPhoneNumber: String): OtpChallenge {
        val challenge = otpService.requestOtp(fullPhoneNumber)
        _activeOtpChallenge.value = challenge
        return challenge
    }

    fun verifyPhoneOtp(enteredCode: String): Boolean {
        val challenge = _activeOtpChallenge.value ?: return false
        return otpService.verifyOtp(challenge, enteredCode)
    }

    fun clearOtpChallenge() {
        _activeOtpChallenge.value = null
    }

    fun createVerifiedAccount(
        displayName: String,
        handleId: String,
        fullPhoneNumber: String,
        avatarPath: String
    ) {
        viewModelScope.launch {
            repository.saveSelfProfile(
                displayName = displayName,
                handleId = handleId,
                phoneNumber = fullPhoneNumber,
                avatarPath = avatarPath,
                isPhoneVerified = true
            )
            _activeOtpChallenge.value = null
        }
    }

    fun saveSelfProfile(
        displayName: String,
        handleId: String,
        phoneNumber: String,
        avatarPath: String
    ) {
        val verified = selfProfile.value?.isPhoneVerified ?: false
        viewModelScope.launch {
            repository.saveSelfProfile(
                displayName = displayName,
                handleId = handleId,
                phoneNumber = phoneNumber,
                avatarPath = avatarPath,
                isPhoneVerified = verified
            )
        }
    }

    fun signOutSelfAccount() {
        viewModelScope.launch {
            _activeChat.value = null
            _activeCall.value = null
            _activeOtpChallenge.value = null
            repository.signOutSelf()
        }
    }

    fun addPerson(
        displayName: String,
        handleId: String,
        phoneNumber: String,
        avatarPath: String
    ) {
        viewModelScope.launch {
            repository.addOrUpdatePerson(
                displayName = displayName,
                handleId = handleId,
                phoneNumber = phoneNumber,
                avatarPath = avatarPath
            )
        }
    }

    fun deletePerson(uid: String) {
        viewModelScope.launch {
            if ((_activeChat.value as? ActiveChat.Direct)?.user?.uid == uid) {
                _activeChat.value = null
            }
            repository.removePerson(uid)
        }
    }

    fun createGroupAndOpen(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        val creator = selfProfile.value?.displayName ?: "আমি"
        viewModelScope.launch {
            val group = repository.createGroup(trimmed, creator)
            _activeChat.value = ActiveChat.Group(group)
        }
    }

    fun deleteGroup(groupId: String) {
        viewModelScope.launch {
            if ((_activeChat.value as? ActiveChat.Group)?.group?.groupId == groupId) {
                _activeChat.value = null
            }
            repository.removeGroup(groupId)
        }
    }

    fun updateGroupInfo(groupId: String, name: String, avatarPath: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            repository.updateGroupInfo(groupId, trimmed, avatarPath)
            val current = _activeChat.value
            if (current is ActiveChat.Group && current.group.groupId == groupId) {
                _activeChat.value = ActiveChat.Group(
                    current.group.copy(name = trimmed, avatarPath = avatarPath)
                )
            }
        }
    }

    fun addExistingPersonToGroup(groupId: String, user: UserProfileEntity) {
        viewModelScope.launch {
            repository.addExistingUserToGroup(groupId, user)
        }
    }

    fun addAllPeopleToGroup(groupId: String) {
        val all = people.value
        if (all.isEmpty()) return
        viewModelScope.launch {
            repository.addAllPeopleToGroup(groupId, all)
        }
    }

    fun createAndAddPersonToGroup(
        groupId: String,
        displayName: String,
        handleId: String,
        phoneNumber: String
    ) {
        viewModelScope.launch {
            repository.createAndAddPersonToGroup(
                groupId = groupId,
                displayName = displayName,
                handleId = handleId,
                phoneNumber = phoneNumber
            )
        }
    }

    fun removePersonFromGroup(groupId: String, memberUid: String) {
        viewModelScope.launch {
            repository.removeMemberFromGroup(groupId, memberUid)
        }
    }

    fun sendTextMessage(text: String) {
        val chat = _activeChat.value ?: return
        val sender = selfProfile.value?.displayName ?: "আমি"
        viewModelScope.launch {
            repository.sendTextMessage(chat.threadId, sender, text)
        }
    }

    fun sendVoiceMessage(filePath: String, durationSec: Int) {
        val chat = _activeChat.value ?: return
        val sender = selfProfile.value?.displayName ?: "আমি"
        viewModelScope.launch {
            repository.sendVoiceMessage(chat.threadId, sender, filePath, durationSec)
        }
    }

    fun deleteMessage(id: Long) {
        viewModelScope.launch {
            repository.deleteMessage(id)
        }
    }
}
