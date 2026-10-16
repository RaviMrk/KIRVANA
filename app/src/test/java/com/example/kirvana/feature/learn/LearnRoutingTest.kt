package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.MockContent
import org.junit.Assert.assertEquals
import org.junit.Test

class LearnRoutingTest {
    private fun item(id: String) = MockContent.items.first { it.id == id }

    @Test fun article_routesToArticle() = assertEquals("article/bp-explained", routeFor(item("bp-explained")))
    @Test fun video_routesToVideo() = assertEquals("video/gentle-exercises", routeFor(item("gentle-exercises")))
    @Test fun gallery_routesToGallery() = assertEquals("gallery/heart-meals", routeFor(item("heart-meals")))

    @Test fun placeholderCaption_addsPrefixOnce() {
        assertEquals("photo: oatmeal, berries, walnuts", placeholderCaption("photo", "oatmeal, berries, walnuts"))
        assertEquals("video: seated arm raises", placeholderCaption("video", "video: seated arm raises"))
    }
}
