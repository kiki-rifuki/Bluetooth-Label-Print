package com.labelprint.app.printer

import org.junit.Assert.assertEquals
import org.junit.Test

class PrintOrderTest {

    @Test
    fun `prints every copy when starting at first label`() {
        assertEquals(5, copiesForBlock(done = 0, copies = 5, startAt = 0))
    }

    @Test
    fun `prints remaining copies when starting inside a block`() {
        assertEquals(3, copiesForBlock(done = 0, copies = 5, startAt = 2))
    }

    @Test
    fun `skips blocks that end before the start`() {
        assertEquals(0, copiesForBlock(done = 5, copies = 2, startAt = 7))
    }

    @Test
    fun `prints last copy when start lands on it`() {
        assertEquals(1, copiesForBlock(done = 5, copies = 2, startAt = 6))
    }
}
