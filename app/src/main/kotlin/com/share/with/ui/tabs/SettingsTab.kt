package com.share.with.ui.tabs

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryAlert
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.core.net.toUri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.share.with.R
import com.share.with.state.AppState
import com.share.with.state.SecurityMode
import com.share.with.ui.components.AppCard
import com.share.with.ui.components.SectionHeader
import com.share.with.ui.theme.Alpha
import com.share.with.ui.theme.AppShapes
import com.share.with.ui.theme.Elevation
import com.share.with.ui.theme.Size
import com.share.with.ui.theme.Spacing
import com.share.with.ui.theme.Status
import com.share.with.ui.utils.isPortAvailable
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
private fun SettingsSection(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit,
) {
    AppCard(modifier = Modifier.animateContentSize()) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            SectionHeader(icon, title)
            content()
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun HelperText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownField(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    enabled: Boolean = true,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val currentName = options.find { it.first == selected }?.second ?: options.first().second
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        FieldLabel(label)
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { if (enabled) expanded = !expanded }) {
            OutlinedTextField(
                value = currentName,
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled).fillMaxWidth(),
                shape = AppShapes.medium,
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { (value, name) ->
                    val isSelected = value == selected
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        },
                        trailingIcon = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(Size.iconSmall),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                        modifier = Modifier.background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = Alpha.mid) else Color.Transparent),
                        onClick = {
                            onSelect(value)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    placeholder: String,
    enabled: Boolean = true,
    onChange: (String) -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        placeholder = { Text(placeholder) },
        singleLine = true,
        enabled = enabled,
        shape = AppShapes.medium,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = stringResource(R.string.cd_toggle_password),
                )
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PortField(
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    error: String?,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        isError = error != null,
        supportingText = { error?.let { Text(it, color = MaterialTheme.colorScheme.error) } },
        enabled = enabled,
        shape = AppShapes.medium,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
    )
}

@Composable
private fun Reveal(
    visible: Boolean,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) { content() }
    }
}

@Composable
fun SettingsTab(onSelectCertificate: () -> Unit) {
    val coroutineScope = rememberCoroutineScope()
    val appVersion = rememberAppVersion()
    var portError by remember { mutableStateOf<String?>(null) }
    var httpsPortError by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    val checkBatteryOptimizations =
        remember(context) {
            {
                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                pm?.isIgnoringBatteryOptimizations(context.packageName) ?: true
            }
        }
    var isIgnoringBatteryOptimizations by remember { mutableStateOf(checkBatteryOptimizations()) }
    var isWarningDismissed by remember { mutableStateOf(false) }
    val showBatteryWarning = !(isIgnoringBatteryOptimizations || isWarningDismissed)

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer =
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    isIgnoringBatteryOptimizations = checkBatteryOptimizations()
                }
            }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val portInvalidStr = stringResource(R.string.port_validation_invalid)
    val portCollisionStr = stringResource(R.string.port_validation_collision)

    fun validatePort(
        input: String,
        onError: (String?) -> Unit,
        onValid: (Int) -> Unit,
    ) {
        val parsed = input.toIntOrNull()
        if (parsed == null || parsed < 1 || parsed > 65535) {
            onError(portInvalidStr)
            return
        }
        coroutineScope.launch {
            val available = withContext(Dispatchers.IO) { isPortAvailable(parsed) }
            if (available) {
                onError(null)
                onValid(parsed)
            } else {
                onError(portCollisionStr)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item {
            SettingsSection(Icons.Default.Palette, stringResource(R.string.appearance_interface_header)) {
                DropdownField(
                    label = stringResource(R.string.theme_label),
                    options =
                        listOf(
                            "System" to stringResource(R.string.theme_system),
                            "Light" to stringResource(R.string.theme_light),
                            "Dark" to stringResource(R.string.theme_dark),
                        ),
                    selected = AppState.selectedTheme,
                ) { AppState.updateTheme(it) }
                DropdownField(
                    label = stringResource(R.string.language_label),
                    options =
                        listOf(
                            "en" to stringResource(R.string.language_en),
                            "he" to stringResource(R.string.language_he),
                            "fr" to stringResource(R.string.language_fr),
                            "ru" to stringResource(R.string.language_ru),
                            "es" to stringResource(R.string.language_es),
                            "ar" to stringResource(R.string.language_ar),
                        ),
                    selected = AppState.selectedLanguage,
                ) { code ->
                    AppState.updateLanguage(code)
                    Locale.setDefault(Locale.forLanguageTag(code))
                }
            }
        }

        item {
            AnimatedVisibility(
                visible = showBatteryWarning,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppShapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                Icon(Icons.Default.BatteryAlert, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text(
                                    text = stringResource(R.string.battery_optimization_header),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                            Text(
                                text = stringResource(R.string.battery_optimization_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            Button(
                                onClick = { openBatteryOptimizationSettings(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            ) {
                                Text(stringResource(R.string.battery_optimization_button))
                            }
                        }
                        IconButton(
                            onClick = { isWarningDismissed = true },
                            modifier = Modifier.align(Alignment.TopEnd).padding(Spacing.xs),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_dismiss_warning),
                                tint = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = Alpha.strong),
                            )
                        }
                    }
                }
            }
        }

        item {
            SettingsSection(Icons.Default.Lan, stringResource(R.string.connection_settings_header)) {
                FieldLabel(stringResource(R.string.port_label))
                PortField(
                    value = AppState.portInput,
                    enabled = !AppState.serverRunning,
                    error = portError,
                    onValueChange = { input ->
                        if (!AppState.serverRunning) {
                            AppState.updatePortInput(input)
                            validatePort(input, { portError = it }) { AppState.updateServerPort(it) }
                        }
                    },
                )
            }
        }

        item {
            SettingsSection(Icons.Default.Security, stringResource(R.string.security_header)) {
                val securityOptions =
                    listOf(
                        SecurityMode.NONE to stringResource(R.string.security_mode_none),
                        SecurityMode.PASSWORD to stringResource(R.string.security_mode_password),
                        SecurityMode.MANUAL_APPROVAL to stringResource(R.string.security_mode_approval),
                    )
                DropdownField(
                    label = stringResource(R.string.security_mode_label),
                    options = securityOptions,
                    selected = AppState.securityMode,
                ) { AppState.updateSecurityMode(it) }
                HelperText(
                    when (AppState.securityMode) {
                        SecurityMode.NONE -> stringResource(R.string.security_mode_none_desc)
                        SecurityMode.PASSWORD -> stringResource(R.string.security_mode_password_desc)
                        SecurityMode.MANUAL_APPROVAL -> stringResource(R.string.security_mode_approval_desc)
                    },
                )
                Reveal(AppState.securityMode == SecurityMode.PASSWORD) {
                    FieldLabel(stringResource(R.string.password_label))
                    PasswordField(
                        value = AppState.password,
                        placeholder = stringResource(R.string.password_placeholder),
                    ) { AppState.updatePassword(it) }
                }
            }
        }

        item {
            SettingsSection(Icons.Default.Lock, stringResource(R.string.https_header)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.https_enabled_label),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = AppState.isHttpsEnabled,
                        onCheckedChange = { AppState.updateHttpsEnabled(it) },
                        enabled = !AppState.serverRunning,
                    )
                }
                Reveal(AppState.isHttpsEnabled) {
                    FieldLabel(stringResource(R.string.https_port_label))
                    PortField(
                        value = AppState.httpsPortInput,
                        enabled = !AppState.serverRunning,
                        error = httpsPortError,
                        onValueChange = { input ->
                            if (!AppState.serverRunning) {
                                AppState.updateHttpsPortInput(input)
                                validatePort(input, { httpsPortError = it }) { AppState.updateHttpsPort(it) }
                            }
                        },
                    )
                    FieldLabel(stringResource(R.string.https_certificate_label))
                    val certName =
                        if (AppState.keystoreUri.isNotEmpty()) {
                            DocumentFile.fromSingleUri(context, AppState.keystoreUri.toUri())?.name ?: AppState.keystoreUri
                        } else {
                            stringResource(R.string.https_no_certificate)
                        }
                    FilledTonalButton(
                        onClick = onSelectCertificate,
                        enabled = !AppState.serverRunning,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.https_select_certificate))
                    }
                    HelperText(
                        if (AppState.keystoreUri.isNotEmpty()) {
                            stringResource(R.string.https_certificate_selected, certName)
                        } else {
                            certName
                        },
                    )
                    FieldLabel(stringResource(R.string.https_password_label))
                    PasswordField(
                        value = AppState.keystorePassword,
                        placeholder = stringResource(R.string.https_password_placeholder),
                        enabled = !AppState.serverRunning,
                    ) { AppState.updateKeystorePassword(it) }
                }
            }
        }

        aboutItems(appVersion)
    }
}

