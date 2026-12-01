package dev.blakeharris.common.utils

class FakeClock(var now: Long = 1_000L) : Clock {
    override fun nowMillis(): Long = now
}
