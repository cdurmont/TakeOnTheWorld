package net.durmont.takeontheworld.core.geo

/** Natural Earth `TYPE` attribute. [label] is the exact value found in the source data. */
enum class CountryType(
    val label: String,
) {
    COUNTRY("Country"),
    DEPENDENCY("Dependency"),
    DISPUTED("Disputed"),
    INDETERMINATE("Indeterminate"),
    SOVEREIGN("Sovereign country"),
    SOVEREIGNTY("Sovereignty"),
    ;

    companion object {
        /** Fails on an unknown value: a new Natural Earth type must be handled explicitly. */
        fun fromNaturalEarth(label: String): CountryType =
            entries.firstOrNull { it.label == label }
                ?: throw IllegalArgumentException("Unknown Natural Earth TYPE: \"$label\"")
    }
}
