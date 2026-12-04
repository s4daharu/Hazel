package com.hazel.android.gallery.queue

import com.hazel.android.gallery.GalleryItem
import com.hazel.android.gallery.GalleryPost

/**
 * Indexes a queue snapshot once so each card can look up its coverage without scanning the queue.
 * A direct file, a whole post, or a file index within a post can each cover the same card.
 * The last matching record wins, regardless of which kind of coverage matched it.
 */
internal class GalleryCoverageIndex<T>(
    records: List<T>,
    requestOf: (T) -> GalleryDownloadRequest
) {
    private data class PostItem(val source: String, val index: Int)
    private data class Ranked<T>(val order: Int, val record: T)

    private val files = HashMap<String, Ranked<T>>()
    private val posts = HashMap<String, Ranked<T>>()
    private val indexes = HashMap<PostItem, Ranked<T>>()

    init {
        records.forEachIndexed { order, record ->
            val request = requestOf(record)
            val ranked = Ranked(order, record)
            when {
                request.files != null -> request.files.forEach { files[it] = ranked }
                request.indexes != null -> request.indexes.forEach {
                    indexes[PostItem(request.url, it)] = ranked
                }
                else -> posts[request.url] = ranked
            }
        }
    }

    fun newest(post: GalleryPost, item: GalleryItem): T? {
        var newest = files[item.url]
        val wholePost = posts[post.source]
        if (wholePost != null && wholePost.order > (newest?.order ?: -1)) newest = wholePost
        val indexed = indexes[PostItem(post.source, item.index)]
        if (indexed != null && indexed.order > (newest?.order ?: -1)) newest = indexed
        return newest?.record
    }
}
