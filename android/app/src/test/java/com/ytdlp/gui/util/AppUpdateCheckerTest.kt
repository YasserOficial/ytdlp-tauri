package com.ytdlp.gui.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {
    @Test
    fun comparesNumbersNotText() {
        assertTrue(AppUpdateChecker.isNewer("0.1.10", "0.1.9"))
        assertTrue(AppUpdateChecker.isNewer("v0.2.0", "0.1.9"))
        assertFalse(AppUpdateChecker.isNewer("0.1.9", "0.1.9"))
        assertFalse(AppUpdateChecker.isNewer("0.1.8", "0.1.9"))
        assertFalse(AppUpdateChecker.isNewer("", "0.1.9"))
    }
}
