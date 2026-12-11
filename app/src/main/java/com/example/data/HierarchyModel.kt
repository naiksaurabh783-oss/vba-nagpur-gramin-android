package com.example.data

data class Village(
    val fullName: String,
    val strippedName: String
)

data class GramPanchayat(
    val name: String,
    val strippedName: String,
    val villages: List<Village>
) {
    val villageCount: Int get() = villages.size
}

data class Gan(
    val name: String,
    val gramPanchayats: List<GramPanchayat>
) {
    val gpCount: Int get() = gramPanchayats.size
    val villageCount: Int get() = gramPanchayats.sumOf { it.villageCount }
}

data class Division(
    val name: String,
    val gans: List<Gan>
) {
    val gansCount: Int get() = gans.size
    val gpCount: Int get() = gans.sumOf { it.gpCount }
    val villageCount: Int get() = gans.sumOf { it.villageCount }
}

data class Taluka(
    val name: String,
    val divisions: List<Division>
) {
    val divisionsCount: Int get() = divisions.size
    val gansCount: Int get() = divisions.sumOf { it.gansCount }
    val gpCount: Int get() = divisions.sumOf { it.gpCount }
    val villageCount: Int get() = divisions.sumOf { it.villageCount }
}

data class OverallStats(
    val totalTalukas: Int,
    val totalDivisions: Int,
    val totalGans: Int,
    val totalGps: Int,
    val totalVillages: Int
)

/**
 * Strips the leading number prefix from GP and village names up to the first '.' or '-'.
 * E.g. "१.नक्षी" -> "नक्षी", "२४.अड्याळ (पुनर्वसित)" -> "अड्याळ (पुनर्वसित)".
 */
fun stripLeadingNumber(text: String): String {
    val dotIndex = text.indexOf('.')
    val dashIndex = text.indexOf('-')
    val splitIndex = when {
        dotIndex != -1 && dashIndex != -1 -> minOf(dotIndex, dashIndex)
        dotIndex != -1 -> dotIndex
        dashIndex != -1 -> dashIndex
        else -> -1
    }
    if (splitIndex != -1) {
        val prefix = text.substring(0, splitIndex).trim()
        if (prefix.isNotEmpty() && prefix.all { it.isDigit() || it in '०'..'९' || it.isWhitespace() }) {
            return text.substring(splitIndex + 1).trim()
        }
    }
    return text.trim()
}
