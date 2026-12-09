package com.share.with.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.share.with.Alpha
import com.share.with.ActiveSession
import com.share.with.AppShapes
import com.share.with.AppState
import com.share.with.Elevation
import com.share.with.PendingConnection
import com.share.with.R
import com.share.with.ServerManager
import com.share.with.Size
import com.share.with.Spacing
import com.share.with.Status

@Composable
fun ClientConnectionRow(
    title: String,
    subtitle: String?,
    backgroundColor: Color,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    actions: @Composable RowScope.() -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = AppShapes.large,
        color = backgroundColor,
        tonalElevation = Elevation.card,
    ) {
        Row(
            modifier =
                Modifier
                    .padding(Spacing.md)
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(end = Spacing.md),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = Alpha.text),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
}

@Composable
fun PendingApprovalRow(pending: PendingConnection) {
    ClientConnectionRow(
        title = pending.ipAddress,
        subtitle = pending.userAgent,
        backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = Alpha.subtle),
    ) {
        AppIconButton(
            onClick = {
                AppState.approvePending(pending.token)
                AppState.addLog("Host APPROVED access to client IP: ${pending.ipAddress}")
            },
            modifier = Modifier.size(Size.avatar),
            colors =
                IconButtonDefaults.filledIconButtonColors(
                    containerColor = Status.success,
                    contentColor = Status.onSuccess,
                ),
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = stringResource(R.string.approve_button),
                modifier = Modifier.size(Size.iconSmall),
            )
        }
        AppIconButton(
            onClick = {
                ServerManager.rejectPending(pending.token)
                AppState.addLog("Host REJECTED access to client IP: ${pending.ipAddress}")
            },
            modifier = Modifier.size(Size.avatar),
            colors =
                IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = stringResource(R.string.reject_button),
                modifier = Modifier.size(Size.iconSmall),
            )
        }
    }
}

@Composable
fun ActiveSessionRow(active: ActiveSession) {
    ClientConnectionRow(
        title = active.ipAddress,
        subtitle = active.userAgent,
        backgroundColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = Alpha.soft),
    ) {
        TextButton(
            onClick = {
                AppState.removeActive(active.ipAddress)
                AppState.addLog("Disconnecting active client IP: ${active.ipAddress}")
            },
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Text(stringResource(R.string.notif_action_stop))
        }
    }
}

@Composable
fun BlockedIpRow(ip: String) {
    ClientConnectionRow(
        title = ip,
        subtitle = null,
        backgroundColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = Alpha.tint),
        titleColor = MaterialTheme.colorScheme.error,
    ) {
        FilledTonalButton(
            onClick = {
                AppState.unblockIp(ip)
                AppState.addLog("Host UNBLOCKED IP: $ip")
            },
            modifier = Modifier.height(Size.control),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = Spacing.md),
        ) {
            Text(
                stringResource(R.string.unblock_button),
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
