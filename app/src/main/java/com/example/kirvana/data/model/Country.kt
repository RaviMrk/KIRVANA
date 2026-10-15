package com.example.kirvana.data.model

data class Country(val iso: String, val name: String, val dialCode: String) {
    /** Shown in the phone field: text, not a flag (S-07a) — e.g. "US +1". */
    val short: String get() = "$iso $dialCode"
}

object Countries {
    val all: List<Country> = listOf(
        // Designed order (S-07b): US pinned first, then most likely for the audience.
        Country("US", "United States", "+1"),
        Country("PR", "Puerto Rico", "+1"),
        Country("CA", "Canada", "+1"),
        Country("MX", "Mexico", "+52"),
        Country("PH", "Philippines", "+63"),
        Country("IN", "India", "+91"),
        Country("GB", "United Kingdom", "+44"),
        Country("VN", "Vietnam", "+84"),
        // The rest, alphabetical by name.
        Country("AU", "Australia", "+61"),
        Country("BR", "Brazil", "+55"),
        Country("CN", "China", "+86"),
        Country("CO", "Colombia", "+57"),
        Country("DO", "Dominican Republic", "+1"),
        Country("SV", "El Salvador", "+503"),
        Country("FR", "France", "+33"),
        Country("DE", "Germany", "+49"),
        Country("GT", "Guatemala", "+502"),
        Country("HT", "Haiti", "+509"),
        Country("JM", "Jamaica", "+1"),
        Country("JP", "Japan", "+81"),
        Country("NG", "Nigeria", "+234"),
        Country("KR", "South Korea", "+82"),
    )
}
