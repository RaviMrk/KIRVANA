package com.example.kirvana.data.model

/** Article body size (S-16c). Applied on top of the system font scale. */
enum class TextSize(val bodySp: Int, val lineSp: Int, val label: String) {
    DEFAULT(18, 27, "Default"),
    LARGE(22, 33, "Large"),
    EXTRA_LARGE(26, 39, "Extra large"),
}
