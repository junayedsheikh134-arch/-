package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChatMessageEntity
import com.example.data.ChatRepository
import com.example.data.GroupMembershipEntity
import com.example.data.GroupRoomEntity
import com.example.data.StoryItemEntity
import com.example.data.UserProfileEntity
import com.example.ui.components.UserAvatar
import com.example.ui.theme.LocalNoticeBg
import com.example.ui.theme.LocalNoticeBorder
import com.example.ui.theme.LocalNoticeText
import com.example.ui.theme.LocalSemanticColors

@Composable
fun HomeChatsScreen(
    selfProfile: UserProfileEntity?,
    people: List<UserProfileEntity>,
    groups: List<GroupRoomEntity>,
    allMemberships: List<GroupMembershipEntity>,
    stories: List<StoryItemEntity>,
    followedUids: Set<String>,
    allMessages: List<ChatMessageEntity>,
    isSearchVisible: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onCloseSearch: () -> Unit,
    onEditSelfProfile: () -> Unit,
    onOpenAccountSetup: () -> Unit,
    onSignOutAccount: () -> Unit,
    onOpenNewGroup: () -> Unit,
    onOpenAddPerson: () -> Unit,
    onAddStoryClick: () -> Unit,
    onStoryClick: (StoryItemEntity) -> Unit,
    onToggleFollow: (targetUid: String, targetName: String) -> Unit,
    onOpenGroupChat: (GroupRoomEntity) -> Unit,
    onManageGroupMembers: (GroupRoomEntity) -> Unit,
    onOpenDirectChat: (UserProfileEntity) -> Unit,
    onCallUser: (UserProfileEntity) -> Unit,
    onCallGroup: (GroupRoomEntity) -> Unit,
    onDeleteGroup: (String) -> Unit,
    onDeletePerson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current

    val latestByThread = remember(allMessages) {
        allMessages.groupBy { it.threadId }.mapValues { it.value.firstOrNull() }
    }
    val memberCountByGroup = remember(allMemberships) {
        allMemberships.groupBy { it.groupId }.mapValues { it.value.size }
    }

    val normalizedQuery = searchQuery.trim().lowercase()
    val filteredGroups = remember(groups, normalizedQuery) {
        if (normalizedQuery.isEmpty()) groups
        else groups.filter { it.name.lowercase().contains(normalizedQuery) }
    }
    val filteredPeople = remember(people, normalizedQuery) {
        if (normalizedQuery.isEmpty()) people
        else people.filter {
            it.displayName.lowercase().contains(normalizedQuery) ||
                it.handleId.lowercase().contains(normalizedQuery) ||
                it.phoneNumber.contains(normalizedQuery)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AnimatedVisibility(
                    visible = isSearchVisible,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text(stringResource(R.string.search_hint)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = {
                                if (searchQuery.isNotEmpty()) onSearchQueryChange("") else onCloseSearch()
                            }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_close_search)
                                )
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = semantic.inputBorder,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .testTag("search_input")
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = LocalNoticeBg,
                    border = BorderStroke(1.dp, LocalNoticeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = LocalNoticeText,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.local_mode_banner),
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalNoticeText
                        )
                    }
                }
            }

            // Stories / History horizontal strip
            item {
                StoriesStrip(
                    stories = stories,
                    selfName = selfProfile?.displayName?.ifBlank { null }
                        ?: stringResource(R.string.add_story_label),
                    selfAvatarPath = selfProfile?.avatarPath ?: "",
                    onAddStoryClick = onAddStoryClick,
                    onStoryClick = onStoryClick
                )
            }

            // My Profile / ID card
            item {
                val myName = selfProfile?.displayName?.ifBlank { null }
                    ?: stringResource(R.string.my_profile_default_name)
                val myHandle = selfProfile?.handleId?.ifBlank { null }
                val isVerified = selfProfile?.isPhoneVerified == true
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (selfProfile == null) onOpenAccountSetup() else onEditSelfProfile()
                        }
                        .testTag("my_profile_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            UserAvatar(
                                displayName = myName,
                                avatarPath = selfProfile?.avatarPath ?: "",
                                size = 54.dp,
                                contentDescription = myName
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = myName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = semantic.navyTitle
                                    )
                                    if (isVerified) {
                                        Icon(
                                            imageVector = Icons.Filled.Verified,
                                            contentDescription = stringResource(R.string.verified_badge),
                                            tint = semantic.success,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = buildString {
                                        if (myHandle != null) append("@$myHandle")
                                        else append(stringResource(R.string.tap_to_setup_profile))
                                        if (!selfProfile?.phoneNumber.isNullOrBlank()) {
                                            append(" • ${selfProfile?.phoneNumber}")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.slateBody,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (selfProfile != null) {
                                IconButton(
                                    onClick = onEditSelfProfile,
                                    modifier = Modifier.testTag("edit_profile_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = stringResource(R.string.cd_edit_profile),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        if (selfProfile == null) {
                            Button(
                                onClick = onOpenAccountSetup,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_account_setup_button")
                            ) {
                                Text(stringResource(R.string.account_title))
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                OutlinedButton(
                                    onClick = onSignOutAccount,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("switch_account_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Logout,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.btn_switch_account),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Actions: Instant 1-field Group + Add Person ID
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenNewGroup,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("btn_new_group")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GroupAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_new_group),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenAddPerson,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("btn_add_person_id")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_add_id),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Groups Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.section_groups),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = semantic.navyTitle
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${filteredGroups.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (filteredGroups.isEmpty()) {
                item {
                    EmptySectionCard(
                        message = if (normalizedQuery.isNotEmpty()) {
                            stringResource(R.string.empty_search)
                        } else {
                            stringResource(R.string.empty_groups_hint)
                        },
                        actionLabel = if (normalizedQuery.isEmpty()) stringResource(R.string.btn_new_group) else null,
                        onAction = onOpenNewGroup
                    )
                }
            } else {
                items(items = filteredGroups, key = { it.groupId }) { group ->
                    val lastMsg = latestByThread[ChatRepository.groupThreadId(group.groupId)]
                    GroupRowCard(
                        group = group,
                        memberCount = memberCountByGroup[group.groupId] ?: 0,
                        lastMessage = lastMsg,
                        onOpen = { onOpenGroupChat(group) },
                        onAddMember = { onManageGroupMembers(group) },
                        onCall = { onCallGroup(group) },
                        onDelete = { onDeleteGroup(group.groupId) }
                    )
                }
            }

            // People / IDs Section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.section_people),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = semantic.navyTitle
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "${filteredPeople.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (filteredPeople.isEmpty()) {
                item {
                    EmptySectionCard(
                        message = if (normalizedQuery.isNotEmpty()) {
                            stringResource(R.string.empty_search)
                        } else {
                            stringResource(R.string.empty_people_hint)
                        },
                        actionLabel = if (normalizedQuery.isEmpty()) stringResource(R.string.btn_add_id) else null,
                        onAction = onOpenAddPerson
                    )
                }
            } else {
                items(items = filteredPeople, key = { it.uid }) { user ->
                    val lastMsg = latestByThread[ChatRepository.directThreadId(user.uid)]
                    PersonRowCard(
                        user = user,
                        isFollowed = user.uid in followedUids,
                        lastMessage = lastMsg,
                        onToggleFollow = { onToggleFollow(user.uid, user.displayName) },
                        onOpenChat = { onOpenDirectChat(user) },
                        onCall = { onCallUser(user) },
                        onDelete = { onDeletePerson(user.uid) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun GroupRowCard(
    group: GroupRoomEntity,
    memberCount: Int,
    lastMessage: ChatMessageEntity?,
    onOpen: () -> Unit,
    onAddMember: () -> Unit,
    onCall: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val previewText = when {
        lastMessage == null -> "ট্যাপ করে চ্যাট ও ভয়েস শুরু করুন"
        lastMessage.isVoice -> "ভয়েস মেসেজ (${lastMessage.voiceDurationSec}s)"
        else -> lastMessage.text
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .testTag("group_row_${group.groupId}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clickable(onClick = onAddMember)
                    .testTag("edit_group_avatar_${group.groupId}")
            ) {
                UserAvatar(
                    displayName = group.name,
                    avatarPath = group.avatarPath,
                    size = 48.dp,
                    isGroup = true,
                    contentDescription = stringResource(R.string.group_edit_photo_label)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = group.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = semantic.navyTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$memberCount ${stringResource(R.string.group_member_count_suffix)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (lastMessage?.isVoice == true) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.slateBody,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onAddMember,
                modifier = Modifier.testTag("add_member_group_${group.groupId}")
            ) {
                Icon(
                    imageVector = Icons.Filled.PersonAdd,
                    contentDescription = stringResource(R.string.cd_add_member_to_group),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onCall,
                modifier = Modifier.testTag("call_group_${group.groupId}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = stringResource(R.string.cd_call),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_group_${group.groupId}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_member),
                    tint = semantic.slateBody,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PersonRowCard(
    user: UserProfileEntity,
    isFollowed: Boolean,
    lastMessage: ChatMessageEntity?,
    onToggleFollow: () -> Unit,
    onOpenChat: () -> Unit,
    onCall: () -> Unit,
    onDelete: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val previewText = when {
        lastMessage == null -> "@${user.handleId}"
        lastMessage.isVoice -> "@${user.handleId} • ভয়েস (${lastMessage.voiceDurationSec}s)"
        else -> "@${user.handleId} • ${lastMessage.text}"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenChat)
            .testTag("person_row_${user.uid}")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                UserAvatar(
                    displayName = user.displayName,
                    avatarPath = user.avatarPath,
                    size = 48.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = user.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = semantic.navyTitle,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = previewText,
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.slateBody,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isFollowed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                    border = if (isFollowed) BorderStroke(1.dp, semantic.cardBorder) else null,
                    modifier = Modifier
                        .clickable(onClick = onToggleFollow)
                        .testTag("follow_person_${user.uid}")
                ) {
                    Text(
                        text = stringResource(if (isFollowed) R.string.btn_following else R.string.btn_follow),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isFollowed) semantic.navyTitle else MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onOpenChat,
                    modifier = Modifier.testTag("msg_person_${user.uid}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubbleOutline,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onCall,
                    modifier = Modifier.testTag("call_person_${user.uid}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = stringResource(R.string.cd_call),
                        tint = semantic.success,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_person_${user.uid}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_member),
                        tint = semantic.slateBody,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptySectionCard(
    message: String,
    actionLabel: String?,
    onAction: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, semantic.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = semantic.slateBody
            )
            if (actionLabel != null) {
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}
