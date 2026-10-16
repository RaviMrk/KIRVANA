package com.example.kirvana.feature.learn

import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.navigation.Routes

/** Detail route for a Learn item, chosen by its content type. */
internal fun routeFor(item: ContentItem): String = when (item.type) {
    ContentType.ARTICLE -> Routes.article(item.id)
    ContentType.VIDEO -> Routes.video(item.id)
    ContentType.GALLERY -> Routes.gallery(item.id)
}

/**
 * Caption for an ImagePlaceholder in the "<prefix>: <subject>" form used by the design
 * ("photo: oatmeal, berries, walnuts", "video: seated arm raises").
 * A caption that already has a prefix is returned unchanged.
 */
internal fun placeholderCaption(prefix: String, raw: String): String =
    if (raw.contains(':')) raw else "$prefix: $raw"
