package com.phuonghai.jscattendanceapp.ui.screen.report

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.*
import com.phuonghai.jscattendanceapp.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AttendanceReportScreenTest {

    @get:Rule(order = 0)
    var hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun loginAsHr_thenOpenReports_showsSummaryLabels() {
        // ---- Step 1: Login as HR/Admin ----
        composeTestRule.onNodeWithText("Email")
            .performTextInput("hr@gmail.com")
        composeTestRule.onNodeWithText("Password")
            .performTextInput("12345678")
        composeTestRule.onNode(hasText("Login") and hasClickAction()).performClick()

        // ---- Step 2: Wait for burger menu ----
        composeTestRule.waitUntilAtLeastOneExists(
            hasContentDescription("Menu"),
            timeoutMillis = 10_000
        )

        // ---- Step 3: Open drawer and navigate to Reports ----
        composeTestRule.onNodeWithContentDescription("Menu").performClick()
        composeTestRule.onNodeWithText("Reports").performClick()

        // ---- Step 4: Verify summary block ----
        composeTestRule.waitUntilAtLeastOneExists(
            hasText("Summary"),
            timeoutMillis = 5_000
        )

        composeTestRule.onNodeWithText("Summary").assertIsDisplayed()
        composeTestRule.onNodeWithText("Present:", substring = true).assertExists()
        composeTestRule.onNodeWithText("Absent:", substring = true).assertExists()
        composeTestRule.onNodeWithText("Late:", substring = true).assertExists()
    }
}
