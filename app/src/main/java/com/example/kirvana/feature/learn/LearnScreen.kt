package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.ui.components.ChipRow
import com.example.kirvana.ui.components.CompactMediaRow
import com.example.kirvana.ui.components.FeaturedArticleCard
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.SkeletonBlock
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private const val SEARCH_PLACEHOLDER = "Search articles and videos"
private val CategoryLabels = Category.entries.map { it.label }

@Composable
fun LearnRoute(
    onOpen: (ContentItem) -> Unit,
    viewModel: LearnViewModel = viewModel(factory = LearnViewModel.Factory),
) {
    // Main.immediate gives the text field a synchronous read-back, so the cursor doesn't jump.
    val query by viewModel.query.collectAsStateWithLifecycle(context = Dispatchers.Main.immediate)
    val category by viewModel.category.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LearnScreen(
        query = query,
        category = category,
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelect = viewModel::onCategorySelect,
        onClearSearch = viewModel::clearSearch,
        onOpen = onOpen,
    )
}

@Composable
fun LearnScreen(
    query: String,
    category: Category,
    uiState: LearnUiState,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (Category) -> Unit,
    onClearSearch: () -> Unit,
    onOpen: (ContentItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    // KirvanaRoot already pads the NavHost by the bottom-bar height on tab routes.
    val bottomClearance = Dimens.ScreenMargin
    // Hoisted above the Loading/Content switch so the list's scroll position outlives a skeleton pass.
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    fun toTop() { scope.launch { listState.scrollToItem(0) } }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenTitle("Learn", Modifier.padding(horizontal = Dimens.ScreenMargin))
        LearnSearchField(
            value = query,
            onValueChange = { onQueryChange(it); toTop() },
            onClear = { onClearSearch(); toTop() },
            modifier = Modifier.padding(horizontal = Dimens.ScreenMargin),
        )
        ChipRow(
            labels = CategoryLabels,
            selected = category.label,
            onSelect = { label -> onCategorySelect(Category.entries.first { it.label == label }); toTop() },
        )
        val body = Modifier.weight(1f).fillMaxWidth()
        when (uiState) {
            LearnUiState.Loading -> LearnLoading(body)
            is LearnUiState.Content -> LearnList(uiState, onOpen, bottomClearance, listState, body)
            is LearnUiState.Empty -> LearnEmpty(
                state = uiState,
                onClearSearch = onClearSearch,
                onShowAll = { onCategorySelect(Category.ALL) },
                bottomClearance = bottomClearance,
                modifier = body,
            )
        }
    }
}

@Composable
private fun LearnSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val keyboard = LocalSoftwareKeyboardController.current
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = KColors.Ink),
        cursorBrush = SolidColor(KColors.Primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }), // results already update live
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = SEARCH_PLACEHOLDER },
        decorationBox = { innerField ->
            Row(
                modifier = Modifier
                    .heightIn(min = Dimens.FieldHeight)
                    .background(KColors.Surface, KShapes.Input)
                    .border(
                        width = if (focused) 2.dp else 1.dp,
                        color = if (focused) KColors.Primary else KColors.FieldBorder,
                        shape = KShapes.Input,
                    )
                    .padding(start = 16.dp, end = if (value.isEmpty()) 16.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = KColors.OnSurfaceVariant)
                Box(Modifier.weight(1f).padding(vertical = 16.dp)) {
                    if (value.isEmpty()) {
                        Text(
                            text = SEARCH_PLACEHOLDER,
                            style = MaterialTheme.typography.bodyMedium,
                            color = KColors.OnSurfaceVariant,
                            modifier = Modifier.clearAndSetSemantics { }, // already the field's description
                        )
                    }
                    innerField()
                }
                if (value.isNotEmpty()) {
                    IconButton(onClick = onClear, modifier = Modifier.size(Dimens.MinTouch)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = KColors.OnSurfaceVariant)
                    }
                }
            }
        },
    )
}

