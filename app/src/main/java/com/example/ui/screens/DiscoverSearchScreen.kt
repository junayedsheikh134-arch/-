package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GroupMembershipEntity
import com.example.data.GroupRoomEntity
import com.example.data.UserProfileEntity
import com.example.data.VideoPostEntity
import com.example.ui.components.UserAvatar
import com.example.ui.theme.LocalNoticeBg
import com.example.ui.theme.LocalNoticeBorder
import com.example.ui.theme.LocalNoticeText
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.TikTokBlack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverSearchScreen(
    selfProfile: UserProfileEntity?,
    people: List<UserProfileEntity>,
    groups: List<GroupRoomEntity>,
    allMemberships: List<GroupMembershipEntity>,
    videos: List<VideoPostEntity>,
    followedUids: Set<String>,
    onBack: () -> Unit,
    onToggleFollow: (targetUid: String, targetName: String) -> Unit,
    onOpenDirectChat: (UserProfileEntity) -> Unit,
    onCallUser: (UserProfileEntity) -> Unit,
    onOpenGroupChat: (GroupRoomEntity) -> Unit,
    onManageGroupMembers: (GroupRoomEntity) -> Unit,
    onOpenVideosFeed: () -> Unit,
    onOpenAddPerson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    var query by remember { mutableStateOf("") }
    val normalized = query.trim().removePrefix("@").lowercase()

    val allSearchableUsers = remember(selfProfile, people) {
        buildList {
            if (selfProfile != null) add(selfProfile)
            addAll(people)
        }
    }

    val matchedUsers = remember(allSearchableUsers, normalized) {
        if (normalized.isEmpty()) allSearchableUsers
        else allSearchableUsers.filter {
            it.displayName.lowercase().contains(normalized) ||
                it.handleId.lowercase().contains(normalized) ||
                it.phoneNumber.contains(normalized)
        }
    }

    val matchedGroups = remember(groups, normalized) {
        if (normalized.isEmpty()) groups
        else groups.filter { it.name.lowercase().contains(normalized) }
    }

    val matchedVideos = remember(videos, normalized) {
        if (normalized.isEmpty()) videos.take(6)
        else videos.filter {
            it.caption.lowercase().contains(normalized) ||
                it.authorName.lowercase().contains(normalized) ||
                it.authorHandle.lowercase().contains(normalized)
        }
    }

    val memberCountByGroup = remember(allMemberships) {
        allMemberships.groupBy { it.groupId }.mapValues { it.value.size }
    }

    BackHandler(onBack = onBack)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("discover_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.discover_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.discover_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.cd_close_search)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = semantic.inputBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("discover_search_input")
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = LocalNoticeBg,
                    border = BorderStroke(1.dp, LocalNoticeBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = LocalNoticeText,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.discover_local_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = LocalNoticeText
                        )
                    }
                }
            }

            // IDs & People Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.discover_section_ids)} (${matchedUsers.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.navyTitle
                    )
                    Button(
                        onClick = onOpenAddPerson,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("discover_add_id_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_add_id))
                    }
                }
            }

            if (matchedUsers.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.empty_search),
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.slateBody
                    )
                }
            } else {
                items(items = matchedUsers, key = { it.uid }) { user ->
                    val isSelf = user.isSelf
                    val isFollowed = user.uid in followedUids
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSelf) { onOpenDirectChat(user) }
                            .testTag("discover_user_${user.uid}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatar(
                                displayName = user.displayName,
                                avatarPath = user.avatarPath,
                                size = 46.dp
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = user.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = semantic.navyTitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isSelf) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = stringResource(R.string.badge_self_you),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = buildString {
                                        append("@${user.handleId}")
                                        if (user.phoneNumber.isNotBlank()) append(" • ${user.phoneNumber}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = semantic.slateBody,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!isSelf) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isFollowed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                    border = if (isFollowed) BorderStroke(1.dp, semantic.cardBorder) else null,
                                    modifier = Modifier
                                        .clickable { onToggleFollow(user.uid, user.displayName) }
                                        .testTag("discover_follow_${user.uid}")
                                ) {
                                    Text(
                                        text = stringResource(if (isFollowed) R.string.btn_following else R.string.btn_follow),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isFollowed) semantic.navyTitle else MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onOpenDirectChat(user) },
                                    modifier = Modifier.testTag("discover_msg_${user.uid}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ChatBubbleOutline,
                                        contentDescription = stringResource(R.string.cd_send_message),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onCallUser(user) },
                                    modifier = Modifier.testTag("discover_call_${user.uid}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = stringResource(R.string.cd_call),
                                        tint = semantic.success,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Groups Section
            if (matchedGroups.isNotEmpty()) {
                item {
                    Text(
                        text = "${stringResource(R.string.discover_section_groups)} (${matchedGroups.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.navyTitle,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(items = matchedGroups, key = { it.groupId }) { group ->
                    val count = memberCountByGroup[group.groupId] ?: 0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenGroupChat(group) }
                            .testTag("discover_group_${group.groupId}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatar(
                                displayName = group.name,
                                avatarPath = group.avatarPath,
                                size = 46.dp,
                                isGroup = true
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = group.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.navyTitle
                                )
                                Text(
                                    text = "$count ${stringResource(R.string.group_member_count_suffix)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { onManageGroupMembers(group) },
                                modifier = Modifier.testTag("discover_group_members_${group.groupId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonAdd,
                                    contentDescription = stringResource(R.string.cd_add_member_to_group),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Videos Section
            if (matchedVideos.isNotEmpty()) {
                item {
                    Text(
                        text = "${stringResource(R.string.discover_section_videos)} (${matchedVideos.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = semantic.navyTitle,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                items(items = matchedVideos, key = { it.id }) { post ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, semantic.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenVideosFeed)
                            .testTag("discover_video_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = TikTokBlack,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = post.caption.ifBlank { "@${post.authorHandle}" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${post.authorHandle} • ${post.likesCount} ${stringResource(R.string.stat_likes)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = semantic.slateBody
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
