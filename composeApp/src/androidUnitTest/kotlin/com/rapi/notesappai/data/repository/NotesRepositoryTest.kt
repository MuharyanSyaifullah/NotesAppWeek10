package com.rapi.notesappai.data.repository

import com.rapi.notesappai.data.local.NoteDao
import com.rapi.notesappai.data.model.Note
import com.rapi.notesappai.data.remote.GeminiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class NotesRepositoryTest {

    private lateinit var repository: NotesRepositoryImpl
    private val geminiService: GeminiService = mockk()
    private val noteDao: NoteDao = mockk()

    @BeforeTest
    fun setup() {
        repository = NotesRepositoryImpl(geminiService, noteDao)
    }

    @Test
    fun `getAllNotes should return notes from dao`() = runTest {
        val notes = listOf(Note("1", "Title", "Content", "Date"))
        coEvery { noteDao.getAllNotes() } returns flowOf(notes)

        repository.getAllNotes().collect {
            assertEquals(notes, it)
        }
    }

    @Test
    fun `saveNote should call dao insert`() = runTest {
        val note = Note("1", "Title", "Content", "Date")
        coEvery { noteDao.insertNote(any()) } returns Unit

        repository.saveNote(note)

        coVerify { noteDao.insertNote(note) }
    }

    @Test
    fun `updateNote should call dao insert`() = runTest {
        val note = Note("1", "Title", "Content", "Date")
        coEvery { noteDao.insertNote(any()) } returns Unit

        repository.updateNote(note)

        coVerify { noteDao.insertNote(note) }
    }

    @Test
    fun `deleteNote should call dao delete`() = runTest {
        val note = Note("1", "Title", "Content", "Date")
        coEvery { noteDao.deleteNote(any()) } returns Unit

        repository.deleteNote(note)

        coVerify { noteDao.deleteNote(note) }
    }

    @Test
    fun `summarizeNote should return success when service succeeds`() = runTest {
        val note = Note("1", "Title", "Content", "Date")
        coEvery { geminiService.generateContent(any()) } returns Result.success("Summary")

        val result = repository.summarizeNote(note)

        assertEquals("Summary", result.getOrNull())
    }
}
