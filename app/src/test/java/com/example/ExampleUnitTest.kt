package com.example

import com.example.data.DesktopPreferencesRepository
import com.example.model.AccentPreset
import com.example.model.AndroidLaunchMode
import com.example.model.DesktopConfig
import com.example.model.DisplayResolutionPreset
import com.example.model.PcAppType
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `default desktop config has valid landscape and fullscreen defaults`() {
        val config = DesktopConfig()
        assertTrue(config.darkTheme)
        assertTrue(config.autoFullscreen)
        assertEquals(1.0f, config.screenWidthPercent, 0.001f)
        assertEquals(1.0f, config.desktopScale, 0.001f)
        assertEquals(DisplayResolutionPreset.AUTO, config.resolutionPreset)
        assertEquals(AccentPreset.HYPER_BLUE, config.accentPreset)
        assertEquals(TaskbarAlignment.CENTER, config.taskbarAlignment)
        assertEquals(TaskbarPosition.BOTTOM, config.taskbarPosition)
        assertEquals(AndroidLaunchMode.IN_APP_WINDOW, config.androidLaunchMode)
    }

    @Test
    fun `default desktop and taskbar tokens map to valid PcAppType`() {
        DesktopPreferencesRepository.DEFAULT_DESKTOP_TOKENS.forEach { token ->
            assertTrue(token.startsWith("pc:"))
            val type = PcAppType.valueOf(token.removePrefix("pc:"))
            assertTrue(type.title.isNotBlank())
        }
        DesktopPreferencesRepository.DEFAULT_TASKBAR_TOKENS.forEach { token ->
            assertTrue(token.startsWith("pc:"))
            val type = PcAppType.valueOf(token.removePrefix("pc:"))
            assertTrue(type.shortLabel.isNotBlank())
        }
        assertFalse(PcAppType.ANDROID_APP.isUserLaunchableTool)
    }
}
