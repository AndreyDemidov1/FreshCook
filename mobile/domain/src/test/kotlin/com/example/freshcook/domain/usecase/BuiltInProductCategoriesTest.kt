package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.model.BuiltInProductCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Regression tests for built in product categories. */
class BuiltInProductCategoriesTest {
    /** Test case: built in categories use stable local ids and display names. */
    @Test
    fun builtInCategoriesUseStableLocalIdsAndDisplayNames() {
        val ids = BuiltInProductCategories.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.startsWith("local:") })
        assertEquals("Молочные продукты", BuiltInProductCategories.nameOf("local:dairy"))
        assertEquals("Без категории", BuiltInProductCategories.nameOf(null))
    }
}
