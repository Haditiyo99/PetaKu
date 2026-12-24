import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// ==========================================================================
// MEMBACA API KEY DARI local.properties
//
// local.properties TIDAK ikut ter-commit ke Git sehingga kunci tetap aman.
// Tambahkan baris berikut pada file local.properties di root proyek:
//
//     MAPS_API_KEY=API_KEY_ANDA
//
// Lalu klik "Sync Now" di Android Studio.
// ==========================================================================
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}
val mapsApiKey: String = localProperties.getProperty("MAPS_API_KEY") ?: ""

if (mapsApiKey.isBlank()) {
    logger.lifecycle(
        "***********************************************************\n" +
        " WARNING: MAPS_API_KEY belum diisi di local.properties.\n" +
        " Peta akan tampil kosong dan pencarian tempat nonaktif.\n" +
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
