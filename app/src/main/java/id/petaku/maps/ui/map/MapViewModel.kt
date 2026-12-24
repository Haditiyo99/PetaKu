package id.petaku.maps.ui.map

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.tasks.CancellationTokenSource
import id.petaku.maps.PetaKuApplication
import id.petaku.maps.data.PlacesRepository
import id.petaku.maps.data.model.MapPlace
import id.petaku.maps.data.model.MapTypeOption
import id.petaku.maps.data.model.PlaceSuggestion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel layar peta (pola MVVM).
 *
 * Bertanggung jawab atas:
 * - izin lokasi & deteksi posisi pengguna (FusedLocationProviderClient),
 * - perintah animasi kamera,
 * - pergantian jenis peta,
 * - pencarian tempat via Places API (dengan debounce 300 ms).
 *
 * UI (MapScreen) hanya mengobservasi [uiState] dan memanggil fungsi publik.
 */
class MapViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlacesRepository((application as? PetaKuApplication)?.placesClient)

    private val _uiState = MutableStateFlow(MapUiState(isApiConfigured = repository.isAvailable))
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var firstLocationFixApplied = false

    // ==========================================================================
    // Izin lokasi & posisi pengguna
    // ==========================================================================

    /** Dipanggil UI setelah dialog izin lokasi ditutup. */
    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(hasLocationPermission = granted) }
        if (granted) {
            // Saat aplikasi baru dibuka: kamera otomatis mengikuti lokasi pengguna.
            fetchUserLocation(moveCamera = !firstLocationFixApplied)
        }
    }

    /** Dipanggil ketika tombol floating "lokasi saya" ditekan. */
    fun onMyLocationClicked() {
        if (_uiState.value.hasLocationPermission) {
            fetchUserLocation(moveCamera = true)
        } else {
            // Minta izin lewat UI: UI mengamati token ini lalu meluncurkan dialog.
            _uiState.update { it.copy(permissionRequestToken = it.permissionRequestToken + 1) }
        }
    }

    /**
     * Mengambil lokasi terakhir perangkat; bila tidak ada (misal GPS lama
     * tidak dipakai), minta lokasi baru dengan [requestFreshLocation].
     */
    private fun fetchUserLocation(moveCamera: Boolean) {
        if (!_uiState.value.hasLocationPermission) return

        val fusedClient = getFusedClient()
        fusedClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    handleLocationFound(location.latitude, location.longitude, moveCamera)
                } else {
                    requestFreshLocation(fusedClient, moveCamera)
                }
            }
            .addOnFailureListener {
                requestFreshLocation(fusedClient, moveCamera)
            }
    }

    /** Meminta posisi baru secara langsung (prioritas akurasi tinggi). */
    private fun requestFreshLocation(fusedClient: FusedLocationProviderClient, moveCamera: Boolean) {
        val request = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setDurationMillis(10_000L) // maksimal 10 detik
            .build()

        fusedClient.getCurrentLocation(request, CancellationTokenSource().token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    handleLocationFound(location.latitude, location.longitude, moveCamera)
                }
            }
        // Kegagalan dibiarkan senyap: kamera tetap di posisi default,
        // pengguna bisa mencoba lagi lewat tombol lokasi.
    }

    /** Simpan lokasi ke state dan (opsional) perintahkan animasi kamera. */
    private fun handleLocationFound(latitude: Double, longitude: Double, moveCamera: Boolean) {
        val latLng = LatLng(latitude, longitude)
        val shouldMoveCamera = moveCamera || !firstLocationFixApplied
        firstLocationFixApplied = true

        _uiState.update { current ->
            current.copy(
                userLocation = latLng,
                pendingCameraTarget = if (shouldMoveCamera) latLng else current.pendingCameraTarget,
                cameraToken = if (shouldMoveCamera) current.cameraToken + 1 else current.cameraToken
            )
        }
    }

    private fun getFusedClient(): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(getApplication<Application>())

    // ==========================================================================
    // Jenis peta
    // ==========================================================================

    fun onMapTypeChanged(option: MapTypeOption) {
        _uiState.update { it.copy(mapType = option) }
    }

    // ==========================================================================
    // Pencarian tempat (Places API)
    // ==========================================================================

    /**
     * Dipanggil tiap kali teks di kolom pencarian berubah.
     * Menggunakan debounce 300 ms agar tidak memanggil API tiap huruf.
     */
    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query, searchErrorMessage = null) }
        searchJob?.cancel()

        val trimmed = query.trim()
        if (trimmed.length < MIN_QUERY_LENGTH) {
            _uiState.update { it.copy(suggestions = emptyList(), isSearching = false) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS)
            try {
                _uiState.update { it.copy(isSearching = true) }
                val results = repository.autocomplete(trimmed)
                _uiState.update { it.copy(suggestions = results, isSearching = false) }
            } catch (e: Exception) {
                _uiState.update { current ->
                    current.copy(
                        isSearching = false,
                        suggestions = emptyList(),
                        searchErrorMessage = "Pencarian gagal: ${e.message ?: "kesalahan tidak diketahui"}"
                    )
                }
            }
        }
    }

    /** Pengguna memilih salah satu saran: ambil detail tempat, tambah marker, pindah kamera. */
    fun onSuggestionClicked(suggestion: PlaceSuggestion) {
        searchJob?.cancel()
        _uiState.update { it.copy(isSearching = true, suggestions = emptyList(), searchErrorMessage = null) }

        viewModelScope.launch {
            try {
                val place = repository.fetchPlace(suggestion.placeId)
                _uiState.update { current ->
                    current.copy(
                        isSearching = false,
                        searchQuery = place.name,
                        searchResults = current.searchResults.filterNot { it.id == place.id } + place,
                        selectedPlace = place,
                        pendingCameraTarget = place.location,
                        cameraToken = current.cameraToken + 1
                    )
                }
            } catch (e: Exception) {
                _uiState.update { current ->
                    current.copy(
                        isSearching = false,
                        searchErrorMessage = "Gagal memuat tempat: ${e.message ?: "kesalahan tidak diketahui"}"
                    )
                }
            }
        }
    }

    // ==========================================================================
    // Interaksi marker & peta
    // ==========================================================================

    /** Pengguna menekan marker: tampilkan kartu detail tempat. */
    fun onPlaceSelected(place: MapPlace) {
        _uiState.update { it.copy(selectedPlace = place) }
    }

    fun onPlaceCardDismissed() {
        _uiState.update { it.copy(selectedPlace = null) }
    }

    /** Peta diklik: tutup kartu detail dan daftar saran pencarian. */
    fun onMapClicked() {
        _uiState.update { it.copy(selectedPlace = null, suggestions = emptyList()) }
    }

    /** Dipanggil UI setelah animasi kamera dijalankan, agar tidak berulang. */
    fun onCameraHandled() {
        _uiState.update { it.copy(pendingCameraTarget = null) }
    }

    companion object {
        private const val MIN_QUERY_LENGTH = 3
        private const val SEARCH_DEBOUNCE_MS = 300L
    }
}
