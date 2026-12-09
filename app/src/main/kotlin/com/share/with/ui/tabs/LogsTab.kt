package com.share.with.ui.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.share.with.AppShapes
import com.share.with.AppState
import com.share.with.Elevation
import com.share.with.FontSizes
import com.share.with.R
import com.share.with.Size
import com.share.with.Spacing
import com.share.with.Status

@Composable
fun LogsTab() {
    val logs by AppState.logsFlow.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.logs_header),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            )
            FilledTonalButton(onClick = { AppState.clearLogs() }) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(Size.iconSmall))
                Spacer(modifier = Modifier.width(Spacing.sm))
                Text(stringResource(R.string.clear_logs_button))
            }
        }

        Spacer(modifier = Modifier.height(Spacing.lg))

        Card(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
            shape = AppShapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = Elevation.card),
        ) {
            if (logs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.empty_logs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    )
                }
            } else {
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    items(logs) { log ->
                        Text(
                            text = log,
                            style =
                                TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = FontSizes.small,
                                    color =
                                        if (log.contains("alert", ignoreCase = true) || log.contains("failed", ignoreCase = true) || log.contains("Error", ignoreCase = true)) {
                                            MaterialTheme.colorScheme.error
                                        } else if (log.contains("APPROVED")) {
                                            Status.success
                                        } else {
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                        },
                                ),
                        )
                    }
                }
            }
        }
    }
}
