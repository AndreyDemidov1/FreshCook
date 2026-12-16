package com.example.freshcook.presentation.media

import androidx.lifecycle.SavedStateHandle
import com.example.freshcook.domain.repository.PhotoStore
import com.example.freshcook.domain.usecase.ImportPhotoUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for photo editor view model. */
@OptIn(ExperimentalCoroutinesApi::class)
class PhotoEditorViewModelTest {
    /** Test case: import completes without screen collector. */
    @Test
    fun importCompletesWithoutScreenCollector() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val result = CompletableDeferred<String>()
                val useCase = ImportPhotoUseCase(PhotoStore { result.await() })
                val savedState = SavedStateHandle()
                val vm = PhotoEditorViewModel(savedState, useCase)
                var cleaned = false
                vm.initialize("old.jpg")
                vm.selectPhoto("content://photo") { cleaned = true }
                runCurrent()
                assertTrue(vm.state.value.busy)
                vm.initialize("old.jpg")
                result.complete("new.jpg")
                runCurrent()
                assertFalse(vm.state.value.busy)
                assertTrue(cleaned)
                assertEquals("new.jpg", vm.state.value.imageUri)
                val restored = PhotoEditorViewModel(savedState, useCase)
                restored.initialize("old.jpg")
                assertEquals("new.jpg", restored.state.value.imageUri)
            } finally {
                Dispatchers.resetMain()
            }
        }

    /** Test case: failed import keeps existing image. */
    @Test
    fun failedImportKeepsExistingImage() =
        runTest {
            Dispatchers.setMain(StandardTestDispatcher(testScheduler))
            try {
                val vm = PhotoEditorViewModel(SavedStateHandle(), ImportPhotoUseCase(PhotoStore { error("unreadable") }))
                vm.initialize("old.jpg")
                vm.selectPhoto("content://photo")
                runCurrent()
                assertEquals("old.jpg", vm.state.value.imageUri)
                assertFalse(vm.state.value.busy)
                assertNotNull(vm.state.value.error)
            } finally {
                Dispatchers.resetMain()
            }
        }

    /** Test case: removed image is not restored from initial value. */
    @Test
    fun removedImageIsNotRestoredFromInitialValue() {
        val savedState = SavedStateHandle()
        val useCase = ImportPhotoUseCase(PhotoStore { it })
        val vm = PhotoEditorViewModel(savedState, useCase)
        vm.initialize("old.jpg")
        vm.remove()
        val restored = PhotoEditorViewModel(savedState, useCase)
        restored.initialize("old.jpg")
        assertTrue(restored.state.value.initialized)
        assertNull(restored.state.value.imageUri)
    }
}
