package com.example.kirvana.data.model

enum class ContentType { ARTICLE, VIDEO, GALLERY }

enum class Category(val label: String) {
    ALL("All"),
    HEART_HEALTH("Heart Health"),
    NUTRITION("Nutrition"),
    EXERCISE("Exercise"),
    LIFESTYLE("Lifestyle"),
    MENTAL_WELLBEING("Mental Wellbeing"),
}

data class ContentItem(
    val id: String,
    val type: ContentType,
    val category: Category,
    val title: String,
    val meta: String,
    /** Placeholder caption for the list image, e.g. "nurse checking blood pressure". */
    val imageCaption: String,
    val featured: Boolean = false,
    val keywords: List<String> = emptyList(),
)

/** [heading] null = intro paragraphs directly under the source line. */
data class ArticleSection(val heading: String?, val paragraphs: List<String>)

data class Article(
    val item: ContentItem,
    /** Collapsed app-bar title, e.g. "Blood pressure, explained". */
    val shortTitle: String,
    val dek: String,
    val reviewer: String,
    val sourceLine: String,
    val sections: List<ArticleSection>,
    /** Without surrounding quotation marks; the UI adds them. */
    val pullQuote: String,
    val pullQuoteBy: String,
    /** Any ContentItem ids (article, video or gallery). */
    val relatedIds: List<String>,
    /** Hero image placeholder caption (can differ from the list caption). */
    val heroCaption: String = item.imageCaption,
)

data class TranscriptLine(val atSec: Int, val text: String)

data class Video(
    val item: ContentItem,
    val durationSec: Int,
    val metaLine: String,
    val description: String,
    val transcript: List<TranscriptLine>,
)

data class GalleryImage(val title: String, val body: String, val credit: String, val imageCaption: String)

data class Gallery(val item: ContentItem, val images: List<GalleryImage>)
