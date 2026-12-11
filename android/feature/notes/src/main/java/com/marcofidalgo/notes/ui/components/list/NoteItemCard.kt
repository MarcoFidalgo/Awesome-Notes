package com.marcofidalgo.notes.ui.components.list

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marcofidalgo.designsystem.theme.AwesomeNotesTheme
import com.marcofidalgo.network.data.remote.dto.NoteResponse
import com.marcofidalgo.localisation.R as LR

@Composable
fun NoteItemCard(
    note: NoteResponse,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val content = note.content
                if (!content.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val updatedAt = note.updatedAt
                Text(
                    text = stringResource(LR.string.updated_at, updatedAt.take(10)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Note",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true)
@Composable
private fun NoteItemCardLightPreview() {
    AwesomeNotesTheme(darkTheme = false) {
        Box(modifier = Modifier.padding(16.dp)) {
            NoteItemCard(
                note = NoteResponse(
                    id = "1",
                    title = "Shopping List",
                    content = "Buy milk, eggs, bread, and apples.",
                    latitude = 38.71,
                    longitude = -9.13,
                    createdAt = "2025-02-17T12:00:00Z",
                    updatedAt = "2025-02-17T12:30:00Z"
                ),
                onClick = {},
                onDelete = {}
            )
        }
    }
}

@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun NoteItemCardDarkPreview() {
    AwesomeNotesTheme(darkTheme = true) {
        Box(modifier = Modifier.padding(16.dp)) {
            NoteItemCard(
                note = NoteResponse(
                    id = "1",
                    title = "Shopping List",
                    content = "Buy milk, eggs, bread, and apples.",
                    latitude = 38.71,
                    longitude = -9.13,
                    createdAt = "2025-02-17T12:00:00Z",
                    updatedAt = "2025-02-17T12:30:00Z"
                ),
                onClick = {},
                onDelete = {}
            )
        }
    }
}
