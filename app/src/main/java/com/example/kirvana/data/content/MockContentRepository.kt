package com.example.kirvana.data.content

import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.data.model.Video
import kotlinx.coroutines.delay
import java.util.Locale

class MockContentRepository(private val latencyMs: Long = 800) : ContentRepository {

    override suspend fun list(query: String, category: Category): List<ContentItem> {
        delay(latencyMs)
        val words = query.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).filter { it.isNotEmpty() }
        return MockContent.items
            .filter { category == Category.ALL || it.category == category }
            .filter { item ->
                if (words.isEmpty()) return@filter true
                val haystack = (item.title + " " + item.keywords.joinToString(" ")).lowercase(Locale.ROOT)
                words.all { it in haystack }
            }
            .sortedByDescending { it.featured } // stable: keeps catalogue order otherwise
    }

    override suspend fun article(id: String): Article {
        delay(latencyMs)
        return MockContent.articles[id] ?: throw NoSuchElementException("No article \"$id\"")
    }

    override suspend fun video(id: String): Video {
        delay(latencyMs)
        return MockContent.videos[id] ?: throw NoSuchElementException("No video \"$id\"")
    }

    override suspend fun gallery(id: String): Gallery {
        delay(latencyMs)
        return MockContent.galleries[id] ?: throw NoSuchElementException("No gallery \"$id\"")
    }
}
