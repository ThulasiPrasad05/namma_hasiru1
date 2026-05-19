package com.nammahasiru.app.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.tasks.await

class LocationHelper(private val context: Context) {

    private val fused by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    @android.annotation.SuppressLint("MissingPermission")
    suspend fun lastKnownLatLng(): LatLng? {
        if (!hasPermission()) return null
        
        // 1. Try last location first (fastest)
        val lastLoc = try { fused.lastLocation.await() } catch (e: Exception) { null }
        if (lastLoc != null) return LatLng(lastLoc.latitude, lastLoc.longitude)
        
        // 2. Try getting a fresh High Accuracy location (best for outdoors)
        val highLoc = try {
            fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).await()
        } catch (e: Exception) { null }
        if (highLoc != null) return LatLng(highLoc.latitude, highLoc.longitude)

        // 3. Fallback to Balanced Accuracy (works better indoors using Wi-Fi/Cell)
        val balancedLoc = try {
            fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
        } catch (e: Exception) { null }
        
        return balancedLoc?.let { LatLng(it.latitude, it.longitude) }
    }
}
