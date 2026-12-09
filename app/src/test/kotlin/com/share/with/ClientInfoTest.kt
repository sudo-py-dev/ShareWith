package com.share.with

import com.share.with.ui.components.parseUserAgent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClientInfoTest {
    @Test
    fun androidChromeIsMobile() {
        val info = parseUserAgent("Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36")
        assertEquals("Chrome", info.browser)
        assertEquals("Android", info.os)
        assertTrue(info.isMobile)
    }

    @Test
    fun windowsEdgeIsDesktop() {
        val info = parseUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/126.0 Safari/537.36 Edg/126.0")
        assertEquals("Edge", info.browser)
        assertEquals("Windows", info.os)
        assertFalse(info.isMobile)
    }

    @Test
    fun iphoneSafari() {
        val info = parseUserAgent("Mozilla/5.0 (iPhone; CPU iPhone OS 17_5 like Mac OS X) AppleWebKit/605.1.15 Version/17.5 Mobile/15E148 Safari/604.1")
        assertEquals("Safari", info.browser)
        assertEquals("iOS", info.os)
    }

    @Test
    fun unknownAndEmpty() {
        val info = parseUserAgent(null)
        assertNull(info.browser)
        assertNull(info.os)
        assertFalse(info.isMobile)
    }
}
