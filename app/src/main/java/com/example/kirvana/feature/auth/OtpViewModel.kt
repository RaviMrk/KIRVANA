package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.core.Clock
import com.example.kirvana.data.auth.AuthRepository
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.data.auth.VerifyResult
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface OtpStatus {
    data object Default : OtpStatus
    data object Entering : OtpStatus
    data object Verifying : OtpStatus
    data class Error(val triesLeft: Int) : OtpStatus
    data object Locked : OtpStatus
    data object Expired : OtpStatus
    data object Success : OtpStatus
}

data class OtpUiState(
    val channel: OtpChannel,
    val destination: String,
    val code: String = "",
    val status: OtpStatus = OtpStatus.Default,
    val expiresInSec: Int = 0,
    val resendInSec: Int = 0,
    /** Live-region text. It only changes at 30s boundaries. */
    val announcement: String = "",
    /** Incremented when the field should take focus again (Try again, new code). */
    val focusRequests: Int = 0,
    val sending: Boolean = false,
) {
    val canVerify: Boolean get() = status == OtpStatus.Entering && code.length == OtpViewModel.OTP_LENGTH && !sending
    val canResend: Boolean get() = resendInSec == 0 && !sending && status != OtpStatus.Verifying
    val timersVisible: Boolean
        get() = status == OtpStatus.Default || status == OtpStatus.Entering ||
            status == OtpStatus.Verifying || status is OtpStatus.Error
}

