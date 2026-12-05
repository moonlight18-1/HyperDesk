package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches HyperDesk`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("HyperDesk", appName)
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
