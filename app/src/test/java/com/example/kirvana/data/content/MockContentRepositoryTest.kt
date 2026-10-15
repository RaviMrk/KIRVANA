@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.example.kirvana.data.content

import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentType
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockContentRepositoryTest {

    private val repo = MockContentRepository()

    @Test
    fun allListsEverythingFeaturedFirst() = runTest {
        val items = repo.list("", Category.ALL)
        assertEquals(MockContent.items.size, items.size)
        assertEquals("bp-explained", items.first().id)
        assertTrue(items.first().featured)
        assertEquals(1, items.count { it.featured })
    }

    @Test
    fun listTakesMockLatency() = runTest {
        repo.list("", Category.ALL)
        assertEquals(800L, currentTime)
    }

    @Test
    fun searchPotassiumFindsPotassiumFoods() = runTest {
        assertEquals(listOf("potassium-foods"), repo.list("potassium", Category.ALL).map { it.id })
    }

    @Test
    fun searchIsTrimmedAndCaseInsensitive() = runTest {
        assertEquals(listOf("potassium-foods"), repo.list("  POTASSIUM  ", Category.ALL).map { it.id })
    }

    @Test
    fun everyWordMustMatch() = runTest {
        assertEquals(emptyList<String>(), repo.list("potassium smoothie", Category.ALL).map { it.id })
        assertEquals(
            setOf("bp-explained", "bp-at-home"),
            repo.list("blood pressure", Category.ALL).map { it.id }.toSet(),
        )
    }

    @Test
    fun searchResultsKeepFeaturedFirst() = runTest {
        val ids = repo.list("heart", Category.ALL).map { it.id }
        assertEquals("bp-explained", ids.first())
        assertTrue(ids.containsAll(listOf("gentle-exercises", "heart-meals", "sleep-heart")))
    }

    @Test
    fun mentalWellbeingIsEmpty() = runTest {
        assertEquals(emptyList<String>(), repo.list("", Category.MENTAL_WELLBEING).map { it.id })
    }

    @Test
    fun categoryFilters() = runTest {
        assertEquals(listOf("heart-meals", "potassium-foods"), repo.list("", Category.NUTRITION).map { it.id })
        assertEquals(listOf("bp-explained", "bp-at-home"), repo.list("", Category.HEART_HEALTH).map { it.id })
        assertEquals(listOf("potassium-foods"), repo.list("salt", Category.NUTRITION).map { it.id })
        assertEquals(emptyList<String>(), repo.list("potassium", Category.EXERCISE))
    }

    @Test
    fun requiredItemsMatchContract() {
        val byId = MockContent.items.associateBy { it.id }
        with(byId.getValue("bp-explained")) {
            assertEquals(ContentType.ARTICLE, type); assertEquals(Category.HEART_HEALTH, category); assertTrue(featured)
            assertEquals("Your blood pressure numbers, explained", title)
            assertEquals("6 min read · American Heart Association", meta)
            assertEquals("nurse checking blood pressure", imageCaption)
        }
        with(byId.getValue("gentle-exercises")) {
            assertEquals(ContentType.VIDEO, type); assertEquals(Category.EXERCISE, category)
            assertEquals("5 gentle exercises for a stronger heart", title)
            assertEquals("4 min watch · KIRVANA Care Team", meta)
            assertEquals("seated arm raises", imageCaption)
        }
        assertEquals("How to take your blood pressure at home", byId.getValue("bp-at-home").title)
        assertEquals("5 min read", byId.getValue("bp-at-home").meta)
        assertEquals(ContentType.GALLERY, byId.getValue("heart-meals").type)
        assertEquals("A week of heart-healthy meals", byId.getValue("heart-meals").title)
        assertEquals("Swap some salt for potassium-rich foods", byId.getValue("potassium-foods").title)
        assertEquals("A 10-minute walking plan for beginners", byId.getValue("walk-plan").title)
        assertEquals("How sleep affects your heart", byId.getValue("sleep-heart").title)
    }

    @Test
    fun everyItemHasItsDetail() {
        MockContent.items.forEach { item ->
            when (item.type) {
                ContentType.ARTICLE -> assertEquals(item, MockContent.articles.getValue(item.id).item)
                ContentType.VIDEO -> assertEquals(item, MockContent.videos.getValue(item.id).item)
                ContentType.GALLERY -> assertEquals(item, MockContent.galleries.getValue(item.id).item)
            }
        }
        val ids = MockContent.items.map { it.id }.toSet()
        MockContent.articles.values.forEach { a -> assertTrue(a.relatedIds.all { it in ids }) }
    }

    @Test
    fun bpArticleCopyIsVerbatim() = runTest {
        val a = repo.article("bp-explained")
        assertEquals("Blood pressure, explained", a.shortTitle)
        assertEquals(
            "What the top and bottom numbers mean, and when a reading is worth calling your doctor about.",
            a.dek,
        )
        assertEquals("Dr. Priya Raman, MD, FACC", a.reviewer)
        assertEquals("American Heart Association · Sep 2026 · 6 min", a.sourceLine)
        assertEquals("home blood pressure cuff", a.heroCaption)
        assertEquals(
            "A blood pressure reading has two numbers, like 128 over 82. Both tell your doctor how hard your heart is working.",
            a.sections.first().paragraphs.first(),
        )
        val twoNumbers = a.sections.first { it.heading == "What do the two numbers mean?" }
        assertEquals(
            "The top number is the pressure when your heart beats. The bottom number is the pressure when your heart rests between beats.",
            twoNumbers.paragraphs.first(),
        )
        assertEquals("One high reading isn't a diagnosis. What matters is the pattern over a few weeks.", a.pullQuote)
        assertEquals("Dr. Priya Raman, cardiologist", a.pullQuoteBy)
        assertEquals(listOf("bp-at-home"), a.relatedIds)
        assertTrue(a.sections.sumOf { it.paragraphs.size } >= 6)
    }

    @Test
    fun videoCopy() = runTest {
        val v = repo.video("gentle-exercises")
        assertEquals(270, v.durationSec)
        assertEquals("4 min 30 s · KIRVANA Care Team · Reviewed by Dr. Priya Raman", v.metaLine)
        assertEquals(
            "Easy moves you can do from a chair. Stop if you feel chest pain, dizziness or shortness of breath.",
            v.description,
        )
        assertTrue(v.transcript.size >= 8)
        assertTrue(v.transcript.contains(com.example.kirvana.data.model.TranscriptLine(58, "Breathe in through your nose.")))
        assertTrue(v.transcript.contains(com.example.kirvana.data.model.TranscriptLine(72, "Sit tall and raise both arms slowly.")))
        assertEquals(v.transcript.sortedBy { it.atSec }, v.transcript)
        assertTrue(v.transcript.all { it.atSec < v.durationSec })
    }

    @Test
    fun galleryCopy() = runTest {
        val g = repo.gallery("heart-meals")
        assertEquals(8, g.images.size)
        with(g.images[2]) {
            assertEquals("Breakfast: oats with berries", title)
            assertEquals(
                "Oats have fibre that helps lower cholesterol. Add berries for sweetness instead of sugar, and a few walnuts for healthy fats.",
                body,
            )
            assertEquals("KIRVANA Nutrition Team · Reviewed by a registered dietitian", credit)
            assertEquals("oatmeal, berries, walnuts", imageCaption)
        }
        assertEquals(8, g.images.map { it.title }.toSet().size)
    }

    @Test(expected = NoSuchElementException::class)
    fun unknownArticleThrows() = runTest {
        repo.article("nope")
    }
}
