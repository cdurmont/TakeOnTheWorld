package net.durmont.takeontheworld.core.data

import net.durmont.takeontheworld.core.geo.Country

interface CountryRepository {
    suspend fun countries(): List<Country>
}
