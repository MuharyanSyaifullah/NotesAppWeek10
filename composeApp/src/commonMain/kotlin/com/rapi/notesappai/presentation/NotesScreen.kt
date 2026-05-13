package com.rapi.notesappai.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.rapi.notesappai.data.model.Note

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    viewModel: NotesViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            if (uiState.currentScreen != Screen.PROFILE) {
                TopAppBar(
                    title = {
                        Text(
                            when (uiState.currentScreen) {
                                Screen.NOTES -> "NotesAppAI ✨"
                                Screen.FAVORITES -> "Favorites ❤️"
                                else -> ""
                            }
                        )
                    }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = uiState.currentScreen == Screen.NOTES,
                    onClick = { viewModel.setScreen(Screen.NOTES) },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Notes") },
                    label = { Text("Notes") }
                )
                NavigationBarItem(
                    selected = uiState.currentScreen == Screen.FAVORITES,
                    onClick = { viewModel.setScreen(Screen.FAVORITES) },
                    icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                    label = { Text("Favorites") }
                )
                NavigationBarItem(
                    selected = uiState.currentScreen == Screen.PROFILE,
                    onClick = { viewModel.setScreen(Screen.PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                    label = { Text("Profile") }
                )
            }
        }
    ) { paddingValues ->
        when (uiState.currentScreen) {
            Screen.NOTES -> NotesContent(paddingValues, uiState, viewModel)
            Screen.FAVORITES -> FavoritesContent(paddingValues, uiState, viewModel)
            Screen.PROFILE -> ProfileContent(paddingValues, uiState, viewModel)
        }
    }
}

@Composable
fun NotesContent(
    paddingValues: PaddingValues,
    uiState: NotesUiState,
    viewModel: NotesViewModel
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .testTag(TestTags.NOTES_LIST),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Tulis catatanmu dan dapatkan ringkasan instan dari AI.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Tambah Catatan",
                        style = MaterialTheme.typography.titleMedium
                    )

                    OutlinedTextField(
                        value = uiState.titleInput,
                        onValueChange = viewModel::onTitleChanged,
                        label = { Text("Judul") },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.TITLE_INPUT),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = uiState.contentInput,
                        onValueChange = viewModel::onContentChanged,
                        label = { Text("Isi Catatan") },
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.CONTENT_INPUT),
                        minLines = 3
                    )

                    Button(
                        onClick = viewModel::addNote,
                        modifier = Modifier.fillMaxWidth().testTag(TestTags.ADD_BUTTON)
                    ) {
                        Text("Simpan Catatan")
                    }
                }
            }
        }

        if (uiState.notes.isNotEmpty()) {
            item {
                Text(
                    text = "Daftar Catatan (${uiState.sortOption.name.replace("_", " ").lowercase()})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(uiState.sortedNotes) { note ->
                NoteItem(note, viewModel)
            }
        }

        if (uiState.isLoading) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Text(text = "Gemini sedang merangkum...")
                    }
                }
            }
        }

        uiState.errorMessage?.let { message ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }

        if (uiState.aiSummary.isNotBlank()) {
            item {
                AlertDialog(
                    onDismissRequest = viewModel::clearSummary,
                    confirmButton = {
                        TextButton(onClick = viewModel::clearSummary) {
                            Text("Tutup")
                        }
                    },
                    title = {
                        Text("AI Summary ✨")
                    },
                    text = {
                        Text(uiState.aiSummary)
                    }
                )
            }
        }
    }
}

@Composable
fun FavoritesContent(
    paddingValues: PaddingValues,
    uiState: NotesUiState,
    viewModel: NotesViewModel
) {
    val favoriteNotes = uiState.notes.filter { it.isFavorite }

    if (favoriteNotes.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .testTag(TestTags.EMPTY_STATE),
            contentAlignment = Alignment.Center
        ) {
            Text("Belum ada catatan favorit ❤️")
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(favoriteNotes) { note ->
                NoteItem(note, viewModel)
            }
        }
    }
}

@Composable
fun ProfileContent(
    paddingValues: PaddingValues,
    uiState: NotesUiState,
    viewModel: NotesViewModel
) {
    var showSortMenu by remember { mutableStateOf(false) }
    var showThemeMenu by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(80.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Muharyan Syaifullah",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "NIM: 123140045",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    HorizontalDivider()

                    Text(
                        text = "Pengembangan Aplikasi Mobile",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        item {
            Text(
                text = "Pengaturan",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Tema") },
                        supportingContent = { Text(uiState.themeMode.name.lowercase()) },
                        leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) },
                        trailingContent = {
                            Box {
                                TextButton(onClick = { showThemeMenu = true }) {
                                    Text("Ubah")
                                }
                                DropdownMenu(
                                    expanded = showThemeMenu,
                                    onDismissRequest = { showThemeMenu = false }
                                ) {
                                    ThemeMode.entries.forEach { mode ->
                                        DropdownMenuItem(
                                            text = { Text(mode.name.lowercase()) },
                                            onClick = {
                                                viewModel.setThemeMode(mode)
                                                showThemeMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    )
                    
                    HorizontalDivider()

                    ListItem(
                        headlineContent = { Text("Urutan Catatan") },
                        supportingContent = { Text(uiState.sortOption.name.replace("_", " ").lowercase()) },
                        leadingContent = { Icon(Icons.Default.Menu, contentDescription = null) },
                        trailingContent = {
                            Box {
                                TextButton(onClick = { showSortMenu = true }) {
                                    Text("Ubah")
                                }
                                DropdownMenu(
                                    expanded = showSortMenu,
                                    onDismissRequest = { showSortMenu = false }
                                ) {
                                    SortOption.entries.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option.name.replace("_", " ").lowercase()) },
                                            onClick = {
                                                viewModel.setSortOption(option)
                                                showSortMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NoteItem(
    note: Note,
    viewModel: NotesViewModel
) {
    Card(
        modifier = Modifier.fillMaxWidth().testTag(TestTags.NOTE_ITEM)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = {
                        viewModel.deleteNote(note)
                    },
                    modifier = Modifier.testTag(TestTags.DELETE_BUTTON)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatTimestamp(note.date),
                    style = MaterialTheme.typography.labelSmall
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            viewModel.toggleFavorite(note)
                        }
                    ) {
                        Icon(
                            imageVector = if (note.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (note.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    }

                    TextButton(
                        onClick = {
                            viewModel.summarizeNote(note)
                        }
                    ) {
                        Text("Ringkas ✨")
                    }
                }
            }
        }
    }
}

fun formatTimestamp(timestamp: String): String {
    return try {
        // Just a simple split for now if it's ISO, or return as is if it's "Hari ini"
        if (timestamp.contains("T")) {
            timestamp.split("T")[0] + " " + timestamp.split("T")[1].take(5)
        } else {
            timestamp
        }
    } catch (e: Exception) {
        timestamp
    }
}
