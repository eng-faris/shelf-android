package com.example.shelfandroid.ui.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shelfandroid.model.ReadingStatus
import com.example.shelfandroid.model.label
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text("Search title or author") },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun StatusFilterRow(
    selected: ReadingStatus?,
    onSelected: (ReadingStatus?) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selected == null,
            onClick = { onSelected(null) },
            label = { Text("All") },
        )
        ReadingStatus.entries.forEach { status ->
            FilterChip(
                selected = selected == status,
                onClick = { onSelected(status) },
                label = { Text(status.label()) },
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StatusFilterRowPreview() {
    ShelfAndroidTheme {
        StatusFilterRow(selected = ReadingStatus.READING, onSelected = {})
    }
}