class OtpViewModel(
    val channel: OtpChannel,
    val destination: String,
    private val auth: AuthRepository,
    private val clock: Clock,
    private val handle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {

    private sealed interface Phase {
        data object Input : Phase
        data object Verifying : Phase
        data class Wrong(val triesLeft: Int) : Phase
        data object Locked : Phase
        data object ServerExpired : Phase
        data object Success : Phase
    }

    private data class Core(
        val code: String,
        val phase: Phase,
        val expiresAtMs: Long,
        val resendAtMs: Long,
        val focusRequests: Int = 0,
        val sending: Boolean = false,
    )

    private val core = MutableStateFlow(restoreCore())
    private var generation = 0

    /** Ticks once a second while someone collects [state]. It stops 5s after the UI goes away. */
    private val ticker = flow {
        while (true) {
            emit(Unit)
            delay(TICK_MS)
        }
    }

    val state: StateFlow<OtpUiState> = combine(core, ticker) { c, _ -> c.toUi(clock.now()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), core.value.toUi(clock.now()))

    fun onCodeChange(raw: String) {
        val status = current().status
        val editable = status == OtpStatus.Default || status == OtpStatus.Entering || status is OtpStatus.Error
        if (!editable) return
        val digits = raw.filter { it in '0'..'9' }.take(OTP_LENGTH)   // ASCII only: Char.isDigit also accepts other scripts
        handle[KEY_CODE] = digits
        core.update { it.copy(code = digits, phase = Phase.Input) }
    }

    /** Only the user's tap calls this. There is no auto-verify on the 6th digit. */
    fun verify() {
        val snapshot = core.value
        if (!snapshot.toUi(clock.now()).canVerify) return
        val startGen = ++generation
        core.update { it.copy(phase = Phase.Verifying) }
        viewModelScope.launch {
            val next = when (val result = auth.verifyCode(snapshot.code)) {
                VerifyResult.Success -> Phase.Success
                is VerifyResult.Wrong -> Phase.Wrong(result.triesLeft)
                VerifyResult.Expired -> Phase.ServerExpired
                VerifyResult.Locked -> Phase.Locked
            }
            // Drop the result if a newer verify/reissue started meanwhile.
            if (generation == startGen) core.update { it.copy(phase = next) }
        }
    }

    fun tryAgain() {
        if (current().status !is OtpStatus.Error) return
        handle[KEY_CODE] = ""
        core.update { it.copy(code = "", phase = Phase.Input, focusRequests = it.focusRequests + 1) }
    }

    /** "Resend code" link. Only works once the 60s cooldown has passed. */
    fun resend() {
        val ui = current()
        if (!ui.canResend || !ui.timersVisible) return
        reissue()
    }

    /** "Send a new code" CTA for Expired / Locked. */
    fun sendNewCode() {
        val status = current().status
        if (status != OtpStatus.Expired && status != OtpStatus.Locked) return
        reissue()
    }

    private fun reissue() {
        if (core.value.sending || current().status == OtpStatus.Verifying) return
        val startGen = ++generation
        core.update { it.copy(sending = true) }
        viewModelScope.launch {
            val sent = try {
                auth.sendCode(channel, destination).isSuccess   // resets tries to 3 in the repository
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            if (!sent || generation != startGen) {
                // Failure or stale: keep the old timers and code, only clear the busy flag.
                core.update { it.copy(sending = false) }
                return@launch
            }
            val now = clock.now()
            val expiresAt = now + CODE_TTL_MS
            val resendAt = now + RESEND_COOLDOWN_MS
            handle[KEY_EXPIRES_AT] = expiresAt
            handle[KEY_RESEND_AT] = resendAt
            handle[KEY_CODE] = ""
            core.update {
                it.copy(
                    code = "",
                    phase = Phase.Input,
                    expiresAtMs = expiresAt,
                    resendAtMs = resendAt,
                    focusRequests = it.focusRequests + 1,
                    sending = false,
                )
            }
        }
    }

    private fun current(): OtpUiState = core.value.toUi(clock.now())

    private fun restoreCore(): Core {
        val now = clock.now()
        // The code was sent by the previous screen just before navigating here.
        // On recreation, the stored timestamps win, so the countdown doesn't restart.
        val expiresAt = handle.get<Long>(KEY_EXPIRES_AT) ?: (now + CODE_TTL_MS)
        val resendAt = handle.get<Long>(KEY_RESEND_AT) ?: (now + RESEND_COOLDOWN_MS)
        handle[KEY_EXPIRES_AT] = expiresAt
        handle[KEY_RESEND_AT] = resendAt
        return Core(
            code = handle.get<String>(KEY_CODE).orEmpty(),
            phase = Phase.Input,
            expiresAtMs = expiresAt,
            resendAtMs = resendAt,
        )
    }

    private fun Core.toUi(now: Long): OtpUiState {
        val expiresIn = secondsUntil(expiresAtMs, now)
        val resendIn = secondsUntil(resendAtMs, now)
        val phase = phase
        val status = when {
            phase == Phase.Success -> OtpStatus.Success
            phase == Phase.Locked -> OtpStatus.Locked
            phase == Phase.ServerExpired || expiresIn == 0 -> OtpStatus.Expired
            phase == Phase.Verifying -> OtpStatus.Verifying
            phase is Phase.Wrong -> OtpStatus.Error(phase.triesLeft)
            code.isEmpty() -> OtpStatus.Default
            else -> OtpStatus.Entering
        }
        val ui = OtpUiState(
            channel = channel,
            destination = destination,
            code = code,
            status = status,
            expiresInSec = expiresIn,
            resendInSec = resendIn,
            focusRequests = focusRequests,
            sending = sending,
        )
        return ui.copy(announcement = if (ui.timersVisible) OtpCopy.announcement(expiresIn) else "")
    }

    companion object {
        const val OTP_LENGTH = 6
        const val TICK_MS = 1_000L
        const val CODE_TTL_MS = MockAuthRepository.CODE_TTL_MS
        const val RESEND_COOLDOWN_MS = MockAuthRepository.RESEND_COOLDOWN_MS
        private const val KEY_EXPIRES_AT = "otp_expires_at_ms"
        private const val KEY_RESEND_AT = "otp_resend_at_ms"
        private const val KEY_CODE = "otp_code"

        /** Whole seconds remaining, rounded up (599.2s → 600), and never negative. */
        internal fun secondsUntil(targetMs: Long, nowMs: Long): Int {
            val ms = (targetMs - nowMs).coerceAtLeast(0L)
            return ((ms + 999L) / 1_000L).toInt()
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                val handle = createSavedStateHandle()
                val channel = OtpChannel.valueOf(checkNotNull(handle.get<String>("channel")))
                val destination = when (channel) {
                    OtpChannel.SMS -> smsDestination(container.session.country, container.session.phoneDigits)
                    OtpChannel.EMAIL -> container.session.email
                }
                OtpViewModel(channel, destination, container.auth, container.clock, handle)
            }
        }
    }
}
