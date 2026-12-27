package net.durmont.takeontheworld.geodata

/** The 193 UN members, plus Vatican, Palestine, Kosovo and Taiwan. */
const val QUIZ_COUNTRY_COUNT = 197

/** Territories and special cases: drawn on the map, never asked in the quiz. */
val NOT_IN_QUIZ: Set<String> =
    """
    ABW AIA ALD ASM ATA ATC ATF BLM BMU COK CUW CYM CYN FLK FRO
    GGY GRL GUM HKG HMD IMN IOA IOT JEY KAS MAC MAF MNP MSR NCL
    NFK NIU PCN PRI PYF SAH SGS SHN SOL SPM SXM TCA VGB VIR WLF
    """.trim().split(Regex("\\s+")).toSet()

/** Replaces a Natural Earth name. Null keeps the original one. */
class NameFix(
    val fr: String? = null,
    val en: String? = null,
)

val NAME_FIXES: Map<String, NameFix> =
    mapOf(
        "CHN" to NameFix(fr = "Chine", en = "China"),
        "FSM" to NameFix(fr = "Micronésie", en = "Micronesia"),
        "USA" to NameFix(en = "United States"),
        "VAT" to NameFix(fr = "Vatican"),
        "VNM" to NameFix(fr = "Vietnam"),
    )
