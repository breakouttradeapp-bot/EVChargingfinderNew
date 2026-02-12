package com.evcharging.finder.utils

import android.content.Context
import android.location.Location
import android.view.View
import android.widget.Toast
import androidx.annotation.StringRes
import com.google.android.material.snackbar.Snackbar
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Extension functions for various Android components
 */

// View Extensions
fun View.visible() {
    visibility = View.VISIBLE
}

fun View.invisible() {
    visibility = View.INVISIBLE
}

fun View.gone() {
    visibility = View.GONE
}

fun View.isVisible(): Boolean = visibility == View.VISIBLE

fun View.enable() {
    isEnabled = true
}

fun View.disable() {
    isEnabled = false
}

// Context Extensions
fun Context.toast(message: String, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, message, duration).show()
}

fun Context.toast(@StringRes messageRes: Int, duration: Int = Toast.LENGTH_SHORT) {
    Toast.makeText(this, messageRes, duration).show()
}

fun Context.longToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

// View Extensions for Snackbar
fun View.snackbar(message: String, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(this, message, duration).show()
}

fun View.snackbar(@StringRes messageRes: Int, duration: Int = Snackbar.LENGTH_SHORT) {
    Snackbar.make(this, messageRes, duration).show()
}

fun View.longSnackbar(message: String) {
    Snackbar.make(this, message, Snackbar.LENGTH_LONG).show()
}

fun View.snackbarWithAction(
    message: String,
    actionText: String,
    duration: Int = Snackbar.LENGTH_LONG,
    action: () -> Unit
) {
    Snackbar.make(this, message, duration)
        .setAction(actionText) { action() }
        .show()
}

// Location Extensions
/**
 * Calculate distance between two locations in meters
 */
fun Location.distanceTo(latitude: Double, longitude: Double): Float {
    val results = FloatArray(1)
    Location.distanceBetween(
        this.latitude,
        this.longitude,
        latitude,
        longitude,
        results
    )
    return results[0]
}

/**
 * Calculate distance between two locations using Haversine formula
 */
fun calculateDistance(
    lat1: Double,
    lon1: Double,
    lat2: Double,
    lon2: Double
): Double {
    val earthRadius = 6371000.0 // meters
    
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
    
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    
    return earthRadius * c
}

/**
 * Format distance in meters to human-readable string
 */
fun formatDistance(meters: Double, useMetric: Boolean = false): String {
    return if (useMetric) {
        when {
            meters < 1000 -> String.format("%.0f m", meters)
            else -> String.format("%.1f km", meters / 1000)
        }
    } else {
        val miles = meters * Constants.METERS_TO_MILES
        when {
            miles < 0.1 -> String.format("%.0f ft", meters * 3.28084)
            else -> String.format("%.1f mi", miles)
        }
    }
}

/**
 * Format distance in meters to miles
 */
fun Double.toMiles(): Double = this * Constants.METERS_TO_MILES

/**
 * Format distance in meters to kilometers
 */
fun Double.toKilometers(): Double = this * Constants.METERS_TO_KILOMETERS

// String Extensions
fun String?.isNotNullOrEmpty(): Boolean = !this.isNullOrEmpty()

fun String?.orDefault(default: String = ""): String = this ?: default

/**
 * Capitalize first letter of each word
 */
fun String.titleCase(): String {
    return split(" ").joinToString(" ") { word ->
        word.lowercase().replaceFirstChar { it.uppercase() }
    }
}

// Number Extensions
/**
 * Round to specified decimal places
 */
fun Double.round(decimals: Int): Double {
    var multiplier = 1.0
    repeat(decimals) { multiplier *= 10 }
    return kotlin.math.round(this * multiplier) / multiplier
}

fun Float.round(decimals: Int): Float {
    var multiplier = 1.0f
    repeat(decimals) { multiplier *= 10 }
    return kotlin.math.round(this * multiplier) / multiplier
}

/**
 * Format number with commas
 */
fun Int.formatWithCommas(): String = String.format("%,d", this)

fun Long.formatWithCommas(): String = String.format("%,d", this)

// Collection Extensions
fun <T> List<T>?.orEmpty(): List<T> = this ?: emptyList()

fun <T> List<T>.second(): T {
    if (size < 2) throw NoSuchElementException("List has less than two elements.")
    return this[1]
}

fun <T> List<T>.secondOrNull(): T? = if (size >= 2) this[1] else null

// Boolean Extensions
fun Boolean.toInt() = if (this) 1 else 0

fun Int.toBoolean() = this != 0
