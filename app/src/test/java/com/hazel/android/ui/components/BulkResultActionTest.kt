package com.hazel.android.ui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class BulkResultActionTest {
    @Test
    fun `select all takes a snapshot of the current eligible keys only`() {
        val eligible = mutableSetOf("visible-a", "visible-b")
        val selected = BulkResultAction.ALL.apply(setOf("stale-queued-item"), eligible)
        eligible.add("new-result")
        assertEquals(setOf("visible-a", "visible-b"), selected)
    }

    @Test
    fun `select none clears ticks without leaving selection mode`() {
        val result = BulkResultAction.NONE.apply(setOf("a"), setOf("a", "b"))
        assertEquals(emptySet(), assertNotNull(result))
        assertEquals(setOf("a", "b"), BulkResultAction.ALL.apply(result, setOf("a", "b")))
    }

    @Test
    fun `bulk actions never enter selection mode from browsing`() {
        assertNull(BulkResultAction.ALL.apply(null, setOf("a")))
        assertNull(BulkResultAction.NONE.apply(null, setOf("a")))
        assertEquals(emptySet(), BulkResultAction.ALL.apply(emptySet(), emptySet<String>()))
    }
}
