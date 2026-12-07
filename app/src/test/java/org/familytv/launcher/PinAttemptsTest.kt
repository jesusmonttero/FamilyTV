package org.familytv.launcher

import org.junit.Assert.assertEquals
import org.junit.Test

class PinAttemptsTest {
    private val now = 1_000_000L

    @Test fun fifthFailureLocksSettingsForOneMinute() {
        val beforeLock = failTimes(4)
        assertEquals(4, beforeLock.failures)
        assertEquals(0L, beforeLock.remainingLockMillis(now))

        val locked = beforeLock.registerFailure(now)
        assertEquals(60_000L, locked.remainingLockMillis(now))
        assertEquals(1L, locked.remainingLockMillis(now + 59_999L))
    }

    @Test fun attemptsDuringLockDoNotExtendIt() {
        val locked = failTimes(5)
        assertEquals(locked, locked.registerFailure(now + 20_000L))
        assertEquals(40_000L, locked.remainingLockMillis(now + 20_000L))
    }

    @Test fun expiredLockStartsANewSetOfAttempts() {
        val locked = failTimes(5)
        val afterExpiry = now + 60_000L
        assertEquals(0L, locked.remainingLockMillis(afterExpiry))
        assertEquals(PinAttempts(failures = 1), locked.registerFailure(afterExpiry))
    }

    @Test fun aClockResetDoesNotLockSettingsIndefinitely() {
        val newTime = now - 120_000L
        val locked = failTimes(5).withCurrentClock(newTime)
        assertEquals(60_000L, locked.remainingLockMillis(newTime))
        assertEquals(locked, locked.withCurrentClock(newTime + 1_000L))
        assertEquals(0L, locked.remainingLockMillis(newTime + 60_000L))
    }

    private fun failTimes(count: Int): PinAttempts = (1..count).fold(PinAttempts()) { attempts, _ ->
        attempts.registerFailure(now)
    }
}
