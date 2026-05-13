package com.rapi.notesappai.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.rapi.notesappai.data.model.Note
import com.rapi.notesappai.data.repository.NotesRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NotesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val repository: NotesRepository = mockk()

    @Test
    fun testAddNoteFlow() {
        coEvery { repository.getAllNotes() } returns flowOf(emptyList())
        coEvery { repository.saveNote(any()) } returns Unit

        val viewModel = NotesViewModel(repository)

        composeTestRule.setContent {
            NotesScreen(viewModel = viewModel)
        }

        // Check if title input exists
        composeTestRule.onNodeWithTag(TestTags.TITLE_INPUT).assertIsDisplayed()
        
        // Input title and content
        composeTestRule.onNodeWithTag(TestTags.TITLE_INPUT).performTextInput("Test Title")
        composeTestRule.onNodeWithTag(TestTags.CONTENT_INPUT).performTextInput("Test Content")
        
        // Click add button
        composeTestRule.onNodeWithTag(TestTags.ADD_BUTTON).performClick()
    }

    @Test
    fun testDisplayNotes() {
        val notes = listOf(Note("1", "Hello", "World", "Date"))
        coEvery { repository.getAllNotes() } returns flowOf(notes)

        val viewModel = NotesViewModel(repository)

        composeTestRule.setContent {
            NotesScreen(viewModel = viewModel)
        }

        // Check if note item is displayed
        composeTestRule.onNodeWithTag(TestTags.NOTE_ITEM).assertIsDisplayed()
    }

    @Test
    fun testEmptyState() {
        coEvery { repository.getAllNotes() } returns flowOf(emptyList())

        val viewModel = NotesViewModel(repository)
        viewModel.setScreen(Screen.FAVORITES)

        composeTestRule.setContent {
            NotesScreen(viewModel = viewModel)
        }

        // Check if empty state is displayed in Favorites
        composeTestRule.onNodeWithTag(TestTags.EMPTY_STATE).assertIsDisplayed()
    }
}
