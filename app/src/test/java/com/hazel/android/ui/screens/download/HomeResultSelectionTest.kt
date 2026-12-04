package com.hazel.android.ui.screens.download

import kotlin.test.Test
import kotlin.test.assertEquals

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
}
