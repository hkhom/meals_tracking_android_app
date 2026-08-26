package com.chasposty.app.ui.screens

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.chasposty.app.R
import com.chasposty.app.data.FoodSource
import com.chasposty.app.ui.theme.ChasPoistyTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LogMealScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun saveIsDisabledUntilASourceIsChosenThenReportsTheChoice() {
        var savedSource: FoodSource? = null
        var savedDescription: String? = null

        composeRule.setContent {
            ChasPoistyTheme {
                LogMealScreen(
                    onSave = { source, description ->
                        savedSource = source
                        savedDescription = description
                    },
                    onCancel = {}
                )
            }
        }

        val saveLabel = composeRule.activity.getString(R.string.action_save)
        val sourceLabel = composeRule.activity.getString(R.string.label_source)
        val readyMadeLabel = composeRule.activity.getString(R.string.source_ready_made)
        val descriptionLabel = composeRule.activity.getString(R.string.label_what_exactly)

        composeRule.onNodeWithText(saveLabel).assertIsNotEnabled()

        composeRule.onNodeWithText(sourceLabel).performClick()
        composeRule.onNodeWithText(readyMadeLabel).performClick()

        composeRule.onNodeWithText(saveLabel).assertIsEnabled()
        // Picking a source reveals the free-text "what exactly" field.
        composeRule.onNodeWithText(descriptionLabel).assertExists()

        composeRule.onNodeWithText(saveLabel).performClick()

        assertEquals(FoodSource.READY_MADE, savedSource)
        assertEquals(null, savedDescription)
    }
}
