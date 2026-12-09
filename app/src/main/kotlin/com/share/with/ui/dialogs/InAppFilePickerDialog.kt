package com.share.with.ui.dialogs

import android.os.Environment
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import com.share.with.R
import com.share.with.ui.components.KeepLocale
import com.share.with.ui.components.isolateLtr
import com.share.with.ui.theme.AppShapes
import com.share.with.ui.theme.Size
import com.share.with.ui.theme.Spacing
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InAppFilePickerDialog(
    isDirectoryMode: Boolean,
    onDismiss: () -> Unit,
    onPathSelected: (File) -> Unit,
) {
    var currentDir by remember { mutableStateOf(Environment.getExternalStorageDirectory() ?: File("/")) }
    val filesList =
        remember(currentDir) {
            try {
                currentDir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() })) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }

    val localizedContext = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = AppShapes.large,
        confirmButton = {
            KeepLocale(localizedContext) {
                if (isDirectoryMode) {
                    Button(onClick = {
                        onPathSelected(currentDir)
                        onDismiss()
                    }) {
                        Text(stringResource(R.string.picker_select_folder))
                    }
                }
            }
        },
        dismissButton = {
            KeepLocale(localizedContext) {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.cancel_button))
                }
            }
        },
        title = {
            KeepLocale(localizedContext) {
                Text(if (isDirectoryMode) stringResource(R.string.picker_select_folder) else stringResource(R.string.picker_select_file))
            }
        },
        text = {
            KeepLocale(localizedContext) {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = Size.listHeight)) {
                Surface(
                    shape = AppShapes.medium,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.sm),
                ) {
                    Text(
                        text = isolateLtr(currentDir.absolutePath),
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr, textAlign = TextAlign.Start),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.md, vertical = Spacing.sm),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val parentFile = currentDir.parentFile
                if (parentFile != null && parentFile.canRead()) {
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(AppShapes.medium)
                                .clickable { currentDir = parentFile }
                                .padding(vertical = Spacing.md, horizontal = Spacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(Spacing.sm))
                        Text(
                            stringResource(R.string.picker_go_up),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    items(filesList) { file ->
                        val isDir = file.isDirectory
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(AppShapes.medium)
                                    .clickable {
                                        if (isDir) {
                                            currentDir = file
                                        } else if (!isDirectoryMode) {
                                            onPathSelected(file)
                                            onDismiss()
                                        }
                                    }
                                    .padding(vertical = Spacing.sm, horizontal = Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isDir) Icons.Default.Folder else Icons.AutoMirrored.Filled.InsertDriveFile,
                                tint = if (isDir) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                contentDescription = null,
                                modifier = Modifier.size(Size.iconMedium),
                            )
                            Spacer(modifier = Modifier.width(Spacing.md))
                            Text(
                                text = file.name,
                                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Content, textAlign = TextAlign.Start),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            }
        },
    )
}
