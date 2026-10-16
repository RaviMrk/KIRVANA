package com.example.kirvana.feature.auth

import androidx.compose.ui.text.AnnotatedString
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PhoneFormattingTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun transform(digits: String) = UsPhoneVisualTransformation.filter(AnnotatedString(digits))

    // ---- VisualTransformation -------------------------------------------

    @Test fun `full number is formatted`() =
        assertEquals("(555) 012-3456", transform("5550123456").text.text)

    @Test fun `partial numbers format progressively`() {
        assertEquals("(5", transform("5").text.text)
        assertEquals("(555", transform("555").text.text)
        assertEquals("(555) 0", transform("5550").text.text)
        assertEquals("", transform("").text.text)
    }

    @Test fun `original to transformed puts the cursor after the right digit`() {
        val map = transform("5550123456").offsetMapping
        assertEquals(1, map.originalToTransformed(0))    // after "("
        assertEquals(6, map.originalToTransformed(3))    // after "(555) "
        assertEquals(10, map.originalToTransformed(6))   // after "(555) 012-"
        assertEquals(14, map.originalToTransformed(10))  // end
    }

    @Test fun `transformed to original counts digits before the cursor`() {
        val map = transform("5550123456").offsetMapping
        assertEquals(0, map.transformedToOriginal(0))
        assertEquals(3, map.transformedToOriginal(5))    // inside ") "
        assertEquals(3, map.transformedToOriginal(6))
        assertEquals(6, map.transformedToOriginal(10))
        assertEquals(10, map.transformedToOriginal(14))
    }

    @Test fun `partial number cursor at end maps to end`() {
        val t = transform("555")
        assertEquals(4, t.offsetMapping.originalToTransformed(3))
        assertEquals(3, t.offsetMapping.transformedToOriginal(4))
    }

    @Test fun `offset mapping stays in bounds for every prefix`() {
        val full = "5550123456"
        for (n in 0..full.length) {
            val digits = full.take(n)
            val t = transform(digits)
            val out = t.text.length
            for (o in 0..n) {
                val tr = t.offsetMapping.originalToTransformed(o)
                assertTrue("o=$o n=$n tr=$tr", tr in 0..out)
            }
            for (tr in 0..out) {
                val o = t.offsetMapping.transformedToOriginal(tr)
                assertTrue("tr=$tr n=$n o=$o", o in 0..n)
            }
        }
    }

    // ---- copy + destination ----------------------------------------------

    @Test fun `send code disabled reasons`() {
        assertEquals("Enter your 10-digit mobile number.", phoneDisabledReason(""))
        assertEquals("4 more numbers to go.", phoneDisabledReason("555012"))
        assertEquals("1 more number to go.", phoneDisabledReason("555012345"))
        assertNull(phoneDisabledReason("5550123456"))
    }

    @Test fun `sms destination`() {
        val us = Countries.all.first { it.iso == "US" }
        val mx = Countries.all.first { it.iso == "MX" }
        assertEquals("(555) 012-3456", smsDestination(us, "5550123456"))
        assertEquals("+52 (555) 012-3456", smsDestination(mx, "5550123456"))
    }

    // ---- country filter ---------------------------------------------------

    @Test fun `blank query returns all countries with US first`() {
        assertEquals(Countries.all, filterCountries("  "))
        assertEquals("US", filterCountries("").first().iso)
    }

    @Test fun `search by name is case-insensitive`() {
        assertEquals(listOf("CA"), filterCountries("canad").map { it.iso })
        val united = filterCountries("united").map { it.iso }
        assertEquals("US", united.first())
        assertTrue("GB" in united)
    }

    @Test fun `search by dial code with or without plus`() {
        val plusOne = filterCountries("+1")
        assertEquals("US", plusOne.first().iso)
        assertTrue(plusOne.all { it.dialCode.startsWith("+1") })
        assertTrue(plusOne.any { it.iso == "PR" } && plusOne.any { it.iso == "CA" })
        assertTrue(filterCountries("52").all { it.dialCode.startsWith("+52") })
        assertTrue(filterCountries("52").any { it.iso == "MX" })
    }

    @Test fun `no match returns empty`() = assertTrue(filterCountries("zzzz").isEmpty())

    // ---- sendSmsCode ------------------------------------------------------

    @Test fun `sendSmsCode emits SmsCodeSent only with 10 digits`() = runTest {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onPhoneChange("555012345")
        vm.sendSmsCode()
        advanceUntilIdle()
        assertTrue(events.isEmpty())
        vm.onPhoneChange("5550123456")
        vm.sendSmsCode()
        assertTrue(vm.state.value.smsLoading)
        advanceUntilIdle()
        assertEquals(listOf<AuthEvent>(AuthEvent.SmsCodeSent), events)
    }

    // ---- phone field cap (controller ruling) ------------------------------

    @Test fun `typing an 11th digit never shifts the existing digits`() {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        vm.onPhoneChange("1555012345")           // 10 digits starting with 1
        vm.onPhoneChange("15550123456")          // user types an 11th digit
        assertEquals("1555012345", vm.state.value.phoneDigits)
        vm.onPhoneChange("5550123456")
        vm.onPhoneChange("55501234567")          // 11th digit, not a leading 1
        assertEquals("5550123456", vm.state.value.phoneDigits)
    }

    @Test fun `a pasted number with country code is normalised`() {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        vm.onPhoneChange("+1 (555) 012-3456")
        assertEquals("5550123456", vm.state.value.phoneDigits)
    }
}
