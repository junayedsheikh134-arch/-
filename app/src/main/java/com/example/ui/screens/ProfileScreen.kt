package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserProfileEntity
import com.example.data.VideoPostEntity
import com.example.ui.components.UserAvatar
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.TikTokBlack
import com.example.ui.theme.TikTokPink

@Composable
fun ProfileScreen(
    selfProfile: UserProfileEntity?,
    myVideos: List<VideoPostEntity>,
    likedVideos: List<VideoPostEntity>,
    followingCount: Int,
    onEditProfile: () -> Unit,
    onOpenAccountSetup: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenVideosFeed: () -> Unit,
    onDeleteVideo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val semantic = LocalSemanticColors.current
    val displayName = selfProfile?.displayName?.ifBlank { null }
        ?: stringResource(R.string.my_profile_default_name)
    val handleId = selfProfile?.handleId?.ifBlank { null }
    val isVerified = selfProfile?.isPhoneVerified == true
    val totalLikes = remember(myVideos) { myVideos.sumOf { it.likesCount } }

    // 0 = My Videos, 1 = Liked Videos
    var selectedGridTab by remember { mutableIntStateOf(0) }
    val displayedVideos = if (selectedGridTab == 0) myVideos else likedVideos

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatar(
                        displayName = displayName,
                        avatarPath = selfProfile?.avatarPath ?: "",
                        size = 94.dp,
                        contentDescription = displayName
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleLarge,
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
                                if (handleId != null) append("@$handleId")
                                else append(stringResource(R.string.tap_to_setup_profile))
                                if (!selfProfile?.phoneNumber.isNullOrBlank()) {
                                    append(" • ${selfProfile?.phoneNumber}")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = semantic.slateBody,
                            textAlign = TextAlign.Center
                        )
                    }

                    // TikTok-style stats row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatColumn(
                            value = followingCount.toString(),
                            label = stringResource(R.string.stat_following)
                        )
                        StatColumn(
                            value = "0",
                            label = stringResource(R.string.stat_followers)
                        )
                        StatColumn(
                            value = totalLikes.toString(),
                            label = stringResource(R.string.stat_likes)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (selfProfile == null) onOpenAccountSetup() else onEditProfile()
                            },
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_edit_or_create_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selfProfile == null) {
                                    stringResource(R.string.account_title)
                                } else {
                                    stringResource(R.string.btn_edit_profile)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenCamera,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_add_video_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.btn_post_video),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.profile_tab_videos))
                        }

                        OutlinedButton(
                            onClick = onOpenSettings,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("profile_open_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.cd_settings),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // TikTok-style Grid Tabs (Videos | Liked)
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                    ) {
                        ProfileGridTab(
                            icon = Icons.Filled.GridOn,
                            label = "${stringResource(R.string.profile_tab_videos)} (${myVideos.size})",
                            selected = selectedGridTab == 0,
                            onClick = { selectedGridTab = 0 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_tab_videos")
                        )
                        ProfileGridTab(
                            icon = Icons.Filled.Favorite,
                            label = "${stringResource(R.string.profile_tab_liked)} (${likedVideos.size})",
                            selected = selectedGridTab == 1,
                            onClick = { selectedGridTab = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_tab_liked")
                        )
                    }
                    HorizontalDivider(color = semantic.cardBorder)
                }
            }

            if (displayedVideos.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedGridTab == 0) Icons.Filled.Videocam else Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = semantic.slateBody,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = stringResource(
                                if (selectedGridTab == 0) R.string.profile_no_videos else R.string.profile_no_liked_videos
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = semantic.slateBody,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // 3-column tight TikTok grid
                val rows = displayedVideos.chunked(3)
                items(rows.size) { rowIndex ->
                    val rowItems = rows[rowIndex]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        rowItems.forEach { post ->
                            ProfileVideoTile(
                                post = post,
                                showDelete = selectedGridTab == 0,
                                onOpen = onOpenVideosFeed,
                                onDelete = { onDeleteVideo(post.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileGridTab(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.onSurface
    val inactiveColor = LocalSemanticColors.current.slateBody
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(top = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) activeColor else inactiveColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) activeColor else inactiveColor
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(2.5.dp)
                .background(if (selected) activeColor else Color.Transparent)
        )
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = LocalSemanticColors.current.navyTitle
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = LocalSemanticColors.current.slateBody
        )
    }
}

@Composable
private fun ProfileVideoTile(
    post: VideoPostEntity,
    showDelete: Boolean,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = TikTokBlack,
        modifier = modifier
            .aspectRatio(0.72f)
            .clickable(onClick = onOpen)
            .testTag("profile_video_tile_${post.id}")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Icon(
                imageVector = Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.72f),
                modifier = Modifier
                    .size(34.dp)
                    .align(Alignment.Center)
            )
            if (showDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_post),
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = if (post.isLikedBySelf) TikTokPink else Color.White,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = post.likesCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}
