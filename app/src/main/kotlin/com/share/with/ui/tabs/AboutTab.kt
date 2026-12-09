package com.share.with.ui.tabs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.share.with.R
import com.share.with.ui.components.AppCard
import com.share.with.ui.components.CardBody
import com.share.with.ui.components.SectionHeader
import com.share.with.ui.theme.AppShapes
import com.share.with.ui.theme.Size
import com.share.with.ui.theme.Spacing

private const val REPO_URL = "https://github.com/sudo-py-dev/ShareWith"
private const val ISSUES_URL = "$REPO_URL/issues/new"

fun LazyListScope.aboutItems(appVersion: String) {
    item {
        AppCard {
            CardBody {
                SectionHeader(Icons.Default.Info, stringResource(R.string.about_header))
                InfoRow(stringResource(R.string.version_label), appVersion, highlight = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(R.string.developer_label), stringResource(R.string.developer_name))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(R.string.license_label), stringResource(R.string.license_name))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LinkRow(Icons.Default.Code, stringResource(R.string.about_source_code), REPO_URL)
                LinkRow(Icons.Default.BugReport, stringResource(R.string.about_report_issue), ISSUES_URL)
            }
        }
    }
    item {
        AppCard {
            CardBody {
                SectionHeader(Icons.Default.Description, stringResource(R.string.libraries_used_header))
                LibraryItem("Ktor", stringResource(R.string.library_ktor_desc))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LibraryItem("Jetpack Compose", stringResource(R.string.library_compose_desc))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                LibraryItem("QRCode-Kotlin", stringResource(R.string.library_qrcode_desc))
            }
        }
    }
}

@Composable
fun rememberAppVersion(): String {
    val context = LocalContext.current
    return remember(context) {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: context.getString(R.string.version_unknown)
        } catch (e: Exception) {
            context.getString(R.string.version_unknown)
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String,
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            // Isolate left-to-right so versions like 1.1.0-alpha.4 are not reordered in RTL layouts.
            text = "\u2066$value\u2069",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun LinkRow(
    icon: ImageVector,
    label: String,
    url: String,
) {
    val uriHandler = LocalUriHandler.current
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(AppShapes.medium)
                .clickable { uriHandler.openUri(url) }
                .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(Size.iconSmall), tint = MaterialTheme.colorScheme.primary)
        Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Icon(
            Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(Size.iconSmall),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun LibraryItem(
    name: String,
    description: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
