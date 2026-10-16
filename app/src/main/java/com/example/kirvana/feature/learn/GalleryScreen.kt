package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.ImagePlaceholder
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.TypeRow
import com.example.kirvana.ui.components.icon
import com.example.kirvana.ui.components.label
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShadow
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import com.example.kirvana.ui.theme.kShadow
import kotlinx.coroutines.launch

@Composable
fun GalleryRoute(
    onBack: () -> Unit,
    viewModel: GalleryViewModel = viewModel(factory = GalleryViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    GalleryScreen(
        state = state,
        onBack = onBack,
        onToggleBookmark = viewModel::toggleBookmark,
        onUndoBookmark = viewModel::undoBookmark,
        onShare = { title -> context.shareContent(title) },
    )
}

@Composable
fun GalleryScreen(
    state: GalleryUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current,
) {
    val gallery = state.gallery
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        if (gallery == null) {
            GalleryTopBar(
                title = null, onBack = onBack, bookmarked = state.bookmarked,
                onToggleBookmark = onToggleBookmark, onUndoBookmark = onUndoBookmark,
                onShare = {}, snackbarHostState = snackbarHostState,
            )
            DetailLoading("Loading gallery", Modifier.weight(1f))
        } else {
            GalleryContent(
                gallery = gallery,
                initialPage = initialPage,
                bookmarked = state.bookmarked,
                onBack = onBack,
                onToggleBookmark = onToggleBookmark,
                onUndoBookmark = onUndoBookmark,
                onShare = { onShare(gallery.item.title) },
                snackbarHostState = snackbarHostState,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun GalleryContent(
    gallery: Gallery,
    initialPage: Int,
    bookmarked: Boolean,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: () -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val count = gallery.images.size
    val pagerState = rememberPagerState(initialPage = initialPage.coerceIn(0, count - 1)) { count }
    val page = pagerState.currentPage
    val image = gallery.images[page]
    val animate = rememberAnimationsEnabled()
    val scope = rememberCoroutineScope()
    val goTo: (Int) -> Unit = { target ->
        scope.launch {
            if (animate) pagerState.animateScrollToPage(target) else pagerState.scrollToPage(target)
        }
    }

    GalleryTopBar(
        title = "Image ${page + 1} of $count",
        onBack = onBack,
        bookmarked = bookmarked,
        onToggleBookmark = onToggleBookmark,
        onUndoBookmark = onUndoBookmark,
        onShare = onShare,
        snackbarHostState = snackbarHostState,
    )

    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(320.dp)) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { index ->
                ImagePlaceholder(
                    caption = placeholderCaption("photo", gallery.images[index].imageCaption),
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape,
                )
            }
            PagerArrow(
                icon = Icons.Rounded.ChevronLeft,
                contentDescription = "Previous image",
                enabled = page > 0,
                onClick = { goTo(page - 1) },
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp),
            )
            PagerArrow(
                icon = Icons.Rounded.ChevronRight,
                contentDescription = "Next image",
                enabled = page < count - 1,
                onClick = { goTo(page + 1) },
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            )
        }

        ThumbnailStrip(gallery = gallery, selected = page, onSelect = goTo)

        Column(
            modifier = Modifier.padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            TypeRow(icon = gallery.item.type.icon(), text = "${gallery.item.type.label()} · ${gallery.item.title}")
            Text(
                text = image.title,
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Text(image.body, style = MaterialTheme.typography.bodyLarge, color = KColors.Ink)
            Text(image.credit, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
        Spacer(Modifier.navigationBarsPadding().padding(bottom = 24.dp))
    }
}

/** Matches KTopBar visually (64dp, padding 0 16), and adds a polite live region on the position title. */
@Composable
private fun GalleryTopBar(
    title: String?,
    onBack: () -> Unit,
    bookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onShare: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.TopBarHeight)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KIconAction(icon = Icons.Rounded.ArrowBackIosNew, contentDescription = "Back", onClick = onBack)
        Text(
            text = title.orEmpty(),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = KColors.Ink,
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp)
                .semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
        )
        BookmarkAction(bookmarked, onToggleBookmark, onUndoBookmark, snackbarHostState)
        KIconAction(icon = Icons.Rounded.Share, contentDescription = "Share", onClick = onShare)
    }
}

@Composable
private fun PagerArrow(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(Dimens.MinTouch)
            .alpha(if (enabled) 1f else 0.6f)
            .kShadow(KShadow.Small, CircleShape)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.95f))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = if (enabled) KColors.Ink else KColors.OnDisabled)
    }
}

@Composable
private fun ThumbnailStrip(gallery: Gallery, selected: Int, onSelect: (Int) -> Unit) {
    val listState = rememberLazyListState()
    val animate = rememberAnimationsEnabled()
    LaunchedEffect(selected) {
        if (animate) listState.animateScrollToItem(selected) else listState.scrollToItem(selected)
    }
    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = Dimens.ScreenMargin, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(gallery.images) { index, image ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(index) })
                    .semantics { contentDescription = "Image ${index + 1}: ${image.title}" },
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clip(KShapes.Input)
                        .background(KColors.PrimaryContainer)
                        .then(if (isSelected) Modifier.border(3.dp, KColors.Primary, KShapes.Input) else Modifier),
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-6).dp)
                            .size(20.dp)
                            .background(KColors.Primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.width(1.dp)) }
    }
}

@Preview(name = "S-18 Gallery (image 3 of 8)", widthDp = 360, heightDp = 800)
@Composable
private fun GalleryPreview() {
    KirvanaTheme {
        GalleryScreen(
            state = GalleryUiState(gallery = MockContent.galleries.getValue("heart-meals")),
            onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onShare = {},
            initialPage = 2,
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
