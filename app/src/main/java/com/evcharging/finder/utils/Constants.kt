package com.evcharging.finder.utils

/**
 * Application-wide constants
 */
object Constants {
    
    // API Configuration
    const val BASE_URL = "https://ev-charge-finder1.p.rapidapi.com/"
    const val RAPID_API_HOST = "ev-charge-finder1.p.rapidapi.com"
    
    // API Endpoints
    const val ENDPOINT_SEARCH_BY_LOCATION = "search-by-location"
    
    // Default Search Parameters
    const val DEFAULT_SEARCH_RADIUS = 10 // miles
    const val DEFAULT_RESULT_COUNT = 20
    const val MAX_RESULT_COUNT = 50
    
    // Location
    const val DEFAULT_ZOOM_LEVEL = 13f
    const val LOCATION_UPDATE_INTERVAL = 10000L // 10 seconds
    const val LOCATION_FASTEST_INTERVAL = 5000L // 5 seconds
    
    // Map
    const val MAP_MARKER_ANCHOR_U = 0.5f
    const val MAP_MARKER_ANCHOR_V = 1.0f
    
    // Permissions
    const val PERMISSION_REQUEST_LOCATION = 100
    
    // Shared Preferences
    const val PREFS_NAME = "EVChargingFinderPrefs"
    const val PREF_LAST_LATITUDE = "last_latitude"
    const val PREF_LAST_LONGITUDE = "last_longitude"
    const val PREF_SEARCH_RADIUS = "search_radius"
    const val PREF_RESULT_COUNT = "result_count"
    const val PREF_IS_DARK_MODE = "is_dark_mode"
    const val PREF_IS_PREMIUM = "is_premium"
    
    // AdMob Test IDs (Replace with real IDs in production)
    const val ADMOB_BANNER_ID = "ca-app-pub-3940256099942544/6300978111"
    const val ADMOB_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    
    // Premium Features
    const val INTERSTITIAL_SHOW_AFTER_VIEWS = 3
    
    // Network
    const val NETWORK_TIMEOUT = 30L // seconds
    const val CACHE_SIZE = 10 * 1024 * 1024L // 10 MB
    
    // Distance Calculation
    const val METERS_TO_MILES = 0.000621371
    const val METERS_TO_KILOMETERS = 0.001
    
    // Charger Types
    val CHARGER_TYPE_ICONS = mapOf(
        "Level 1" to "🔌",
        "Level 2" to "⚡",
        "DC Fast Charge" to "⚡⚡",
        "Tesla Supercharger" to "🔋",
        "CCS" to "🔌",
        "CHAdeMO" to "🔌",
        "Type 2" to "🔌"
    )
    
    // Error Messages
    const val ERROR_NETWORK = "Network error. Please check your connection."
    const val ERROR_NO_LOCATION = "Unable to get your location."
    const val ERROR_PERMISSION_DENIED = "Location permission is required to find nearby stations."
    const val ERROR_NO_RESULTS = "No charging stations found nearby."
    const val ERROR_API_LIMIT = "API rate limit reached. Please try again later."
    const val ERROR_GENERIC = "Something went wrong. Please try again."
    
    // Success Messages
    const val SUCCESS_LOCATION_UPDATED = "Location updated"
    const val SUCCESS_STATIONS_LOADED = "Stations loaded successfully"
}
