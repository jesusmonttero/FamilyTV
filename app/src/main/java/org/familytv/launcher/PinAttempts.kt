package org.familytv.launcher

internal data class PinAttempts(
    val failures: Int = 0,
    val unlockAtMillis: Long = 0L,
) {
    fun remainingLockMillis(nowMillis: Long): Long =
        (unlockAtMillis - nowMillis).coerceIn(0L, LOCK_MILLIS)

    fun withCurrentClock(nowMillis: Long): PinAttempts =
        if (unlockAtMillis - nowMillis > LOCK_MILLIS) {
            copy(unlockAtMillis = nowMillis + LOCK_MILLIS)
        } else {
            this
        }

    fun registerFailure(nowMillis: Long): PinAttempts {
        if (remainingLockMillis(nowMillis) > 0) return this

        val nextCount = if (unlockAtMillis > 0) 1 else failures + 1
        return if (nextCount >= MAX_FAILURES) {
            PinAttempts(MAX_FAILURES, nowMillis + LOCK_MILLIS)
        } else {
            PinAttempts(nextCount)
        }
    }

    companion object {
        const val MAX_FAILURES = 5
        const val LOCK_MILLIS = 60_000L
    }
}
