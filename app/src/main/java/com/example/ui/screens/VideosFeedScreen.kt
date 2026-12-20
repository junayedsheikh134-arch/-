package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.VideoView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.VideoCommentEntity
import com.example.data.VideoPostEntity
import com.example.ui.components.UserAvatar
import com.example.ui.theme.LocalSemanticColors
import com.example.ui.theme.TikTokBlack
import com.example.ui.theme.TikTokCyan
import com.example.ui.theme.TikTokGold
import com.example.ui.theme.TikTokPink
import com.example.ui.theme.TikTokSurfaceDark
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current

    // 0 = Following, 1 = For You (default TikTok behavior)
    var selectedFeedTab by remember { mutableIntStateOf(1) }
    var activeCommentVideoId by remember { mutableStateOf<Long?>(null) }
    var bookmarkedIds by remember { mutableStateOf<Set<Long>>(emptySet()) }

    val displayedVideos = remember(videos, followedUids, selectedFeedTab) {
        if (selectedFeedTab == 0) {
            videos.filter { it.authorUid in followedUids }
        } else {
            videos
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TikTokBlack)
    ) {
        if (displayedVideos.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = TikTokSurfaceDark,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.size(92.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = null,
                            tint = TikTokPink,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = if (selectedFeedTab == 0) {
                        stringResource(R.string.feed_following_empty)
                    } else {
                        stringResource(R.string.videos_empty_title)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.videos_empty_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onOpenCamera,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TikTokPink,
                        contentColor = Color.White
                    ),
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
                    Text(
                        text = stringResource(R.string.btn_post_video),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { displayedVideos.size })

            VerticalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .background(TikTokBlack)
                    .testTag("videos_vertical_pager")
            ) { page ->
                val post = displayedVideos[page]
                val isActivePage = pagerState.currentPage == page
                val commentCount = remember(comments, post.id) { comments.count { it.videoId == post.id } }
                val isFollowed = post.authorUid in followedUids
                val isBookmarked = post.id in bookmarkedIds

                VideoReelPage(
                    post = post,
                    isActivePage = isActivePage,
                    autoplay = autoplay,
                    isSelfPost = post.authorUid == selfUid,
                    isFollowed = isFollowed,
                    isBookmarked = isBookmarked,
                    commentCount = commentCount,
                    onToggleLike = { onToggleLike(post) },
                    onToggleFollow = { onToggleFollow(post.authorUid, post.authorName) },
                    onToggleBookmark = {
                        bookmarkedIds = if (isBookmarked) bookmarkedIds - post.id else bookmarkedIds + post.id
                    },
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
        }

        // Top subtle gradient scrim for crisp TikTok top bar readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent)
                    )
                )
        )

        // Authentic TikTok Top Bar: Following | For You + Search icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.size(48.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                TikTokTopTab(
                    label = stringResource(R.string.feed_tab_following),
                    selected = selectedFeedTab == 0,
                    onClick = { selectedFeedTab = 0 },
                    testTag = "tiktok_tab_following"
                )
                Text(
                    text = "|",
                    color = Color.White.copy(alpha = 0.3f),
                    style = MaterialTheme.typography.titleMedium
                )
                TikTokTopTab(
                    label = stringResource(R.string.feed_tab_for_you),
                    selected = selectedFeedTab == 1,
                    onClick = { selectedFeedTab = 1 },
                    testTag = "tiktok_tab_for_you"
                )
            }

            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("tiktok_top_search_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.cd_search),
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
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
                            .height(240.dp)
                    ) {
                        items(items = videoComments, key = { it.id }) { item ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                UserAvatar(
                                    displayName = item.authorName,
                                    avatarPath = "",
                                    size = 34.dp
                                )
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
                            tint = TikTokPink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TikTokTopTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(if (selected) Color.White else Color.Transparent)
        )
    }
}

