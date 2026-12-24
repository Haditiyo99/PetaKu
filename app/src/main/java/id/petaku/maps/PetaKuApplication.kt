package id.petaku.maps

import android.app.Application
import android.util.Log
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.net.PlacesClient

/**
 * Kelas Application: tempat inisialisasi yang hanya perlu dijalankan
 * satu kali untuk seluruh siklus hidup aplikasi.
 *
 * Di sini kita menyiapkan [PlacesClient] untuk fitur pencarian tempat.
 * API key dibaca dari BuildConfig yang diisi dari local.properties
 * (lihat app/build.gradle.kts).
 */
class PetaKuApplication : Application() {

    /**
     * PlacesClient siap pakai untuk seluruh aplikasi.
     * Bernilai null bila MAPS_API_KEY belum diisi — fitur pencarian
     * otomatis dinonaktifkan agar aplikasi tidak crash.
     */
    var placesClient: PlacesClient? = null
        private set

    override fun onCreate() {
        super.onCreate()

        val apiKey = BuildConfig.MAPS_API_KEY
        if (apiKey.isBlank()) {
            Log.w(
                TAG,
                "MAPS_API_KEY kosong di local.properties. " +
                    "Pencarian tempat tidak aktif. Lihat README.md bagian 'Menambahkan API Key'."
            )
            return
        }

        if (!Places.isInitialized()) {
            // Menggunakan Places API (New) sesuai rekomendasi Places SDK 5/6.
            Places.initializeWithNewPlacesApiEnabled(applicationContext, apiKey)
        }
        placesClient = Places.createClient(this)
    }

    companion object {
        private const val TAG = "PetaKuApplication"
    }
}
