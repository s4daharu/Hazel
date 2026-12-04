package com.hazel.android.gallery.queue

import com.hazel.android.gallery.GalleryItem
import com.hazel.android.gallery.GalleryPost
import kotlin.test.Test
import kotlin.test.assertEquals

class GalleryCoverageIndexTest {
    private val a = GalleryItem(1, "https://media.example/first.jpg", "jpg", "", "", "", 0, 0, null)
    private val b = a.copy(index = 2, url = "https://media.example/second.jpg")
    private val p = GalleryPost("one", "https://gallery.example/one", listOf(a, b))

    @Test
    fun `indexed coverage agrees with the last matching request across coverage kinds`() {
        val records = listOf(
            GalleryDownloadRequest(p.source),
            GalleryDownloadRequest("https://gallery.example/other", files = listOf(a.url)),
            GalleryDownloadRequest(p.source, indexes = listOf(2)),
            GalleryDownloadRequest(p.source, indexes = listOf(1), files = emptyList())
        )
        for (requests in listOf(records, records.reversed(), records.takeLast(1), emptyList())) {
            val index = GalleryCoverageIndex(requests) { it }
            for (post in listOf(p, p.copy(source = "https://gallery.example/other"))) {
                for (item in post.items) {
                    assertEquals(requests.lastOrNull { it.covers(post, item) }, index.newest(post, item))
                }
            }
        }
    }

    @Test
    fun `active coverage beats completed coverage and latest completion controls retry`() {
        val one = GalleryDownloadRequest(p.source, indexes = listOf(1))
        val all = GalleryDownloadRequest(p.source)
        val direct = GalleryDownloadRequest(p.source, files = listOf(b.url))
        val finished = listOf(all to true, direct to false)
        val statuses = GalleryQueue.StatusLookup(listOf(GalleryQueue.Job(one)), finished)
        assertEquals(GalleryQueue.ItemStatus.Waiting, statuses.statusOf(p, a))
        assertEquals(GalleryQueue.ItemStatus.Failed, statuses.statusOf(p, b))
        val running = GalleryQueue.StatusLookup(listOf(GalleryQueue.Job(one, GalleryQueue.State.RUNNING, 1)), finished)
        assertEquals(GalleryQueue.ItemStatus.Running(1f), running.statusOf(p, a))
        val completed = GalleryQueue.StatusLookup(emptyList(), finished)
        assertEquals(GalleryQueue.ItemStatus.Saved, completed.statusOf(p, a))
    }
}
