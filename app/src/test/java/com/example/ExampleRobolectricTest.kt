package com.example

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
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

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun fullNotebookInteractiveFlowWorks() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("notebook_cover_button").assertIsDisplayed()
        composeRule.onNodeWithTag("notebook_cover_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(hasTestTag("create_new_project_postit"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("create_new_project_postit").performClick()

        composeRule.waitUntil(timeoutMillis = 5000) {
            composeRule.onAllNodes(hasTestTag("story_title_input"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("story_title_input").performTextInput("El Faro")
        composeRule.waitForIdle()

        // Test adding checklist and vintage cutout blocks
        composeRule.onNodeWithTag("add_checklist_button").performClick()
        composeRule.onNodeWithTag("add_cutout_button").performClick()
        composeRule.waitForIdle()

        // Switch paper to Grid (Cuadrícula)
        composeRule.onNodeWithTag("dock_paper_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 3000) {
            composeRule.onAllNodes(hasTestTag("paper_style_GRID"))
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("paper_style_GRID").performClick()
        composeRule.waitForIdle()
    }
}
