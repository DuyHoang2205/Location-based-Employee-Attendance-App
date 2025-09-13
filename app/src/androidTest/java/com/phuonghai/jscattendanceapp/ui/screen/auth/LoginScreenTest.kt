package com.phuonghai.jscattendanceapp.ui.screen.auth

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
class LoginScreenTest {

    @get:Rule(order = 0)
    var hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun login_withInvalidCredentials_showsErrorMessage() {
        // Type invalid email and password
        composeTestRule.onNodeWithText("Email")
            .performTextInput("invalid-email")
        composeTestRule.onNodeWithText("Password")
            .performTextInput("12345")

        // Click Login button
        composeTestRule.onNode(
            hasText("Login") and hasClickAction()
        ).performClick()

        // Wait until an error message containing this appears
        composeTestRule.waitUntilAtLeastOneExists(
            hasText("The email address is badly formatted", substring = true),
            timeoutMillis = 5_000
        )

        // Assert error is displayed (substring match, ignores punctuation)
        composeTestRule.onNodeWithText(
            "The email address is badly formatted", substring = true
        ).assertIsDisplayed()
    }
}