package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PlayCircleOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GroupRoomEntity
import com.example.data.StoryItemEntity
import com.example.model.AppTab
import com.example.ui.ActiveChat
import com.example.ui.FeedViewModel
import com.example.ui.GroupAppViewModel
import com.example.ui.SocialViewModel
import com.example.ui.components.CreateGroupDialog
import com.example.ui.components.GroupMembersDialog
import com.example.ui.components.ProfileEditDialog
import com.example.ui.screens.AccountSetupScreen
import com.example.ui.screens.CallOverlayScreen
import com.example.ui.screens.CameraCreateScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.DiscoverSearchScreen
import com.example.ui.screens.HomeChatsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoryViewerOverlay
import com.example.ui.screens.VideosFeedScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.GroupAppTheme
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.TikTokBlack
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokDarkBar
import com.example.ui.theme.TikTokPink

class MainActivity : ComponentActivity() {
    private val groupViewModel: GroupAppViewModel by viewModels()
    private val socialViewModel: SocialViewModel by viewModels()
    private val feedViewModel: FeedViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by feedViewModel.settings.collectAsStateWithLifecycle()
            GroupAppTheme(darkTheme = settings.isDarkMode) {
                var showWelcome by rememberSaveable { mutableStateOf(true) }
                Crossfade(
                    targetState = showWelcome,
                    label = "launch_welcome_crossfade"
                ) { isWelcomeVisible ->
                    if (isWelcomeVisible) {
                        WelcomeScreen(onContinue = { showWelcome = false })
                    } else {
                        GroupAppRoot(
                            groupViewModel = groupViewModel,
                            socialViewModel = socialViewModel,
                            feedViewModel = feedViewModel
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GroupAppRoot(
    groupViewModel: GroupAppViewModel,
    socialViewModel: SocialViewModel,
    feedViewModel: FeedViewModel
) {
    val currentTab by groupViewModel.currentTab.collectAsStateWithLifecycle()

    val selfProfile by socialViewModel.selfProfile.collectAsStateWithLifecycle()
    val activeOtpChallenge by socialViewModel.activeOtpChallenge.collectAsStateWithLifecycle()
    val people by socialViewModel.people.collectAsStateWithLifecycle()
    val groups by socialViewModel.groups.collectAsStateWithLifecycle()
    val allMemberships by socialViewModel.allMemberships.collectAsStateWithLifecycle()
    val allMessages by socialViewModel.allMessages.collectAsStateWithLifecycle()
    val searchQuery by socialViewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchVisible by socialViewModel.isSearchVisible.collectAsStateWithLifecycle()
    val activeChat by socialViewModel.activeChat.collectAsStateWithLifecycle()
    val activeMessages by socialViewModel.activeMessages.collectAsStateWithLifecycle()
    val activeCall by socialViewModel.activeCall.collectAsStateWithLifecycle()

    val videos by feedViewModel.videos.collectAsStateWithLifecycle()
    val comments by feedViewModel.comments.collectAsStateWithLifecycle()
    val stories by feedViewModel.stories.collectAsStateWithLifecycle()
    val followedUids by feedViewModel.followedUids.collectAsStateWithLifecycle()
    val settings by feedViewModel.settings.collectAsStateWithLifecycle()
    val cacheSizeLabel by feedViewModel.cacheSizeLabel.collectAsStateWithLifecycle()

    val semantic = LocalSemanticColors.current

    var showNewGroupDialog by remember { mutableStateOf(false) }
    var showSelfProfileDialog by remember { mutableStateOf(false) }
    var showAddPersonDialog by remember { mutableStateOf(false) }
    var showAccountSetup by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showDiscoverSearch by rememberSaveable { mutableStateOf(false) }
    var activeStory by remember { mutableStateOf<StoryItemEntity?>(null) }
    var managingGroup by remember { mutableStateOf<GroupRoomEntity?>(null) }

    if (showNewGroupDialog) {
        CreateGroupDialog(
            onDismiss = { showNewGroupDialog = false },
            onCreate = { groupName ->
                showNewGroupDialog = false
                socialViewModel.createGroupAndOpen(groupName)
            }
        )
    }

    if (showSelfProfileDialog) {
        ProfileEditDialog(
            title = stringResource(R.string.dialog_profile_title),
            initialName = selfProfile?.displayName ?: "",
            initialHandle = selfProfile?.handleId ?: "",
            initialPhone = selfProfile?.phoneNumber ?: "",
            initialAvatarPath = selfProfile?.avatarPath ?: "",
            onPickPhoto = { uri -> socialViewModel.copyPickedAvatar(uri) },
            onDismiss = { showSelfProfileDialog = false },
            onSave = { name, handle, phone, avatarPath ->
                showSelfProfileDialog = false
                socialViewModel.saveSelfProfile(name, handle, phone, avatarPath)
            }
        )
    }

    if (showAddPersonDialog) {
        ProfileEditDialog(
            title = stringResource(R.string.dialog_add_person_title),
            initialName = "",
            initialHandle = "",
            initialPhone = "",
            initialAvatarPath = "",
            onPickPhoto = { uri -> socialViewModel.copyPickedAvatar(uri) },
            onDismiss = { showAddPersonDialog = false },
            onSave = { name, handle, phone, avatarPath ->
                showAddPersonDialog = false
                socialViewModel.addPerson(name, handle, phone, avatarPath)
            }
        )
    }

    val groupToManage = managingGroup
    if (groupToManage != null) {
        val latestGroup = remember(groups, groupToManage.groupId) {
            groups.find { it.groupId == groupToManage.groupId } ?: groupToManage
        }
        val groupMembers = remember(allMemberships, latestGroup.groupId) {
            allMemberships.filter { it.groupId == latestGroup.groupId }
        }
        GroupMembersDialog(
            group = latestGroup,
            allPeople = people,
            memberships = groupMembers,
            onPickPhoto = { uri -> socialViewModel.copyPickedAvatar(uri) },
            onUpdateGroupInfo = { newName, newAvatarPath ->
                socialViewModel.updateGroupInfo(latestGroup.groupId, newName, newAvatarPath)
            },
            onAddAll = {
                socialViewModel.addAllPeopleToGroup(latestGroup.groupId)
            },
            onAddExisting = { user ->
                socialViewModel.addExistingPersonToGroup(latestGroup.groupId, user)
            },
            onCreateAndAdd = { name, handle, phone ->
                socialViewModel.createAndAddPersonToGroup(latestGroup.groupId, name, handle, phone)
            },
            onRemoveMember = { memberUid ->
                socialViewModel.removePersonFromGroup(latestGroup.groupId, memberUid)
            },
            onDismiss = { managingGroup = null }
        )
    }

    if (showDiscoverSearch) {
        DiscoverSearchScreen(
            selfProfile = selfProfile,
            people = people,
            groups = groups,
            allMemberships = allMemberships,
            videos = videos,
            followedUids = followedUids,
            onBack = { showDiscoverSearch = false },
            onToggleFollow = feedViewModel::toggleFollow,
            onOpenDirectChat = { user ->
                showDiscoverSearch = false
                socialViewModel.openDirectChat(user)
            },
            onCallUser = { user ->
                showDiscoverSearch = false
                socialViewModel.startCallForUser(user)
            },
            onOpenGroupChat = { group ->
                showDiscoverSearch = false
                socialViewModel.openGroupChat(group)
            },
            onManageGroupMembers = { group ->
                managingGroup = group
            },
            onOpenVideosFeed = {
                showDiscoverSearch = false
                groupViewModel.selectTab(AppTab.VIDEOS)
            },
            onOpenAddPerson = { showAddPersonDialog = true }
        )
        return
    }

    val storyToView = activeStory
    if (storyToView != null) {
        StoryViewerOverlay(
            story = storyToView,
            onClose = { activeStory = null },
            onDelete = feedViewModel::deleteStory
        )
        return
    }

    if (showAccountSetup) {
        BackHandler {
            socialViewModel.clearOtpChallenge()
            showAccountSetup = false
        }
        AccountSetupScreen(
            activeChallenge = activeOtpChallenge,
            onRequestOtp = socialViewModel::requestPhoneOtp,
            onVerifyOtp = socialViewModel::verifyPhoneOtp,
            onClearOtp = socialViewModel::clearOtpChallenge,
            onPickPhoto = { uri -> socialViewModel.copyPickedAvatar(uri) },
            onCompleteAccount = { name, handle, phone, avatarPath ->
                socialViewModel.createVerifiedAccount(name, handle, phone, avatarPath)
                showAccountSetup = false
            },
            onSkip = {
                socialViewModel.clearOtpChallenge()
                showAccountSetup = false
            }
        )
        return
    }

    if (showSettings) {
        SettingsScreen(
            settings = settings,
            cacheSizeLabel = cacheSizeLabel,
            phoneNumber = selfProfile?.phoneNumber ?: "",
            onBack = { showSettings = false },
            onManageAccount = { showSelfProfileDialog = true },
            onOpenPhoneSetup = {
                showSettings = false
                showAccountSetup = true
            },
            onPrivateAccountChange = feedViewModel::setPrivateAccount,
            onActivityStatusChange = feedViewModel::setActivityStatus,
            onWhoMessageChange = feedViewModel::setWhoCanMessage,
            onWhoCommentChange = feedViewModel::setWhoCanComment,
            onDarkModeChange = feedViewModel::setDarkMode,
            onAutoplayChange = feedViewModel::setAutoplayVideos,
            onDataSaverChange = feedViewModel::setDataSaver,
            onPushLikesChange = feedViewModel::setPushLikes,
            onPushCommentsChange = feedViewModel::setPushComments,
            onPushFollowersChange = feedViewModel::setPushFollowers,
            onPushMessagesChange = feedViewModel::setPushMessages,
            onClearCache = feedViewModel::clearCache,
            onSwitchAccount = {
                showSettings = false
                socialViewModel.signOutSelfAccount()
                showAccountSetup = true
            }
        )
        return
    }

    val currentCall = activeCall
    if (currentCall != null) {
        CallOverlayScreen(
            call = currentCall,
            onEndCall = socialViewModel::endCall
        )
        return
    }

    val currentChat = activeChat
    if (currentChat != null) {
        val groupMemberCount = if (currentChat is ActiveChat.Group) {
            allMemberships.count { it.groupId == currentChat.group.groupId }
        } else null
        ChatScreen(
            chat = currentChat,
            messages = activeMessages,
            onBack = socialViewModel::closeChat,
            onCallClick = {
                when (currentChat) {
                    is ActiveChat.Direct -> socialViewModel.startCallForUser(currentChat.user)
                    is ActiveChat.Group -> socialViewModel.startCallForGroup(currentChat.group)
                }
            },
            onSendText = socialViewModel::sendTextMessage,
            onSendVoice = socialViewModel::sendVoiceMessage,
            groupMemberCount = groupMemberCount,
            onOpenGroupMembers = if (currentChat is ActiveChat.Group) {
                { managingGroup = currentChat.group }
            } else null
        )
        return
    }

    BackHandler(enabled = currentTab != AppTab.CHATS) {
        groupViewModel.selectTab(AppTab.CHATS)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (currentTab != AppTab.VIDEOS) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_app_logo),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                            )
                            Text(
                                text = when (currentTab) {
                                    AppTab.CHATS -> stringResource(R.string.app_name)
                                    AppTab.VIDEOS -> stringResource(R.string.tab_videos)
                                    AppTab.CAMERA -> stringResource(R.string.camera_title)
                                    AppTab.PROFILE -> stringResource(R.string.tab_profile)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = semantic.navyTitle
                            )
                        }
                    },
                    actions = {
                        when (currentTab) {
                            AppTab.CHATS -> {
                                IconButton(
                                    onClick = { socialViewModel.setSearchVisible(!isSearchVisible) },
                                    modifier = Modifier.testTag("top_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = stringResource(R.string.cd_search),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            AppTab.PROFILE -> {
                                IconButton(
                                    onClick = { showDiscoverSearch = true },
                                    modifier = Modifier.testTag("profile_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = stringResource(R.string.cd_search),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        feedViewModel.refreshCacheSize()
                                        showSettings = true
                                    },
                                    modifier = Modifier.testTag("top_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = stringResource(R.string.cd_settings),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            else -> {}
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        floatingActionButton = {
            if (currentTab == AppTab.CHATS) {
                FloatingActionButton(
                    onClick = { showNewGroupDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_new_group")
                ) {
                    Icon(
                        imageVector = Icons.Filled.GroupAdd,
                        contentDescription = stringResource(R.string.cd_add_group)
                    )
                }
            }
        },
        bottomBar = {
            val isTikTokChrome = currentTab == AppTab.VIDEOS
            NavigationBar(
                containerColor = if (isTikTokChrome) TikTokDarkBar else MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = currentTab == AppTab.CHATS,
                    onClick = { groupViewModel.selectTab(AppTab.CHATS) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.CHATS) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline,
                            contentDescription = stringResource(R.string.tab_chats_short)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_chats_short)) },
                    colors = navItemColors(isTikTokChrome),
                    modifier = Modifier.testTag("nav_tab_chats")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.VIDEOS,
                    onClick = { groupViewModel.selectTab(AppTab.VIDEOS) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.VIDEOS) Icons.Filled.PlayCircle else Icons.Outlined.PlayCircleOutline,
                            contentDescription = stringResource(R.string.tab_videos)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_videos)) },
                    colors = navItemColors(isTikTokChrome),
                    modifier = Modifier.testTag("nav_tab_videos")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.CAMERA,
                    onClick = { groupViewModel.selectTab(AppTab.CAMERA) },
                    icon = {
                        TikTokCreateButtonIcon(isDarkChrome = isTikTokChrome)
                    },
                    label = { Text(stringResource(R.string.tab_camera)) },
                    colors = navItemColors(isTikTokChrome),
                    modifier = Modifier.testTag("nav_tab_camera")
                )

                NavigationBarItem(
                    selected = currentTab == AppTab.PROFILE,
                    onClick = { groupViewModel.selectTab(AppTab.PROFILE) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == AppTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = stringResource(R.string.tab_profile)
                        )
                    },
                    label = { Text(stringResource(R.string.tab_profile)) },
                    colors = navItemColors(isTikTokChrome),
                    modifier = Modifier.testTag("nav_tab_profile")
                )
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentTab,
            label = "tab_crossfade",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { tab ->
            when (tab) {
                AppTab.CHATS -> HomeChatsScreen(
                    selfProfile = selfProfile,
                    people = people,
                    groups = groups,
                    allMemberships = allMemberships,
                    stories = stories,
                    followedUids = followedUids,
                    allMessages = allMessages,
                    isSearchVisible = isSearchVisible,
                    searchQuery = searchQuery,
                    onSearchQueryChange = socialViewModel::onSearchQueryChange,
                    onCloseSearch = { socialViewModel.setSearchVisible(false) },
                    onEditSelfProfile = { showSelfProfileDialog = true },
                    onOpenAccountSetup = { showAccountSetup = true },
                    onSignOutAccount = {
                        socialViewModel.signOutSelfAccount()
                        showAccountSetup = true
                    },
                    onOpenNewGroup = { showNewGroupDialog = true },
                    onOpenAddPerson = { showAddPersonDialog = true },
                    onAddStoryClick = { groupViewModel.selectTab(AppTab.CAMERA) },
                    onStoryClick = { activeStory = it },
                    onToggleFollow = feedViewModel::toggleFollow,
                    onOpenGroupChat = socialViewModel::openGroupChat,
                    onManageGroupMembers = { managingGroup = it },
                    onOpenDirectChat = socialViewModel::openDirectChat,
                    onCallUser = socialViewModel::startCallForUser,
                    onCallGroup = socialViewModel::startCallForGroup,
                    onDeleteGroup = socialViewModel::deleteGroup,
                    onDeletePerson = socialViewModel::deletePerson
                )

                AppTab.VIDEOS -> VideosFeedScreen(
                    videos = videos,
                    comments = comments,
                    followedUids = followedUids,
                    selfUid = selfProfile?.uid ?: "self_profile",
                    selfDisplayName = selfProfile?.displayName ?: "আমি",
                    autoplay = settings.autoplayVideos,
                    onToggleLike = feedViewModel::toggleLike,
                    onToggleFollow = feedViewModel::toggleFollow,
                    onAddComment = feedViewModel::addComment,
                    onDeleteVideo = feedViewModel::deleteVideo,
                    onOpenCamera = { groupViewModel.selectTab(AppTab.CAMERA) },
                    onOpenSearch = { showDiscoverSearch = true }
                )

                AppTab.CAMERA -> CameraCreateScreen(
                    onCopyMedia = feedViewModel::copyMedia,
                    onPersistCapture = feedViewModel::persistTempCapture,
                    onPublishVideo = { path, caption ->
                        feedViewModel.publishVideo(selfProfile, path, caption)
                        groupViewModel.selectTab(AppTab.VIDEOS)
                    },
                    onPublishStory = { path, isVideo, caption ->
                        feedViewModel.publishStory(selfProfile, path, isVideo, caption)
                        groupViewModel.selectTab(AppTab.CHATS)
                    }
                )

                AppTab.PROFILE -> ProfileScreen(
                    selfProfile = selfProfile,
                    myVideos = videos.filter { it.authorUid == (selfProfile?.uid ?: "self_profile") },
                    likedVideos = videos.filter { it.isLikedBySelf },
                    followingCount = followedUids.size,
                    onEditProfile = { showSelfProfileDialog = true },
                    onOpenAccountSetup = { showAccountSetup = true },
                    onOpenSettings = {
                        feedViewModel.refreshCacheSize()
                        showSettings = true
                    },
                    onOpenCamera = { groupViewModel.selectTab(AppTab.CAMERA) },
                    onOpenVideosFeed = { groupViewModel.selectTab(AppTab.VIDEOS) },
                    onDeleteVideo = feedViewModel::deleteVideo
                )
            }
        }
    }
}

@Composable
private fun TikTokCreateButtonIcon(isDarkChrome: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .width(44.dp)
            .height(28.dp)
    ) {
        Box(
            modifier = Modifier
                .offset(x = (-3).dp)
                .width(36.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(TikTokCyan)
        )
        Box(
            modifier = Modifier
                .offset(x = 3.dp)
                .width(36.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(TikTokPink)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(36.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isDarkChrome) Color.White else TikTokBlack)
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = stringResource(R.string.tab_camera),
                tint = if (isDarkChrome) TikTokBlack else Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun navItemColors(isTikTokChrome: Boolean) = if (isTikTokChrome) {
    NavigationBarItemDefaults.colors(
        selectedIconColor = Color.White,
        selectedTextColor = Color.White,
        indicatorColor = Color.Transparent,
        unselectedIconColor = Color.White.copy(alpha = 0.62f),
        unselectedTextColor = Color.White.copy(alpha = 0.62f)
    )
} else {
    NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = LocalSemanticColors.current.slateBody,
        unselectedTextColor = LocalSemanticColors.current.slateBody
    )
}
