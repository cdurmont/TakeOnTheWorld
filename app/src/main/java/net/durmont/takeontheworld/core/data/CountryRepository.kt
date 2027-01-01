package net.durmont.takeontheworld.core.data

import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.CountryKey
import net.durmont.takeontheworld.core.geo.CountryName

interface CountryRepository {
    suspend fun countries(): List<Country>

    suspend fun countryNames(): Map<CountryKey, CountryName>
}
