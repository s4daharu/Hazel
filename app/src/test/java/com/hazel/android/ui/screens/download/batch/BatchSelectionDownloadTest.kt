package com.hazel.android.ui.screens.download.batch

import com.hazel.android.download.MediaInfo
import com.hazel.android.download.MediaProbe
import com.hazel.android.ui.screens.download.HomeResultSelection
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The playlist sheet once said "1 selected" and then downloaded every link in the list.
 * Download takes the ticked links, and the whole list only outside selection mode.
 */
class BatchSelectionDownloadTest {

    private val links = (1..5).map {
        MediaInfo(
            url = "https://www.youtube.com/watch?v=video0000$it",
            title = "Song $it",
            uploader = "Channel",
            thumbnail = null,
            durationSeconds = 200,
            videoFormats = listOf(MediaProbe.BEST_VIDEO),
            audioFormats = listOf(MediaProbe.BEST_AUDIO)
        )
    }

    private fun state() = BatchDownloadState().apply { results = links }

    @Test
    fun `normal batch review downloads the whole list`() {
        assertEquals(links.map { it.url }, state().plans.map { it.info.url })
    }



    @Test
    fun `unticking the last link does not download the whole list`() {
        val state = state()
        state.startSelection(links[0])
        state.toggle(links[0])
        assertEquals(emptyList(), state.plans)
        state.endSelection()
        assertEquals(links.map { it.url }, state.plans.map { it.info.url })
    }

    @Test
    fun `filtering prunes hidden ticks and bulk actions stay inside the shown links`() {
        val state = state()
        state.startSelection(links[0])
        state.toggle(links[3])
        state.setSelectionScope(setOf(links[1].url, links[3].url))
        assertEquals(listOf(links[3].url), state.plans.map { it.info.url })
        state.toggle(links[0])
        assertEquals(listOf(links[3].url), state.plans.map { it.info.url })
        state.invertSelection()
        assertEquals(listOf(links[1].url), state.plans.map { it.info.url })
        state.selectAll()
        assertEquals(listOf(links[1].url, links[3].url), state.plans.map { it.info.url })
        state.setSelectionScope(null)
        assertEquals(listOf(links[1].url, links[3].url), state.plans.map { it.info.url })
        state.setSelectionScope(emptySet())
        state.selectAll()
        assertEquals(emptyList(), state.plans)
        state.endSelection()
        assertEquals(links.map { it.url }, state.plans.map { it.info.url })
    }

    @Test
    fun `select none clears plans without leaving filtered selection mode`() {
        val state = state()
        state.startSelection()
        state.setSelectionScope(setOf(links[1].url, links[3].url))
        state.selectAll()
        state.clearSelection()
        assertTrue(state.selectionMode)
        assertEquals(emptyList(), state.plans)
        assertEquals(links, state.results)
        state.selectAll()
        assertEquals(listOf(links[1].url, links[3].url), state.plans.map { it.info.url })
    }

    @Test
    fun `playlist smoke selects none then reviews two and queues only the remaining pick`() {
        val longList = List(5000) { i -> links.first().copy(url = "https://media.example/$i", title = "Song $i") }
        val state = BatchDownloadState().apply { results = longList }
        state.startSelection()
        state.selectAll()
        assertEquals(5000, state.selected.size)
        state.clearSelection()
        assertEquals(emptyList(), state.plans)
        state.toggle(longList[137])
        state.toggle(longList.last())
        val reviewed = state.plans.map { it.info }
        assertEquals(listOf(longList[137], longList.last()), reviewed)
        val remaining = setOf(longList.last().url)
        val fromReview = reviewed.filter { it.url in remaining }
        assertEquals(listOf(longList.last()), HomeResultSelection.confirm(fromReview, remaining, MediaInfo::url))
        assertEquals(null, HomeResultSelection.confirm(reviewed, remaining, MediaInfo::url))
    }

    @Test
    fun `inverting a selection downloads the other links`() {
        val state = state()
        state.startSelection(links[0])
        state.invertSelection()
        assertEquals(links.drop(1).map { it.url }, state.plans.map { it.info.url })
    }




}
