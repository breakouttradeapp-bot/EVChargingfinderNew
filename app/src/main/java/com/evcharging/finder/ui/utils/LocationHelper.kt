package com.evcharging.finder.ui.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.os.Looper
import androidx.core.content.ContextCompat
import com.evcharging.finder.utils.Constants
import com.google.android.gms.location.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Helper class for managing location services
 * Uses FusedLocationProviderClient for accurate location
 */
class LocationHelper(private val context: Context) {
    
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
    
    /**
     * Check if location permissions are granted
     */
    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Get the last known location
     * Returns null if permission is not granted or location is unavailable
     */
    suspend fun getLastKnownLocation(): Location? = suspendCancellableCoroutine { continuation ->
        if (!hasLocationPermission()) {
            Timber.w("Location permission not granted")
            continuation.resume(null)
            return@suspendCancellableCoroutine
        }
        
        try {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        Timber.d("Last known location: ${location.latitude}, ${location.longitude}")
                        continuation.resume(location)
                    } else {
                        Timber.w("Last known location is null, requesting current location")
                        // If last location is null, try to get current location
                        requestCurrentLocation(continuation)
                    }
                }
                .addOnFailureListener { exception ->
                    Timber.e(exception, "Failed to get last known location")
                    continuation.resumeWithException(exception)
                }
        } catch (e: SecurityException) {
            Timber.e(e, "Security exception getting location")
            continuation.resumeWithException(e)
        }
    }
    
    /**
     * Request current location (single update)
     */
    private fun requestCurrentLocation(
        continuation: kotlinx.coroutines.CancellableContinuation<Location?>
    ) {
        if (!hasLocationPermission()) {
            continuation.resume(null)
            return
        }
        
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L
        ).build()
        
        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    Timber.d("Current location: ${location.latitude}, ${location.longitude}")
                    continuation.resume(location)
                    fusedLocationClient.removeLocationUpdates(this)
                } ?: run {
                    continuation.resume(null)
                }
            }
        }
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
            
            // Cancel location updates if coroutine is cancelled
            continuation.invokeOnCancellation {
                fusedLocationClient.removeLocationUpdates(locationCallback)
            }
        } catch (e: SecurityException) {
            Timber.e(e, "Security exception requesting location updates")
            continuation.resumeWithException(e)
        }
    }
    
    /**
     * Get continuous location updates as Flow
     * Useful for tracking user movement
     */
    fun getLocationUpdates(): Flow<Location> = callbackFlow {
        if (!hasLocationPermission()) {
            Timber.w("Location permission not granted for updates")
            close()
            return@callbackFlow
        }
        
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            Constants.LOCATION_UPDATE_INTERVAL
        ).apply {
            setMinUpdateIntervalMillis(Constants.LOCATION_FASTEST_INTERVAL)
            setWaitForAccurateLocation(false)
        }.build()
        
        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    Timber.d("Location update: ${location.latitude}, ${location.longitude}")
                    trySend(location)
                }
            }
        }
        
        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Timber.e(e, "Security exception requesting location updates")
            close(e)
        }
        
        awaitClose {
            Timber.d("Removing location updates")
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }
    
    /**
     * Check if location services are enabled
     */
    suspend fun isLocationEnabled(): Boolean = suspendCancellableCoroutine { continuation ->
        val settingsClient = LocationServices.getSettingsClient(context)
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L
        ).build()
        
        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)
        
        val task = settingsClient.checkLocationSettings(builder.build())
        
        task.addOnSuccessListener {
            Timber.d("Location services are enabled")
            continuation.resume(true)
        }
        
        task.addOnFailureListener { exception ->
            Timber.w(exception, "Location services are disabled")
            continuation.resume(false)
        }
    }
    
    /**
     * Calculate distance between two locations in meters
     */
    fun calculateDistance(
        startLat: Double,
        startLon: Double,
        endLat: Double,
        endLon: Double
    ): Float {
        val results = FloatArray(1)
        Location.distanceBetween(startLat, startLon, endLat, endLon, results)
        return results[0]
    }
    
    /**
     * Create a Location object from latitude and longitude
     */
    fun createLocation(latitude: Double, longitude: Double): Location {
        return Location("").apply {
            this.latitude = latitude
            this.longitude = longitude
        }
    }
}
