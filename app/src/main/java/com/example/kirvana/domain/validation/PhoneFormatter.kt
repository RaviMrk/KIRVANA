package com.example.kirvana.domain.validation

object PhoneFormatter {

    private const val US_LENGTH = 10

    /**
     * Keeps only digits (any script, normalised to ASCII) and caps at [max].
     * For US numbers (max = 10) a pasted 11-digit number starting with the
     * country code 1, like "+1 (555) 012-3456", drops that leading 1.
     */
    fun digits(input: String, max: Int = US_LENGTH): String {
        val all = buildString {
            input.forEach { c ->
                val d = Character.digit(c, 10)
                if (d >= 0) append('0' + d)
            }
        }
        val national = if (max == US_LENGTH && all.length == US_LENGTH + 1 && all.startsWith('1')) {
            all.drop(1)
        } else {
            all
        }
        return national.take(max)
    }

    /** Progressive US display: "5"→"(5", "5550"→"(555) 0", "5550123456"→"(555) 012-3456". */
    fun formatUs(digits: String): String {
        val d = digits.filter { it in '0'..'9' }.take(US_LENGTH)
        return when {
            d.isEmpty() -> ""
            d.length <= 3 -> "($d"
            d.length <= 6 -> "(${d.substring(0, 3)}) ${d.substring(3)}"
            else -> "(${d.substring(0, 3)}) ${d.substring(3, 6)}-${d.substring(6)}"
        }
    }

    fun isComplete(digits: String): Boolean =
        digits.length == US_LENGTH && digits.all { it in '0'..'9' }
}
