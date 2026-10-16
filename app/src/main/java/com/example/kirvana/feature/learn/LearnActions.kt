package com.example.kirvana.feature.learn

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.theme.KColors
import kotlinx.coroutines.launch

/** Plain-text share sheet carrying the content title. */
internal fun Context.shareContent(title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, title)
    }
    try {
        startActivity(Intent.createChooser(send, null))
    } catch (e: ActivityNotFoundException) {
        // No share target on this device: nothing to do in the demo.
    }
}

/**
 * Bookmark app-bar action: `bookmark` → "Save", `bookmark_added` (primary) → "Saved".
 * Saving shows "Saved to your list" with an "Undo" action. Undo calls [onUndo].
 */
@Composable
internal fun BookmarkAction(
    bookmarked: Boolean,
    onToggle: () -> Unit,
    onUndo: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val scope = rememberCoroutineScope()
    KIconAction(
        icon = if (bookmarked) Icons.Rounded.BookmarkAdded else Icons.Rounded.BookmarkBorder,
        contentDescription = if (bookmarked) "Saved" else "Save",
        tint = if (bookmarked) KColors.Primary else KColors.Ink,
        onClick = {
            val willSave = !bookmarked
            onToggle()
            snackbarHostState.currentSnackbarData?.dismiss()
            if (willSave) {
                scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = "Saved to your list",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long, // action snackbars need time for TalkBack users
                    )
                    if (result == SnackbarResult.ActionPerformed) onUndo()
                }
            }
        },
    )
}

/** Shown during the mock repository latency on detail screens. */
@Composable
internal fun DetailLoading(contentDescription: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics {
                this.contentDescription = contentDescription
                liveRegion = LiveRegionMode.Polite
            },
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(color = KColors.Primary)
    }
}
