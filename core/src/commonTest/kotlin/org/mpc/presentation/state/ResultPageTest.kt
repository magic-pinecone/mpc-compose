package org.mpc.presentation.state

import de.infix.testBalloon.framework.core.testSuite
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

private val items = (1..120).toList()

val resultPageTests by testSuite {
    test("a middle page holds its slice and numbers it from 1") {
        val page = items.page(1, size = 50)
        assertEquals((51..100).toList(), page.items)
        assertEquals(51, page.firstNumber)
        assertEquals(100, page.lastNumber)
        assertEquals(3, page.pageCount)
        assertEquals(120, page.total)
        assertTrue(page.hasPrevious)
        assertTrue(page.hasNext)
    }

    test("the last page is short and has no next") {
        val page = items.page(2, size = 50)
        assertEquals((101..120).toList(), page.items)
        assertFalse(page.hasNext)
    }

    test("a page past the end, after the list shrank, clamps to the last page") {
        val page = items.take(60).page(2, size = 50)
        assertEquals(1, page.index)
        assertEquals((51..60).toList(), page.items)
    }

    test("a negative page clamps to the first") {
        assertEquals(0, items.page(-1, size = 50).index)
    }

    test("an empty list is one empty page numbered 0") {
        val page = emptyList<Int>().page(3, size = 50)
        assertEquals(0, page.index)
        assertEquals(0, page.pageCount)
        assertEquals(0, page.firstNumber)
        assertEquals(0, page.lastNumber)
        assertFalse(page.hasPrevious)
        assertFalse(page.hasNext)
    }
}
