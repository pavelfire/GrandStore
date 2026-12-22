package com.vk.directop.grandstore.detailcard.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vk.directop.grandstore.detailcard.domain.model.Game

@Composable
fun DetailRoute(
    onBack: () -> Unit,
    onOpenAppList: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                DetailEffect.NavigateBack -> onBack()
                DetailEffect.NavigateToAppList -> onOpenAppList()
            }
        }
    }
    DetailCardScreen(
        state = state,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
fun DetailCardScreen(
    state: DetailState,
    onAction: (DetailAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        CardColorsTopBar(
            isInWishlist = state.isInWishlist,
            wishlistEnabled = !state.isLoading && !state.isMissing && state.errorMessage == null,
            onBackClick = { onAction(DetailAction.OnBackClick) },
            onWishlistClick = { onAction(DetailAction.OnWishlistClick) },
            onShareClick = { onAction(DetailAction.OnShareClick) },
        )
        val errorMessage = state.errorMessage
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
                return@Column
            }
            state.isMissing -> {
                Text(text = "Игра не найдена")
                return@Column
            }
            errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(text = errorMessage)
                    TextButton(onClick = { onAction(DetailAction.OnRetryClick) }) {
                        Text(text = "Повторить")
                    }
                }
                return@Column
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
        ) {
        PictureAndAppNameItem(
            title = state.title,
            category = state.category,
            imageUrl = state.imageUrl,
            developer = state.developer,
            ageRating = "${state.ageRating}+",
            size = formatSize(state.sizeMb),
        )
        val installState = state.installState
        Button(
            onClick = { onAction(DetailAction.OnInstallClick) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2281CC),
                contentColor = Color.White
            )
        ) {
            Text(
                text = when (installState) {
                    InstallState.NotInstalled -> "Установить"
                    is InstallState.Installing -> "Отменить"
                    InstallState.Installed -> "Установлено"
                }
            )
        }
        if (installState is InstallState.Installing) {
            Text(
                text = "${installState.progress}%",
                modifier = Modifier.padding(top = 8.dp),
            )
            LinearProgressIndicator(
                progress = { installState.progress / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            )
        }
        ScreenShotsItem(
            screenshotUrls = state.screenshotUrls,
            onScreenshotClick = { index -> onAction(DetailAction.OnScreenshotClick(index)) },
        )
        AppDescriptionItem(
            description = state.description,
            isExpanded = state.isDescriptionExpanded,
            onToggle = { onAction(DetailAction.OnDescriptionClick) },
        )
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 24.dp),
            thickness = 1.dp,
            color = Color.LightGray
        )
        DeveloperItem(developer = state.developer)
        ShowcaseItem(
            pages = state.showcasePages,
            onAppClick = { onAction(DetailAction.OnShowcaseAppClick) },
            modifier = Modifier.padding(top = 24.dp),
        )
        }
    }
    val openedScreenshotIndex = state.openedScreenshotIndex
    if (openedScreenshotIndex != null && openedScreenshotIndex in state.screenshotUrls.indices) {
        ScreenshotViewerScreen(
            screenshotUrls = state.screenshotUrls,
            currentIndex = openedScreenshotIndex,
            onPrevious = { onAction(DetailAction.OnScreenshotViewerPrevious) },
            onNext = { onAction(DetailAction.OnScreenshotViewerNext) },
            onClose = { onAction(DetailAction.OnScreenshotViewerClose) },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailedCardScreenPreview() {
    DetailCardScreen(
        state = DetailState(
            gameId = "guild-of-heroes",
            title = "Гильдия Героев: Экшен ММО РПГ",
            description = "Легендарный рейд героев в Фэнтези РПГ.",
            category = "Игры",
            imageUrl = "https://i0.wp.com/dictionaryblog.cambridge.org/wp-content/uploads/2026/09/climate.jpg?ssl=1",
            developer = "VK Play",
            ageRating = 12,
            sizeMb = 224.0,
            screenshotUrls = listOf(
                "https://i0.wp.com/dictionaryblog.cambridge.org/wp-content/uploads/2026/09/climate.jpg?ssl=1",
            ),
            showcasePages = listOf(
                listOf(
                    Game(
                        id = "guild-of-heroes",
                        title = "Гильдия Героев",
                        description = "Легендарный рейд героев в Фэнтези РПГ.",
                        category = "Игры",
                        image = "https://i0.wp.com/dictionaryblog.cambridge.org/wp-content/uploads/2026/09/climate.jpg?ssl=1",
                    ),
                ),
            ),
        ),
        onAction = {}
    )
}

private fun formatSize(sizeMb: Double): String {
    val text = if (sizeMb % 1.0 == 0.0) sizeMb.toInt().toString() else sizeMb.toString()
    return "$text MB"
}
