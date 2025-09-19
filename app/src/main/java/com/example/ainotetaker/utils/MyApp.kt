package com.example.ainotetaker.utils

import android.app.Application
import android.content.Context
import com.google.android.gms.ads.MobileAds

class MyApp: Application() {

    override fun attachBaseContext(base: Context) {
        val lang = LanguageManager.getSavedLanguage(base) ?: "en"
        val wrapped = LanguageManager.wrapContextWithLocale(base, lang)
        super.attachBaseContext(wrapped)
    }

    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this) {}
        com.tom_roush.pdfbox.android.PDFBoxResourceLoader.init(applicationContext)
    }
}