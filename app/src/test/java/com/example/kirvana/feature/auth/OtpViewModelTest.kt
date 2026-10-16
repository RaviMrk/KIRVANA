package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * NOTE: the ViewModel has an endless 1s ticker. Never call advanceUntilIdle() here, because it would never return.
 * Time moves with [elapse]: move the FakeClock, then let exactly one ticker tick run.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OtpViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val clock = FakeClock(nowMs = 1_000_000L)
    private val auth = MockAuthRepository(clock, latencyMs = 0)
    private val handle = SavedStateHandle()
    private val phone = "(555) 012-3456"

    private suspend fun TestScope.newVm(
        channel: OtpChannel = OtpChannel.SMS,
        h: SavedStateHandle = handle,
        issueCode: Boolean = true,
    ): OtpViewModel {
        if (issueCode) auth.sendCode(channel, phone)          // the previous screen sent it
        val vm = OtpViewModel(channel, phone, auth, clock, h)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        runCurrent()
        return vm
    }

    private fun TestScope.elapse(ms: Long) {
        clock.advance(ms)
        advanceTimeBy(1_000)
        runCurrent()
    }

    private fun TestScope.type(vm: OtpViewModel, code: String) {
        vm.onCodeChange(code); runCurrent()
    }

    private fun TestScope.submit(vm: OtpViewModel, code: String) {
        type(vm, code); vm.verify(); runCurrent()
    }

    private val OtpViewModel.ui get() = state.value

    @Test fun `initial state is Default with full timers`() = runTest {
        val vm = newVm()
        assertEquals(OtpStatus.Default, vm.ui.status)
        assertEquals(600, vm.ui.expiresInSec)
        assertEquals(60, vm.ui.resendInSec)
        assertFalse(vm.ui.canResend)
        assertFalse(vm.ui.canVerify)
        assertEquals("Code expires in 10 minutes.", vm.ui.announcement)
    }

    @Test fun `partial code is Entering and cannot verify`() = runTest {
        val vm = newVm()
        type(vm, "482")
        assertEquals(OtpStatus.Entering, vm.ui.status)
        assertFalse(vm.ui.canVerify)
        assertEquals("3 more numbers to go.", OtpCopy.verifyHint(vm.ui.code.length))
    }

    @Test fun `six digits enable verify but do not auto-verify`() = runTest {
        val vm = newVm()
        type(vm, "482735")
        assertTrue(vm.ui.canVerify)
        assertEquals(OtpStatus.Entering, vm.ui.status)
    }

    @Test fun `pasted or autofilled input keeps the first 6 digits`() = runTest {
        val vm = newVm()
        type(vm, "482 735"); assertEquals("482735", vm.ui.code)
        type(vm, "Your code is 482735"); assertEquals("482735", vm.ui.code)
        type(vm, "482735999"); assertEquals("482735", vm.ui.code)
    }

    @Test fun `correct code succeeds`() = runTest {
        val vm = newVm()
        submit(vm, MockAuthRepository.MOCK_CODE)
        assertEquals(OtpStatus.Success, vm.ui.status)
        assertFalse(vm.ui.timersVisible)
        assertEquals("", vm.ui.announcement)
    }

    @Test fun `wrong code gives Error with 2 tries left`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        assertEquals(OtpStatus.Error(2), vm.ui.status)
        assertFalse(vm.ui.canVerify)
    }

    @Test fun `typing after an error leaves the error state`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        type(vm, "11111")
        assertEquals(OtpStatus.Entering, vm.ui.status)
    }

    @Test fun `three wrong codes lock the code`() = runTest {
        val vm = newVm()
        submit(vm, "111111"); assertEquals(OtpStatus.Error(2), vm.ui.status)
        vm.tryAgain(); runCurrent()
        submit(vm, "222222"); assertEquals(OtpStatus.Error(1), vm.ui.status)
        vm.tryAgain(); runCurrent()
        submit(vm, "333333")
        assertEquals(OtpStatus.Locked, vm.ui.status)
        type(vm, "4")                                           // locked boxes ignore input
        assertEquals("333333", vm.ui.code)
        vm.verify(); runCurrent()
        assertEquals(OtpStatus.Locked, vm.ui.status)
    }

    @Test fun `tryAgain clears the code and requests focus`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        val before = vm.ui.focusRequests
        vm.tryAgain(); runCurrent()
        assertEquals("", vm.ui.code)
        assertEquals(OtpStatus.Default, vm.ui.status)
        assertEquals(before + 1, vm.ui.focusRequests)
    }

    @Test fun `resend unlocks at 60 seconds`() = runTest {
        val vm = newVm()
        elapse(59_000)
        assertEquals(1, vm.ui.resendInSec)
        assertFalse(vm.ui.canResend)
        vm.resend(); runCurrent()                               // ignored while locked
        assertEquals(1, vm.ui.resendInSec)
        elapse(1_000)
        assertEquals(0, vm.ui.resendInSec)
        assertTrue(vm.ui.canResend)
    }

    @Test fun `resend resets both timers, the code and the tries`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        elapse(61_000)
        vm.resend(); runCurrent()
        assertEquals(600, vm.ui.expiresInSec)
        assertEquals(60, vm.ui.resendInSec)
        assertEquals("", vm.ui.code)
        assertEquals(OtpStatus.Default, vm.ui.status)
        submit(vm, "111111")
        assertEquals(OtpStatus.Error(2), vm.ui.status)          // tries back to 3
    }

    @Test fun `code expires at exactly 10 minutes`() = runTest {
        val vm = newVm()
        elapse(599_000)
        assertEquals(1, vm.ui.expiresInSec)
        assertEquals(OtpStatus.Default, vm.ui.status)
        elapse(1_000)
        assertEquals(0, vm.ui.expiresInSec)
        assertEquals(OtpStatus.Expired, vm.ui.status)
        type(vm, "1")
        assertEquals("", vm.ui.code)                            // boxes locked
    }

    @Test fun `sendNewCode after expiry restarts the code`() = runTest {
        val vm = newVm()
        elapse(600_000)
        assertEquals(OtpStatus.Expired, vm.ui.status)
        vm.sendNewCode(); runCurrent()
        assertEquals(OtpStatus.Default, vm.ui.status)
        assertEquals(600, vm.ui.expiresInSec)
        submit(vm, MockAuthRepository.MOCK_CODE)
        assertEquals(OtpStatus.Success, vm.ui.status)
    }

    @Test fun `sendNewCode after lock resets tries`() = runTest {
        val vm = newVm()
        repeat(3) { i -> submit(vm, "11111$i"); if (i < 2) { vm.tryAgain(); runCurrent() } }
        assertEquals(OtpStatus.Locked, vm.ui.status)
        vm.sendNewCode(); runCurrent()
        submit(vm, "999999")
        assertEquals(OtpStatus.Error(2), vm.ui.status)
    }

    @Test fun `announcement only changes at 30 second boundaries`() = runTest {
        val vm = newVm()
        val first = vm.ui.announcement
        assertEquals("Code expires in 10 minutes.", first)
        elapse(1_000);  assertEquals(first, vm.ui.announcement)          // 599 s
        elapse(28_000); assertEquals(first, vm.ui.announcement)          // 571 s
        elapse(1_000)                                                     // 570 s
        val second = vm.ui.announcement
        assertEquals("Code expires in 9 minutes 30 seconds.", second)
        elapse(1_000);  assertEquals(second, vm.ui.announcement)         // 569 s
        assertEquals("Code expires in 9:29", OtpCopy.expiresIn(vm.ui.expiresInSec)) // visible text still ticks
    }

    @Test fun `timers survive recreation via SavedStateHandle`() = runTest {
        val first = newVm()
        type(first, "48")
        elapse(30_000)
        val recreated = newVm(h = handle, issueCode = false)
        assertEquals(570, recreated.ui.expiresInSec)
        assertEquals(30, recreated.ui.resendInSec)
        assertEquals("48", recreated.ui.code)
    }

    @Test fun `email channel copy`() = runTest {
        val vm = newVm(channel = OtpChannel.EMAIL)
        assertEquals(OtpChannel.EMAIL, vm.ui.channel)
        submit(vm, MockAuthRepository.MOCK_CODE)
        assertEquals("Email confirmed", OtpCopy.success(vm.ui.channel))
    }

    @Test fun `only ASCII digits are accepted`() = runTest {
        val vm = newVm()
        type(vm, "\u0664\u0668\u0662 12")                        // Arabic-Indic digits are not ASCII 0-9
        assertEquals("12", vm.ui.code)
    }

    @Test fun `resend is refused before the cooldown even with timers visible`() = runTest {
        val vm = newVm()
        submit(vm, "111111")
        elapse(30_000)
        val expiresBefore = vm.ui.expiresInSec
        vm.resend(); runCurrent()
        assertEquals(OtpStatus.Error(2), vm.ui.status)           // nothing was reissued
        assertEquals(expiresBefore, vm.ui.expiresInSec)
        assertEquals(30, vm.ui.resendInSec)
    }

    // ---- latency > 0 interleavings ---------------------------------------

    private val slowAuth = MockAuthRepository(clock, latencyMs = 600)

    private suspend fun TestScope.slowVm(): OtpViewModel {
        slowAuth.sendCode(OtpChannel.SMS, phone)
        val vm = OtpViewModel(OtpChannel.SMS, phone, slowAuth, clock, SavedStateHandle())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        runCurrent()
        return vm
    }

    @Test fun `resend during Verifying is refused and Success survives`() = runTest {
        val vm = slowVm()
        elapse(61_000)                                   // cooldown over
        type(vm, MockAuthRepository.MOCK_CODE)
        vm.verify(); runCurrent()
        assertEquals(OtpStatus.Verifying, vm.ui.status)
        assertFalse(vm.ui.canResend)
        advanceTimeBy(100); runCurrent()
        vm.resend(); runCurrent()
        advanceTimeBy(1_000); runCurrent()
        assertEquals(OtpStatus.Success, vm.ui.status)
        advanceTimeBy(1_000); runCurrent()
        assertEquals(OtpStatus.Success, vm.ui.status)
    }

    @Test fun `verify while a resend is in flight is refused`() = runTest {
        val vm = slowVm()
        elapse(61_000)
        type(vm, MockAuthRepository.MOCK_CODE)
        vm.resend(); runCurrent()
        assertTrue(vm.ui.sending)
        assertFalse(vm.ui.canVerify)
        vm.verify(); runCurrent()
        assertTrue(vm.ui.status != OtpStatus.Verifying)
        advanceTimeBy(1_000); runCurrent()
        assertEquals(OtpStatus.Default, vm.ui.status)    // reissue completed cleanly
        assertEquals("", vm.ui.code)
    }

    @Test fun `a failing sendCode resets sending and keeps the timers`() = runTest {
        val failing = object : com.example.kirvana.data.auth.AuthRepository by auth {
            override suspend fun sendCode(channel: OtpChannel, destination: String): Result<Unit> =
                throw IllegalStateException("boom")
        }
        auth.sendCode(OtpChannel.SMS, phone)
        val vm = OtpViewModel(OtpChannel.SMS, phone, failing, clock, SavedStateHandle())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.state.collect {} }
        runCurrent()
        elapse(61_000)
        val expires = vm.ui.expiresInSec
        vm.resend(); runCurrent()
        assertFalse(vm.ui.sending)
        assertEquals(expires, vm.ui.expiresInSec)
        assertEquals(0, vm.ui.resendInSec)
    }
}
