package com.example.kirvana.ui.components
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Article
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.kirvana.data.model.ContentType

/** article / smart_display / photo_library */
fun ContentType.icon(): ImageVector = when (this) {
    ContentType.ARTICLE -> Icons.Rounded.Article
    ContentType.VIDEO -> Icons.Rounded.SmartDisplay
    ContentType.GALLERY -> Icons.Rounded.PhotoLibrary
}

fun ContentType.label(): String = when (this) {
    ContentType.ARTICLE -> "Article"
    ContentType.VIDEO -> "Video"
    ContentType.GALLERY -> "Gallery"
}
