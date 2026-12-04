package com.hazel.android.ui.screens.gallery

import com.hazel.android.gallery.GalleryItem
import com.hazel.android.gallery.GalleryOptions
import com.hazel.android.gallery.GalleryPost
import com.hazel.android.gallery.queue.GalleryDownloadRequest
import com.hazel.android.gallery.queue.GalleryQueue
import com.hazel.android.gallery.queue.request

/** A stable file target in the current Gallery listing, independent of card position. */
internal object GalleryResultSelection {
    data class Key(val source: String, val index: Int?)
    data class Result(val key: Key, val post: GalleryPost, val item: GalleryItem)

    fun results(posts: List<GalleryPost>): List<Result> = posts.flatMap { post ->
        if (post.source.isBlank()) emptyList() else post.items.mapNotNull { file ->
            val key = if (post.direct) {
                file.url.takeIf { it.isNotBlank() }?.let { Key(it, null) }
            } else file.index.takeIf { it > 0 }?.let { Key(post.source, it) }
            key?.let { Result(it, post, file) }
        }
    }.distinctBy(Result::key)

    fun available(
        results: List<Result>,
        jobs: List<GalleryQueue.Job>,
        finished: List<Pair<GalleryDownloadRequest, Boolean>>
    ): List<Result> = results.filter { (_, post, item) ->
        when (GalleryQueue.statusOf(jobs, finished, post, item)) {
            null, GalleryQueue.ItemStatus.Failed -> true
            else -> false
        }
    }

    /** Reject a stale approval rather than quietly substituting a partial or whole post. */
    fun requests(
        available: List<Result>,
        approved: Set<Key>,
        options: GalleryOptions
    ): List<GalleryDownloadRequest>? {
        if (approved.isEmpty()) return null
        val chosen = available.filter { it.key in approved }
        if (chosen.size != approved.size || chosen.map { it.key }.toSet() != approved) return null
        return chosen.groupBy(Result::post).map { (post, files) ->
            // Use only the approved file records, including when a direct group passes raw URLs.
            val pickedItems = files.map { it.item }
            post.copy(items = pickedItems).request(pickedItems.map { it.index }, options, author = post.author)
        }
    }
}

internal fun galleryPostTargets(
    ofKind: List<GalleryItem>, shown: List<GalleryItem>, selecting: Boolean, selected: Set<Int>
): List<GalleryItem> = if (selecting) shown.filter { it.index in selected } else ofKind
