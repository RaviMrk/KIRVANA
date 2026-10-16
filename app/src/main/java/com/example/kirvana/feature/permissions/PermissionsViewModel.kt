package com.example.kirvana.feature.permissions

import android.content.Context
import android.content.ContextWrapper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Result of a permission step. A sealed type rather than an enum, because Zip carries the code. */
sealed interface PermissionResult {
    data object Granted : PermissionResult
    data object Denied : PermissionResult
    data object Skipped : PermissionResult
    data class Zip(val code: String) : PermissionResult
}

data class PermissionsUiState(
    val location: PermissionResult? = null,
    val notifications: PermissionResult? = null,
)

class PermissionsViewModel : ViewModel() {

    private val _state = MutableStateFlow(PermissionsUiState())
    val state: StateFlow<PermissionsUiState> = _state.asStateFlow()

    fun onLocationPermissionResult(granted: Boolean) =
        _state.update { it.copy(location = if (granted) PermissionResult.Granted else PermissionResult.Denied) }

    fun onLocationSkipped() = _state.update { it.copy(location = PermissionResult.Skipped) }

    /** Keeps a valid ZIP code in memory only (mock app: nothing is sent anywhere). */
    fun onZipEntered(code: String): Boolean {
        if (!isValidZip(code)) return false
        _state.update { it.copy(location = PermissionResult.Zip(code)) }
        return true
    }

    fun onNotificationPermissionResult(granted: Boolean) =
        _state.update { it.copy(notifications = if (granted) PermissionResult.Granted else PermissionResult.Denied) }

    fun onNotificationsSkipped() = _state.update { it.copy(notifications = PermissionResult.Skipped) }

    companion object {
        const val ZIP_LENGTH = 5

        fun sanitizeZip(input: String): String = input.filter { it in '0'..'9' }.take(ZIP_LENGTH)

        fun isValidZip(code: String): Boolean = code.length == ZIP_LENGTH && code.all { it in '0'..'9' }

        /** POST_NOTIFICATIONS is a runtime permission only from API 33 (Tiramisu). */
        fun needsNotificationPermission(sdkInt: Int): Boolean = sdkInt >= 33

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { PermissionsViewModel() }
        }
    }
}

/** One instance per Activity, so S-11 and S-13 record into the same state. */
@Composable
internal fun activityPermissionsViewModel(): PermissionsViewModel {
    val activity = LocalContext.current.findComponentActivity()
    return viewModel(viewModelStoreOwner = activity, factory = PermissionsViewModel.Factory)
}

private tailrec fun Context.findComponentActivity(): ComponentActivity = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> error("Permissions screens must be hosted in a ComponentActivity")
}
