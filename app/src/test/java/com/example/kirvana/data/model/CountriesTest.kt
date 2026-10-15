package com.example.kirvana.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CountriesTest {

    @Test
    fun designedOrderComesFirst() {
        assertEquals(
            listOf(
                "United States +1", "Puerto Rico +1", "Canada +1", "Mexico +52",
                "Philippines +63", "India +91", "United Kingdom +44", "Vietnam +84",
            ),
            Countries.all.take(8).map { "${it.name} ${it.dialCode}" },
        )
    }

    @Test
    fun shortLabelIsIsoAndCode() {
        assertEquals("US +1", Countries.all.first().short)
    }

    @Test
    fun restIsAlphabeticalAndIsoCodesAreUnique() {
        val rest = Countries.all.drop(8).map { it.name }
        assertTrue(rest.size >= 10)
        assertEquals(rest.sorted(), rest)
        assertEquals(Countries.all.size, Countries.all.map { it.iso }.toSet().size)
    }
}
