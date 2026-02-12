package com.evcharging.finder.data.api

import com.evcharging.finder.data.model.ApiResponse
import com.evcharging.finder.utils.Constants
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

/**
 * Retrofit API service interface for EV Charge Finder API
 */
interface EVChargerApiService {
    
    /**
     * Search for charging stations by location
     * 
     * @param latitude Latitude coordinate
     * @param longitude Longitude coordinate
     * @param radius Search radius in miles (default: 10)
     * @param count Number of results to return (default: 20, max: 50)
     * @param rapidApiHost RapidAPI host header
     * @param rapidApiKey RapidAPI key header
     * @return Response containing list of charging stations
     */
    @GET(Constants.ENDPOINT_SEARCH_BY_LOCATION)
    suspend fun searchByLocation(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radius: Int = Constants.DEFAULT_SEARCH_RADIUS,
        @Query("count") count: Int = Constants.DEFAULT_RESULT_COUNT,
        @Header("x-rapidapi-host") rapidApiHost: String = Constants.RAPID_API_HOST,
        @Header("x-rapidapi-key") rapidApiKey: String
    ): Response<ApiResponse>
    
    /**
     * Alternative method that returns the ApiResponse directly
     * Use this if you don't need to handle HTTP response codes
     */
    @GET(Constants.ENDPOINT_SEARCH_BY_LOCATION)
    suspend fun getChargingStations(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("radius") radius: Int = Constants.DEFAULT_SEARCH_RADIUS,
        @Query("count") count: Int = Constants.DEFAULT_RESULT_COUNT,
        @Header("x-rapidapi-host") rapidApiHost: String = Constants.RAPID_API_HOST,
        @Header("x-rapidapi-key") rapidApiKey: String
    ): ApiResponse
}
