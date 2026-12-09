package com.share.with.ui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Spacing scale used for padding, gaps and arrangements. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/** Fixed component sizes. */
object Size {
    val iconSmall = 20.dp
    val iconMedium = 28.dp
    val iconLarge = 32.dp
    val control = 36.dp
    val button = 52.dp
    val avatar = 40.dp
    val logo = 44.dp
    val hero = 80.dp
    val emptyState = 120.dp
    val qrCode = 180.dp
    val logMaxHeight = 300.dp
    val listHeight = 400.dp
}

/** Corner radii, shared by every card, field and button. */
object Radius {
    val small = 8.dp
    val medium = 12.dp
    val large = 20.dp
}

object AppShapes {
    val small = RoundedCornerShape(Radius.small)
    val medium = RoundedCornerShape(Radius.medium)
    val large = RoundedCornerShape(Radius.large)
    val pill = CircleShape
}

object Elevation {
    val card = 1.dp
    val navBar = 3.dp
}

object Stroke {
    val hairline = 1.dp
}

/** Opacity steps for tinted surfaces and secondary text. */
object Alpha {
    const val faint = 0.12f
    const val tintLow = 0.18f
    const val tint = 0.2f
    const val subtle = 0.3f
    const val mid = 0.35f
    const val medium = 0.4f
    const val soft = 0.5f
    const val text = 0.6f
    const val strong = 0.7f
}

object Motion {
    const val ENTER_MS = 220
    const val DELAY_MS = 90
    const val EXIT_MS = 90
    const val PRESS_MS = 100
    const val PRESS_SCALE = 0.9f
}

object FontSizes {
    val caption = 10.sp
    val small = 12.sp
    val tightSpacing = 0.1.sp
}

/** Status colors that stay the same in light and dark themes. */
object Status {
    val success = Color(0xFF1E8E3E)
    val warning = Color(0xFFF9AB00)
    val danger = Color(0xFFD93025)
    val onSuccess = Color.White
}
