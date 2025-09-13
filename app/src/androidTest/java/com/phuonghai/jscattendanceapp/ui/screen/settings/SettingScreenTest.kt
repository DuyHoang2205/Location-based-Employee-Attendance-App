package com.phuonghai.jscattendanceapp.ui.screen.settings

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
class SettingScreenTest {

    @get:Rule(order = 0)
    var hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun login_thenNavigateToSettings_editAndSave_showsSnackbar() {
        // ---- Step 1: Login ----
        composeTestRule.onNodeWithText("Email")
            .performTextInput("lmao@gmail.com")
        composeTestRule.onNodeWithText("Password")
            .performTextInput("Linhga1234!")
        composeTestRule.onNode(
            hasText("Login") and hasClickAction()
        ).performClick()

        // Wait until Dashboard/Home loads by looking for burger menu
        composeTestRule.waitUntilAtLeastOneExists(
            hasContentDescription("Menu"),
            timeoutMillis = 10_000
        )

        // ---- Step 2: Open Drawer ----
        composeTestRule.onNodeWithContentDescription("Menu").performClick()

        // ---- Step 3: Select Settings ----
        composeTestRule.onNodeWithText("Settings").performClick()

        // ---- Step 4: Edit Name and Email ----
        composeTestRule.onNodeWithText("Name").performTextClearance()
        composeTestRule.onNodeWithText("Name").performTextInput("Test User")
        composeTestRule.onNodeWithText("Email").performTextClearance()
        composeTestRule.onNodeWithText("Email").performTextInput("updated@example.com")

        // ---- Step 5: Save ----
        composeTestRule.onNodeWithText("Save").performClick()

        // ---- Step 6: Verify Snackbar ----
        composeTestRule.waitUntilAtLeastOneExists(
            hasText("Saved", substring = true, ignoreCase = true),
            timeoutMillis = 5_000
        )
        composeTestRule.onNodeWithText("Saved", substring = true, ignoreCase = true)
            .assertIsDisplayed()
    }
}
