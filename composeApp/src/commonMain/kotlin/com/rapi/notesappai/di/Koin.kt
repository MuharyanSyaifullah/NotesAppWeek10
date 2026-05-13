package com.rapi.notesappai.di

import com.rapi.notesappai.data.remote.GeminiService
import com.rapi.notesappai.data.repository.NotesRepository
import com.rapi.notesappai.data.repository.NotesRepositoryImpl
import com.rapi.notesappai.presentation.NotesViewModel
import com.rapi.notesappai.data.local.NoteDatabase
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun initKoin(apiKey: String, appDeclaration: KoinAppDeclaration = {}) =
    startKoin {
        appDeclaration()
        modules(
            module { single(named("apiKey")) { apiKey } },
            dataModule,
            viewModelModule,
            platformModule()
        )
    }

fun initKoinIos(apiKey: String) = initKoin(apiKey)

val dataModule = module {
    single { GeminiService(get(named("apiKey"))) }
    single<NotesRepository> { NotesRepositoryImpl(get(), get()) }
    single { get<NoteDatabase>().noteDao() }
}

val viewModelModule = module {
    factory { NotesViewModel(get()) }
}

expect fun platformModule(): Module
