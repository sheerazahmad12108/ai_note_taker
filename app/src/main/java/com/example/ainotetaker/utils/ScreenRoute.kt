package com.example.ainotetaker.utils

import com.example.ainotetaker.R

sealed class Screen(val route: String, val label: String, val icon: Int) {
    data object Home : Screen("home", "Home", R.drawable.home_icon)
    data object SettingsScreen : Screen("settings", "Settings", R.drawable.settings_icon)
    data object RecordVoice : Screen("record_voice", "Record voice", R.drawable.notes_icon)
    data object NotesScreen : Screen("notes_screen", "Notes Screen", R.drawable.notes_icon)
    data object TranscriptScreen : Screen("transcript_screen", "Transcript Screen", R.drawable.notes_icon)
    data object AIChat : Screen("ai_chat", "AI Chat", R.drawable.ai_chat_icon)
    data object TextViewerScreen : Screen("text_viewer", "Text Viewer", R.drawable.profile_icon)
    data object EditTextScreen : Screen("edit_text", "Text Viewer", R.drawable.profile_icon)
    data object UploadAudioVideoScreen : Screen("upload_audio_video", "Upload Audio or Video", R.drawable.profile_icon)
    data object UploadDocumentScreen : Screen("upload_document", "Upload Document", R.drawable.profile_icon)
    data object LanguageScreen : Screen("language_document", "Language Document", R.drawable.profile_icon)
    data object MinutesOfMeeting : Screen("minutes_of_meeting", "Minutes of Meeting", R.drawable.profile_icon)
}