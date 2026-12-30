package io.github.achmalearning.scootercompanion.domain

/**
 * Verified Moroccan Driving Licence (Permis) & Two-Wheeler Road-Law Catalog, ported from v2.
 *
 * Sources:
 * - Law 52-05 relating to the Highway Code, as amended by Law 116.14
 *   (Dahir 1.16.106, BO n° 6490 — 11 August 2016).
 * - Ministry of Equipment, Transport, Logistics & Water —
 *   "Guide de l'enseignant de la conduite des motocycles" (30 pedagogical cards).
 */
data class LicenceCategoryRule(
    val code: String,
    val minAge: Int,
    val probationYears: Int,
    val probationPoints: Int,
    val practicalTestExempt: Boolean = false,
    val grants: List<String> = emptyList(),
    val articleRef: String
)

data class FineTierRule(
    val degree: Int,
    val standardMad: Int,
    val immediate24hMad: Int,
    val within15DaysMad: Int,
    val courtRangeMad: String,
    val articleRef: String
)

data class PointDeductionRule(
    val id: String,
    val points: Int,
    val refNumber: String,
    val isMisdemeanor: Boolean = false
)

data class StoppingEstimate(
    val speedKmh: Int,
    val reactionMeters: Int,
    val dryBrakingMeters: Int,
    val dryTotalMeters: Int,
    val wetTotalMeters: Int
)

object DrivingLicenceCatalog {
    const val AUTOROUTE_MIN_CC = 125
    const val AUTOROUTE_MIN_SPEED_KMH = 60
    const val MAX_POINTS_PROBATION = 20
    const val MAX_POINTS_FULL = 30

    /**
     * Maps engine displacement to the minimum Moroccan driving licence category:
     * - ≤50 cc → AM (moped / cyclomoteur)
     * - 51–125 cc → A1 (light motorcycle)
     * - >125 cc → A (all motorcycles)
     */
    fun recommendedCategoryForCc(engineCc: Int?): String? {
        if (engineCc == null || engineCc <= 0) return null
        return when {
            engineCc <= 50 -> "AM"
            engineCc <= 125 -> "A1"
            else -> "A"
        }
    }

    val categories: List<LicenceCategoryRule> = listOf(
        LicenceCategoryRule("AM", minAge = 14, probationYears = 0, probationPoints = 0, practicalTestExempt = true, articleRef = "Art. 7, 8, 10, 11"),
        LicenceCategoryRule("A1", minAge = 16, probationYears = 2, probationPoints = 20, grants = listOf("AM"), articleRef = "Art. 7, 8, 11, 23"),
        LicenceCategoryRule("A", minAge = 18, probationYears = 2, probationPoints = 20, grants = listOf("A1", "AM"), articleRef = "Art. 7, 8, 11, 23"),
        LicenceCategoryRule("B", minAge = 18, probationYears = 2, probationPoints = 20, grants = listOf("AM"), articleRef = "Art. 7, 8.4")
    )

    val fineTiers: List<FineTierRule> = listOf(
        FineTierRule(1, standardMad = 700, immediate24hMad = 400, within15DaysMad = 500, courtRangeMad = "700–1,400 MAD", articleRef = "Art. 184 & 219"),
        FineTierRule(2, standardMad = 500, immediate24hMad = 300, within15DaysMad = 350, courtRangeMad = "500–1,000 MAD", articleRef = "Art. 185 & 219"),
        FineTierRule(3, standardMad = 300, immediate24hMad = 150, within15DaysMad = 200, courtRangeMad = "300–600 MAD", articleRef = "Art. 186 & 219")
    )

    val pointDeductions: List<PointDeductionRule> = listOf(
        PointDeductionRule("dui", points = 6, refNumber = "#07", isMisdemeanor = true),
        PointDeductionRule("speed_50", points = 6, refNumber = "#15", isMisdemeanor = true),
        PointDeductionRule("red_light", points = 4, refNumber = "#19"),
        PointDeductionRule("wrong_way", points = 4, refNumber = "#21"),
        PointDeductionRule("night_no_lights", points = 3, refNumber = "#24"),
        PointDeductionRule("no_helmet", points = 2, refNumber = "#29"),
        PointDeductionRule("phone", points = 1, refNumber = "#32")
    )

    /**
     * Stopping distance formula from Ministry Pedagogical Cards 17 & 18:
     * - Reaction (1 s): (speed / 10) × 3 m
     * - Total dry stopping ≈ (speed / 10)² m
     * - Wet total ≈ dry × 1.65
     */
    fun estimateStoppingDistance(speedKmh: Int): StoppingEstimate {
        val v = speedKmh.coerceIn(10, 140)
        val tens = v / 10.0
        val reaction = (tens * 3.0).toInt().coerceAtLeast(1)
        val dryTotal = (tens * tens).toInt().coerceAtLeast(reaction + 1)
        val dryBrake = (dryTotal - reaction).coerceAtLeast(1)
        val wetTotal = (dryTotal * 1.65).toInt()
        return StoppingEstimate(v, reaction, dryBrake, dryTotal, wetTotal)
    }
}
