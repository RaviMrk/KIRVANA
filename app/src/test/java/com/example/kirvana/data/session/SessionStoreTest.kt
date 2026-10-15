package com.example.kirvana.data.session

import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.Countries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStoreTest {

    @Test
    fun updatesProfile() {
        val store = SessionStore()
        store.updateProfile { it.copy(firstName = "Margaret", ageRange = AgeRange.AGE_60_69) }
        store.updateProfile { it.copy(nickname = "Maggie") }
        assertEquals("Maggie", store.profile.value.displayName)
        assertEquals(AgeRange.AGE_60_69, store.profile.value.ageRange)
    }

    @Test
    fun updatesConsents() {
        val store = SessionStore()
        store.updateConsents { it.copy(hipaaAgreed = true) }
        assertTrue(store.consents.value.hipaaAgreed)
    }

    @Test
    fun authFieldsDefault() {
        val store = SessionStore()
        assertEquals("", store.email)
        assertEquals("", store.phoneDigits)
        assertEquals(Countries.all.first(), store.country)
    }
}
