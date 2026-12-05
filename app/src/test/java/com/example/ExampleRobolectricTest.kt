package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.PcFileSystemRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h400dp-land")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches HyperDesk and activity is landscape locked`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("HyperDesk", appName)
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            composeRule.activity.requestedOrientation
        )
    }

    @Test
    fun `start menu opens and launches terminal window`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_menu_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("start_menu_panel").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("start_menu_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("start_pc_TERMINAL").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("window_TERMINAL").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("window_TERMINAL").assertIsDisplayed()
    }

    @Test
    fun `action center toggles fullscreen and opens display settings`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("system_tray_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("action_center_panel").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("action_center_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_fullscreen_toggle").assertIsDisplayed()
        composeRule.onNodeWithTag("action_center_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("window_SETTINGS").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_tab_DISPLAY").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("switch_auto_fullscreen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("width_preset_85"))
        composeRule.onNodeWithTag("width_preset_85").performClick()
        composeRule.onNodeWithTag("desktop_viewport").assertIsDisplayed()
    }

    @Test
    fun `apps settings opens device app picker dialog and selects launch mode`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_menu_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("start_settings_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("start_settings_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("settings_tab_APPS").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_tab_APPS").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("launch_mode_FREEFORM_WINDOW").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("launch_mode_FREEFORM_WINDOW").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_add_device_apps_btn").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("add_app_search").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("add_app_search").assertIsDisplayed()
    }

    @Test
    fun `app manager window opens from start menu with add apps button`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("start_menu_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("start_pinned_grid").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("start_pinned_grid").performScrollToNode(hasTestTag("start_pc_APP_MANAGER"))
        composeRule.onNodeWithTag("start_pc_APP_MANAGER").performClick()
        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodesWithTag("window_APP_MANAGER").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("app_manager_add_all").assertIsDisplayed()
    }

    @Test
    fun `virtual pc filesystem seeds and creates folder`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PcFileSystemRepository(context)
        val rootItems = repo.listDirectory("")
        assertTrue(rootItems.any { it.name == "Desktop" && it.isDirectory })
        assertTrue(repo.createFolder("Documents", "TestFolder"))
        val docs = repo.listDirectory("Documents")
        assertTrue(docs.any { it.name == "TestFolder" && it.isDirectory })
    }
}
