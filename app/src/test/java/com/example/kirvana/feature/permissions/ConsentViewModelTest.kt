package com.example.kirvana.feature.permissions

import com.example.kirvana.data.model.Consents
import com.example.kirvana.data.session.SessionStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsentViewModelTest {

    @Test
    fun defaultsAreAllOffAndContinueDisabled() {
        val s = ConsentViewModel(SessionStore()).state.value
        assertFalse(s.hipaaAgreed)
        assertFalse(s.personalisedTips)
        assertFalse(s.research)
        assertFalse(s.canContinue)
        assertEquals("Agree to the HIPAA Authorization to continue.", s.disabledReason)
    }

    @Test
    fun agreeingToHipaaEnablesContinue() {
        val vm = ConsentViewModel(SessionStore())
        vm.setHipaaAgreed(true)
        assertTrue(vm.state.value.canContinue)
        assertNull(vm.state.value.disabledReason)
    }

    @Test
    fun optionalTogglesDoNotEnableContinue() {
        val vm = ConsentViewModel(SessionStore())
        vm.setPersonalisedTips(true)
        vm.setResearch(true)
        assertFalse(vm.state.value.canContinue)
    }

    @Test
    fun submitWithoutHipaaIsRejectedAndNothingPersisted() {
        val session = SessionStore()
        val vm = ConsentViewModel(session)
        vm.setPersonalisedTips(true)
        assertFalse(vm.submit())
        assertEquals(Consents(), session.consents.value)
    }

    @Test
    fun togglesAreNotPersistedUntilSubmit() {
        val session = SessionStore()
        val vm = ConsentViewModel(session)
        vm.setHipaaAgreed(true)
        assertEquals(Consents(), session.consents.value)
        assertTrue(vm.submit())
        assertEquals(Consents(hipaaAgreed = true), session.consents.value)
    }

    @Test
    fun submitPersistsAllChoices() {
        val session = SessionStore()
        val vm = ConsentViewModel(session)
        vm.setHipaaAgreed(true)
        vm.setPersonalisedTips(true)
        vm.setResearch(false)
        assertTrue(vm.submit())
        assertEquals(Consents(hipaaAgreed = true, personalisedTips = true, research = false), session.consents.value)
    }

    @Test
    fun startsFromStoredConsents() {
        val session = SessionStore()
        session.updateConsents { Consents(hipaaAgreed = true, personalisedTips = false, research = true) }
        val s = ConsentViewModel(session).state.value
        assertTrue(s.hipaaAgreed)
        assertTrue(s.research)
    }

    @Test
    fun consentItemRouteArgs() {
        assertEquals("hipaa", ConsentItem.HIPAA.routeArg)
        assertEquals("tips", ConsentItem.TIPS.routeArg)
        assertEquals("research", ConsentItem.RESEARCH.routeArg)
        assertEquals(ConsentItem.TIPS, ConsentItem.fromRouteArg("tips"))
        assertEquals(ConsentItem.HIPAA, ConsentItem.fromRouteArg("unknown"))
        assertEquals(ConsentItem.HIPAA, ConsentItem.fromRouteArg(null))
    }
}
