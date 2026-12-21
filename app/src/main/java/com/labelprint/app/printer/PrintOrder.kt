package com.labelprint.app.printer

fun copiesForBlock(done: Int, copies: Int, startAt: Int): Int {
    val end = done + copies
    return (end - maxOf(done, startAt)).coerceAtLeast(0)
}
