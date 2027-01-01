package net.durmont.takeontheworld.core.geo

/** Languages of the app. [code] is also the value of the `names_lang` string resource. */
enum class Language(
    val code: String,
) {
    ENGLISH("en"),
    FRENCH("fr"),
    ;

    companion object {
        fun fromCode(code: String): Language =
            entries.firstOrNull { it.code == code }
                ?: throw IllegalArgumentException("Unknown language: \"$code\"")
    }
}

/** The name of a country in every language of the app: changing the language needs no reload. */
data class CountryName(
    val english: String,
    val french: String,
) {
    fun inLanguage(language: Language): String =
        when (language) {
            Language.ENGLISH -> english
            Language.FRENCH -> french
        }
}
