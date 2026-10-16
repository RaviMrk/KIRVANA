package com.example.kirvana.feature.profile

import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Sex
import com.example.kirvana.data.model.UserProfile
import com.example.kirvana.data.session.SessionStore
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileViewModelTest {

    private val originalLocale: Locale = Locale.getDefault()

    @After
    fun restoreLocale() {
        Locale.setDefault(originalLocale)
    }

    private fun vm(session: SessionStore = SessionStore(), language: AppLanguage = AppLanguage.EN) =
        ProfileViewModel(session, language)

    private fun ProfileViewModel.fillName(first: String = "Margaret", last: String = "Ellis", nick: String = "") {
        onFirstNameChange(first)
        onLastNameChange(last)
        onNicknameChange(nick)
    }

    /** Moves a fresh VM to [step] with valid answers on every earlier step. */
    private fun ProfileViewModel.advanceTo(step: Int, nick: String = "Maggie") {
        fillName(nick = nick)
        if (step >= 2) assertTrue(next())
        if (step >= 3) { onAgeSelect(AgeRange.AGE_60_69); assertTrue(next()) }
        if (step >= 4) { onSexSelect(Sex.FEMALE); assertTrue(next()) }
    }

    @Test
    fun startsOnStepOneWithContinueDisabledAndReason() {
        val s = vm().state.value
        assertEquals(1, s.step)
        assertFalse(s.canContinue)
        assertEquals("Enter your first and last name to continue.", s.disabledReason)
        assertEquals("Continue", s.ctaLabel)
    }

    @Test
    fun nameStepNeedsBothFirstAndLastName() {
        val vm = vm()
        vm.onFirstNameChange("Margaret")
        assertFalse(vm.state.value.canContinue)
        vm.onLastNameChange("   ")
        assertFalse(vm.state.value.canContinue)
        vm.onLastNameChange("Ellis")
        assertTrue(vm.state.value.canContinue)
        assertNull(vm.state.value.disabledReason)
    }

    @Test
    fun nicknameIsOptional() {
        val vm = vm()
        vm.fillName(nick = "")
        assertTrue(vm.state.value.canContinue)
    }

    @Test
    fun nextIsBlockedWhileStepIsInvalid() {
        val vm = vm()
        assertFalse(vm.next())
        assertEquals(1, vm.state.value.step)
        vm.fillName()
        assertTrue(vm.next())
        assertEquals(2, vm.state.value.step)
    }

    @Test
    fun ageStepNeedsSelection() {
        val vm = vm()
        vm.advanceTo(2)
        assertFalse(vm.state.value.canContinue)
        assertEquals("Choose your age range to continue.", vm.state.value.disabledReason)
        assertFalse(vm.next())
        vm.onAgeSelect(AgeRange.AGE_60_69)
        assertTrue(vm.state.value.canContinue)
        assertTrue(vm.next())
        assertEquals(3, vm.state.value.step)
    }

    @Test
    fun sexStepNeedsSelection() {
        val vm = vm()
        vm.advanceTo(3)
        assertFalse(vm.state.value.canContinue)
        assertEquals("Choose an option to continue.", vm.state.value.disabledReason)
        vm.onSexSelect(Sex.NOT_SAID)
        assertTrue(vm.state.value.canContinue)
    }

    @Test
    fun languageStepAlwaysContinuesAndShowsFinishLabel() {
        val vm = vm()
        vm.advanceTo(4)
        val s = vm.state.value
        assertEquals(4, s.step)
        assertTrue(s.canContinue)
        assertTrue(s.isLastStep)
        assertEquals("Finish profile", s.ctaLabel)
        assertFalse("next() never moves past step 4", vm.next())
        assertEquals(4, vm.state.value.step)
    }

    @Test
    fun backOnFirstStepReturnsFalse() {
        val vm = vm()
        assertFalse(vm.back())
        assertEquals(1, vm.state.value.step)
    }

    @Test
    fun backGoesToPreviousStepAndKeepsAnswers() {
        val vm = vm()
        vm.advanceTo(3)
        assertTrue(vm.back())
        val s = vm.state.value
        assertEquals(2, s.step)
        assertEquals(AgeRange.AGE_60_69, s.ageRange)
        assertEquals("Margaret", s.firstName)
    }

    @Test
    fun finishWritesTrimmedProfileToSession() {
        val session = SessionStore()
        val vm = vm(session, AppLanguage.ES)
        vm.onFirstNameChange("  Margaret ")
        vm.onLastNameChange(" Ellis")
        vm.onNicknameChange(" Maggie ")
        vm.next(); vm.onAgeSelect(AgeRange.AGE_60_69)
        vm.next(); vm.onSexSelect(Sex.FEMALE)
        vm.next()
        assertTrue(vm.finish())
        assertEquals(
            UserProfile(
                firstName = "Margaret",
                lastName = "Ellis",
                nickname = "Maggie",
                ageRange = AgeRange.AGE_60_69,
                sex = Sex.FEMALE,
                language = AppLanguage.ES,
            ),
            session.profile.value,
        )
        assertEquals("Maggie", session.profile.value.displayName)
    }

    @Test
    fun blankNicknameIsStoredAsNullAndDisplayNameFallsBackToFirstName() {
        val session = SessionStore()
        val vm = vm(session)
        vm.advanceTo(4, nick = "   ")
        assertTrue(vm.finish())
        assertNull(session.profile.value.nickname)
        assertEquals("Margaret", session.profile.value.displayName)
    }

    @Test
    fun finishBeforeLastStepDoesNothing() {
        val session = SessionStore()
        val vm = vm(session)
        vm.advanceTo(2)
        assertFalse(vm.finish())
        assertEquals(UserProfile(), session.profile.value)
    }

    @Test
    fun languageDefaultsFromLocale() {
        fun langFor(tag: String) =
            ProfileViewModel(SessionStore(), AppLanguage.fromLocale(Locale.forLanguageTag(tag))).state.value.language
        assertEquals(AppLanguage.ES, langFor("es-US"))
        assertEquals(AppLanguage.TL, langFor("fil"))
        assertEquals(AppLanguage.EN, langFor("de"))
    }

    @Test
    fun defaultParameterUsesDeviceLocale() {
        Locale.setDefault(Locale.forLanguageTag("es-US"))
        assertEquals(AppLanguage.ES, ProfileViewModel(SessionStore()).state.value.language)
        Locale.setDefault(Locale.forLanguageTag("fil-PH"))
        assertEquals(AppLanguage.TL, ProfileViewModel(SessionStore()).state.value.language)
        Locale.setDefault(Locale.GERMANY)
        assertEquals(AppLanguage.EN, ProfileViewModel(SessionStore()).state.value.language)
    }

    @Test
    fun prefillsFromExistingSessionProfile() {
        val session = SessionStore()
        session.updateProfile {
            it.copy(firstName = "Margaret", lastName = "Ellis", nickname = "Maggie",
                ageRange = AgeRange.AGE_70_79, sex = Sex.FEMALE, language = AppLanguage.KO)
        }
        val s = ProfileViewModel(session, AppLanguage.EN).state.value
        assertEquals("Maggie", s.nickname)
        assertEquals(AgeRange.AGE_70_79, s.ageRange)
        assertEquals("A finished profile keeps its language", AppLanguage.KO, s.language)
    }
}
