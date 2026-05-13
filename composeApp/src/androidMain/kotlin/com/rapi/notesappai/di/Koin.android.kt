package com.rapi.notesappai.di

import com.rapi.notesappai.data.local.NoteDatabase
import com.rapi.notesappai.data.local.getDatabaseBuilder
import com.rapi.notesappai.data.local.getRoomDatabase
import org.koin.dsl.module

actual fun platformModule() = module {
    single<NoteDatabase> { getRoomDatabase(getDatabaseBuilder(get())) }
}
