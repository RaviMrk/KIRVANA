package com.example.kirvana.data.model

import java.util.Locale

enum class AgeRange(val label: String) {
    UNDER_40("Under 40"),
    AGE_40_49("40–49"),
    AGE_50_59("50–59"),
    AGE_60_69("60–69"),
    AGE_70_79("70–79"),
    AGE_80_PLUS("80 or older"),
}

enum class Sex(val label: String) {
    FEMALE("Female"),
    MALE("Male"),
    INTERSEX("Intersex"),
    NOT_SAID("I'd rather not say"),
}

enum class AppLanguage(val tag: String, val label: String) {
    EN("en", "English"),
    ES("es", "Español · Spanish"),
    ZH("zh", "中文 · Chinese"),
    VI("vi", "Tiếng Việt · Vietnamese"),
    TL("tl", "Tagalog"),
    KO("ko", "한국어 · Korean");

    companion object {
        /** Device locale → preselected language (S-10d). Filipino ("fil") maps to Tagalog. */
        fun fromLocale(locale: Locale): AppLanguage {
            val language = locale.language.lowercase(Locale.ROOT)
            if (language == "fil" || language == "tl") return TL
            return entries.firstOrNull { it.tag == language } ?: EN
        }
    }
}

data class UserProfile(
    val firstName: String = "",
    val lastName: String = "",
    val nickname: String? = null,
    val ageRange: AgeRange? = null,
    val sex: Sex? = null,
    val language: AppLanguage = AppLanguage.EN,
) {
    /** "You're all set, {nickname}" — falls back to first name. */
    val displayName: String get() = nickname?.takeIf { it.isNotBlank() } ?: firstName
}

data class Consents(
    val hipaaAgreed: Boolean = false,
    val personalisedTips: Boolean = false,
    val research: Boolean = false,
)
