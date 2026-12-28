package com.example

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainActivityStartupTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivity_rendersLumaHomeScreen() {
        composeRule.waitForIdle()
        val hasLuma = composeRule.onAllNodesWithText("Luma").fetchSemanticsNodes().isNotEmpty()
        assertTrue("Expected Luma title on Home screen", hasLuma)
    }
}
