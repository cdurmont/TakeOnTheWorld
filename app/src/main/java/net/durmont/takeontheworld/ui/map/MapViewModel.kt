package net.durmont.takeontheworld.ui.map

import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.durmont.takeontheworld.core.data.CountryRepository
import net.durmont.takeontheworld.core.geo.Country
import net.durmont.takeontheworld.core.geo.CountryKey
import net.durmont.takeontheworld.core.geo.CountryName
import net.durmont.takeontheworld.core.geo.GeoPoint

data class MapUiState(
    /** Null while loading. */
    val paths: Map<Country, Path>? = null,
    val names: Map<CountryKey, CountryName> = emptyMap(),
    val selectedCountry: Country? = null,
    val camera: MapCamera? = null,
)

class MapViewModel(
    private val repository: CountryRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val paths =
                withContext(Dispatchers.Default) {
                    repository.countries().associateWith { it.toPath() }
                }
            val names = repository.countryNames()
            val startCountry = paths.keys.first { it.key.code == DEFAULT_COUNTRY }
            val camera = MapCamera(startCountry.labelPoint.project(), DEFAULT_ZOOM)
            _uiState.update {
                it.copy(paths = paths, names = names, camera = camera)
            }
        }
    }

    fun onTap(point: GeoPoint?) {
        val paths = uiState.value.paths ?: return
        if (point == null) {
            _uiState.update { it.copy(selectedCountry = null) }
            return
        }

        val country = paths.keys.find { it.contains(point) }
        Log.d(TAG, "Tapped country: ${country?.key?.code}")
        _uiState.update { it.copy(selectedCountry = country) }
    }

    fun onTransform(
        centroid: Offset,
        panChange: Offset,
        zoomChange: Float,
        size: Size,
    ) {
        _uiState.update { it.copy(camera = it.camera?.transform(centroid, panChange, zoomChange, size)) }
    }
}

private const val TAG = "MapViewModel"
private const val DEFAULT_COUNTRY = "FRA"
private const val DEFAULT_ZOOM = 11.0f
