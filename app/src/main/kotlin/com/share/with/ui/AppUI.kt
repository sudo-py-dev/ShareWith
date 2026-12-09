package com.share.with.ui

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import com.share.with.R
import com.share.with.server.FileSharingService
import com.share.with.state.AppState
import com.share.with.ui.components.LocalizedContext
import com.share.with.ui.components.pressScale
import com.share.with.ui.dialogs.InAppFilePickerDialog
import com.share.with.ui.tabs.LogsTab
import com.share.with.ui.tabs.SettingsTab
import com.share.with.ui.tabs.ShareTab
import com.share.with.ui.theme.Elevation
import com.share.with.ui.theme.Motion
import com.share.with.ui.theme.Spacing
import com.share.with.ui.utils.hasStoragePermission
import com.share.with.ui.utils.requestStoragePermission

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppUI() {
    var currentTab by remember { mutableStateOf("Share") }
    val context = LocalContext.current

    var showPickerMode by remember { mutableStateOf<Boolean?>(null) }

    val manageStorageLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
            onResult = {
                if (hasStoragePermission(context)) {
                    AppState.addLog("Storage permission granted")
                } else {
                    AppState.addLog("Warning: Storage permission not granted")
                }
            },
        )

    val legacyStorageLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { isGranted ->
                if (isGranted) {
                    AppState.addLog("Storage permission granted")
                } else {
                    AppState.addLog("Warning: Storage permission not granted")
                }
            },
        )

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { isGranted ->
                if (isGranted) {
                    AppState.addLog("Notification permission granted")
                } else {
                    AppState.addLog("Warning: Notification permission denied. Background service status might not be visible.")
                }
                AppState.detectLocalIp()
                FileSharingService.startService(context)
            },
        )

    val certPickerLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        it,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                    AppState.updateKeystoreUri(it.toString())
                } catch (e: Exception) {
                    AppState.addLog("Error granting URI permission: ${e.message}")
                }
            }
        }

    val checkAndOpenPicker = { isDir: Boolean ->
        if (hasStoragePermission(context)) {
            showPickerMode = isDir
        } else {
            requestStoragePermission(context, manageStorageLauncher, legacyStorageLauncher)
        }
    }

    val layoutDirection =
        if (AppState.selectedLanguage == "he" || AppState.selectedLanguage == "ar") {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        }

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        LocalizedContext(AppState.selectedLanguage) {
            key(AppState.selectedLanguage) {
            showPickerMode?.let { isDir ->
                InAppFilePickerDialog(
                    isDirectoryMode = isDir,
                    onDismiss = { showPickerMode = null },
                    onPathSelected = { file ->
                        AppState.addSharedItem(file, isDir)
                    },
                )
            }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style =
                                        MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                        ),
                                )
                            },
                            colors =
                                TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ),
                        )
                    },
                    bottomBar = {
                        val navItemColors =
                            NavigationBarItemDefaults.colors(
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                            )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = Elevation.navBar,
                        ) {
                            AppNavItem(
                                selected = currentTab == "Share",
                                onClick = { currentTab = "Share" },
                                selectedIcon = Icons.AutoMirrored.Filled.Send,
                                unselectedIcon = Icons.AutoMirrored.Outlined.Send,
                                label = stringResource(R.string.tab_share),
                                colors = navItemColors,
                            )
                            AppNavItem(
                                selected = currentTab == "Logs",
                                onClick = { currentTab = "Logs" },
                                selectedIcon = Icons.AutoMirrored.Filled.List,
                                unselectedIcon = Icons.AutoMirrored.Outlined.List,
                                label = stringResource(R.string.tab_logs),
                                colors = navItemColors,
                            )
                            AppNavItem(
                                selected = currentTab == "Settings",
                                onClick = { currentTab = "Settings" },
                                selectedIcon = Icons.Filled.Settings,
                                unselectedIcon = Icons.Outlined.Settings,
                                label = stringResource(R.string.tab_settings),
                                colors = navItemColors,
                            )
                        }
                    },
                ) { paddingValues ->
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                                .background(MaterialTheme.colorScheme.background)
                                .padding(start = Spacing.lg, top = Spacing.lg, end = Spacing.lg, bottom = Spacing.lg),
                    ) {
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                fadeIn(tween(Motion.ENTER_MS, delayMillis = Motion.DELAY_MS)) togetherWith fadeOut(tween(Motion.EXIT_MS))
                            },
                        ) { tab ->
                            when (tab) {
                                "Share" ->
                                    ShareTab(
                                        onAddFile = { checkAndOpenPicker(false) },
                                        onAddFolder = { checkAndOpenPicker(true) },
                                        onRequestNotificationPermission = {
                                            notificationPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                        },
                                    )
                                "Settings" ->
                                    SettingsTab(
                                        onSelectCertificate = { certPickerLauncher.launch(arrayOf("application/x-pkcs12")) },
                                    )
                                "Logs" -> LogsTab()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.AppNavItem(
    selected: Boolean,
    onClick: () -> Unit,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    label: String,
    colors: NavigationBarItemColors,
) {
    val source = remember { MutableInteractionSource() }
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        interactionSource = source,
        colors = colors,
        icon = {
            AnimatedContent(
                targetState = selected,
                transitionSpec = {
                    (fadeIn(tween(Motion.ENTER_MS)) + scaleIn(initialScale = 0.8f)) togetherWith fadeOut(tween(Motion.EXIT_MS))
                },
                label = "navIcon",
                modifier = Modifier.pressScale(source),
            ) { isSelected ->
                Icon(if (isSelected) selectedIcon else unselectedIcon, contentDescription = null)
            }
        },
        label = { Text(label) },
    )
}
