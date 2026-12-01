package dev.blakeharris.common.utils

/**
 * Supplies the current time.
 */
fun interface Clock {
    fun nowMillis(): Long
}

/**
 * [Clock] backed by the system time.
 */
internal class SystemClock : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}
