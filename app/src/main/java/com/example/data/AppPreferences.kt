package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AudienceOption(val key: String) {
    EVERYONE("everyone"),
    FOLLOWERS("followers"),
    ONLY_ME("only_me");

    companion object {
        fun fromKey(key: String?): AudienceOption =
            entries.firstOrNull { it.key == key } ?: EVERYONE
    }
}

data class AppSettingsState(
    val isPrivateAccount: Boolean = false,
    val showActivityStatus: Boolean = true,
    val whoCanMessage: AudienceOption = AudienceOption.EVERYONE,
    val whoCanComment: AudienceOption = AudienceOption.EVERYONE,
    val isDarkMode: Boolean = false,
    val autoplayVideos: Boolean = true,
    val dataSaverEnabled: Boolean = false,
    val pushLikes: Boolean = true,
    val pushComments: Boolean = true,
    val pushFollowers: Boolean = true,
    val pushMessages: Boolean = true
)

class AppSettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<AppSettingsState> = _state.asStateFlow()

    private fun load(): AppSettingsState = AppSettingsState(
        isPrivateAccount = prefs.getBoolean("private_account", false),
        showActivityStatus = prefs.getBoolean("activity_status", true),
        whoCanMessage = AudienceOption.fromKey(prefs.getString("who_message", null)),
        whoCanComment = AudienceOption.fromKey(prefs.getString("who_comment", null)),
        isDarkMode = prefs.getBoolean("dark_mode", false),
        autoplayVideos = prefs.getBoolean("autoplay_videos", true),
        dataSaverEnabled = prefs.getBoolean("data_saver", false),
        pushLikes = prefs.getBoolean("push_likes", true),
        pushComments = prefs.getBoolean("push_comments", true),
        pushFollowers = prefs.getBoolean("push_followers", true),
        pushMessages = prefs.getBoolean("push_messages", true)
    )

    fun setPrivateAccount(value: Boolean) = update("private_account", value) { it.copy(isPrivateAccount = value) }
    fun setActivityStatus(value: Boolean) = update("activity_status", value) { it.copy(showActivityStatus = value) }
    fun setDarkMode(value: Boolean) = update("dark_mode", value) { it.copy(isDarkMode = value) }
    fun setAutoplayVideos(value: Boolean) = update("autoplay_videos", value) { it.copy(autoplayVideos = value) }
    fun setDataSaver(value: Boolean) = update("data_saver", value) { it.copy(dataSaverEnabled = value) }
    fun setPushLikes(value: Boolean) = update("push_likes", value) { it.copy(pushLikes = value) }
    fun setPushComments(value: Boolean) = update("push_comments", value) { it.copy(pushComments = value) }
    fun setPushFollowers(value: Boolean) = update("push_followers", value) { it.copy(pushFollowers = value) }
    fun setPushMessages(value: Boolean) = update("push_messages", value) { it.copy(pushMessages = value) }

    fun setWhoCanMessage(option: AudienceOption) {
        prefs.edit().putString("who_message", option.key).apply()
        _state.value = _state.value.copy(whoCanMessage = option)
    }

    fun setWhoCanComment(option: AudienceOption) {
        prefs.edit().putString("who_comment", option.key).apply()
        _state.value = _state.value.copy(whoCanComment = option)
    }

    private fun update(key: String, value: Boolean, reducer: (AppSettingsState) -> AppSettingsState) {
        prefs.edit().putBoolean(key, value).apply()
        _state.value = reducer(_state.value)
    }

    companion object {
        private const val PREFS_NAME = "rafi_bhai_gc_settings"
    }
}
