package com.evcharging.finder.ui.utils

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.result.ActivityResultLauncher
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.evcharging.finder.utils.Constants

/**
 * Helper class for managing runtime permissions
 */
object PermissionHelper {
    
    /**
     * Location permissions required by the app
     */
    val LOCATION_PERMISSIONS = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    
    /**
     * Check if location permission is granted
     */
    fun hasLocationPermission(context: Context): Boolean {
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
     * Check if fine location permission is granted
     */
    fun hasFineLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Check if coarse location permission is granted
     */
    fun hasCoarseLocationPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * Request location permission using traditional method
     * @deprecated Use ActivityResultLauncher instead
     */
    @Deprecated("Use requestLocationPermission with ActivityResultLauncher")
    fun requestLocationPermission(activity: Activity) {
        ActivityCompat.requestPermissions(
            activity,
            LOCATION_PERMISSIONS,
            Constants.PERMISSION_REQUEST_LOCATION
        )
    }
    
    /**
     * Request location permission using ActivityResultLauncher
     */
    fun requestLocationPermission(launcher: ActivityResultLauncher<Array<String>>) {
        launcher.launch(LOCATION_PERMISSIONS)
    }
    
    /**
     * Check if we should show permission rationale
     */
    fun shouldShowRationale(activity: Activity): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) || ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }
    
    /**
     * Check if permission was permanently denied
     */
    fun isPermissionPermanentlyDenied(activity: Activity): Boolean {
        return !hasLocationPermission(activity) && !shouldShowRationale(activity)
    }
    
    /**
     * Open app settings for the user to manually grant permissions
     */
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
    
    /**
     * Handle permission result from traditional onRequestPermissionsResult
     */
    fun handlePermissionResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
        onGranted: () -> Unit,
        onDenied: () -> Unit,
        onPermanentlyDenied: (() -> Unit)? = null
    ) {
        if (requestCode != Constants.PERMISSION_REQUEST_LOCATION) return
        
        if (grantResults.isNotEmpty() && 
            grantResults.any { it == PackageManager.PERMISSION_GRANTED }) {
            onGranted()
        } else {
            // Check if permanently denied
            val isPermanentlyDenied = permissions.all { permission ->
                grantResults.isEmpty() || 
                grantResults[permissions.indexOf(permission)] == PackageManager.PERMISSION_DENIED
            }
            
            if (isPermanentlyDenied && onPermanentlyDenied != null) {
                onPermanentlyDenied()
            } else {
                onDenied()
            }
        }
    }
    
    /**
     * Get permission status message for UI
     */
    fun getPermissionStatusMessage(context: Context, activity: Activity): String {
        return when {
            hasLocationPermission(context) -> "Location permission granted"
            shouldShowRationale(activity) -> "Location permission is required to find nearby charging stations"
            else -> "Location permission was denied. Please enable it in app settings."
        }
    }
}

/**
 * Extension function to check location permission
 */
fun Context.hasLocationPermission(): Boolean {
    return PermissionHelper.hasLocationPermission(this)
}

/**
 * Extension function to check fine location permission
 */
fun Context.hasFineLocationPermission(): Boolean {
    return PermissionHelper.hasFineLocationPermission(this)
}
