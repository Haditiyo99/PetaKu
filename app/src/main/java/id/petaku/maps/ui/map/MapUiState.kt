package id.petaku.maps.ui.map

import com.google.android.gms.maps.model.LatLng
import id.petaku.maps.data.DemoPlaces
import id.petaku.maps.data.model.MapPlace
import id.petaku.maps.data.model.MapTypeOption
import id.petaku.maps.data.model.PlaceSuggestion

/**
 * Titik kamera default: Monas, Jakarta Pusat.
 * Dipakai sebelum lokasi pengguna berhasil dideteksi.
 */
val DEFAULT_CAMERA_TARGET = LatLng(-6.175392, 106.827153)

/** Zoom kamera standar aplikasi. */
const val DEFAULT_CAMERA_ZOOM = 15f

/**
 * Seluruh state UI layar peta dalam satu data class.
 *
 * Prinsip MVVM: MapScreen hanya "membaca" state ini dan meneruskan
 * interaksi pengguna ke [MapViewModel]; tidak ada logika di UI.
 */
data class MapUiState(
    // ---- Izin & lokasi pengguna ----
    val hasLocationPermission: Boolean = false,
    val userLocation: LatLng? = null,

    // ---- Kamera ----
    // Target kamera berikutnya + token pemicu animasi di UI.
    // UI mengamati cameraToken; tiap perubahan = perintah animasi kamera baru.
    val pendingCameraTarget: LatLng? = null,
    val cameraToken: Int = 0,

    // ---- Jenis peta ----
    val mapType: MapTypeOption = MapTypeOption.NORMAL,

    // ---- Marker ----
    val demoPlaces: List<MapPlace> = DemoPlaces.all,
    val searchResults: List<MapPlace> = emptyList(),
    val selectedPlace: MapPlace? = null,

    // ---- Pencarian tempat ----
    val searchQuery: String = "",
    val suggestions: List<PlaceSuggestion> = emptyList(),
    val isSearching: Boolean = false,
    val searchErrorMessage: String? = null,

    // ---- Status konfigurasi ----
    val isApiConfigured: Boolean = true,

    // ---- Pemicu dialog izin ulang (dari tombol lokasi) ----
    val permissionRequestToken: Int = 0
) {
    /** Semua marker yang ditampilkan: hasil pencarian + tempat contoh. */
    val allMarkers: List<MapPlace>
        get() = searchResults + demoPlaces
}
