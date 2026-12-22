package net.durmont.takeontheworld.core.geo

/** Natural Earth `ADM0_A3`: three uppercase letters, always present. Identifies a country. */
@JvmInline
value class CountryKey(
    val code: String,
) {
    init {
        require(code.isUppercaseLetters(length = 3)) { "Invalid ADM0_A3 code: \"$code\"" }
    }
}

/**
 * Natural Earth `ISO_A2_EH`: two uppercase letters. Countries without an ISO code
 * (`-99` in the source) have no [IsoCode] at all, see [Country.isoCode].
 */
@JvmInline
value class IsoCode(
    val code: String,
) {
    init {
        require(code.isUppercaseLetters(length = 2)) { "Invalid ISO_A2_EH code: \"$code\"" }
    }
}

private fun String.isUppercaseLetters(length: Int): Boolean = this.length == length && all { it in 'A'..'Z' }
