package com.hazel.android.ui.screens.download

import com.hazel.android.download.BatchItem
import com.hazel.android.download.BatchState
import com.hazel.android.util.LinkKey

/** Home selection always means exactly the selected URLs still eligible in list order. */
internal object HomeResultSelection {
    /** Keep link identity consistent with downloaded history without changing the submitted URL. */
    fun <T> available(results: List<T>, unavailable: Iterable<String>, url: (T) -> String): List<T> {
        val blocked = unavailable.mapTo(hashSetOf(), LinkKey::canonical)
        val identities = hashSetOf<String>()
        return results.filter {
            val key = LinkKey.canonical(url(it))
            key !in blocked && identities.add(key)
        }
    }

    fun toggle(selected: Set<String>, url: String): Set<String> =
        if (url in selected) selected - url else selected + url

    fun <T> targets(results: List<T>, selected: Set<String>, url: (T) -> String): List<T> =
        if (selected.isEmpty()) emptyList()
        else results.filter { url(it) in selected }.distinctBy(url)

    /** Null means what was approved is no longer what can safely be queued. */
    fun <T> confirm(plans: List<T>, eligible: Set<String>, url: (T) -> String): List<T>? =
        plans.takeIf { it.isNotEmpty() && targets(it, eligible, url).size == it.size }
}

/** Keep the first card status and the independent done/queued checks from the existing queue rules. */
internal class HomeBatchIndex(batch: List<BatchItem>) {
    val firstByUrl: Map<String, BatchItem>
    val doneUrls: Set<String>
    val inHandUrls: Set<String>
    val hasRunningOrPaused: Boolean

    init {
        val first = HashMap<String, BatchItem>()
        val done = HashSet<String>()
        val inHand = HashSet<String>()
        var runningOrPaused = false
        batch.forEach { item ->
            first.putIfAbsent(item.url, item)
            when (item.state) {
                BatchState.DONE -> done.add(item.url)
                BatchState.QUEUED -> inHand.add(item.url)
                BatchState.DOWNLOADING, BatchState.PAUSED -> {
                    runningOrPaused = true
                    inHand.add(item.url)
                }
                BatchState.FAILED -> Unit
            }
        }
        firstByUrl = first
        doneUrls = done
        inHandUrls = inHand
        hasRunningOrPaused = runningOrPaused
    }
}
