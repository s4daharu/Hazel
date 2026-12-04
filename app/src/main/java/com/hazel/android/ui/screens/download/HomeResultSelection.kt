package com.hazel.android.ui.screens.download

/** Home selection always means exactly the selected URLs still eligible in list order. */
internal object HomeResultSelection {
    fun toggle(selected: Set<String>, url: String): Set<String> =
        if (url in selected) selected - url else selected + url

    fun <T> targets(results: List<T>, selected: Set<String>, url: (T) -> String): List<T> =
        if (selected.isEmpty()) emptyList()
        else results.filter { url(it) in selected }.distinctBy(url)
}
