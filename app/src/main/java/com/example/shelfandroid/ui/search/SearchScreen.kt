package com.example.shelfandroid.ui.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shelfandroid.data.remote.SearchResult
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    state: SearchUiState,
    onQueryChange: (String) -> Unit,
    onRetry: () -> Unit,
    onResultClick: (SearchResult) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Find books online") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Title or author") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
            SearchContent(state = state, onResultClick = onResultClick, onRetry = onRetry)
        }
    }
}

@Composable
private fun SearchContent(
    state: SearchUiState,
    onResultClick: (SearchResult) -> Unit,
    onRetry: () -> Unit,
) {
    when (state) {
        SearchUiState.Idle -> Message("Type at least three letters. The search starts when you stop typing.")
        SearchUiState.Loading -> Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) { CircularProgressIndicator() }
        is SearchUiState.Empty -> Message("No books found for \"${state.query}\".")
        is SearchUiState.Error -> Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Message(state.message)
            Button(onClick = onRetry) { Text("Try again") }
        }
        is SearchUiState.Results -> LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(items = state.items, key = { it.key }) { result ->
                SearchResultRow(result = result, onClick = { onResultClick(result) })
            }
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp)
            // A screen reader announces the message when it changes, without moving the focus.
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}

@Composable
private fun SearchResultRow(result: SearchResult, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = result.title, style = MaterialTheme.typography.titleMedium)
            Text(text = result.author, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = resultDetails(result),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

/** For example "2008 · 444 pages", or "Pages unknown" when the catalogue has no page count. */
internal fun resultDetails(result: SearchResult): String {
    val parts = listOfNotNull(
        result.firstPublishYear?.toString(),
        result.pages?.let { "$it pages" } ?: "Pages unknown",
    )
    return parts.joinToString(" · ")
}

@Preview(showBackground = true)
@Composable
private fun SearchScreenPreview() {
    ShelfAndroidTheme {
        SearchScreen(
            query = "clean code",
            state = SearchUiState.Results(
                listOf(
                    SearchResult("/works/OL1W", "Clean Code", "Robert C. Martin", 2008, 444, "9780132350884"),
                    SearchResult("/works/OL2W", "Unknown Pages Book", "Someone", null, null, null),
                ),
            ),
            onQueryChange = {}, onRetry = {}, onResultClick = {}, onBack = {},
        )
    }
}
