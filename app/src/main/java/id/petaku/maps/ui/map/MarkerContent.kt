package id.petaku.maps.ui.map

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import id.petaku.maps.data.model.MapPlace
import id.petaku.maps.ui.components.categoryColor
import id.petaku.maps.ui.components.categoryIcon

/**
 * Pin marker custom yang dirender langsung oleh Compose
 * (com.google.maps.android.compose.MarkerComposable).
 *
 * Bentuk: lingkaran berisi ikon kategori + ujung pin (belah ketupat kecil).
 * Warna mengikuti kategori tempat, sehingga pengguna bisa membedakan
 * jenis lokasi sekilas tanpa membuka info.
 */
@Composable
fun CustomMarkerContent(place: MapPlace) {
    val color = categoryColor(place.category)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {

        // Kepala pin: lingkaran berisi ikon kategori
        Box(
            modifier = Modifier
                .size(36.dp)
                .shadow(elevation = 4.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(color)
                .border(width = 2.dp, color = Color.White, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = categoryIcon(place.category),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // Ujung pin: belah ketupat kecil menunjuk titik lokasi
        Box(
            modifier = Modifier
                .offset(y = (-3).dp)
                .graphicsLayer(rotationZ = 45f)
                .size(10.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
    }
}
