package com.evcharging.finder.data.repository

import com.evcharging.finder.BuildConfig
import com.evcharging.finder.data.api.EVChargerApiService
import com.evcharging.finder.data.api.RetrofitInstance
import com.evcharging.finder.data.model.ChargingStation
import com.evcharging.finder.utils.Constants
import com.evcharging.finder.utils.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber

/**
 * Repository class for managing charging station data
 * Implements single source of truth pattern
 */
class ChargingStationRepository(
    private val apiService: EVChargerApiService = RetrofitInstance.apiService
) {
    
    /**
     * Fetch charging stations from the API
     * 
     * @param latitude Current latitude
     * @param longitude Current longitude
     * @param radius Search radius in miles
     * @param count Number of results
     * @return Resource containing list of charging stations or error
     */
    suspend fun getChargingStations(
        latitude: Double,
        longitude: Double,
        radius: Int = Constants.DEFAULT_SEARCH_RADIUS,
        count: Int = Constants.DEFAULT_RESULT_COUNT
    ): Resource<List<ChargingStation>> = withContext(Dispatchers.IO) {
        try {
            Timber.d("Fetching stations: lat=$latitude, lon=$longitude, radius=$radius, count=$count")
            
            // Validate API key
            if (BuildConfig.RAPID_API_KEY.isEmpty()) {
                Timber.e("RapidAPI key is not configured")
                return@withContext Resource.error("API key not configured. Please add RAPID_API_KEY to local.properties")
            }
            
            // Make API call
            val response = apiService.searchByLocation(
                latitude = latitude,
                longitude = longitude,
                radius = radius,
                count = count,
                rapidApiKey = BuildConfig.RAPID_API_KEY
            )
            
            // Check response
            if (response.isSuccessful) {
                val apiResponse = response.body()
                val stations = apiResponse?.stations
                
                if (stations != null && stations.isNotEmpty()) {
                    Timber.d("Successfully fetched ${stations.size} stations")
                    
                    // Calculate distance from user for each station
                    val stationsWithDistance = stations.map { station ->
                        station.copy(
                            distanceFromUser = calculateDistance(
                                latitude,
                                longitude,
                                station.latitude ?: 0.0,
                                station.longitude ?: 0.0
                            )
                        )
                    }.sortedBy { it.distanceFromUser }
                    
                    Resource.success(stationsWithDistance)
                } else {
                    Timber.w("No stations found in response")
                    Resource.error(Constants.ERROR_NO_RESULTS)
                }
            } else {
                val errorMessage = when (response.code()) {
                    429 -> Constants.ERROR_API_LIMIT
                    401, 403 -> "Invalid API key. Please check your configuration."
                    404 -> "API endpoint not found."
                    500, 502, 503 -> "Server error. Please try again later."
                    else -> "Error: ${response.code()} - ${response.message()}"
                }
                Timber.e("API error: ${response.code()} - ${response.message()}")
                Resource.error(errorMessage)
            }
            
        } catch (e: Exception) {
            Timber.e(e, "Exception fetching stations")
            val errorMessage = when (e) {
                is java.net.UnknownHostException -> Constants.ERROR_NETWORK
                is java.net.SocketTimeoutException -> "Request timeout. Please try again."
                is javax.net.ssl.SSLException -> "Secure connection failed."
                else -> "${Constants.ERROR_GENERIC} (${e.localizedMessage})"
            }
            Resource.error(errorMessage, e)
        }
    }
    
    /**
     * Calculate distance between two coordinates using Haversine formula
     * 
     * @param lat1 First latitude
     * @param lon1 First longitude
     * @param lat2 Second latitude
     * @param lon2 Second longitude
     * @return Distance in meters
     */
    private fun calculateDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadius = 6371000.0 // meters
        
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        
        return earthRadius * c
    }
    
    /**
     * Filter stations based on criteria
     */
    fun filterStations(
        stations: List<ChargingStation>,
        showDcFastOnly: Boolean = false,
        showLevel2Only: Boolean = false,
        maxDistance: Double = Double.MAX_VALUE
    ): List<ChargingStation> {
        return stations.filter { station ->
            val distanceCheck = station.distanceFromUser <= maxDistance
            val dcFastCheck = !showDcFastOnly || station.hasDcFastCharging()
            val level2Check = !showLevel2Only || station.hasLevel2Charging()
            
            distanceCheck && dcFastCheck && level2Check
        }
    }
    
    /**
     * Sort stations by different criteria
     */
    fun sortStations(
        stations: List<ChargingStation>,
        sortBy: SortCriteria = SortCriteria.DISTANCE
    ): List<ChargingStation> {
        return when (sortBy) {
            SortCriteria.DISTANCE -> stations.sortedBy { it.distanceFromUser }
            SortCriteria.NAME -> stations.sortedBy { it.name }
            SortCriteria.CHARGER_COUNT -> stations.sortedByDescending { it.getTotalChargers() }
            SortCriteria.DC_FAST_FIRST -> stations.sortedByDescending { it.hasDcFastCharging() }
        }
    }
    
    enum class SortCriteria {
        DISTANCE,
        NAME,
        CHARGER_COUNT,
        DC_FAST_FIRST
    }
}
