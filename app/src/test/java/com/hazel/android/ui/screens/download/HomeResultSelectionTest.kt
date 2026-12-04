package com.hazel.android.ui.screens.download

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class HomeResultSelectionTest {
    private data class Result(val url: String, val title: String)

    @Test
    fun `review keeps only eligible picked URLs once and in visible order`() {
        val first = Result("a", "First")
        val second = Result("b", "Not selected")
        val third = Result("c", "Third")
        val visible = listOf(first, second, third, third.copy(title = "Duplicate"))
        val selected = linkedSetOf("c", "already-queued", "a")
        assertEquals(listOf(first, third), HomeResultSelection.targets(visible, selected, Result::url))
    }

    @Test
    fun `clearing the last tick or losing the last result never broadens review`() {
        val visible = listOf(Result("b", "Unselected"))
        val selected = HomeResultSelection.toggle(setOf("a"), "a")
        assertEquals(emptySet(), selected)
        assertEquals(emptyList(), HomeResultSelection.targets(visible, selected, Result::url))
        assertEquals(emptyList(), HomeResultSelection.targets(visible, setOf("a"), Result::url))
    }
    @Test
    fun `review does not offer aliases of queued or already listed media`() {
        val alreadyQueued = Result("https://www.youtube.com/watch?v=abcdefghijk", "Queued")
        val first = Result("https://youtu.be/lmnopqrstuv", "First")
        val alias = Result("https://youtube.com/shorts/lmnopqrstuv", "Same result")
        val other = Result("https://youtu.be/wxyz1234567", "Other")
        assertEquals(
            listOf(first, other),
            HomeResultSelection.available(listOf(alreadyQueued, first, alias, other),
                listOf("https://youtu.be/abcdefghijk?si=source"), Result::url)
        )
    }

    @Test
    fun `confirmation refuses a stale partial or duplicate batch`() {
        val first = Result("a", "First")
        val second = Result("b", "Second")
        assertEquals(listOf(first, second),
            HomeResultSelection.confirm(listOf(first, second), setOf("a", "b"), Result::url))
        assertNull(HomeResultSelection.confirm(listOf(first, second), setOf("a"), Result::url))
        assertNull(HomeResultSelection.confirm(listOf(first, first), setOf("a"), Result::url))
        assertNull(HomeResultSelection.confirm(emptyList<Result>(), setOf("a"), Result::url))
    }

}
