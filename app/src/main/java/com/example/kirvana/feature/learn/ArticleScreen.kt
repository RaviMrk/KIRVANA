package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.R
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.ArticleSection
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.CompactMediaRow
import com.example.kirvana.ui.components.ImagePlaceholder
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.TypeRow
import com.example.kirvana.ui.components.icon
import com.example.kirvana.ui.components.label
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras
import com.example.kirvana.ui.theme.KirvanaTheme

/** Task 4 gives Article its own `heroCaption` (S-16a hero differs from the S-15a list card). */
private fun heroCaption(article: Article): String =
    placeholderCaption("hero photo", article.heroCaption)

@Composable
fun ArticleRoute(
    onBack: () -> Unit,
    onOpen: (ContentItem) -> Unit,
    viewModel: ArticleViewModel = viewModel(factory = ArticleViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    ArticleScreen(
        state = state,
        onBack = onBack,
        onToggleBookmark = viewModel::toggleBookmark,
        onUndoBookmark = viewModel::undoBookmark,
        onTextSizeChange = viewModel::setTextSize,
        onOpen = onOpen,
        onShare = { title -> context.shareContent(title) },
    )
}

@Composable
fun ArticleScreen(
    state: ArticleUiState,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onUndoBookmark: () -> Unit,
    onTextSizeChange: (TextSize) -> Unit,
    onOpen: (ContentItem) -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = LocalSnackbarHostState.current,
) {
    val listState = rememberLazyListState()
    val collapsed by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    var showTextSize by rememberSaveable { mutableStateOf(false) }
    val article = state.article

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        KTopBar(
            onBack = onBack,
            title = if (collapsed && article != null) article.shortTitle else null,
            actions = {
                KIconAction(
                    icon = ImageVector.vectorResource(R.drawable.ic_text_increase),
                    contentDescription = "Text size",
                    onClick = { showTextSize = true },
                )
                BookmarkAction(
                    bookmarked = state.bookmarked,
                    onToggle = onToggleBookmark,
                    onUndo = onUndoBookmark,
                    snackbarHostState = snackbarHostState,
                )
                KIconAction(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share",
                    onClick = { article?.let { onShare(it.item.title) } },
                )
            },
        )
        if (collapsed) HorizontalDivider(thickness = 1.dp, color = KColors.OutlineVariant)

        if (article == null) {
            DetailLoading("Loading article", Modifier.weight(1f))
        } else {
            ArticleBody(
                article = article,
                related = state.related,
                textSize = state.textSize,
                listState = listState,
                onOpen = onOpen,
                modifier = Modifier.weight(1f),
            )
        }
    }

    if (showTextSize) {
        TextSizeSheet(
            selected = state.textSize,
            onSelect = onTextSizeChange,
            onDismiss = { showTextSize = false },
        )
    }
}

@Composable
private fun TextSize.bodyStyle(): TextStyle = when (this) {
    TextSize.DEFAULT -> MaterialTheme.typography.bodyLarge
    TextSize.LARGE -> KTextExtras.ArticleLarge
    TextSize.EXTRA_LARGE -> KTextExtras.ArticleXL
}

/** Section headings step 20/28 → 24/32 → 28/36 alongside the body text. */
@Composable
private fun TextSize.headingStyle(): TextStyle =
    MaterialTheme.typography.titleLarge.copy(fontSize = (bodySp + 2).sp, lineHeight = (bodySp + 10).sp)

/** Reading column: 24dp margins; max 600dp ≈ 38 characters per line at 18sp on a 360dp phone. */
private fun Modifier.readingColumn(): Modifier =
    this.padding(horizontal = Dimens.ScreenMargin).widthIn(max = 600.dp)

