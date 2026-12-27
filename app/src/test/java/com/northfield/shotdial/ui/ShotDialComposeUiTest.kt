package com.northfield.shotdial.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.printToString
import com.northfield.shotdial.MainActivity
import com.northfield.shotdial.ShotDialApp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h915dp-420dpi")
class ShotDialComposeUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `cold start lands on timer hud and navigates across compass grinder and vault`() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Ethiopia Guji Hambela").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("shot_timer_dial_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_timer_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_timer_toggle").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_log_shot").performScrollTo().performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("extraction_compass_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("extraction_compass_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("ey_value_text").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_grinder").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("btn_click_plus").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_click_plus").performScrollTo().performClick()
        composeRule.onNodeWithTag("grinder_microns_text").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("btn_open_pro").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("switch_pro_preview").performClick()
        val toggledViaTouch = runCatching {
            composeRule.waitUntil(timeoutMillis = 3_000) {
                val nodes = composeRule.onAllNodesWithTag("switch_pro_preview").fetchSemanticsNodes()
                nodes.firstOrNull()?.config?.getOrElse(SemanticsProperties.ToggleableState) { ToggleableState.Off } ==
                    ToggleableState.On
            }
            true
        }.getOrDefault(false)
        if (!toggledViaTouch) {
            composeRule.onNodeWithTag("switch_pro_preview").performSemanticsAction(SemanticsActions.OnClick)
            composeRule.waitForIdle()
            val afterSemantic = (composeRule.activity.application as ShotDialApp).entitlementRepository.state.value
            throw AssertionError(
                "performClick did not toggle switch! afterSemanticsOnClick=$afterSemantic\nTree:\n" +
                    composeRule.onRoot().printToString(),
            )
        }
        composeRule.onNodeWithTag("switch_pro_preview").assertIsOn()
        composeRule.onNodeWithText("Close").performScrollTo().performClick()

        composeRule.onNodeWithTag("nav_vault").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("PRO ACTIVE").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("btn_ai_preview_scan").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_ai_preview_scan").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("ai_scan_result_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ai_scan_result_card").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_save_scanned_bean").performScrollTo().performClick()
    }
}
