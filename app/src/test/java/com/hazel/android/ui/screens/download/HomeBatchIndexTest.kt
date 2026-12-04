package com.hazel.android.ui.screens.download

import com.hazel.android.download.BatchItem
import com.hazel.android.download.BatchState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HomeBatchIndexTest {
    @Test
    fun `one queue snapshot preserves card and bulk status across a long playlist`() {
        val batch = List(12000) { n ->
            BatchItem("URL-$n", "Song $n", BatchState.entries[n % BatchState.entries.size])
        }
        val duplicateDone = batch[0].copy(state = BatchState.DONE)
        val index = HomeBatchIndex(batch + duplicateDone)
        assertEquals(batch.associateBy(BatchItem::url), index.firstByUrl)
        assertEquals(batch.filter { it.state == BatchState.DONE }.map { it.url }.toSet() + duplicateDone.url, index.doneUrls)
        assertEquals(batch.filter { it.state in setOf(BatchState.QUEUED, BatchState.DOWNLOADING, BatchState.PAUSED) }.map { it.url }.toSet(), index.inHandUrls)
        assertTrue(index.hasRunningOrPaused)
    }
}
