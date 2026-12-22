package net.durmont.takeontheworld

import android.app.Application
import net.durmont.takeontheworld.core.data.CountryRepository
import net.durmont.takeontheworld.core.data.GeoDbCountryRepository

class TakeOnTheWorldApp : Application() {
    val countryRepository: CountryRepository by lazy { GeoDbCountryRepository(this) }
}