private fun openBatteryOptimizationSettings(context: Context) {
    val isXiaomi = Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true)
    var opened = false

    if (isXiaomi) {
        // 1. Try MIUI HiddenAppsConfigActivity (App Battery Saver)
        try {
            val intent =
                Intent().apply {
                    component =
                        android.content.ComponentName(
                            "com.miui.powerkeeper",
                            "com.miui.powerkeeper.ui.HiddenAppsConfigActivity",
                        )
                    putExtra("package_name", context.packageName)
                    putExtra(
                        "package_label",
                        context.applicationInfo.loadLabel(context.packageManager).toString(),
                    )
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            opened = true
        } catch (e: Exception) {
            AppState.addLog("Battery saver screen not available on this device, opening app info instead")
        }

        // 2. Try App Details / Info settings
        if (!opened) {
            try {
                val intent =
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = "package:${context.packageName}".toUri()
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                context.startActivity(intent)
                opened = true
            } catch (e: Exception) {
                AppState.addLog("Xiaomi App Info intent failed, trying Autostart: ${e.message}")
            }
        }

        // 3. Try Autostart Settings
        if (!opened) {
            try {
                val intent =
                    Intent().apply {
                        component =
                            android.content.ComponentName(
                                "com.miui.securitycenter",
                                "com.miui.permcenter.autostart.AutoStartManagementActivity",
                            )
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                context.startActivity(intent)
                opened = true
            } catch (e: Exception) {
                AppState.addLog("Xiaomi Autostart intent failed: ${e.message}")
            }
        }
    }

    // 4. Try standard Android ignore battery optimization settings
    if (!opened) {
        try {
            val intent =
                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            opened = true
        } catch (e: Exception) {
            AppState.addLog("Standard ignore battery optimization settings failed: ${e.message}")
        }
    }

    // 5. Try standard Android App Details / Info
    if (!opened) {
        try {
            val intent =
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = "package:${context.packageName}".toUri()
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            opened = true
        } catch (e: Exception) {
            AppState.addLog("Standard App Info settings failed: ${e.message}")
        }
    }

    // 6. Try standard system settings
    if (!opened) {
        try {
            val intent =
                Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            context.startActivity(intent)
            opened = true
        } catch (e: Exception) {
            AppState.addLog("Standard settings failed: ${e.message}")
        }
    }
}
