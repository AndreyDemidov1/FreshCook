package com.example.freshcook.platform.notifications

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpiryReminderPolicyTest {
    @Test
    fun manualCheckCanRepeatSameReminder() {
        assertTrue(shouldPostExpiryReminder(true, "today:batch", "today:batch"))
    }

    @Test
    fun automaticCheckSuppressesSameReminder() {
        assertFalse(shouldPostExpiryReminder(false, "today:batch", "today:batch"))
    }

    @Test
    fun automaticCheckAllowsNewDayOrChangedBatches() {
        assertTrue(shouldPostExpiryReminder(false, null, "today:batch"))
        assertTrue(shouldPostExpiryReminder(false, "yesterday:batch", "today:batch"))
        assertTrue(shouldPostExpiryReminder(false, "today:batch", "today:other"))
    }
}
