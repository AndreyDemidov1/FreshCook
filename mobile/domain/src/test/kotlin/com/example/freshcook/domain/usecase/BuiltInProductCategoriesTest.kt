package com.example.freshcook.domain.usecase

import com.example.freshcook.domain.model.BuiltInProductCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BuiltInProductCategoriesTest {
    @Test
    fun builtInCategoriesUseStableLocalIdsAndDisplayNames() {
        val ids = BuiltInProductCategories.entries.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertTrue(ids.all { it.startsWith("local:") })
        assertEquals("Молочные продукты", BuiltInProductCategories.nameOf("local:dairy"))
        assertEquals("Без категории", BuiltInProductCategories.nameOf(null))
    }
}
