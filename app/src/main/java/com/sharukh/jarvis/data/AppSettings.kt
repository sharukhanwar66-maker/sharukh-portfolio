package com.sharukh.jarvis.data

enum class AssistantLanguage(val displayName: String, val localeTag: String) {
    ENGLISH("English", "en-US"),
    HINDI("Hindi", "hi-IN"),
    TELUGU("Telugu", "te-IN")
}

data class AppSettings(
    val endpoint: String = "",
    val model: String = "",
    val language: AssistantLanguage = AssistantLanguage.ENGLISH,
    val voiceOutput: Boolean = true,
    val speechRate: Float = 1f,
    val speechVolume: Float = 1f,
    val darkTheme: Boolean = true,
    val saveHistory: Boolean = true,
    val conversationJson: String = ""
)
