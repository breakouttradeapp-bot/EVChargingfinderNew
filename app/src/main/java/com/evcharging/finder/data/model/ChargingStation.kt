package com.evcharging.finder.data.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

/**
 * Main response model from the EV Charge Finder API
 */
data class ApiResponse(
    @SerializedName("stations")
    val stations: List<ChargingStation>? = null,
    
    @SerializedName("total")
    val total: Int? = null,
    
    @SerializedName("message")
    val message: String? = null,
    
    @SerializedName("status")
    val status: String? = null
)

/**
 * Charging Station data model
 */
@Parcelize
data class ChargingStation(
    @SerializedName("id")
    val id: String? = null,
    
    @SerializedName("name")
    val name: String? = null,
    
    @SerializedName("address")
    val address: String? = null,
    
    @SerializedName("city")
    val city: String? = null,
    
    @SerializedName("state")
    val state: String? = null,
    
    @SerializedName("zip")
    val zip: String? = null,
    
    @SerializedName("country")
    val country: String? = null,
    
    @SerializedName("latitude")
    val latitude: Double? = null,
    
    @SerializedName("longitude")
    val longitude: Double? = null,
    
    @SerializedName("phone")
    val phone: String? = null,
    
    @SerializedName("ev_network")
    val evNetwork: String? = null,
    
    @SerializedName("ev_connector_types")
    val evConnectorTypes: List<String>? = null,
    
    @SerializedName("ev_pricing")
    val evPricing: String? = null,
    
    @SerializedName("ev_dc_fast_num")
    val evDcFastNum: Int? = null,
    
    @SerializedName("ev_level1_evse_num")
    val evLevel1EvseNum: Int? = null,
    
    @SerializedName("ev_level2_evse_num")
    val evLevel2EvseNum: Int? = null,
    
    @SerializedName("access_days_time")
    val accessDaysTime: String? = null,
    
    @SerializedName("status")
    val status: String? = null,
    
    @SerializedName("groups_with_access_code")
    val groupsWithAccessCode: String? = null,
    
    @SerializedName("facility_type")
    val facilityType: String? = null,
    
    @SerializedName("distance")
    val distance: Double? = null,
    
    // Additional computed properties
    var distanceFromUser: Double = 0.0,
    var isAvailable: Boolean = true,
    var isFavorite: Boolean = false
) : Parcelable {
    
    /**
     * Get formatted address
     */
    fun getFullAddress(): String {
        val parts = mutableListOf<String>()
        address?.let { parts.add(it) }
        city?.let { parts.add(it) }
        state?.let { parts.add(it) }
        zip?.let { parts.add(it) }
        return parts.joinToString(", ")
    }
    
    /**
     * Get short address (city, state)
     */
    fun getShortAddress(): String {
        val parts = mutableListOf<String>()
        city?.let { parts.add(it) }
        state?.let { parts.add(it) }
        return parts.joinToString(", ")
    }
    
    /**
     * Get total number of chargers
     */
    fun getTotalChargers(): Int {
        return (evDcFastNum ?: 0) + (evLevel1EvseNum ?: 0) + (evLevel2EvseNum ?: 0)
    }
    
    /**
     * Get charger type summary
     */
    fun getChargerTypeSummary(): String {
        val types = mutableListOf<String>()
        evDcFastNum?.let { if (it > 0) types.add("DC Fast ($it)") }
        evLevel2EvseNum?.let { if (it > 0) types.add("Level 2 ($it)") }
        evLevel1EvseNum?.let { if (it > 0) types.add("Level 1 ($it)") }
        return types.joinToString(" • ")
    }
    
    /**
     * Get connector types as comma-separated string
     */
    fun getConnectorTypesString(): String {
        return evConnectorTypes?.joinToString(", ") ?: "N/A"
    }
    
    /**
     * Check if station has DC fast charging
     */
    fun hasDcFastCharging(): Boolean {
        return (evDcFastNum ?: 0) > 0
    }
    
    /**
     * Check if station has Level 2 charging
     */
    fun hasLevel2Charging(): Boolean {
        return (evLevel2EvseNum ?: 0) > 0
    }
    
    /**
     * Get status color (for UI)
     * Returns: "available", "limited", "unavailable"
     */
    fun getStatusType(): String {
        return when {
            status?.contains("available", ignoreCase = true) == true -> "available"
            status?.contains("temporarily unavailable", ignoreCase = true) == true -> "limited"
            else -> "unavailable"
        }
    }
    
    /**
     * Check if coordinates are valid
     */
    fun hasValidCoordinates(): Boolean {
        return latitude != null && longitude != null && 
               latitude != 0.0 && longitude != 0.0
    }
    
    /**
     * Get network icon/emoji
     */
    fun getNetworkIcon(): String {
        return when {
            evNetwork?.contains("tesla", ignoreCase = true) == true -> "🔋"
            hasDcFastCharging() -> "⚡⚡"
            hasLevel2Charging() -> "⚡"
            else -> "🔌"
        }
    }
    
    /**
     * Get opening hours display
     */
    fun getOpeningHours(): String {
        return accessDaysTime ?: "Hours not available"
    }
    
    /**
     * Get pricing information
     */
    fun getPricingInfo(): String {
        return evPricing ?: "Pricing not available"
    }
}

/**
 * Filter options for charging stations
 */
data class StationFilter(
    var showDcFastOnly: Boolean = false,
    var showLevel2Only: Boolean = false,
    var showAvailableOnly: Boolean = false,
    var networks: List<String> = emptyList(),
    var maxDistance: Double = Double.MAX_VALUE,
    var connectorTypes: List<String> = emptyList()
) {
    fun isActive(): Boolean {
        return showDcFastOnly || showLevel2Only || showAvailableOnly ||
               networks.isNotEmpty() || maxDistance != Double.MAX_VALUE ||
               connectorTypes.isNotEmpty()
    }
    
    fun clear() {
        showDcFastOnly = false
        showLevel2Only = false
        showAvailableOnly = false
        networks = emptyList()
        maxDistance = Double.MAX_VALUE
        connectorTypes = emptyList()
    }
}
