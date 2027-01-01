package net.durmont.takeontheworld.ui.map

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import net.durmont.takeontheworld.R
import net.durmont.takeontheworld.core.data.CountryRepository
import net.durmont.takeontheworld.core.geo.Language

@Composable
fun MapScreen(
    repository: CountryRepository,
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = viewModel { MapViewModel(repository) },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val language = Language.fromCode(stringResource(R.string.names_lang))
    val selectedCountry = uiState.selectedCountry

    val loadedPaths = uiState.paths
    val camera = uiState.camera
    if (loadedPaths == null || camera == null) {
        CircularProgressIndicator(modifier)
    } else {
        WorldMap(
            camera = camera,
            countryMap = loadedPaths,
            selectedCountry = selectedCountry,
            selectedName = selectedCountry?.let { uiState.names[it.key]?.inLanguage(language) },
            onTap = viewModel::onTap,
            onTransform = viewModel::onTransform,
            modifier = modifier,
        )
    }
}
