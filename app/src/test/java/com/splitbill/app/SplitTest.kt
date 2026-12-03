package com.splitbill.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SplitTest {
    private val p = listOf("A", "B", "C")

    @Test fun evenThreeWay() =
        assertEquals(listOf(100L, 100L, 100L), split(p, listOf(Item("xyz", 300, setOf("A", "B", "C"))), 0))

    @Test fun oddCentsStillSumExactly() {
        val r = split(p, listOf(Item("x", 10000, setOf("A", "B", "C"))), 0)
        assertEquals(listOf(3334L, 3333L, 3333L), r)
    }

    @Test fun soloItemAndSharedItem() {
        val r = split(p, listOf(Item("a", 500, setOf("A")), Item("b", 300, setOf("B", "C"))), 0)
        assertEquals(listOf(500L, 150L, 150L), r)
    }

    @Test fun itemWithNobodyIsIgnored() =
        assertEquals(listOf(0L, 0L, 0L), split(p, listOf(Item("x", 900, emptySet())), 0))

    @Test fun extraIsProportionalAndSumsExactly() {
        val items = listOf(Item("a", 700, setOf("A")), Item("b", 300, setOf("B")))
        val r = split(p, items, 101)
        assertEquals(1101L, r.sum())
        assertEquals(listOf(771L, 330L, 0L), r) // 70 / 30 / 1 leftover cent to A
    }

    @Test fun extraWithNoItemsSplitsEqually() =
        assertEquals(listOf(34L, 33L, 33L), split(p, emptyList(), 100))

    @Test fun parsing() {
        assertEquals(1250L, parseCents("12.5"))
        assertEquals(null, parseCents("abc"))
        assertEquals(null, parseCents("-1"))
    }
}
