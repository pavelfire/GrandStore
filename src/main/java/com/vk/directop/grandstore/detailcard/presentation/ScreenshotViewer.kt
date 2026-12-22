package com.vk.directop.grandstore.detailcard.presentation

object ScreenshotViewer {
    fun openIndex(index: Int, count: Int): Int? =
        index.takeIf { count > 0 && it in 0 until count }

    fun previousIndex(index: Int): Int = (index - 1).coerceAtLeast(0)

    fun nextIndex(index: Int, count: Int): Int =
        if (count <= 0) 0 else (index + 1).coerceAtMost(count - 1)

    fun canGoPrevious(index: Int): Boolean = index > 0

    fun canGoNext(index: Int, count: Int): Boolean = count > 0 && index < count - 1

    fun counterText(index: Int, count: Int): String = "${index + 1} из $count"
}
