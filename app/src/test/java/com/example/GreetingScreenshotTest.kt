package com.example

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Subway
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.example.presentation.details.ParameterRow
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun moscow_components_screenshot() {
        composeTestRule.setContent { 
            MyApplicationTheme { 
                ParameterRow(
                    icon = Icons.Default.Subway,
                    title = "Метро ВДНХ",
                    content = "Проспект Мира, д. 111"
                ) 
            } 
        }

        // Wait for Compose rendering to stabilize
        composeTestRule.waitForIdle()

        composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/moscow_components.png")
    }
}
