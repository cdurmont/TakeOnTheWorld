package net.durmont.takeontheworld.ui.map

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

@Composable
fun MapScreen(
    repository: CountryRepository,
    modifier: Modifier = Modifier,
) {
    var paths by remember { mutableStateOf<List<Path>?>(null) }

    LaunchedEffect(repository) {
        paths =
            withContext(Dispatchers.Default) {
                repository.countries().map { it.toPath() }
            }
    }

    val loadedPaths = paths
    if (loadedPaths == null) {
        CircularProgressIndicator(modifier)
    } else {
        WorldMap(loadedPaths, modifier)
    }
}
