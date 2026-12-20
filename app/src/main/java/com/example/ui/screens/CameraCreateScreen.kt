package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ui.theme.LocalSemanticColors
import com.example.util.AvatarStorage
import com.example.util.PostMediaStorage
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun CameraCreateScreen(
    onCopyMedia: suspend (uri: Uri, isVideo: Boolean, asStory: Boolean) -> String?,
    onPersistCapture: suspend (file: File, isVideo: Boolean, asStory: Boolean) -> String?,
    onPublishVideo: (videoPath: String, caption: String) -> Unit,
    onPublishStory: (mediaPath: String, isVideo: Boolean, caption: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    val scope = rememberCoroutineScope()

    var postAsStory by remember { mutableStateOf(false) }
    var caption by remember { mutableStateOf("") }
    var selectedPath by remember { mutableStateOf<String?>(null) }
    var selectedIsVideo by remember { mutableStateOf(false) }

    var pendingTempFile by remember { mutableStateOf<File?>(null) }
    var pendingCaptureVideo by remember { mutableStateOf(false) }

    val cameraPermissionMsg = stringResource(R.string.camera_permission_needed)
    val cameraUnavailableMsg = stringResource(R.string.camera_unavailable)
    val videoPostedMsg = stringResource(R.string.video_posted_toast)
    val storyPostedMsg = stringResource(R.string.story_posted_toast)

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingTempFile
        pendingTempFile = null
        if (success && file != null) {
            scope.launch {
                val saved = onPersistCapture(file, false, true)
                if (saved != null) {
                    selectedPath = saved
                    selectedIsVideo = false
                    postAsStory = true
                }
            }
        }
    }

    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val file = pendingTempFile
        pendingTempFile = null
        if (success && file != null) {
            scope.launch {
                val saved = onPersistCapture(file, true, postAsStory)
                if (saved != null) {
                    selectedPath = saved
                    selectedIsVideo = true
                }
            }
        }
    }

    val launchCameraNow = { isVideo: Boolean ->
        runCatching {
            val (uri, file) = PostMediaStorage.createTempCaptureUri(context, isVideo)
            pendingTempFile = file
            pendingCaptureVideo = isVideo
            if (isVideo) captureVideoLauncher.launch(uri) else takePictureLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(context, cameraUnavailableMsg, Toast.LENGTH_SHORT).show()
        }
        Unit
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraNow(pendingCaptureVideo)
        } else {
            Toast.makeText(context, cameraPermissionMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val requestCamera = { isVideo: Boolean ->
        pendingCaptureVideo = isVideo
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            launchCameraNow(isVideo)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onCopyMedia(uri, true, postAsStory)
                if (saved != null) {
                    selectedPath = saved
                    selectedIsVideo = true
                }
            }
        }
    }

    val pickPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = onCopyMedia(uri, false, true)
                if (saved != null) {
                    selectedPath = saved
                    selectedIsVideo = false
                    postAsStory = true
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.camera_title),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = semantic.navyTitle
                )
                Text(
                    text = stringResource(R.string.camera_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = semantic.slateBody
                )
            }

            // Target toggle: Video Feed vs Story
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                FilterChip(
                    selected = !postAsStory,
                    onClick = { postAsStory = false },
                    label = { Text(stringResource(R.string.post_as_video)) },
                    leadingIcon = {
                        Icon(Icons.Filled.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("chip_post_video")
                )
                FilterChip(
                    selected = postAsStory,
                    onClick = { postAsStory = true },
                    label = { Text(stringResource(R.string.post_as_story)) },
                    leadingIcon = {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    },
                    modifier = Modifier.testTag("chip_post_story")
                )
            }

            val previewPath = selectedPath
            if (previewPath == null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { requestCamera(true) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_record_video_camera")
                        ) {
                            Icon(Icons.Filled.Videocam, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.btn_record_video))
                        }

                        Button(
                            onClick = { requestCamera(false) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("btn_capture_photo_camera")
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.btn_capture_photo))
                        }

                        OutlinedButton(
                            onClick = {
                                pickVideoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_pick_gallery_video")
                        ) {
                            Icon(Icons.Filled.VideoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.btn_pick_gallery_video))
                        }

                        OutlinedButton(
                            onClick = {
                                pickPhotoLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("btn_pick_gallery_photo")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.btn_pick_gallery_photo))
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, semantic.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (selectedIsVideo) R.string.media_selected_video else R.string.media_selected_photo
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = semantic.navyTitle
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedIsVideo && File(previewPath).exists()) {
                                AndroidView(
                                    factory = { ctx ->
                                        VideoView(ctx).apply {
                                            setVideoURI(Uri.fromFile(File(previewPath)))
                                            setOnPreparedListener { mp ->
                                                mp.isLooping = true
                                                start()
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                val bmp by produceState<Bitmap?>(initialValue = null, key1 = previewPath) {
                                    value = AvatarStorage.loadBitmap(previewPath)
                                }
                                bmp?.let {
                                    Image(
                                        bitmap = it.asImageBitmap(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = caption,
                            onValueChange = { caption = it },
                            placeholder = {
                                Text(
                                    stringResource(
                                        if (postAsStory || !selectedIsVideo) R.string.story_caption_hint
                                        else R.string.video_caption_hint
                                    )
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_caption_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedPath = null
                                    caption = ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(stringResource(R.string.btn_discard))
                            }

                            Button(
                                onClick = {
                                    if (postAsStory || !selectedIsVideo) {
                                        onPublishStory(previewPath, selectedIsVideo, caption)
                                        Toast.makeText(context, storyPostedMsg, Toast.LENGTH_SHORT).show()
                                    } else {
                                        onPublishVideo(previewPath, caption)
                                        Toast.makeText(context, videoPostedMsg, Toast.LENGTH_SHORT).show()
                                    }
                                    selectedPath = null
                                    caption = ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("btn_publish_post")
                            ) {
                                Text(stringResource(R.string.btn_publish))
                            }
                        }
                    }
                }
            }
        }
    }
}
