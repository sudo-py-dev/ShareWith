package com.share.with.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import com.share.with.R
import com.share.with.server.ServerManager
import com.share.with.state.ActiveSession
import com.share.with.state.AppState
import com.share.with.state.PendingConnection
import com.share.with.state.SecurityMode
import com.share.with.ui.theme.Alpha
import com.share.with.ui.theme.AppShapes
import com.share.with.ui.theme.Size
import com.share.with.ui.theme.Spacing
import com.share.with.ui.theme.Status
import java.text.DateFormat
import java.util.Date

private enum class ClientFilter { Active, Pending, Blocked }

@Composable
fun ConnectionsCard() {
    val showPending = AppState.securityMode == SecurityMode.MANUAL_APPROVAL
    val showBlocked = AppState.blockedIps.isNotEmpty()
    var filter by remember(AppState.securityMode) {
        mutableStateOf(if (AppState.securityMode == SecurityMode.MANUAL_APPROVAL) ClientFilter.Pending else ClientFilter.Active)
    }
    if ((filter == ClientFilter.Pending && !showPending) || (filter == ClientFilter.Blocked && !showBlocked)) {
        filter = ClientFilter.Active
    }

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Spacing.lg)) {
            Text(
                text = stringResource(R.string.clients_header),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            Spacer(modifier = Modifier.height(Spacing.md))
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            ) {
                CountChip(stringResource(R.string.active_sessions), AppState.activeSessions.size, filter == ClientFilter.Active) { filter = ClientFilter.Active }
                if (showPending) {
                    CountChip(stringResource(R.string.pending_approvals), AppState.pendingApprovals.size, filter == ClientFilter.Pending) { filter = ClientFilter.Pending }
                }
                if (showBlocked) {
                    CountChip(stringResource(R.string.blocked_ips_header), AppState.blockedIps.size, filter == ClientFilter.Blocked) { filter = ClientFilter.Blocked }
                }
            }
            Spacer(modifier = Modifier.height(Spacing.lg))
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
                when (filter) {
                    ClientFilter.Active ->
                        if (AppState.activeSessions.isEmpty()) {
                            EmptyClients(stringResource(R.string.no_active_sessions))
                        } else {
                            AppState.activeSessions.forEach { ActiveClientRow(it) }
                        }
                    ClientFilter.Pending ->
                        if (AppState.pendingApprovals.isEmpty()) {
                            EmptyClients(stringResource(R.string.no_pending_approvals))
                        } else {
                            AppState.pendingApprovals.forEach { PendingClientRow(it) }
                        }
                    ClientFilter.Blocked -> AppState.blockedIps.forEach { BlockedClientRow(it) }
                }
            }
        }
    }
}

@Composable
private fun CountChip(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text("$label ($count)", maxLines = 1) },
        shape = AppShapes.pill,
        colors =
            FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ),
    )
}

@Composable
private fun EmptyClients(text: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        Icon(
            imageVector = Icons.Default.Devices,
            contentDescription = null,
            modifier = Modifier.size(Size.iconLarge),
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = Alpha.soft),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = Alpha.text),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun deviceTitle(userAgent: String): String {
    val info = parseUserAgent(userAgent)
    return when {
        info.browser != null && info.os != null -> stringResource(R.string.device_on_os, info.browser, info.os)
        info.browser != null -> info.browser
        info.os != null -> info.os
        else -> stringResource(R.string.device_unknown)
    }
}

@Composable
private fun formatTime(millis: Long): String {
    val locale = LocalConfiguration.current.locales[0]
    return DateFormat.getTimeInstance(DateFormat.SHORT, locale).format(Date(millis))
}

@Composable
private fun ClientRow(
    userAgent: String,
    ip: String,
    detail: String?,
    container: androidx.compose.ui.graphics.Color,
    actions: @Composable () -> Unit,
) {
    val info = parseUserAgent(userAgent)
    val icon: ImageVector = if (info.isMobile) Icons.Default.PhoneAndroid else Icons.Default.Computer
    Surface(shape = AppShapes.large, color = container, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(Size.avatar),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(shape = AppShapes.pill, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(Size.avatar)) {}
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(Size.iconSmall))
                }
                Spacer(modifier = Modifier.width(Spacing.md))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = deviceTitle(userAgent),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = isolateLtr(ip),
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Ltr, textAlign = TextAlign.Start),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (detail != null) {
                        Text(
                            text = detail,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions()
            }
        }
    }
}

