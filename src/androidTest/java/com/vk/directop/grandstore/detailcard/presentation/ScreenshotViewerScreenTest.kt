package com.vk.directop.grandstore.detailcard.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vk.directop.grandstore.ui.theme.GrandStoreTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScreenshotViewerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun cardWithoutScreenshotsDoesNotShowViewerEntry() {
        composeTestRule.setContent {
            GrandStoreTheme {
                DetailCardScreen(
                    state = DetailState(title = "Empty", screenshotUrls = emptyList()),
                    onAction = {},
                )
            }
        }

        composeTestRule.onAllNodesWithText("Скриншоты").assertCountEquals(0)
        composeTestRule.onAllNodesWithText("Закрыть").assertCountEquals(0)
    }

    @Test
    fun singleScreenshotOpensViewerWithDisabledNavigation() {
        setInteractiveCard(
            screenshotUrls = listOf("https://invalid.example/one.jpg"),
        )

        composeTestRule.onNodeWithContentDescription("Снимок 1").performClick()
        composeTestRule.onNodeWithText("1 из 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Предыдущий").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Следующий").assertIsNotEnabled()
        waitForLoadError()
        composeTestRule.onNodeWithText("Закрыть").performClick()
        composeTestRule.onAllNodesWithText("Закрыть").assertCountEquals(0)
        composeTestRule.onNodeWithText("Viewer app").assertIsDisplayed()
    }

    @Test
    fun severalScreenshotsOpenClickedImageAndMoveWithButtons() {
        setInteractiveCard(
            screenshotUrls = listOf(
                "https://invalid.example/1.jpg",
                "https://invalid.example/2.jpg",
                "https://invalid.example/3.jpg",
            ),
        )

        composeTestRule.onNodeWithContentDescription("Снимок 2").performClick()
        composeTestRule.onNodeWithText("2 из 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Предыдущий").assertIsEnabled()
        composeTestRule.onNodeWithText("Следующий").assertIsEnabled()

        composeTestRule.onNodeWithText("Следующий").performClick()
        composeTestRule.onNodeWithText("3 из 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Следующий").assertIsNotEnabled()

        composeTestRule.onNodeWithText("Предыдущий").performClick()
        composeTestRule.onNodeWithText("2 из 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Предыдущий").performClick()
        composeTestRule.onNodeWithText("1 из 3").assertIsDisplayed()
        composeTestRule.onNodeWithText("Предыдущий").assertIsNotEnabled()
    }

    private fun waitForLoadError() {
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule
                .onAllNodesWithText("Не удалось загрузить снимок")
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        composeTestRule.onNodeWithText("Не удалось загрузить снимок").assertIsDisplayed()
    }

    private fun setInteractiveCard(screenshotUrls: List<String>) {
        composeTestRule.setContent {
            var state by remember {
                mutableStateOf(
                    DetailState(
                        title = "Viewer app",
                        screenshotUrls = screenshotUrls,
                    ),
                )
            }
            GrandStoreTheme {
                DetailCardScreen(
                    state = state,
                    onAction = { action ->
                        state = reduceViewerState(state, action)
                    },
                )
            }
        }
    }

    private fun reduceViewerState(state: DetailState, action: DetailAction): DetailState {
        return when (action) {
            is DetailAction.OnScreenshotClick -> {
                val openedIndex = ScreenshotViewer.openIndex(action.index, state.screenshotUrls.size)
                state.copy(openedScreenshotIndex = openedIndex)
            }
            DetailAction.OnScreenshotViewerClose -> state.copy(openedScreenshotIndex = null)
            DetailAction.OnScreenshotViewerPrevious -> {
                val currentIndex = state.openedScreenshotIndex ?: return state
                state.copy(openedScreenshotIndex = ScreenshotViewer.previousIndex(currentIndex))
            }
            DetailAction.OnScreenshotViewerNext -> {
                val currentIndex = state.openedScreenshotIndex ?: return state
                state.copy(
                    openedScreenshotIndex = ScreenshotViewer.nextIndex(
                        index = currentIndex,
                        count = state.screenshotUrls.size,
                    ),
                )
            }
            else -> state
        }
    }
}
