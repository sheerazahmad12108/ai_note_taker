package com.example.ainotetaker.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.*
import androidx.core.content.edit
import com.example.ainotetaker.R
import com.example.ainotetaker.activities.MainActivity

object LanguageManager {

//    fun setLocale(context: Context, languageCode: String) {
//        saveLanguage(context, languageCode)
//
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            val localeList = LocaleListCompat.forLanguageTags(languageCode)
//            AppCompatDelegate.setApplicationLocales(localeList)
//
//            if (context is Activity) {
//                context.recreate()
//            }
//        } else {
//            if (context is Activity) {
//                context.recreate()
//            }
//        }
//    }

    fun restartApp(activity: Activity) {
        val intent = Intent(activity, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
        activity.startActivity(intent)
        activity.finish()
    }

    fun wrapContextWithLocale(context: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = context.resources.configuration
        config.setLocale(locale)
        config.setLayoutDirection(locale)

        return context.createConfigurationContext(config)
    }

    fun getSavedLanguage(context: Context): String {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getString("language", "en") ?: "en"
    }
    fun getSavedLanguageName(context: Context): String {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .getString("languageName", context.getString(R.string.english)) ?: context.getString(R.string.english)
    }

    fun saveLanguage(context: Context, code: String) {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .edit {
                putString("language", code)
            }
    }
    fun saveLanguageName(context: Context, languageName: String) {
        context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            .edit {
                putString("languageName", languageName)
            }
    }
}
