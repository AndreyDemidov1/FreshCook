package com.example.freshcook.platform.notifications

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for expiry reminder policy. */
class ExpiryReminderPolicyTest {
    /** Test case: manual check can repeat same reminder. */
    @Test
    fun manualCheckCanRepeatSameReminder() {
        assertTrue(shouldPostExpiryReminder(true, "today:batch", "today:batch"))
    }

    /** Test case: automatic check suppresses same reminder. */
    @Test
    fun automaticCheckSuppressesSameReminder() {
        assertFalse(shouldPostExpiryReminder(false, "today:batch", "today:batch"))
    }

    /** Test case: automatic check allows new day or changed batches. */
    @Test
    fun automaticCheckAllowsNewDayOrChangedBatches() {
        assertTrue(shouldPostExpiryReminder(false, null, "today:batch"))
        assertTrue(shouldPostExpiryReminder(false, "yesterday:batch", "today:batch"))
        assertTrue(shouldPostExpiryReminder(false, "today:batch", "today:other"))
    }
}
