package id.petaku.maps.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import id.petaku.maps.data.model.PlaceCategory
import id.petaku.maps.ui.theme.MarkerBelanja
import id.petaku.maps.ui.theme.MarkerHasilCari
import id.petaku.maps.ui.theme.MarkerKuliner
import id.petaku.maps.ui.theme.MarkerSejarah
import id.petaku.maps.ui.theme.MarkerWisata

/**
 * Pemetaan kategori tempat -> warna & ikon.
 * Dipakai oleh marker custom dan kartu info agar tampilan konsisten.
 */
fun categoryColor(category: PlaceCategory): Color = when (category) {
    PlaceCategory.WISATA -> MarkerWisata
    PlaceCategory.KULINER -> MarkerKuliner
    PlaceCategory.SEJARAH -> MarkerSejarah
    PlaceCategory.BELANJA -> MarkerBelanja
    PlaceCategory.HASIL_CARI -> MarkerHasilCari
}

fun categoryIcon(category: PlaceCategory): ImageVector = when (category) {
    PlaceCategory.WISATA -> Icons.Filled.Landscape
    PlaceCategory.KULINER -> Icons.Filled.Restaurant
    PlaceCategory.SEJARAH -> Icons.Filled.AccountBalance
    PlaceCategory.BELANJA -> Icons.Filled.Storefront
    PlaceCategory.HASIL_CARI -> Icons.Filled.LocationOn
}
