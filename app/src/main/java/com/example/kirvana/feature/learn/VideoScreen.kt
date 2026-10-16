package com.example.kirvana.feature.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Subject
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionOff
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.TranscriptLine
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.ImagePlaceholder
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.TypeRow
import com.example.kirvana.ui.components.icon
import com.example.kirvana.ui.components.label
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlin.math.roundToInt

@Composable
fun VideoRoute(
    onBack: () -> Unit,
    viewModel: VideoViewModel = viewModel(factory = VideoViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.pause() }
    VideoScreen(
        state = state,
        onBack = onBack,
        onTogglePlay = viewModel::togglePlay,
        onSeek = viewModel::seekTo,
        onToggleCaptions = viewModel::toggleCaptions,
        onToggleTranscript = viewModel::toggleTranscript,
        onToggleBookmark = viewModel::toggleBookmark,
        onUndoBookmark = viewModel::undoBookmark,
        onShare = { title -> context.shareContent(title) },
    )
}

@Composable
fun VideoScreen(
    state: VideoUiState,
    onBack: () -> Unit,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleCaptions: () -> Unit,
    onToggleTranscript: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current,
) {
    var fullScreen by rememberSaveable { mutableStateOf(false) }
    val video = state.video

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        KTopBar(
            onBack = onBack,
            actions = {
                BookmarkAction(state.bookmarked, onToggleBookmark, onUndoBookmark, snackbarHostState)
                KIconAction(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share",
                    onClick = { video?.let { onShare(it.item.title) } },
                )
            },
        )
        if (video == null) {
            DetailLoading("Loading video", Modifier.weight(1f))
        } else {
            VideoPlayer(
                state = state,
                onTogglePlay = onTogglePlay,
                onSeek = onSeek,
                onToggleCaptions = onToggleCaptions,
                isFullScreen = false,
                onToggleFullScreen = { fullScreen = true },
                modifier = Modifier.fillMaxWidth(),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TypeRow(icon = video.item.type.icon(), text = "${video.item.type.label()} · ${video.item.category.label}")
                Text(
                    text = video.item.title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp, lineHeight = 30.sp),
                    color = KColors.Ink,
                    modifier = Modifier.semantics { heading() },
                )
                Text(video.metaLine, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
                Text(video.description, style = MaterialTheme.typography.bodyMedium, color = KColors.Ink)
                Transcript(
                    lines = video.transcript,
                    currentIndex = state.currentLineIndex,
                    expanded = state.transcriptExpanded,
                    onToggle = onToggleTranscript,
                    onSeek = onSeek,
                )
                Spacer(Modifier.navigationBarsPadding().padding(bottom = 24.dp))
            }
        }
    }

    if (fullScreen && video != null) {
        Dialog(
            onDismissRequest = { fullScreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) {
            Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
                VideoPlayer(
                    state = state,
                    onTogglePlay = onTogglePlay,
                    onSeek = onSeek,
                    onToggleCaptions = onToggleCaptions,
                    isFullScreen = true,
                    onToggleFullScreen = { fullScreen = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun VideoPlayer(
    state: VideoUiState,
    onTogglePlay: () -> Unit,
    onSeek: (Int) -> Unit,
    onToggleCaptions: () -> Unit,
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val playLabel = if (state.playing) "Pause" else "Play"
    Column(modifier.background(KColors.Ink)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
            ImagePlaceholder(
                caption = placeholderCaption("video", state.video?.item?.imageCaption.orEmpty()),
                modifier = Modifier.fillMaxSize(),
                shape = RectangleShape,
            )
            if (!state.playing) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.95f))
                        .clickable(role = Role.Button, onClick = onTogglePlay)
                        .semantics { contentDescription = playLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(40.dp))
                }
            }
            val line = state.currentLine
            if (state.captionsOn && line != null) {
                Text(
                    text = line.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
                        .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
        Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            Slider(
                value = state.positionSec.toFloat(),
                onValueChange = { onSeek(it.roundToInt()) },
                valueRange = 0f..state.durationSec.coerceAtLeast(1).toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Color.White,
                    activeTrackColor = Color.White,
                    inactiveTrackColor = KColors.OnDisabled,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .semantics {
                        contentDescription = "Seek"
                        stateDescription = "${formatClock(state.positionSec)} of ${formatClock(state.durationSec)}"
                    },
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onTogglePlay) {
                    Icon(
                        imageVector = if (state.playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = playLabel,
                        tint = Color.White,
                    )
                }
                Text(state.timeLabel, style = MaterialTheme.typography.bodySmall, color = Color.White)
                Spacer(Modifier.weight(1f))
                CaptionsToggle(on = state.captionsOn, onToggle = onToggleCaptions)
                IconButton(onClick = onToggleFullScreen) {
                    Icon(
                        imageVector = if (isFullScreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                        contentDescription = if (isFullScreen) "Exit full screen" else "Full screen",
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

/** State written in words ("CC on" / "CC off"): a 36dp pill inside a 48dp touch target. */
@Composable
private fun CaptionsToggle(on: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .heightIn(min = Dimens.MinTouch)
            .toggleable(value = on, role = Role.Switch, onValueChange = { onToggle() })
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        val pill = Modifier
            .heightIn(min = 36.dp)
            .clip(KShapes.Pill)
            .then(
                if (on) Modifier.background(Color.White)
                else Modifier.border(1.dp, Color.White, KShapes.Pill),
            )
            .padding(horizontal = 10.dp)
        Row(pill, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            val tint = if (on) KColors.Ink else Color.White
            Icon(
                imageVector = if (on) Icons.Rounded.ClosedCaption else Icons.Rounded.ClosedCaptionOff,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Text(if (on) "CC on" else "CC off", style = MaterialTheme.typography.labelMedium, color = tint)
        }
    }
}

@Composable
private fun Transcript(
    lines: List<TranscriptLine>,
    currentIndex: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSeek: (Int) -> Unit,
) {
    val animate = rememberAnimationsEnabled()
    Column(Modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = KColors.OutlineVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable(role = Role.Button, onClickLabel = if (expanded) "Collapse" else "Expand", onClick = onToggle)
                .semantics(mergeDescendants = true) { stateDescription = if (expanded) "expanded" else "collapsed" },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Rounded.Subject, contentDescription = null, tint = KColors.Primary)
            Text(
                text = "Transcript",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = KColors.Ink,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = KColors.Ink,
            )
        }
        AnimatedVisibility(
            visible = expanded,
            enter = if (animate) expandVertically() + fadeIn() else EnterTransition.None,
            exit = if (animate) shrinkVertically() + fadeOut() else ExitTransition.None,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                lines.forEachIndexed { index, line ->
                    TranscriptRow(line = line, current = index == currentIndex, onSeek = onSeek)
                }
            }
        }
    }
}

@Composable
private fun TranscriptRow(line: TranscriptLine, current: Boolean, onSeek: (Int) -> Unit) {
    val color = if (current) KColors.Primary else KColors.OnSurfaceVariant
    val stamp = formatClock(line.atSec)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .sizeIn(minWidth = Dimens.MinTouch, minHeight = Dimens.MinTouch)
                .clip(KShapes.Input)
                .clickable(role = Role.Button, onClick = { onSeek(line.atSec) })
                .semantics { contentDescription = "Play from $stamp" },
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = stamp,
                color = color,
                style = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 24.sp),
            )
        }
        Text(
            text = line.text,
            color = color,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = if (current) FontWeight.SemiBold else FontWeight.Normal),
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 12.dp)
                .semantics { if (current) stateDescription = "Now playing" },
        )
    }
}

@Preview(name = "S-17 Video", widthDp = 360, heightDp = 800)
@Composable
private fun VideoPreview() {
    KirvanaTheme {
        VideoScreen(
            state = VideoUiState(video = MockContent.videos.getValue("gentle-exercises"), positionSec = 72),
            onBack = {}, onTogglePlay = {}, onSeek = {}, onToggleCaptions = {}, onToggleTranscript = {},
            onToggleBookmark = {}, onUndoBookmark = {}, onShare = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
