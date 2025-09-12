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

    @Test
    fun summaryBlock_showsCorrectLabels() {
        // Check static labels inside the summary block
        composeTestRule.onNodeWithText("Summary").assertExists()
        composeTestRule.onAllNodesWithText("Present:")[0].assertExists()
        composeTestRule.onAllNodesWithText("Absent:")[0].assertExists()
        composeTestRule.onAllNodesWithText("Late:")[0].assertExists()
    }
}
