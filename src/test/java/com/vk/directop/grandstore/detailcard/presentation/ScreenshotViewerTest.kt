package com.vk.directop.grandstore.detailcard.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenshotViewerTest {

    @Test
    fun openIndexAcceptsOnlyExistingScreenshot() {
        assertEquals(1, ScreenshotViewer.openIndex(index = 1, count = 4))
        assertNull(ScreenshotViewer.openIndex(index = 4, count = 4))
        assertNull(ScreenshotViewer.openIndex(index = 0, count = 0))
    }

    @Test
    fun previousAndNextStayInsideBounds() {
        assertEquals(0, ScreenshotViewer.previousIndex(0))
        assertEquals(1, ScreenshotViewer.previousIndex(2))
        assertEquals(3, ScreenshotViewer.nextIndex(index = 2, count = 4))
        assertEquals(3, ScreenshotViewer.nextIndex(index = 3, count = 4))
    }

    @Test
    fun edgeButtonsAreDisabledOnFirstAndLastScreenshot() {
        assertFalse(ScreenshotViewer.canGoPrevious(0))
        assertTrue(ScreenshotViewer.canGoNext(index = 0, count = 4))
        assertTrue(ScreenshotViewer.canGoPrevious(3))
        assertFalse(ScreenshotViewer.canGoNext(index = 3, count = 4))
        assertFalse(ScreenshotViewer.canGoPrevious(0))
        assertFalse(ScreenshotViewer.canGoNext(index = 0, count = 1))
    }

    @Test
    fun counterUsesHumanReadableNumbers() {
        assertEquals("2 из 4", ScreenshotViewer.counterText(index = 1, count = 4))
        assertEquals("1 из 1", ScreenshotViewer.counterText(index = 0, count = 1))
    }
}
