package com.share.with.ui.tabs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.share.with.R
import com.share.with.state.AppState
import com.share.with.ui.components.AppCard
import com.share.with.ui.theme.FontSizes
import com.share.with.ui.theme.Size
import com.share.with.ui.theme.Spacing
import com.share.with.ui.theme.Status

private val TimestampRegex = Regex("""^\[(\d{2}:\d{2}:\d{2})] (.*)$""")

@Composable
fun LogsTab() {
    val logs by AppState.logsFlow.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.logs_header),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
            )
            FilledTonalButton(onClick = { AppState.clearLogs() }, enabled = logs.isNotEmpty()) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(Size.iconSmall))
                Spacer(modifier = Modifier.width(Spacing.sm))
                Text(stringResource(R.string.clear_logs_button))
            }
        }

        AppCard(modifier = Modifier.weight(1f)) {
            if (logs.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(Spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        modifier = Modifier.size(Size.iconLarge),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.empty_logs),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                // Log lines are English text with timestamps, so always lay them out left to right.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(Spacing.lg),
                        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        items(logs) { log -> LogLine(log) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogLine(log: String) {
    val match = TimestampRegex.matchEntire(log)
    val message = match?.groupValues?.get(2) ?: log
    val time = match?.groupValues?.get(1)
    val messageColor =
        when {
            log.contains("alert", ignoreCase = true) || log.contains("failed", ignoreCase = true) ||
                log.contains("error", ignoreCase = true) -> MaterialTheme.colorScheme.error
            log.contains("APPROVED") -> Status.success
            else -> MaterialTheme.colorScheme.onSurface
        }
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        if (time != null) {
            Text(
                text = time,
                style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = FontSizes.small),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = message,
            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = FontSizes.small),
            color = messageColor,
            modifier = Modifier.weight(1f),
        )
    }
}