@Composable
private fun LearnList(
    content: LearnUiState.Content,
    onOpen: (ContentItem) -> Unit,
    bottomClearance: Dp,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(bottom = bottomClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        content.featured?.let { featured ->
            item(key = featured.id) {
                FeaturedArticleCard(
                    item = featured,
                    onClick = { onOpen(featured) },
                    modifier = Modifier.padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, bottom = 4.dp),
                )
            }
        }
        items(content.rows, key = { it.id }) { item ->
            CompactMediaRow(
                item = item,
                onClick = { onOpen(item) },
                modifier = Modifier.padding(horizontal = Dimens.ScreenMargin),
            )
        }
    }
}

@Composable
private fun SkeletonLine(height: Dp, fraction: Float) {
    SkeletonBlock(Modifier.fillMaxWidth(fraction).height(height), shape = RoundedCornerShape(4.dp))
}

/** S-15b: mirrors the featured card and 3 compact rows. TalkBack hears one "Loading articles" node. */
@Composable
private fun LearnLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clearAndSetSemantics {
                contentDescription = "Loading articles"
                liveRegion = LiveRegionMode.Polite
            }
            .padding(horizontal = Dimens.ScreenMargin),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonBlock(Modifier.fillMaxWidth().height(140.dp), shape = KShapes.Card)
            SkeletonLine(14.dp, 0.4f)
            SkeletonLine(18.dp, 0.85f)
            SkeletonLine(14.dp, 0.6f)
        }
        repeat(3) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                SkeletonBlock(Modifier.size(88.dp), shape = KShapes.Input)
                Column(
                    modifier = Modifier.weight(1f).padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SkeletonLine(14.dp, 0.4f)
                    SkeletonLine(16.dp, 0.95f)
                    SkeletonLine(16.dp, 0.7f)
                    SkeletonLine(14.dp, 0.55f)
                }
            }
        }
    }
}

/** S-15c, plus the empty-category variant. */
@Composable
private fun LearnEmpty(
    state: LearnUiState.Empty,
    onClearSearch: () -> Unit,
    onShowAll: () -> Unit,
    bottomClearance: Dp,
    modifier: Modifier = Modifier,
) {
    val searching = state.query.isNotBlank()
    val title = if (searching) "No results for \"${state.query}\"" else "No videos here yet"
    val body = if (searching) "Try one word, like \"potassium\", or check the spelling." else "Try another topic."
    val action = if (searching) "Clear search" else "Show all"

    BoxWithConstraints(modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(start = 32.dp, end = 32.dp, top = 16.dp, bottom = bottomClearance),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            SpotIllustration(
                symbol = Icons.Rounded.SearchOff,
                badge = Icons.Rounded.FavoriteBorder,
                size = 144.dp,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics {
                    heading()
                    liveRegion = LiveRegionMode.Polite
                },
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            SecondaryButton(
                text = action,
                onClick = if (searching) onClearSearch else onShowAll,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            )
        }
    }
}

@Preview(name = "S-15a Learn list", widthDp = 360, heightDp = 800)
@Composable
private fun LearnListPreview() {
    val featured = MockContent.items.first { it.featured }
    KirvanaTheme {
        LearnScreen(
            query = "", category = Category.ALL,
            uiState = LearnUiState.Content(featured, MockContent.items.filterNot { it.id == featured.id }),
            onQueryChange = {}, onCategorySelect = {}, onClearSearch = {}, onOpen = {},
        )
    }
}

@Preview(name = "S-15b Learn loading", widthDp = 360, heightDp = 800)
@Composable
private fun LearnLoadingPreview() {
    KirvanaTheme {
        LearnScreen("", Category.ALL, LearnUiState.Loading, {}, {}, {}, {})
    }
}

@Preview(name = "S-15c Learn empty", widthDp = 360, heightDp = 800)
@Composable
private fun LearnEmptyPreview() {
    KirvanaTheme {
        LearnScreen(
            "potassium smoothie", Category.ALL,
            LearnUiState.Empty("potassium smoothie", Category.ALL), {}, {}, {}, {},
        )
    }
}
