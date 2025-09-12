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

    @Test
    fun updateNameAndEmail_showsSnackbar() {
        // Enter new data into Name and Email fields
        composeTestRule.onNodeWithText("Name").performTextInput("Test User")
        composeTestRule.onNodeWithText("Email").performTextInput("test@example.com")

        // Click Save
        composeTestRule.onNodeWithText("Save").performClick()

        // Snackbar should appear
        composeTestRule.onNodeWithText("Saved").assertExists()
    }
}
