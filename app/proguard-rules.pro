# Aturan ProGuard/R8 untuk build release.
#
# Maps SDK for Android dan Places SDK sudah menyertakan "consumer rules"
# masing-masing di dalam artifact-nya, jadi biasanya tidak perlu rule tambahan.
#
# Jika di kemudian hari Anda mengaktifkan R8 (isMinifyEnabled = true),
# dan ada kelas yang hilang saat runtime, tambahkan keep rule di bawah ini:

# -keep class com.google.android.gms.maps.** { *; }
# -keep class com.google.android.libraries.places.** { *; }
