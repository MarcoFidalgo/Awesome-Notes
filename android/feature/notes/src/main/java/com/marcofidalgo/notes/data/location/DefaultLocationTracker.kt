package com.marcofidalgo.notes.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import com.marcofidalgo.notes.domain.location.LocationTracker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultLocationTracker @Inject constructor(
    @param:ApplicationContext private val context: Context
) : LocationTracker {

    @SuppressLint("MissingPermission")
    override suspend fun getCurrentLocation(): Pair<Double, Double>? {
        return try {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            if (location != null) {
                Pair(location.latitude, location.longitude)
            } else {
                Pair(38.7167, -9.1333)
            }
        } catch (_: SecurityException) {
            Pair(38.7167, -9.1333)
        }
    }
}
