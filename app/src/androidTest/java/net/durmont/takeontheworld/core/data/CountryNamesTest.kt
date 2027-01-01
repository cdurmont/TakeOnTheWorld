package net.durmont.takeontheworld.core.data

import android.content.Context
import android.content.res.Configuration
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import net.durmont.takeontheworld.R
import net.durmont.takeontheworld.core.geo.CountryKey
import net.durmont.takeontheworld.core.geo.CountryName
import net.durmont.takeontheworld.core.geo.Language
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/** Instrumented: reading geo.db and picking resources by locale both need Android. */
@RunWith(AndroidJUnit4::class)
class CountryNamesTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun everyCountryHasItsNames() {
        val repository = GeoDbCountryRepository(context)
        val (countries, names) = runBlocking { repository.countries() to repository.countryNames() }

        assertEquals(countries.map { it.key }.toSet(), names.keys)
        assertEquals(CountryName(english = "China", french = "Chine"), names[CountryKey("CHN")])
    }

    @Test
    fun namesFollowTheLanguageOfTheTexts() {
        assertEquals(Language.FRENCH, namesLanguage(Locale.FRANCE))
        assertEquals(Language.ENGLISH, namesLanguage(Locale.UK))
        assertEquals("English is the default", Language.ENGLISH, namesLanguage(Locale.GERMANY))
    }

    private fun namesLanguage(locale: Locale): Language {
        val configuration = Configuration(context.resources.configuration).apply { setLocale(locale) }
        return Language.fromCode(context.createConfigurationContext(configuration).getString(R.string.names_lang))
    }
}
