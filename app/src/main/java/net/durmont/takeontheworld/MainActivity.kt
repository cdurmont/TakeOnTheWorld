package net.durmont.takeontheworld

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import net.durmont.takeontheworld.ui.map.MapScreen
import net.durmont.takeontheworld.ui.theme.TakeOnTheWorldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as TakeOnTheWorldApp).countryRepository
        setContent {
            TakeOnTheWorldTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MapScreen(repository, Modifier.padding(innerPadding))
                }
            }
        }
    }
}