@Composable
private fun ArticleBody(
    article: Article,
    related: List<ContentItem>,
    textSize: TextSize,
    listState: LazyListState,
    onOpen: (ContentItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bodyStyle = textSize.bodyStyle()
    val headingStyle = textSize.headingStyle()
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val quoteAfter = minOf(1, article.sections.lastIndex) // the pull quote follows the 2nd section (S-16b)

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = navInset + 32.dp),
    ) {
        item(key = "hero") {
            ImagePlaceholder(
                caption = heroCaption(article),
                modifier = Modifier.fillMaxWidth().height(192.dp),
                shape = RectangleShape,
            )
        }
        item(key = "header") {
            ArticleHeader(article, Modifier.readingColumn().padding(top = 16.dp))
        }
        article.sections.forEachIndexed { index, section ->
            item(key = "section-$index") {
                ArticleSectionBlock(section, headingStyle, bodyStyle, Modifier.readingColumn().padding(top = 16.dp))
            }
            if (index == quoteAfter) {
                item(key = "quote") {
                    PullQuote(article.pullQuote, article.pullQuoteBy, Modifier.readingColumn().padding(top = 16.dp))
                }
            }
        }
        if (related.isNotEmpty()) {
            item(key = "related-title") {
                Text(
                    text = "Related",
                    style = MaterialTheme.typography.titleLarge,
                    color = KColors.Ink,
                    modifier = Modifier
                        .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 20.dp, bottom = 6.dp)
                        .semantics { heading() },
                )
            }
            items(related, key = { "related-${it.id}" }) { item ->
                CompactMediaRow(
                    item = item,
                    onClick = { onOpen(item) },
                    modifier = Modifier.padding(horizontal = Dimens.ScreenMargin, vertical = 6.dp),
                )
            }
        }
    }
}

@Composable
private fun ArticleHeader(article: Article, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TypeRow(
            icon = article.item.type.icon(),
            text = "${article.item.type.label()} · ${article.item.category.label}",
        )
        Text(
            text = article.item.title,
            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp, lineHeight = 34.sp),
            color = KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        Text(text = article.dek, style = MaterialTheme.typography.bodyLarge, color = KColors.OnSurfaceVariant)
        ReviewBadge(reviewer = article.reviewer, sourceLine = article.sourceLine)
    }
}

/** Credibility badge = icon + "Medically reviewed" + named reviewer + source. Read as one TalkBack item. */
@Composable
private fun ReviewBadge(reviewer: String, sourceLine: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(KColors.Surface)
            .semantics(mergeDescendants = true) { }
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).clip(CircleShape).background(KColors.PrimaryContainer))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.Verified, contentDescription = null, tint = KColors.Success, modifier = Modifier.size(18.dp))
                Text("Medically reviewed", style = MaterialTheme.typography.labelMedium, color = KColors.Success)
            }
            Text(reviewer, style = MaterialTheme.typography.labelMedium, color = KColors.Ink)
            Text(sourceLine, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
private fun ArticleSectionBlock(
    section: ArticleSection,
    headingStyle: TextStyle,
    bodyStyle: TextStyle,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        section.heading?.let {
            Text(it, style = headingStyle, color = KColors.Ink, modifier = Modifier.semantics { heading() })
        }
        section.paragraphs.forEach { paragraph ->
            Text(paragraph, style = bodyStyle, color = KColors.Ink)
        }
    }
}

@Composable
private fun PullQuote(quote: String, by: String, modifier: Modifier = Modifier) {
    val quoted = if (quote.startsWith("\"")) quote else "\"$quote\""
    Column(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val top = 2.dp.toPx()
                val bottom = 1.dp.toPx()
                drawRect(KColors.Primary, size = Size(size.width, top))
                drawRect(KColors.OutlineVariant, topLeft = Offset(0f, size.height - bottom), size = Size(size.width, bottom))
            }
            .semantics(mergeDescendants = true) { }
            .padding(vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(Icons.Rounded.FormatQuote, contentDescription = null, tint = KColors.Accent, modifier = Modifier.size(32.dp))
        Text(quoted, style = MaterialTheme.typography.titleLarge.copy(lineHeight = 30.sp), color = KColors.Primary)
        Text(by, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
    }
}

@Preview(name = "S-16a Article top", widthDp = 360, heightDp = 800)
@Composable
private fun ArticlePreview() {
    val article = MockContent.articles.getValue("bp-explained")
    KirvanaTheme {
        ArticleScreen(
            state = ArticleUiState(
                article = article,
                related = MockContent.items.filter { it.id in article.relatedIds },
            ),
            onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onTextSizeChange = {},
            onOpen = {}, onShare = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview(name = "S-16b Article saved, Large text", widthDp = 360, heightDp = 800)
@Composable
private fun ArticleSavedLargePreview() {
    KirvanaTheme {
        ArticleScreen(
            state = ArticleUiState(
                article = MockContent.articles.getValue("bp-explained"),
                bookmarked = true,
                textSize = TextSize.LARGE,
            ),
            onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onTextSizeChange = {},
            onOpen = {}, onShare = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}
