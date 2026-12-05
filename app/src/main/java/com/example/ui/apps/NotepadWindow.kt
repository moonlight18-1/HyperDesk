package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily

@Composable
fun NotepadWindow(
    filePath: String,
    content: String,
    isDirty: Boolean,
    onContentChange: (String) -> Unit,
    onNewFile: () -> Unit,
    onSave: () -> Unit,
    onSaveAs: (String) -> Unit
) {
    var useMonospace by remember { mutableStateOf(true) }
    var showSaveAsDialog by remember { mutableStateOf(false) }

    val lineCount = remember(content) { if (content.isEmpty()) 1 else content.count { it == '\n' } + 1 }
    val wordCount = remember(content) {
        content.trim().split(Regex("\\s+")).count { it.isNotEmpty() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Editor Toolbar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isDirty) "$filePath *" else filePath,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onNewFile) {
                Icon(Icons.AutoMirrored.Rounded.NoteAdd, contentDescription = "New Document")
            }
            IconButton(
                onClick = onSave,
                modifier = Modifier.testTag("notepad_save_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = "Save Document")
            }
            IconButton(onClick = { showSaveAsDialog = true }) {
                Icon(Icons.Rounded.SaveAs, contentDescription = "Save As")
            }
            IconButton(onClick = { useMonospace = !useMonospace }) {
                Icon(
                    imageVector = Icons.Rounded.Code,
                    contentDescription = "Toggle monospace font",
                    tint = if (useMonospace) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Main Text Area
        OutlinedTextField(
            value = content,
            onValueChange = onContentChange,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = if (useMonospace) JetBrainsMonoFamily else PlusJakartaSansFamily
            ),
            placeholder = { Text("Start typing your notes or code...") },
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp)
                .testTag("notepad_editor")
        )

        // Status Bar
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = "Ln $lineCount • Words $wordCount • ${content.length} chars",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = if (useMonospace) "UTF-8 • Mono" else "UTF-8 • Sans",
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showSaveAsDialog) {
        var newPath by remember { mutableStateOf(filePath) }
        AlertDialog(
            onDismissRequest = { showSaveAsDialog = false },
            title = { Text("Save As") },
            text = {
                OutlinedTextField(
                    value = newPath,
                    onValueChange = { newPath = it },
                    singleLine = true,
                    label = { Text("Path inside C:\\HyperDesk") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSaveAsDialog = false
                    if (newPath.isNotBlank()) onSaveAs(newPath.trim())
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAsDialog = false }) { Text("Cancel") }
            }
        )
    }
}
