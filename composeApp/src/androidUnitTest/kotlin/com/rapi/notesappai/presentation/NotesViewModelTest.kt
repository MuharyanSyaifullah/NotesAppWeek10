package com.rapi.notesappai.presentation

import app.cash.turbine.test
import com.rapi.notesappai.data.model.Note
import com.rapi.notesappai.data.repository.NotesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    private val repository: NotesRepository = mockk()
    private lateinit var viewModel: NotesViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.getAllNotes() } returns flowOf(emptyList())
        viewModel = NotesViewModel(repository)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have empty notes`() = runTest {
        viewModel.uiState.test {
            val item = awaitItem()
            assertTrue(item.notes.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `addNote should call repository saveNote`() = runTest {
        coEvery { repository.saveNote(any()) } returns Unit
        viewModel.onTitleChanged("New Title")
        viewModel.onContentChanged("New Content")

        viewModel.addNote()

        coVerify { repository.saveNote(match { it.title == "New Title" && it.content == "New Content" }) }
    }

    @Test
    fun `deleteNote should call repository deleteNote`() = runTest {
        val note = Note("1", "Title", "Content", "Date")
        coEvery { repository.deleteNote(any()) } returns Unit

        viewModel.deleteNote(note)

        coVerify { repository.deleteNote(note) }
    }

    @Test
    fun `summarizeNote should update state with summary`() = runTest {
        val note = Note("1", "Title", "Content", "Date")
        coEvery { repository.summarizeNote(any()) } returns Result.success("AI Summary")

        viewModel.summarizeNote(note)

        viewModel.uiState.test {
            val item = awaitItem()
            assertEquals("AI Summary", item.aiSummary)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
