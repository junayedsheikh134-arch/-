package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.VideoView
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.VideoCommentEntity
import com.example.data.VideoPostEntity
import com.example.ui.components.UserAvatar
import com.example.ui.theme.CallEndRed
import com.example.ui.theme.LocalSemanticColors
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideosFeedScreen(
    videos: List<VideoPostEntity>,
    comments: List<VideoCommentEntity>,
    followedUids: Set<String>,
    selfUid: String,
    selfDisplayName: String,
    autoplay: Boolean,
    onToggleLike: (VideoPostEntity) -> Unit,
    onToggleFollow: (targetUid: String, targetName: String) -> Unit,
    onAddComment: (videoId: Long, authorName: String, text: String) -> Unit,
    onDeleteVideo: (Long) -> Unit,
    onOpenCamera: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    var activeCommentVideoId by remember { mutableStateOf<Long?>(null) }

    if (videos.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(88.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.videos_empty_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = semantic.navyTitle,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.videos_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = semantic.slateBody,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onOpenCamera,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("empty_post_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Videocam,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_post_video))
                }
            }
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { videos.size })

    VerticalPager(
        state = pagerState,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("videos_vertical_pager")
    ) { page ->
        val post = videos[page]
        val isActivePage = pagerState.currentPage == page
        val commentCount = remember(comments, post.id) { comments.count { it.videoId == post.id } }
        val isFollowed = post.authorUid in followedUids

        VideoReelPage(
            post = post,
            isActivePage = isActivePage,
            autoplay = autoplay,
            isSelfPost = post.authorUid == selfUid,
            isFollowed = isFollowed,
            commentCount = commentCount,
            onToggleLike = { onToggleLike(post) },
            onToggleFollow = { onToggleFollow(post.authorUid, post.authorName) },
            onOpenComments = { activeCommentVideoId = post.id },
            onShare = {
                val shareText = buildString {
                    append(post.authorName)
                    if (post.caption.isNotBlank()) {
                        append(": ")
                        append(post.caption)
                    }
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, shareText)
                }
                runCatching {
                    context.startActivity(Intent.createChooser(shareIntent, post.authorName))
                }
            },
            onDelete = { onDeleteVideo(post.id) }
        )
    }

    activeCommentVideoId?.let { videoId ->
        val videoComments = remember(comments, videoId) { comments.filter { it.videoId == videoId } }
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var draftComment by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { activeCommentVideoId = null },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${stringResource(R.string.comments_title)} (${videoComments.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (videoComments.isEmpty()) {
                    Text(
                        text = stringResource(R.string.comments_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = semantic.slateBody,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    ) {
                        items(items = videoComments, key = { it.id }) { item ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = item.authorName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = semantic.navyTitle
                                )
                                Text(
                                    text = item.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = draftComment,
                        onValueChange = { draftComment = it },
                        placeholder = { Text(stringResource(R.string.comment_hint)) },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("video_comment_input")
                    )
                    IconButton(
                        onClick = {
                            if (draftComment.isNotBlank()) {
                                onAddComment(videoId, selfDisplayName, draftComment)
                                draftComment = ""
                            }
                        },
                        modifier = Modifier.testTag("send_video_comment_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send_message),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoReelPage(
    post: VideoPostEntity,
    isActivePage: Boolean,
    autoplay: Boolean,
    isSelfPost: Boolean,
    isFollowed: Boolean,
    commentCount: Int,
    onToggleLike: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    var userPaused by remember(post.id) { mutableStateOf(!autoplay) }
    var videoViewRef by remember(post.id) { mutableStateOf<VideoView?>(null) }

    DisposableEffect(post.id) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable {
                userPaused = !userPaused
                videoViewRef?.let { vv ->
                    if (userPaused && vv.isPlaying) vv.pause()
                    else if (!userPaused && isActivePage) vv.start()
                }
            }
    ) {
        val fileExists = remember(post.videoFilePath) { File(post.videoFilePath).exists() }
        if (fileExists) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoURI(Uri.fromFile(File(post.videoFilePath)))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            if (isActivePage && !userPaused) {
                                start()
                            }
                        }
                        videoViewRef = this
                    }
                },
                update = { vv ->
                    videoViewRef = vv
                    if (isActivePage && !userPaused) {
                        if (!vv.isPlaying) runCatching { vv.start() }
                    } else {
                        if (vv.isPlaying) runCatching { vv.pause() }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Videocam,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.5f),
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
            )
        }

        if (userPaused) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }

        // Bottom gradient scrim for readable captions
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                    )
                )
        )

        // Right-side TikTok action stack
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 28.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("like_video_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isLikedBySelf) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.label_like),
                        tint = if (post.isLikedBySelf) CallEndRed else Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = post.likesCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenComments,
                    modifier = Modifier.testTag("comment_video_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubble,
                        contentDescription = stringResource(R.string.label_comment),
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = commentCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onShare,
                    modifier = Modifier.testTag("share_video_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.label_share),
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.label_share),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            if (isSelfPost) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_video_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_post),
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        // Bottom-left creator info & caption
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 86.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UserAvatar(
                    displayName = post.authorName,
                    avatarPath = post.authorAvatarPath,
                    size = 42.dp
                )
                Column {
                    Text(
                        text = "@${post.authorHandle}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = post.authorName,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                if (!isSelfPost) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isFollowed) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primary,
                        border = if (isFollowed) BorderStroke(1.dp, Color.White) else null,
                        modifier = Modifier
                            .clickable(onClick = onToggleFollow)
                            .testTag("follow_reel_${post.authorUid}")
                    ) {
                        Text(
                            text = stringResource(if (isFollowed) R.string.btn_following else R.string.btn_follow),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    }
}
