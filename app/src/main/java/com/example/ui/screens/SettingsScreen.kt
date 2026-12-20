package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettingsState
import com.example.data.AudienceOption
import com.example.ui.theme.LocalSemanticColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    cacheSizeLabel: String,
    phoneNumber: String,
    onBack: () -> Unit,
    onManageAccount: () -> Unit,
    onOpenPhoneSetup: () -> Unit,
    onPrivateAccountChange: (Boolean) -> Unit,
    onActivityStatusChange: (Boolean) -> Unit,
    onWhoMessageChange: (AudienceOption) -> Unit,
    onWhoCommentChange: (AudienceOption) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onAutoplayChange: (Boolean) -> Unit,
    onDataSaverChange: (Boolean) -> Unit,
    onPushLikesChange: (Boolean) -> Unit,
    onPushCommentsChange: (Boolean) -> Unit,
    onPushFollowersChange: (Boolean) -> Unit,
    onPushMessagesChange: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onSwitchAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val semantic = LocalSemanticColors.current
    val clearedMsg = stringResource(R.string.cache_cleared_toast)

    var showMessagePicker by remember { mutableStateOf(false) }
    var showCommentPicker by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    if (showMessagePicker) {
        AudiencePickerDialog(
            title = stringResource(R.string.setting_who_message),
            selected = settings.whoCanMessage,
            onSelect = {
                onWhoMessageChange(it)
                showMessagePicker = false
            },
            onDismiss = { showMessagePicker = false }
        )
    }

    if (showCommentPicker) {
        AudiencePickerDialog(
            title = stringResource(R.string.setting_who_comment),
            selected = settings.whoCanComment,
            onSelect = {
                onWhoCommentChange(it)
                showCommentPicker = false
            },
            onDismiss = { showCommentPicker = false }
        )
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("tiktok_settings_screen"),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = semantic.navyTitle
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Account section
                item {
                    SettingsSectionHeader(stringResource(R.string.settings_section_account))
                    SettingsGroupCard {
                        SettingsActionRow(
                            icon = Icons.Filled.AccountCircle,
                            title = stringResource(R.string.setting_manage_account),
                            subtitle = stringResource(R.string.setting_manage_account_sub),
                            onClick = onManageAccount,
                            tag = "setting_manage_account"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Filled.PhoneAndroid,
                            title = stringResource(R.string.setting_phone_verification),
                            subtitle = phoneNumber.ifBlank { "নম্বর যুক্ত করুন" },
                            onClick = onOpenPhoneSetup,
                            tag = "setting_phone_verification"
                        )
                    }
                }

                // Privacy & Safety
                item {
                    SettingsSectionHeader(stringResource(R.string.settings_section_privacy))
                    SettingsGroupCard {
                        SettingsToggleRow(
                            icon = Icons.Filled.Lock,
                            title = stringResource(R.string.setting_private_account),
                            subtitle = stringResource(R.string.setting_private_account_sub),
                            checked = settings.isPrivateAccount,
                            onCheckedChange = onPrivateAccountChange,
                            tag = "setting_private_account"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsToggleRow(
                            icon = Icons.Filled.Visibility,
                            title = stringResource(R.string.setting_activity_status),
                            subtitle = stringResource(R.string.setting_activity_status_sub),
                            checked = settings.showActivityStatus,
                            onCheckedChange = onActivityStatusChange,
                            tag = "setting_activity_status"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Filled.ChatBubbleOutline,
                            title = stringResource(R.string.setting_who_message),
                            subtitle = audienceLabel(settings.whoCanMessage),
                            onClick = { showMessagePicker = true },
                            tag = "setting_who_message"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsActionRow(
                            icon = Icons.Filled.Person,
                            title = stringResource(R.string.setting_who_comment),
                            subtitle = audienceLabel(settings.whoCanComment),
                            onClick = { showCommentPicker = true },
                            tag = "setting_who_comment"
                        )
                    }
                }

                // Content & Display (Live Dark Mode!)
                item {
                    SettingsSectionHeader(stringResource(R.string.settings_section_display))
                    SettingsGroupCard {
                        SettingsToggleRow(
                            icon = Icons.Filled.DarkMode,
                            title = stringResource(R.string.setting_dark_mode),
                            subtitle = stringResource(R.string.setting_dark_mode_sub),
                            checked = settings.isDarkMode,
                            onCheckedChange = onDarkModeChange,
                            tag = "setting_dark_mode"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsToggleRow(
                            icon = Icons.Filled.PlayCircleOutline,
                            title = stringResource(R.string.setting_autoplay),
                            subtitle = stringResource(R.string.setting_autoplay_sub),
                            checked = settings.autoplayVideos,
                            onCheckedChange = onAutoplayChange,
                            tag = "setting_autoplay"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsToggleRow(
                            icon = Icons.Filled.DataSaverOn,
                            title = stringResource(R.string.setting_data_saver),
                            subtitle = stringResource(R.string.setting_data_saver_sub),
                            checked = settings.dataSaverEnabled,
                            onCheckedChange = onDataSaverChange,
                            tag = "setting_data_saver"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsInfoRow(
                            icon = Icons.Filled.Language,
                            title = stringResource(R.string.setting_language),
                            trailingValue = stringResource(R.string.setting_language_value)
                        )
                    }
                }

                // Notifications
                item {
                    SettingsSectionHeader(stringResource(R.string.settings_section_notifications))
                    SettingsGroupCard {
                        SettingsToggleRow(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(R.string.setting_push_likes),
                            checked = settings.pushLikes,
                            onCheckedChange = onPushLikesChange,
                            tag = "setting_push_likes"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsToggleRow(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(R.string.setting_push_comments),
                            checked = settings.pushComments,
                            onCheckedChange = onPushCommentsChange,
                            tag = "setting_push_comments"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsToggleRow(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(R.string.setting_push_followers),
                            checked = settings.pushFollowers,
                            onCheckedChange = onPushFollowersChange,
                            tag = "setting_push_followers"
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsToggleRow(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(R.string.setting_push_messages),
                            checked = settings.pushMessages,
                            onCheckedChange = onPushMessagesChange,
                            tag = "setting_push_messages"
                        )
                    }
                }

                // Cache & Storage
                item {
                    SettingsSectionHeader(stringResource(R.string.settings_section_cache))
                    SettingsGroupCard {
                        SettingsActionRow(
                            icon = Icons.Filled.CleaningServices,
                            title = stringResource(R.string.setting_clear_cache),
                            subtitle = cacheSizeLabel,
                            onClick = {
                                onClearCache()
                                Toast.makeText(context, clearedMsg, Toast.LENGTH_SHORT).show()
                            },
                            tag = "setting_clear_cache"
                        )
                    }
                }

                // About & Switch Account
                item {
                    SettingsSectionHeader(stringResource(R.string.settings_section_about))
                    SettingsGroupCard {
                        SettingsInfoRow(
                            icon = Icons.Filled.Info,
                            title = stringResource(R.string.setting_version),
                            trailingValue = stringResource(R.string.setting_version_value)
                        )
                        HorizontalDivider(color = semantic.cardBorder)
                        SettingsActionRow(
                            icon = Icons.AutoMirrored.Filled.Logout,
                            title = stringResource(R.string.btn_switch_account),
                            subtitle = null,
                            onClick = onSwitchAccount,
                            tag = "setting_switch_account",
                            isDestructive = true
                        )
                    }
                }

                item {
                    Text(
                        text = stringResource(R.string.setting_local_note),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantic.slateBody,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = LocalSemanticColors.current.slateBody,
        modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
    )
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalSemanticColors.current.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    tag: String,
    isDestructive: Boolean = false
) {
    val tint = if (isDestructive) MaterialTheme.colorScheme.error else LocalSemanticColors.current.navyTitle
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = tint
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalSemanticColors.current.slateBody
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = LocalSemanticColors.current.slateBody
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
    subtitle: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = LocalSemanticColors.current.navyTitle
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalSemanticColors.current.slateBody
                )
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsInfoRow(
    icon: ImageVector,
    title: String,
    trailingValue: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = LocalSemanticColors.current.navyTitle,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = trailingValue,
            style = MaterialTheme.typography.bodyMedium,
            color = LocalSemanticColors.current.slateBody
        )
    }
}

@Composable
private fun AudiencePickerDialog(
    title: String,
    selected: AudienceOption,
    onSelect: (AudienceOption) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = {
            Column {
                AudienceOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(option) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = option == selected, onClick = { onSelect(option) })
                        Text(
                            text = audienceLabel(option),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.delete_dialog_cancel))
            }
        }
    )
}

@Composable
private fun audienceLabel(option: AudienceOption): String = when (option) {
    AudienceOption.EVERYONE -> stringResource(R.string.setting_opt_everyone)
    AudienceOption.FOLLOWERS -> stringResource(R.string.setting_opt_followers)
    AudienceOption.ONLY_ME -> stringResource(R.string.setting_opt_only_me)
}
