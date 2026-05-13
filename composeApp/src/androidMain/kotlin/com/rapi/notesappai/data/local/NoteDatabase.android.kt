package com.rapi.notesappai.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<NoteDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("notes_v2.db")
    return Room.databaseBuilder<NoteDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    ).fallbackToDestructiveMigration(true)
}
