package com.example.shelfandroid.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shelfandroid.R
import com.example.shelfandroid.ui.theme.ShelfAndroidTheme
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    state: SettingsUiState,
    onWeeklyBackupChange: (Boolean) -> Unit,
    onBackupNow: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.action_back)) } },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.backup_heading),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = stringResource(
                    R.string.last_backup,
                    lastBackupText(state.lastBackupMillis, never = stringResource(R.string.last_backup_never)),
                ),
                style = MaterialTheme.typography.bodyLarge,
            )
            Button(
                onClick = onBackupNow,
                enabled = !state.backupRunning,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(if (state.backupRunning) R.string.backup_running else R.string.backup_now))
            }
            // The whole row is the switch. The label and the switch are read as one control,
            // and the touch target is the full width of the row.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .toggleable(
                        value = state.weeklyBackup,
                        role = Role.Switch,
                        onValueChange = onWeeklyBackupChange,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(stringResource(R.string.backup_weekly), style = MaterialTheme.typography.bodyLarge)
                Switch(checked = state.weeklyBackup, onCheckedChange = null)
            }
            Text(
                text = stringResource(R.string.backup_note),
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

/** [never], or the date and time in the format of the user's language and region. */
internal fun lastBackupText(millis: Long?, never: String): String =
    if (millis == null) {
        never
    } else {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))
    }

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    ShelfAndroidTheme {
        SettingsScreen(
            state = SettingsUiState(weeklyBackup = true, lastBackupMillis = 1_700_000_000_000L),
            onWeeklyBackupChange = {}, onBackupNow = {}, onBack = {},
        )
    }
}
