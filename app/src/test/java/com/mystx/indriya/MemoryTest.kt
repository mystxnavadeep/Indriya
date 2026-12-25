package com.mystx.indriya
import org.junit.Assert.*
import org.junit.Test

class MemoryTest {
    private val item = Memory(7, "రేపు Exam", "Room 218")
    @Test fun acrossSources() = assertTrue(item.matches(" 218   రేపు exam "))
    @Test fun emptyQuery() = assertTrue(item.matches(""))
    @Test fun missingWord() = assertFalse(item.matches("exam 219"))
}
