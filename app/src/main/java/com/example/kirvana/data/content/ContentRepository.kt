package com.example.kirvana.data.content

import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.data.model.Video

interface ContentRepository {
    /** Featured items first. Blank [query] = no text filter; [Category.ALL] = no category filter. */
    suspend fun list(query: String, category: Category): List<ContentItem>
    /** @throws NoSuchElementException for an unknown id. */
    suspend fun article(id: String): Article
    suspend fun video(id: String): Video
    suspend fun gallery(id: String): Gallery
}
