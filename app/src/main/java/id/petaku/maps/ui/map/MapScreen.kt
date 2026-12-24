package id.petaku.maps.ui.map

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import id.petaku.maps.data.model.MapPlace
import id.petaku.maps.ui.components.MapTypeChips
import id.petaku.maps.ui.components.PlaceInfoCard
import id.petaku.maps.ui.components.SearchBarWithSuggestions

/**
 * LAYAR UTAMA APLIKASI — Google Maps penuh satu layar.
 *
 * Susunan (dari belakang ke depan):
 * 1. GoogleMap        : peta + marker custom
 * 2. SearchBar        : pencarian tempat (Places API) di atas
 * 3. PlaceInfoCard    : kartu detail tempat yang dipilih, di bawah
 * 4. MapTypeChips     : chip Normal/Satelit/Terrain/Hybrid di bawah
 * 5. FloatingActionButton : tombol "lokasi saya" di kanan bawah
 */
@Composable
fun MapScreen(viewModel: MapViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // ---- Kamera peta ----
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(DEFAULT_CAMERA_TARGET, DEFAULT_CAMERA_ZOOM)
    }

    // ---- Peluncur dialog izin lokasi ----
    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        viewModel.onPermissionResult(
            granted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        )
    }

    // Minta izin saat layar pertama kali dibuka
    LaunchedEffect(Unit) {
        permissionLauncher.launch(locationPermissions)
    }
    // Minta ulang izin ketika tombol lokasi ditekan sebelum izin diberikan
    LaunchedEffect(uiState.permissionRequestToken) {
        if (uiState.permissionRequestToken > 0) {
            permissionLauncher.launch(locationPermissions)
        }
    }
    // Animasikan kamera ke target terbaru (lokasi pengguna / hasil pencarian)
    LaunchedEffect(uiState.cameraToken) {
        val target = uiState.pendingCameraTarget ?: return@LaunchedEffect
        cameraPositionState.animate(
            CameraUpdateFactory.newCameraPosition(
                CameraPosition.fromLatLngZoom(target, DEFAULT_CAMERA_ZOOM)
            )
        )
        viewModel.onCameraHandled()
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // =====================================================
        // Peta
        // =====================================================
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = uiState.hasLocationPermission,
                mapType = uiState.mapType.gmsType
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false, // pakai tombol custom di bawah
                compassEnabled = true
            ),
            onMapClick = { viewModel.onMapClicked() }
        ) {
            uiState.allMarkers.forEach { place ->
                MarkerComposable(
                    keys = arrayOf(place.id),
                    state = rememberMarkerState(key = place.id, position = place.location),
                    title = place.name,
                    snippet = place.address,
                    onClick = {
                        viewModel.onPlaceSelected(place)
                        true // konsumsi event: tampilkan kartu, bukan info window bawaan
                    }
                ) {
                    CustomMarkerContent(place)
                }
            }
        }

        // =====================================================
        // Pencarian tempat (atas)
        // =====================================================
        SearchBarWithSuggestions(
            query = uiState.searchQuery,
            suggestions = uiState.suggestions,
            isSearching = uiState.isSearching,
            errorMessage = uiState.searchErrorMessage,
            apiConfigured = uiState.isApiConfigured,
            onQueryChanged = viewModel::onSearchQueryChanged,
            onSuggestionClicked = viewModel::onSuggestionClicked,
            onClearClicked = { viewModel.onSearchQueryChanged("") },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )

        // =====================================================
        // Tombol "lokasi saya" (kanan bawah)
        // =====================================================
        val fabBottomPadding = if (uiState.selectedPlace != null) 210.dp else 120.dp
        FloatingActionButton(
            onClick = viewModel::onMyLocationClicked,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 16.dp, bottom = fabBottomPadding),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                imageVector = Icons.Filled.MyLocation,
                contentDescription = "Pindahkan kamera ke lokasi saya"
            )
        }

        // =====================================================
        // Kartu detail tempat terpilih (bawah)
        // =====================================================
        uiState.selectedPlace?.let { place ->
            PlaceInfoCard(
                place = place,
                onDismiss = viewModel::onPlaceCardDismissed,
                onOpenRoute = { openRouteInGoogleMaps(context, place) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, bottom = 120.dp)
                    .fillMaxWidth()
            )
        }

        // =====================================================
        // Chip jenis peta (paling bawah, di tengah)
        // =====================================================
        MapTypeChips(
            selected = uiState.mapType,
            onSelect = viewModel::onMapTypeChanged,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        )
    }
}

/**
 * Membuka aplikasi Google Maps dengan navigasi menuju tempat terpilih.
 * Bila Google Maps tidak terpasang, dibuka dengan intent geo: generik.
 */
private fun openRouteInGoogleMaps(context: Context, place: MapPlace) {
    val uri = Uri.parse(
        "google.navigation:q=${place.location.latitude},${place.location.longitude}"
    )
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        val fallback = Intent(
            Intent.ACTION_VIEW,
            Uri.parse(
                "geo:${place.location.latitude},${place.location.longitude}" +
                    "?q=${Uri.encode(place.name)}"
            )
        )
        context.startActivity(fallback)
    }
}
