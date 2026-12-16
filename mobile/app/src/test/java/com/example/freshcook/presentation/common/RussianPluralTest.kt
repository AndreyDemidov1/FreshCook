package com.example.freshcook.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Test

/** Regression tests for russian plural. */
class RussianPluralTest {
    /** Test case: singular and plural forms. */
    @Test
    fun singularAndPluralForms() {
        val expected =
            mapOf(
                0 to "ингредиентов",
                1 to "ингредиент",
                2 to "ингредиента",
                5 to "ингредиентов",
                11 to "ингредиентов",
                14 to "ингредиентов",
                21 to "ингредиент",
                22 to "ингредиента",
            )
        expected.forEach { (count, form) ->
            assertEquals(form, russianPlural(count, "ингредиент", "ингредиента", "ингредиентов"))
        }
    }
}
