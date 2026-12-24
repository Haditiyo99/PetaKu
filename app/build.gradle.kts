import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// ==========================================================================
// MEMBACA API KEY — TIGA SUMBER, URUTAN PRIORITAS:
//   1. Environment variable MAPS_API_KEY  -> dipakai GitHub Actions
//      (diisi lewat Settings > Secrets and variables > Actions).
//   2. Properti Gradle -PMAPS_API_KEY atau gradle.properties -> opsi lanjutan.
//   3. local.properties di root proyek -> dipakai saat build di Android Studio.
//      local.properties TIDAK ikut ter-commit ke Git sehingga kunci tetap aman.
//
// Bila tidak ada satupun yang terisi: build TETAP SUKSES, tetapi peta
// tampil kosong dan pencarian tempat nonaktif (lihat README.md bagian
// "Menambahkan API Key").
// ==========================================================================
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}
val mapsApiKey: String = listOf(
    System.getenv("MAPS_API_KEY"),
    properties["MAPS_API_KEY"]?.toString(),
    localProperties.getProperty("MAPS_API_KEY")
).firstOrNull { !it.isNullOrBlank() } ?: ""

if (mapsApiKey.isBlank()) {
    logger.lifecycle(
        "***********************************************************\n" +
        " INFO: MAPS_API_KEY belum diatur (secret GitHub MAPS_API_KEY\n" +
        " atau local.properties).\n" +
        " Build tetap berjalan: peta akan tampil kosong dan pencarian\n" +
        " tempat nonaktif sampai API key diisi.\n" +
        " Lihat README.md bagian \"Menambahkan API Key\".\n" +
        "***********************************************************"
    )
}

android {
    namespace = "id.petaku.maps"
    compileSdk = 36

    defaultConfig {
        applicationId = "id.petaku.maps"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        // Placeholder yang dipakai AndroidManifest.xml
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey

        // Field BuildConfig yang dipakai PetaKuApplication untuk Places API
        buildConfigField("String", "MAPS_API_KEY", "\"$mapsApiKey\"")
    }

    // -------------------------------------------------------------
    // Tanda tangan debug memakai keystore yang IKUT di-commit (debug.keystore
    // di root proyek). Tujuan: SHA-1 certificate SAMA untuk semua build —
    // di Android Studio maupun GitHub Actions — sehingga pembatasan API key
    // di Google Cloud Console (package + SHA-1) tetap berlaku untuk APK
    // hasil CI. Keystore ini khusus DEBUG; jangan dipakai untuk rilis.
    // -------------------------------------------------------------
    signingConfigs {
        getByName("debug") {
            storeFile = rootProject.file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    // ---- Jetpack Compose (versi dikelola Compose BOM) ----
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // ---- AndroidX ----
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    // ---- Google Maps SDK + bindings Compose ----
    implementation(libs.maps.compose)

    // ---- Lokasi pengguna ----
    implementation(libs.play.services.location)

    // ---- Google Places SDK (pencarian tempat) ----
    implementation(libs.places)

    // ---- Tooling pratinjau Compose di Android Studio ----
    debugImplementation(libs.androidx.compose.ui.tooling)
}
