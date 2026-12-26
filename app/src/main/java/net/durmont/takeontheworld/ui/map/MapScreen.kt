package net.durmont.takeontheworld.ui.map

import android.util.Log
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.durmont.takeontheworld.core.data.CountryRepository
import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.GeoPoint

private const val TAG = "MapScreen"

@Composable
fun MapScreen(
    repository: CountryRepository,
    modifier: Modifier = Modifier,
) {
    var paths by remember { mutableStateOf<Map<Country, Path>?>(null) }
    var selectedCountry by remember { mutableStateOf<Country?>(null) }

    LaunchedEffect(repository) {
        paths =
            withContext(Dispatchers.Default) {
                repository.countries().associateWith { it.toPath() }
            }
    }

    val loadedPaths = paths
    if (loadedPaths == null) {
        CircularProgressIndicator(modifier)
    } else {
        WorldMap(
            countryMap = loadedPaths,
            selectedCountry = selectedCountry,
            onTap = { selectedCountry = findCountry(loadedPaths.keys, it) },
            modifier = modifier,
        )
    }
}

private fun findCountry(
    countries: Collection<Country>,
    geoPoint: GeoPoint?,
): Country? {
    if (geoPoint == null) return null

    val country = countries.find { it.contains(geoPoint) }
    Log.d(TAG, "Tapped country: ${country?.key?.code}")
    return country
}
