package com.share.with.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

@Composable
fun LocalizedContext(
    localeCode: String,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val locale =
        when (localeCode) {
            "he" -> Locale.forLanguageTag("he")
            else -> Locale.forLanguageTag(localeCode)
        }

    val configuration = LocalConfiguration.current

    val localizedContext =
        remember(localeCode, configuration) {
            val config = android.content.res.Configuration(configuration)
            config.setLocale(locale)
            context.createConfigurationContext(config)
        }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        content = content,
    )
}

/**
 * Dialogs and popups compose in their own window, which resets LocalContext to the window context.
 * Wrap their content with the localized context captured outside the window to keep the app language.
 */
@Composable
fun KeepLocale(
    context: android.content.Context,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalContext provides context, content = content)
}

/** Applies the app language and its layout direction (rtl for he and ar) to [content]. */
@Composable
fun AppLocale(
    localeCode: String,
    content: @Composable () -> Unit,
) {
    val direction = if (localeCode == "he" || localeCode == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        LocalizedContext(localeCode, content)
    }
}
