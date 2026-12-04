package com.example.shelfandroid.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shelfandroid.data.sampleBooks
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.SortOrder
import com.example.shelfandroid.model.label
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    state: LibraryUiState,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (ReadingStatus?) -> Unit,
    onOrderChange: (SortOrder) -> Unit,
    onBookClick: (Long) -> Unit,
    onAddClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Shelf") },
                actions = {
                    if (state is LibraryUiState.Success) {
                        SortMenu(current = state.order, onOrderChange = onOrderChange)
                    }
                    MoreMenu(onSearchClick = onSearchClick, onSettingsClick = onSettingsClick)
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                modifier = Modifier.semantics { contentDescription = "Add a book" },
            ) {
                // The "+" is decoration. TalkBack reads the description above instead.
                Text("+", modifier = Modifier.clearAndSetSemantics { })
            }
        },
    ) { innerPadding ->
        when (state) {
            LibraryUiState.Loading -> CenteredMessage(innerPadding) {
                CircularProgressIndicator()
            }

            is LibraryUiState.Error -> CenteredMessage(innerPadding) {
                Text(state.message, textAlign = TextAlign.Center)
                Button(onClick = onRetry) { Text("Try again") }
            }

            is LibraryUiState.Success -> LibraryContent(
                state = state,
                onQueryChange = onQueryChange,
                onStatusFilterChange = onStatusFilterChange,
                onBookClick = onBookClick,
                contentPadding = innerPadding,
            )
        }
    }
}

@Composable
private fun LibraryContent(
    state: LibraryUiState.Success,
    onQueryChange: (String) -> Unit,
    onStatusFilterChange: (ReadingStatus?) -> Unit,
    onBookClick: (Long) -> Unit,
    contentPadding: PaddingValues,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SearchField(query = state.query, onQueryChange = onQueryChange)
        StatusFilterRow(selected = state.statusFilter, onSelected = onStatusFilterChange)

        if (state.books.isEmpty()) {
            val message = if (state.isEmptyBecauseOfFilters) {
                "No books match your search."
            } else {
                "Your shelf is empty. Tap + to add a book."
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(message, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                items(items = state.books, key = { it.id }) { book ->
                    BookRow(book = book, onClick = { onBookClick(book.id) })
                }
            }
        }
    }
}

@Composable
private fun CenteredMessage(
    padding: PaddingValues,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        content()
    }
}

@Composable
private fun SortMenu(current: SortOrder, onOrderChange: (SortOrder) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    TextButton(onClick = { expanded = true }) { Text("Sort: ${current.label()}") }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        SortOrder.entries.forEach { order ->
            DropdownMenuItem(
                text = { Text(order.label()) },
                onClick = {
                    onOrderChange(order)
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun MoreMenu(onSearchClick: () -> Unit, onSettingsClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    TextButton(
        onClick = { expanded = true },
        modifier = Modifier.semantics { contentDescription = "More options" },
    ) {
        Text("\u22EE", modifier = Modifier.clearAndSetSemantics { })
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        DropdownMenuItem(
            text = { Text("Find books online") },
            onClick = {
                expanded = false
                onSearchClick()
            },
        )
        DropdownMenuItem(
            text = { Text("Settings") },
            onClick = {
                expanded = false
                onSettingsClick()
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LibraryScreenPreview() {
    ShelfAndroidTheme {
        LibraryScreen(
            state = libraryState(sampleBooks(), "", null, SortOrder.TITLE),
            onQueryChange = {}, onStatusFilterChange = {}, onOrderChange = {},
            onBookClick = {}, onAddClick = {}, onSearchClick = {}, onSettingsClick = {}, onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LibraryLoadingPreview() {
    ShelfAndroidTheme {
        LibraryScreen(
            state = LibraryUiState.Loading,
            onQueryChange = {}, onStatusFilterChange = {}, onOrderChange = {},
            onBookClick = {}, onAddClick = {}, onSearchClick = {}, onSettingsClick = {}, onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun LibraryErrorPreview() {
    ShelfAndroidTheme {
        LibraryScreen(
            state = LibraryUiState.Error("Could not load your books."),
            onQueryChange = {}, onStatusFilterChange = {}, onOrderChange = {},
            onBookClick = {}, onAddClick = {}, onSearchClick = {}, onSettingsClick = {}, onRetry = {},
        )
    }
}
