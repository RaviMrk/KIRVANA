package com.example.kirvana.feature.entry

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.R
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.components.TourProgressBars
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.flow.distinctUntilChanged

internal const val TOUR_PAGER_TAG = "tour_pager"

private class TourSlide(
    val title: String,
    val body: String,
    val symbol: @Composable () -> ImageVector,
    val badge: @Composable () -> ImageVector,
)

private val TourSlides = listOf(
    TourSlide(
        title = "Understand your risk",
        body = "Answer simple questions about your health. In about 10 minutes, you'll see your heart risk explained in plain words.",
        symbol = { ImageVector.vectorResource(R.drawable.ic_monitor_heart) },
        badge = { Icons.Rounded.Favorite },
    ),
    TourSlide(
        title = "Talk to a cardiologist",
        body = "Book a video visit with a board-certified heart doctor. Go over your results and ask questions from home.",
        symbol = { ImageVector.vectorResource(R.drawable.ic_stethoscope) },
        badge = { Icons.Rounded.Videocam },
    ),
    TourSlide(
        title = "Build a daily heart habit",
        body = "Get one short tip each day, track your blood pressure and steps, and see your progress over time.",
        symbol = { Icons.AutoMirrored.Rounded.DirectionsWalk },
        badge = { ImageVector.vectorResource(R.drawable.ic_event_repeat) },
    ),
)

/** Stateful entry point used by [entryGraph]: wires [OnboardingViewModel] to the stateless [TourScreen]. */
@Composable
fun TourRoute(
    onSkip: () -> Unit,
    onDone: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = OnboardingViewModel.Factory),
) {
    val page by viewModel.page.collectAsStateWithLifecycle()

    TourScreen(
        page = page,
        onNext = viewModel::next,
        onBack = viewModel::back,
        onSkip = onSkip,
        onDone = onDone,
        onPageSettled = viewModel::onPageSettled,
    )
}

/** S-03a–c. [page] is 0-based and hoisted; the pager follows it and reports settled swipes via [onPageSettled]. */
@Composable
fun TourScreen(
    page: Int,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    onDone: () -> Unit,
    onPageSettled: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pageCount = TourSlides.size
    val pagerState = rememberPagerState(initialPage = page) { pageCount }
    val animationsEnabled = rememberAnimationsEnabled()
    val currentOnPageSettled by rememberUpdatedState(onPageSettled)

    // VM -> pager
    LaunchedEffect(page) {
        if (pagerState.currentPage != page || pagerState.currentPageOffsetFraction != 0f) {
            if (animationsEnabled) pagerState.animateScrollToPage(page) else pagerState.scrollToPage(page)
        }
    }
    // pager -> VM: whenever scrolling goes idle, reconcile the VM with the page the pager settled on.
    // (A drag that interrupts a programmatic scroll can settle on the old page without settledPage changing.)
    val currentPage by rememberUpdatedState(page)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress to pagerState.settledPage }
            .distinctUntilChanged()
            .collect { (scrolling, settled) ->
                if (!scrolling && settled != currentPage) currentOnPageSettled(settled)
            }
    }

    val isLast = page == pageCount - 1
    val whenIdle: (() -> Unit) -> () -> Unit = { action ->
        { if (!pagerState.isScrollInProgress) action() }
    }

    // System Back steps back through the slides (guarded like the Back arrow); on slide 1 it is not consumed,
    // so the user returns to Welcome.
    BackHandler(enabled = page > 0, onBack = whenIdle(onBack))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .systemBarsPadding(),
    ) {
        TourTopBar(
            page = page,
            pageCount = pageCount,
            showBack = page > 0,
            showSkip = !isLast,
            onBack = whenIdle(onBack),
            onSkip = onSkip,
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag(TOUR_PAGER_TAG),
            verticalAlignment = Alignment.CenterVertically,
        ) { index ->
            TourSlidePage(TourSlides[index])
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            TourProgressBars(current = page, count = pageCount, modifier = Modifier.fillMaxWidth())
            PrimaryButton(
                text = if (isLast) "Get started" else "Next",
                onClick = if (isLast) onDone else whenIdle(onNext),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun TourTopBar(
    page: Int,
    pageCount: Int,
    showBack: Boolean,
    showSkip: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(start = if (showBack) 4.dp else 24.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            KIconAction(
                icon = Icons.Rounded.ArrowBackIosNew,
                contentDescription = "Back",
                onClick = onBack,
            )
        }
        Text(
            text = "${page + 1} of $pageCount",
            style = MaterialTheme.typography.labelMedium,
            color = KColors.OnSurfaceVariant,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        )
        Spacer(Modifier.weight(1f))
        if (showSkip) {
            TextButton(
                onClick = onSkip,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .widthIn(min = 64.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = KColors.Primary),
            ) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}

@Composable
private fun TourSlidePage(slide: TourSlide) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            SpotIllustration(
                symbol = slide.symbol(),
                badge = slide.badge(),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 24.dp),
            )
            Text(
                text = slide.title,
                style = MaterialTheme.typography.headlineLarge,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = slide.body,
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TourPreview(page: Int) {
    KirvanaTheme {
        TourScreen(page = page, onNext = {}, onBack = {}, onSkip = {}, onDone = {}, onPageSettled = {})
    }
}

@Preview(name = "S-03a Tour 1", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun TourPage1Preview() = TourPreview(page = 0)

@Preview(name = "S-03b Tour 2", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun TourPage2Preview() = TourPreview(page = 1)

@Preview(name = "S-03c Tour 3", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun TourPage3Preview() = TourPreview(page = 2)

@Preview(name = "S-03a Tour 1 · 200%", widthDp = 360, heightDp = 800, fontScale = 2f, showBackground = true)
@Composable
private fun TourLargeFontPreview() = TourPreview(page = 0)
