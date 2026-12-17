package com.example.freshcook.data.local

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.freshcook.data.local.preferences.DataStoreSettingsRepository
import com.example.freshcook.domain.common.DomainResult
import com.example.freshcook.domain.model.AppThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Regression tests for settings data store instrumented. */
@RunWith(AndroidJUnit4::class)
class SettingsDataStoreInstrumentedTest {
    /** Test case: settings are saved and observed. */
    @Test fun settingsAreSavedAndObserved() =
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val file = context.preferencesDataStoreFile("freshcook-settings-test")
            file.delete()
            val store = PreferenceDataStoreFactory.create(produceFile = { file })
            val repo = DataStoreSettingsRepository(store)
            assertTrue(repo.setThemeMode(AppThemeMode.DARK) is DomainResult.Success)
            assertTrue(repo.setExpiryNotificationsEnabled(false) is DomainResult.Success)
            assertEquals(AppThemeMode.DARK, repo.observeSettings().first().themeMode)
            assertFalse(repo.observeSettings().first().expiryNotificationsEnabled)
        }
}
