package com.example.kirvana.feature.permissions

enum class ConsentItem(val routeArg: String, val title: String) {
    HIPAA("hipaa", "HIPAA Authorization"),
    TIPS("tips", "Personalised tips"),
    RESEARCH("research", "Anonymised research");

    companion object {
        fun fromRouteArg(arg: String?): ConsentItem = entries.firstOrNull { it.routeArg == arg } ?: HIPAA
    }
}