@Composable
private fun VideoReelPage(
    post: VideoPostEntity,
    isActivePage: Boolean,
    autoplay: Boolean,
    isSelfPost: Boolean,
    isFollowed: Boolean,
    isBookmarked: Boolean,
    commentCount: Int,
    onToggleLike: () -> Unit,
    onToggleFollow: () -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var userPaused by remember(post.id) { mutableStateOf(!autoplay) }
    var videoViewRef by remember(post.id) { mutableStateOf<VideoView?>(null) }
    var progressFraction by remember(post.id) { mutableFloatStateOf(0f) }

    // Double-tap heart burst animation
    val heartScale = remember { Animatable(0f) }
    val heartAlpha = remember { Animatable(0f) }

    // Smooth vinyl disc rotation
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_spin")
    val discAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "disc_rotation"
    )

    // Like icon pop animation
    val likePopScale = remember { Animatable(1f) }
    LaunchedEffect(post.isLikedBySelf) {
        if (post.isLikedBySelf) {
            likePopScale.snapTo(0.75f)
            likePopScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    // Lightweight progress bar updater while active video plays
    LaunchedEffect(isActivePage, userPaused, post.id) {
        while (isActivePage && !userPaused) {
            val vv = videoViewRef
            if (vv != null) {
                runCatching {
                    val dur = vv.duration
                    val pos = vv.currentPosition
                    if (dur > 0) progressFraction = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                }
            }
            delay(180L)
        }
    }

    DisposableEffect(post.id) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TikTokBlack)
            .pointerInput(post.id, isActivePage, post.isLikedBySelf) {
                detectTapGestures(
                    onTap = {
                        userPaused = !userPaused
                        videoViewRef?.let { vv ->
                            if (userPaused && vv.isPlaying) vv.pause()
                            else if (!userPaused && isActivePage) vv.start()
                        }
                    },
                    onDoubleTap = {
                        if (!post.isLikedBySelf) onToggleLike()
                        scope.launch {
                            heartScale.snapTo(0.3f)
                            heartAlpha.snapTo(1f)
                            heartScale.animateTo(
                                targetValue = 1.25f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                            heartAlpha.animateTo(0f, animationSpec = tween(420))
                        }
                    }
                )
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
                tint = Color.White.copy(alpha = 0.45f),
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
            )
        }

        // Translucent Play Indicator when paused
        if (userPaused) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.42f),
                modifier = Modifier
                    .size(72.dp)
                    .align(Alignment.Center)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
        }

        // Double-tap bursting crimson heart
        if (heartAlpha.value > 0.01f) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = TikTokPink,
                modifier = Modifier
                    .size(116.dp)
                    .align(Alignment.Center)
                    .scale(heartScale.value)
                    .alpha(heartAlpha.value)
            )
        }

        // Bottom gradient scrim for readable captions & icons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.82f))
                    )
                )
        )

        // Right-side TikTok vertical action rail
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 10.dp, bottom = 22.dp)
        ) {
            // Creator avatar with overlapping crimson + Follow badge
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.White, CircleShape)
                ) {
                    UserAvatar(
                        displayName = post.authorName,
                        avatarPath = post.authorAvatarPath,
                        size = 50.dp
                    )
                }
                if (!isSelfPost) {
                    Surface(
                        shape = CircleShape,
                        color = if (isFollowed) TikTokCyan else TikTokPink,
                        modifier = Modifier
                            .offset(y = 10.dp)
                            .size(24.dp)
                            .clickable(onClick = onToggleFollow)
                            .testTag("follow_reel_${post.authorUid}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isFollowed) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = stringResource(if (isFollowed) R.string.btn_following else R.string.btn_follow),
                                tint = if (isFollowed) TikTokBlack else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Like
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleLike,
                    modifier = Modifier.testTag("like_video_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isLikedBySelf) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.label_like),
                        tint = if (post.isLikedBySelf) TikTokPink else Color.White,
                        modifier = Modifier
                            .size(34.dp)
                            .scale(likePopScale.value)
                    )
                }
                Text(
                    text = post.likesCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            // Comment
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onOpenComments,
                    modifier = Modifier.testTag("comment_video_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ChatBubble,
                        contentDescription = stringResource(R.string.label_comment),
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = commentCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            // Bookmark / Save
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(
                    onClick = onToggleBookmark,
                    modifier = Modifier.testTag("bookmark_video_${post.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = stringResource(if (isBookmarked) R.string.label_saved else R.string.label_bookmark),
                        tint = if (isBookmarked) TikTokGold else Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = stringResource(if (isBookmarked) R.string.label_saved else R.string.label_bookmark),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            // Share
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

            // Spinning vinyl music disc
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .rotate(if (isActivePage && !userPaused) discAngle else 0f)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            colors = listOf(
                                TikTokSurfaceDark,
                                Color.DarkGray,
                                TikTokSurfaceDark,
                                Color.Gray,
                                TikTokSurfaceDark
                            )
                        )
                    )
                    .border(6.dp, Color.Black.copy(alpha = 0.85f), CircleShape)
            ) {
                UserAvatar(
                    displayName = post.authorName,
                    avatarPath = post.authorAvatarPath,
                    size = 24.dp
                )
            }
        }

        // Bottom-left creator info, caption & sound ticker
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 88.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "@${post.authorHandle}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (post.caption.isNotBlank()) {
                Text(
                    text = post.caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${stringResource(R.string.feed_original_sound)} ${post.authorName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Sleek bottom playback progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.BottomCenter)
                .background(Color.White.copy(alpha = 0.22f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progressFraction)
                    .height(2.5.dp)
                    .background(Color.White)
            )
        }
    }
}
