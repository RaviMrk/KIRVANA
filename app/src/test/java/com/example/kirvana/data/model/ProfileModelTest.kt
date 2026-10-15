package com.example.kirvana.data.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Locale

class ProfileModelTest {

    @Test
    fun ageLabelsMatchDesign() {
        assertEquals(
            listOf("Under 40", "40–49", "50–59", "60–69", "70–79", "80 or older"),
            AgeRange.entries.map { it.label },
        )
    }

    @Test
    fun sexLabelsMatchDesign() {
        assertEquals(listOf("Female", "Male", "Intersex", "I'd rather not say"), Sex.entries.map { it.label })
    }

    @Test
    fun languageLabelsMatchDesign() {
        assertEquals(
            listOf("English", "Español · Spanish", "中文 · Chinese", "Tiếng Việt · Vietnamese", "Tagalog", "한국어 · Korean"),
            AppLanguage.entries.map { it.label },
        )
    }

    @Test
    fun languageFromLocale() {
        assertEquals(AppLanguage.ES, AppLanguage.fromLocale(Locale.forLanguageTag("es-MX")))
        assertEquals(AppLanguage.ZH, AppLanguage.fromLocale(Locale.forLanguageTag("zh-Hant-TW")))
        assertEquals(AppLanguage.VI, AppLanguage.fromLocale(Locale.forLanguageTag("vi-VN")))
        assertEquals(AppLanguage.KO, AppLanguage.fromLocale(Locale.KOREA))
        assertEquals(AppLanguage.TL, AppLanguage.fromLocale(Locale.forLanguageTag("fil-PH")))
        assertEquals(AppLanguage.TL, AppLanguage.fromLocale(Locale.forLanguageTag("tl")))
        assertEquals(AppLanguage.EN, AppLanguage.fromLocale(Locale.US))
        assertEquals(AppLanguage.EN, AppLanguage.fromLocale(Locale.FRANCE))
    }

    @Test
    fun displayNamePrefersNickname() {
        assertEquals("Maggie", UserProfile(firstName = "Margaret", nickname = "Maggie").displayName)
        assertEquals("Margaret", UserProfile(firstName = "Margaret", nickname = null).displayName)
        assertEquals("Margaret", UserProfile(firstName = "Margaret", nickname = "   ").displayName)
    }

    @Test
    fun defaultsAreEmptyAndEnglish() {
        val p = UserProfile()
        assertEquals("", p.firstName)
        assertEquals(null, p.ageRange)
        assertEquals(AppLanguage.EN, p.language)
        assertEquals(Consents(hipaaAgreed = false, personalisedTips = false, research = false), Consents())
    }

    @Test
    fun textSizeSteps() {
        assertEquals(listOf(18, 22, 26), TextSize.entries.map { it.bodySp })
        assertEquals(listOf(27, 33, 39), TextSize.entries.map { it.lineSp })
        assertEquals(listOf("Default", "Large", "Extra large"), TextSize.entries.map { it.label })
    }

    @Test
    fun categoryLabels() {
        assertEquals(
            listOf("All", "Heart Health", "Nutrition", "Exercise", "Lifestyle", "Mental Wellbeing"),
            Category.entries.map { it.label },
        )
    }
}
