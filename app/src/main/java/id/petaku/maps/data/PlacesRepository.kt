package id.petaku.maps.data

import com.google.android.gms.maps.model.LatLng
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FindAutocompletePredictionsRequest
import com.google.android.libraries.places.api.net.PlacesClient
import id.petaku.maps.data.model.MapPlace
import id.petaku.maps.data.model.PlaceCategory
import id.petaku.maps.data.model.PlaceSuggestion
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Lapisan data yang membungkus [PlacesClient] Google.
 *
 * Dipakai MapViewModel untuk fitur pencarian tempat:
 * 1. [autocomplete] — saran tempat saat pengguna mengetik.
 * 2. [fetchPlace]   — detail tempat (nama, alamat, koordinat) dari placeId.
 */
class PlacesRepository(private val placesClient: PlacesClient?) {

    /** True bila PlacesClient siap (API key terisi dan klien berhasil dibuat). */
    val isAvailable: Boolean
        get() = placesClient != null

    private val placeFields = listOf(
        Place.Field.ID,
        Place.Field.DISPLAY_NAME,
        Place.Field.FORMATTED_ADDRESS,
        Place.Field.LAT_LNG
    )

    /**
     * Mencari saran tempat berdasarkan query (autocomplete).
     *
     * @throws Exception bila PlacesClient gagal (misal API belum diaktifkan,
     *         kuota habis, atau masalah jaringan) — ditangani di ViewModel.
     * @throws IllegalStateException bila PlacesClient belum diinisialisasi.
     */
    suspend fun autocomplete(query: String): List<PlaceSuggestion> {
        val client = placesClient
            ?: throw IllegalStateException("Places API belum diinisialisasi (MAPS_API_KEY kosong).")

        return suspendCancellableCoroutine { continuation ->
            val request = FindAutocompletePredictionsRequest.builder()
                .setQuery(query)
                .build()

            client.findAutocompletePredictions(request)
                .addOnSuccessListener { response ->
                    val suggestions = response.autocompletePredictions.map { prediction ->
                        PlaceSuggestion(
                            placeId = prediction.placeId,
                            primaryText = prediction.getPrimaryText(null).toString(),
                            secondaryText = prediction.getSecondaryText(null).toString()
                        )
                    }
                    continuation.resume(suggestions)
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
        }
    }

    /**
     * Mengambil detail tempat (nama, alamat, koordinat) dari sebuah placeId.
     *
     * @throws Exception bila permintaan gagal.
     * @throws IllegalStateException bila PlacesClient belum diinisialisasi
     *         atau koordinat tempat tidak tersedia.
     */
    suspend fun fetchPlace(placeId: String): MapPlace {
        val client = placesClient
            ?: throw IllegalStateException("Places API belum diinisialisasi (MAPS_API_KEY kosong).")

        return suspendCancellableCoroutine { continuation ->
            val request = FetchPlaceRequest.builder(placeId, placeFields).build()

            client.fetchPlace(request)
                .addOnSuccessListener { response ->
                    val place = response.place
                    val latLng = place.latLng
                    if (latLng == null) {
                        continuation.resumeWithException(
                            IllegalStateException("Koordinat tempat tidak tersedia.")
                        )
                    } else {
                        continuation.resume(
                            MapPlace(
                                id = place.id ?: placeId,
                                name = place.displayName ?: "Tempat tanpa nama",
                                address = place.formattedAddress ?: "",
                                location = LatLng(latLng.latitude, latLng.longitude),
                                category = PlaceCategory.HASIL_CARI
                            )
                        )
                    }
                }
                .addOnFailureListener { exception ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(exception)
                    }
                }
        }
    }
}
