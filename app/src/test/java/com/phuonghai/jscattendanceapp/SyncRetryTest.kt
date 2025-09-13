package com.phuonghai.jscattendanceapp

import org.junit.Assert.*
import org.junit.Test

class SyncRetryPolicy {
    fun shouldRetry(attempt: Int): Boolean {
        // Retry max 3 times
        return attempt < 3
    }
}

class SyncRetryTest {
    private val policy = SyncRetryPolicy()

    @Test
    fun `retry allowed under 3 attempts`() {
        assertTrue(policy.shouldRetry(2))
    }

    @Test
    fun `retry denied after 3 attempts`() {
        assertFalse(policy.shouldRetry(3))
    }
}