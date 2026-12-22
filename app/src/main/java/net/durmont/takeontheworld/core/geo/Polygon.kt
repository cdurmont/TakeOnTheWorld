package net.durmont.takeontheworld.core.geo

/** One piece of land: an [exterior] ring, minus its [holes] (e.g. Lesotho inside South Africa). */
data class Polygon(
    val exterior: Ring,
    val holes: List<Ring> = emptyList(),
)
