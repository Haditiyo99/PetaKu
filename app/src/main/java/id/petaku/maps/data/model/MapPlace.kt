package id.petaku.maps.data.model

import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng

/**
 * Kategori tempat: menentukan warna & ikon pada marker custom.
 */
enum class PlaceCategory(val label: String) {
    WISATA("Wisata"),
    KULINER("Kuliner"),
    SEJARAH("Sejarah"),
    BELANJA("Belanja"),
    HASIL_CARI("Hasil pencarian")
}

/**
 * Model data tempat yang ditampilkan sebagai marker di peta.
 */
data class MapPlace(
    val id: String,
    val name: String,
    val address: String,
    val location: LatLng,
    val category: PlaceCategory
)

/**
 * Saran hasil autocomplete dari Places API.
 */
data class PlaceSuggestion(
    val placeId: String,
    val primaryText: String,
    val secondaryText: String
)

/**
 * Pilihan jenis peta untuk chip di bagian bawah layar.
 * Nilai [gmsType] mengikuti konstanta com.google.android.gms.maps.GoogleMap.
 */
enum class MapTypeOption(val label: String, val gmsType: Int) {
    NORMAL("Normal", GoogleMap.MAP_TYPE_NORMAL),
    SATELLITE("Satelit", GoogleMap.MAP_TYPE_SATELLITE),
    TERRAIN("Terrain", GoogleMap.MAP_TYPE_TERRAIN),
    HYBRID("Hybrid", GoogleMap.MAP_TYPE_HYBRID)
}
