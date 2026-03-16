package com.yape.docvault.app.data.datasource

import android.content.Context
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import androidx.core.location.LocationManagerCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationDatasource @Inject constructor(private val context: Context) {
    private val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val geocoder = Geocoder(context, Locale.getDefault())

    suspend fun getCurrentStreetAddress(): String? = withContext(Dispatchers.IO) {
        runCatching {
            if (!LocationManagerCompat.isLocationEnabled(locationManager)) return@withContext null
            val provider = locationManager.getBestProvider(android.location.Criteria(), true) ?: LocationManager.GPS_PROVIDER
            val location = locationManager.getLastKnownLocation(provider) ?: return@withContext null
            val fromLocation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(location.latitude, location.longitude, 1)
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(location.latitude, location.longitude, 1)
            }
            val address = fromLocation?.firstOrNull()
            if (address != null) {
                val parts = listOfNotNull(address.thoroughfare, address.subThoroughfare, address.locality).filter { it.isNotEmpty() }
                if (parts.isNotEmpty()) parts.joinToString(", ") else "${location.latitude}, ${location.longitude}"
            } else "${location.latitude}, ${location.longitude}"
        }.getOrNull()
    }
}
