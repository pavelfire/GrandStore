package com.vk.directop.grandstore.detailcard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage

@Composable
fun ScreenshotViewerScreen(
    screenshotUrls: List<String>,
    currentIndex: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit,
) {
    val imageUrl = screenshotUrls.getOrNull(currentIndex).orEmpty()
    var loadFailed by remember(currentIndex, imageUrl) { mutableStateOf(imageUrl.isEmpty()) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = ScreenshotViewer.counterText(currentIndex, screenshotUrls.size),
                    color = Color.White,
                    fontSize = 16.sp,
                )
                TextButton(onClick = onClose) {
                    Text(text = "Закрыть", color = Color.White)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                if (loadFailed) {
                    Text(
                        text = "Не удалось загрузить снимок",
                        color = Color.White,
                        fontSize = 16.sp,
                    )
                } else {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = "Снимок ${currentIndex + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize(),
                        onError = { loadFailed = true },
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onPrevious,
                    enabled = ScreenshotViewer.canGoPrevious(currentIndex),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2281CC),
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Предыдущий")
                }
                Button(
                    onClick = onNext,
                    enabled = ScreenshotViewer.canGoNext(currentIndex, screenshotUrls.size),
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2281CC),
                        contentColor = Color.White,
                    ),
                ) {
                    Text(text = "Следующий")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScreenshotViewerScreenPreview() {
    ScreenshotViewerScreen(
        screenshotUrls = listOf(
            "https://fastly.picsum.photos/id/2/200/200.jpg",
            "https://fastly.picsum.photos/id/3/200/200.jpg",
        ),
        currentIndex = 1,
        onPrevious = {},
        onNext = {},
        onClose = {},
    )
}
