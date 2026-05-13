package com.rapi.notesappai

import android.app.Application
import com.rapi.notesappai.di.initKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class NotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin(BuildConfig.GEMINI_API_KEY) {
            androidLogger()
            androidContext(this@NotesApp)
        }
    }
}
