package com.splitbill.app

import java.math.BigDecimal
import java.math.BigInteger
import java.math.RoundingMode

data class Item(val name: String, val cents: Long, val sharers: Set<String>)

// Parses "12.5" into 1250 cents; null if invalid, negative or absurdly large
fun parseCents(s: String): Long? {
    val v = s.trim().toBigDecimalOrNull() ?: return null
    if (v.signum() < 0 || v >= BigDecimal("1000000000")) return null
    return v.setScale(2, RoundingMode.HALF_UP).movePointRight(2).toLong()
}

fun fmt(c: Long) = "${c / 100}.${(c % 100).toString().padStart(2, '0')}"

// Each item is split equally among its sharers; extra (tax/tip) is split in proportion to subtotals.
// Leftover cents go one each to the earliest people, so totals always sum exactly.
fun split(people: List<String>, items: List<Item>, extra: Long): List<Long> {
    val t = LongArray(people.size)
    for (item in items) {
        val ix = people.indices.filter { people[it] in item.sharers }
        if (ix.isEmpty()) continue
        val base = item.cents / ix.size
        val rem = (item.cents % ix.size).toInt()
        ix.forEachIndexed { n, i -> t[i] += base + if (n < rem) 1 else 0 }
    }
    if (extra <= 0 || people.isEmpty()) return t.toList()

    // with no subtotals at all, the extra is split equally
    val w = if (t.sum() == 0L) LongArray(t.size) { 1 } else t
    val tot = BigInteger.valueOf(w.sum())
    val share = LongArray(t.size) {
        (BigInteger.valueOf(extra) * BigInteger.valueOf(w[it]) / tot).toLong()
    }
    var left = extra - share.sum()
    var i = 0
    while (left > 0) {
        if (w[i % w.size] > 0) { share[i % w.size]++; left-- }
        i++
    }
    return t.indices.map { t[it] + share[it] }
}
