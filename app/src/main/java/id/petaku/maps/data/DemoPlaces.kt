package id.petaku.maps.data

import com.google.android.gms.maps.model.LatLng
import id.petaku.maps.data.model.MapPlace
import id.petaku.maps.data.model.PlaceCategory

/**
 * Daftar tempat contoh yang muncul sebagai marker custom saat aplikasi dibuka.
 *
 * Untuk pengembangan lebih lanjut, ganti sumber data ini dengan data asli Anda
 * (Room database, REST API, Firestore, dsb.) — struktur UI tidak perlu berubah
 * karena hanya objek [MapPlace] yang dikonsumsi ViewModel.
 */
object DemoPlaces {

    val all: List<MapPlace> = listOf(
        MapPlace(
            id = "monas",
            name = "Monumen Nasional (Monas)",
            address = "Gambir, Jakarta Pusat",
            location = LatLng(-6.175392, 106.827153),
            category = PlaceCategory.SEJARAH
        ),
        MapPlace(
            id = "kota_tua",
            name = "Museum Fatahillah (Kota Tua)",
            address = "Pinangsia, Jakarta Barat",
            location = LatLng(-6.135195, 106.813302),
            category = PlaceCategory.SEJARAH
        ),
        MapPlace(
            id = "ancol",
            name = "Pantai Carnival Ancol",
            address = "Ancol, Jakarta Utara",
            location = LatLng(-6.121750, 106.837500),
            category = PlaceCategory.WISATA
        ),
        MapPlace(
            id = "sabang",
            name = "Kawasan Kuliner Jalan Sabang",
            address = "Menteng, Jakarta Pusat",
            location = LatLng(-6.192700, 106.824600),
            category = PlaceCategory.KULINER
        ),
        MapPlace(
            id = "blok_m",
            name = "Blok M Square",
            address = "Kebayoran Baru, Jakarta Selatan",
            location = LatLng(-6.244000, 106.799700),
            category = PlaceCategory.BELANJA
        ),
        MapPlace(
            id = "tmii",
            name = "Taman Mini Indonesia Indah",
            address = "Cipayung, Jakarta Timur",
            location = LatLng(-6.302500, 106.895200),
            category = PlaceCategory.WISATA
        )
    )
}
