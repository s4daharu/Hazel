package com.hazel.android.ui.screens.download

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
