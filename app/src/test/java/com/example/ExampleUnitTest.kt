package com.example

import com.example.data.DesktopPreferencesRepository
import com.example.model.AccentPreset
import com.example.model.DesktopConfig
import com.example.model.PcAppType
import com.example.model.TaskbarAlignment
import com.example.model.TaskbarPosition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `default desktop config has valid defaults`() {
        val config = DesktopConfig()
        assertTrue(config.darkTheme)
        assertEquals(AccentPreset.HYPER_BLUE, config.accentPreset)
        assertEquals(TaskbarAlignment.CENTER, config.taskbarAlignment)
        assertEquals(TaskbarPosition.BOTTOM, config.taskbarPosition)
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
    }
}
