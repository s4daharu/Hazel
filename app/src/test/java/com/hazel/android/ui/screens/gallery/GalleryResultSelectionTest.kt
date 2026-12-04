package com.hazel.android.ui.screens.gallery

import com.hazel.android.gallery.GalleryItem
import com.hazel.android.gallery.GalleryOptions
import com.hazel.android.gallery.GalleryPost
import com.hazel.android.gallery.queue.request
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class GalleryResultSelectionTest {
    private fun file(index: Int, name: String, extension: String = "jpg") =
        GalleryItem(index, "https://media.example/$name.$extension", extension, name, "", "", 0, 0, null)

    private fun post(id: String, vararg files: GalleryItem, direct: Boolean = false) =
        GalleryPost(id, "https://posts.example/$id", files.toList(), direct = direct)

    @Test
    fun `picks are grouped by owning post and always explicit`() {
        val a = post("a", file(1, "first"), file(2, "selected"))
        val b = post("b", file(1, "video", "mp4"))
        val all = GalleryResultSelection.results(listOf(a, b))
        val approvals = setOf(all[1].key, all[2].key)
        val options = GalleryOptions(packZip = true)
        val requests = assertNotNull(GalleryResultSelection.requests(all, approvals, options))
        assertEquals(listOf(a.source, b.source), requests.map { it.url })
        assertEquals(listOf(listOf(2), listOf(1)), requests.map { it.indexes })
        assertEquals(listOf(options, options), requests.map { it.options })
    }

    @Test
    fun `direct groups queue only selected file URLs and drop repeat appearances`() {
        val first = file(1, "first")
        val second = file(2, "second")
        val all = GalleryResultSelection.results(listOf(
            post("a", first, second, direct = true),
            post("b", second.copy(index = 1), direct = true)
        ))
        assertEquals(2, all.size)
        val request = assertNotNull(
            GalleryResultSelection.requests(all, setOf(all[1].key), GalleryOptions())
        ).single()
        assertEquals(listOf(second.url), request.files)
        assertNull(request.indexes)
    }

    @Test
    fun `queued and saved files make an approval stale without queuing the rest`() {
        val p = post("a", file(1, "queued"), file(2, "saved"), file(3, "retry"))
        val all = GalleryResultSelection.results(listOf(p))
        val queued = p.request(listOf(1), null)
        val finished = listOf(p.request(listOf(2), null) to true, p.request(listOf(3), null) to false)
        val available = GalleryResultSelection.available(all, listOf(queued), finished)
        assertEquals(listOf(all[2]), available)
        assertNull(GalleryResultSelection.requests(available, emptySet(), GalleryOptions()))
        assertNull(GalleryResultSelection.requests(available, setOf(all[0].key, all[2].key), GalleryOptions()))
    }

    @Test
    fun `post review cannot download hidden or unselected files in selection mode`() {
        val first = file(1, "visible")
        val hidden = file(2, "hidden")
        val kind = listOf(first, hidden)
        val visible = listOf(first)
        assertEquals(emptyList(), galleryPostTargets(kind, visible, true, emptySet()))
        assertEquals(emptyList(), galleryPostTargets(kind, visible, true, setOf(2)))
        assertEquals(visible, galleryPostTargets(kind, visible, true, setOf(1, 2)))
        assertEquals(kind, galleryPostTargets(kind, visible, false, emptySet()))
    }

    @Test
    fun `large gallery batch preserves exactly the photo and video chosen across posts`() {
        val posts = (0 until 4000).map { n -> post("post-$n", file(1, "photo-$n"), file(2, "video-$n", "mp4")) }
        val all = GalleryResultSelection.results(posts)
        val queued = posts.filterIndexed { n, _ -> n % 2 == 0 }.map { it.request(listOf(1), null) }
        val available = GalleryResultSelection.available(all, queued, emptyList())
        assertEquals(6000, available.size)
        val picked = setOf(all[2].key, all.last().key)
        val out = assertNotNull(GalleryResultSelection.requests(available, picked, GalleryOptions()))
        assertEquals(listOf(posts[1].source, posts.last().source), out.map { it.url })
        assertEquals(listOf(listOf(1), listOf(2)), out.map { it.indexes })
        assertNull(GalleryResultSelection.requests(available, emptySet(), GalleryOptions()))
    }
}