@Composable
private fun PendingClientRow(pending: PendingConnection) {
    ClientRow(
        userAgent = pending.userAgent,
        ip = pending.ipAddress,
        detail = stringResource(R.string.connection_requested_at, formatTime(pending.timestamp)),
        container = MaterialTheme.colorScheme.primaryContainer.copy(alpha = Alpha.subtle),
    ) {
        val blockSource = remember { MutableInteractionSource() }
        TextButton(
            onClick = {
                AppState.blockIp(pending.ipAddress)
                AppState.addLog("Host BLOCKED IP: ${pending.ipAddress}")
            },
            interactionSource = blockSource,
            modifier = Modifier.pressScale(blockSource),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Text(stringResource(R.string.block_button))
        }
        val rejectSource = remember { MutableInteractionSource() }
        OutlinedButton(
            onClick = {
                ServerManager.rejectPending(pending.token)
                AppState.addLog("Host REJECTED access to client IP: ${pending.ipAddress}")
            },
            interactionSource = rejectSource,
            modifier = Modifier.pressScale(rejectSource),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(Size.iconSmall))
            Spacer(modifier = Modifier.width(Spacing.xs))
            Text(stringResource(R.string.reject_button))
        }
        val approveSource = remember { MutableInteractionSource() }
        Button(
            onClick = {
                AppState.approvePending(pending.token)
                AppState.addLog("Host APPROVED access to client IP: ${pending.ipAddress}")
            },
            interactionSource = approveSource,
            modifier = Modifier.pressScale(approveSource),
            colors = ButtonDefaults.buttonColors(containerColor = Status.success, contentColor = Status.onSuccess),
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(Size.iconSmall))
            Spacer(modifier = Modifier.width(Spacing.xs))
            Text(stringResource(R.string.approve_button))
        }
    }
}

@Composable
private fun ActiveClientRow(active: ActiveSession) {
    ClientRow(
        userAgent = active.userAgent,
        ip = active.ipAddress,
        detail = stringResource(R.string.connection_since, formatTime(active.connectedAt)),
        container = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = Alpha.soft),
    ) {
        val blockSource = remember { MutableInteractionSource() }
        TextButton(
            onClick = {
                AppState.blockIp(active.ipAddress)
                AppState.addLog("Host BLOCKED IP: ${active.ipAddress}")
            },
            interactionSource = blockSource,
            modifier = Modifier.pressScale(blockSource),
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
            Text(stringResource(R.string.block_button))
        }
        val stopSource = remember { MutableInteractionSource() }
        FilledTonalButton(
            onClick = {
                AppState.removeActive(active.ipAddress)
                AppState.addLog("Disconnecting active client IP: ${active.ipAddress}")
            },
            interactionSource = stopSource,
            modifier = Modifier.pressScale(stopSource),
        ) {
            Icon(Icons.Default.LinkOff, contentDescription = null, modifier = Modifier.size(Size.iconSmall))
            Spacer(modifier = Modifier.width(Spacing.xs))
            Text(stringResource(R.string.disconnect_button))
        }
    }
}

@Composable
private fun BlockedClientRow(ip: String) {
    ClientRow(
        userAgent = "",
        ip = ip,
        detail = null,
        container = MaterialTheme.colorScheme.errorContainer.copy(alpha = Alpha.tint),
    ) {
        val source = remember { MutableInteractionSource() }
        FilledTonalButton(
            onClick = {
                AppState.unblockIp(ip)
                AppState.addLog("Host UNBLOCKED IP: $ip")
            },
            interactionSource = source,
            modifier = Modifier.pressScale(source),
        ) {
            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(Size.iconSmall))
            Spacer(modifier = Modifier.width(Spacing.xs))
            Text(stringResource(R.string.unblock_button))
        }
    }
}
