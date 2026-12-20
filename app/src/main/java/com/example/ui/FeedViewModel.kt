package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppSettingsRepository
import com.example.data.AppSettingsState
import com.example.data.AudienceOption
import com.example.data.FollowRelationEntity
import com.example.data.StoryItemEntity
import com.example.data.UserProfileEntity
import com.example.data.VideoCommentEntity
import com.example.data.VideoPostEntity
import com.example.util.PostMediaStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class FeedViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val videoDao = db.videoPostDao()
    private val commentDao = db.videoCommentDao()
    private val storyDao = db.storyItemDao()
    private val followDao = db.followDao()
    val settingsRepo = AppSettingsRepository(application)

    val videos: StateFlow<List<VideoPostEntity>> = videoDao.observeAllVideos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val comments: StateFlow<List<VideoCommentEntity>> = commentDao.observeAllComments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stories: StateFlow<List<StoryItemEntity>> = storyDao.observeAllStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followedUids: StateFlow<Set<String>> = followDao.observeAllFollows()
        .map { list -> list.map { it.targetUid }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val settings: StateFlow<AppSettingsState> = settingsRepo.state

    private val _cacheSizeLabel = MutableStateFlow("0.00 MB")
    val cacheSizeLabel: StateFlow<String> = _cacheSizeLabel.asStateFlow()

    init {
        refreshCacheSize()
    }

    fun refreshCacheSize() {
        viewModelScope.launch {
            _cacheSizeLabel.value = PostMediaStorage.computeCacheSizeMb(getApplication())
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            PostMediaStorage.clearAppCache(getApplication())
            _cacheSizeLabel.value = PostMediaStorage.computeCacheSizeMb(getApplication())
        }
    }

    suspend fun copyMedia(uri: Uri, isVideo: Boolean, asStory: Boolean): String? =
        PostMediaStorage.copyMediaToAppStorage(
            context = getApplication(),
            sourceUri = uri,
            isVideo = isVideo,
            folderName = if (asStory) "stories" else "videos"
        )

    suspend fun persistTempCapture(file: File, isVideo: Boolean, asStory: Boolean): String? =
        PostMediaStorage.moveTempCaptureToStorage(
            context = getApplication(),
            tempFile = file,
            isVideo = isVideo,
            folderName = if (asStory) "stories" else "videos"
        )

    fun publishVideo(author: UserProfileEntity?, videoPath: String, caption: String) {
        viewModelScope.launch {
            videoDao.insert(
                VideoPostEntity(
                    authorUid = author?.uid ?: "self_profile",
                    authorName = author?.displayName?.ifBlank { null } ?: "আমার প্রোফাইল",
                    authorHandle = author?.handleId?.ifBlank { null } ?: "rafi_gc_user",
                    authorAvatarPath = author?.avatarPath ?: "",
                    caption = caption.trim(),
                    videoFilePath = videoPath
                )
            )
        }
    }

    fun deleteVideo(id: Long) {
        viewModelScope.launch {
            commentDao.deleteForVideo(id)
            videoDao.deleteById(id)
        }
    }

    fun toggleLike(post: VideoPostEntity) {
        viewModelScope.launch {
            val nextLiked = !post.isLikedBySelf
            val nextCount = (post.likesCount + if (nextLiked) 1 else -1).coerceAtLeast(0)
            videoDao.updateLike(post.id, nextLiked, nextCount)
        }
    }

    fun addComment(videoId: Long, authorName: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            commentDao.insert(
                VideoCommentEntity(
                    videoId = videoId,
                    authorName = authorName.ifBlank { "আমি" },
                    text = trimmed
                )
            )
        }
    }

    fun publishStory(
        author: UserProfileEntity?,
        mediaPath: String,
        isVideo: Boolean,
        caption: String
    ) {
        viewModelScope.launch {
            storyDao.insert(
                StoryItemEntity(
                    authorUid = author?.uid ?: "self_profile",
                    authorName = author?.displayName?.ifBlank { null } ?: "আমার হিস্টরি",
                    authorAvatarPath = author?.avatarPath ?: "",
                    mediaPath = mediaPath,
                    isVideo = isVideo,
                    caption = caption.trim()
                )
            )
        }
    }

    fun deleteStory(id: Long) {
        viewModelScope.launch {
            storyDao.deleteById(id)
        }
    }

    fun toggleFollow(targetUid: String, targetName: String) {
        val currentlyFollowed = targetUid in followedUids.value
        viewModelScope.launch {
            if (currentlyFollowed) {
                followDao.unfollow(targetUid)
            } else {
                followDao.follow(FollowRelationEntity(targetUid = targetUid, targetName = targetName))
            }
        }
    }

    fun setPrivateAccount(value: Boolean) = settingsRepo.setPrivateAccount(value)
    fun setActivityStatus(value: Boolean) = settingsRepo.setActivityStatus(value)
    fun setWhoCanMessage(option: AudienceOption) = settingsRepo.setWhoCanMessage(option)
    fun setWhoCanComment(option: AudienceOption) = settingsRepo.setWhoCanComment(option)
    fun setDarkMode(value: Boolean) = settingsRepo.setDarkMode(value)
    fun setAutoplayVideos(value: Boolean) = settingsRepo.setAutoplayVideos(value)
    fun setDataSaver(value: Boolean) = settingsRepo.setDataSaver(value)
    fun setPushLikes(value: Boolean) = settingsRepo.setPushLikes(value)
    fun setPushComments(value: Boolean) = settingsRepo.setPushComments(value)
    fun setPushFollowers(value: Boolean) = settingsRepo.setPushFollowers(value)
    fun setPushMessages(value: Boolean) = settingsRepo.setPushMessages(value)
}
