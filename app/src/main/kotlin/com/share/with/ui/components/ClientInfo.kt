package com.share.with.ui.components


/** Readable summary of a web client, parsed from its User-Agent header. */
data class ClientInfo(
    val browser: String?,
    val os: String?,
    val isMobile: Boolean,
)

fun parseUserAgent(userAgent: String?): ClientInfo {
    val ua = userAgent.orEmpty()
    val browser =
        when {
            ua.contains("Edg/") || ua.contains("EdgA/") -> "Edge"
            ua.contains("OPR/") -> "Opera"
            ua.contains("SamsungBrowser/") -> "Samsung Internet"
            ua.contains("Firefox/") || ua.contains("FxiOS/") -> "Firefox"
            ua.contains("Chrome/") || ua.contains("CriOS/") -> "Chrome"
            ua.contains("Safari/") -> "Safari"
            else -> null
        }
    val os =
        when {
            ua.contains("Android") -> "Android"
            ua.contains("iPhone") || ua.contains("iPad") -> "iOS"
            ua.contains("Windows") -> "Windows"
            ua.contains("Mac OS X") || ua.contains("Macintosh") -> "macOS"
            ua.contains("CrOS") -> "ChromeOS"
            ua.contains("Linux") -> "Linux"
            else -> null
        }
    val mobile = ua.contains("Mobile") || os == "Android" || os == "iOS"
    return ClientInfo(browser, os, mobile)
}
