package com.example.kirvana.core

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

/** Settings → Accessibility → "Remove animations" sets the animator scale to exactly 0. */
internal fun isAnimatorScaleEnabled(scale: Float): Boolean = scale != 0f

private fun Context.readAnimationsEnabled(): Boolean {
    val scale = Settings.Global.getFloat(
        contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    return isAnimatorScaleEnabled(scale)
}

/**
 * True unless the user turned on "Remove animations". Use it to stop the ECG trace,
 * the skeleton pulse and any other decorative motion. Updates live if the setting changes.
 * Always true in Compose previews.
 */
@Composable
fun rememberAnimationsEnabled(): Boolean {
    val inspectionMode = LocalInspectionMode.current
    val context = LocalContext.current
    var enabled by remember(context, inspectionMode) {
        mutableStateOf(if (inspectionMode) true else context.readAnimationsEnabled())
    }
    DisposableEffect(context, inspectionMode) {
        if (inspectionMode) return@DisposableEffect onDispose { }
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                enabled = context.readAnimationsEnabled()
            }
        }
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer,
        )
        onDispose { context.contentResolver.unregisterContentObserver(observer) }
    }
    return enabled
}
