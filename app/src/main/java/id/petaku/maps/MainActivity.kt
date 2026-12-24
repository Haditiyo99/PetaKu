package id.petaku.maps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import id.petaku.maps.ui.map.MapScreen
import id.petaku.maps.ui.theme.PetaKuTheme

/**
 * Activity utama aplikasi.
 *
 * Layar utama = Google Maps (MapScreen) penuh satu layar, tanpa layout XML
 * karena seluruh UI dibangun dengan Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PetaKuTheme {
                MapScreen()
            }
        }
    }
}
