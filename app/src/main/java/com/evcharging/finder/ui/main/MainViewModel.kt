package com.evcharging.finder.ui.main

import android.location.Location
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evcharging.finder.data.model.ChargingStation
import com.evcharging.finder.data.repository.ChargingStationRepository
import com.evcharging.finder.utils.Constants
import com.evcharging.finder.utils.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * ViewModel for MainActivity
 * Manages UI state and business logic
 */
class MainViewModel(
    private val repository: ChargingStationRepository = ChargingStationRepository()
) : ViewModel() {
    
    // UI State using LiveData
    private val _stations = MutableLiveData<Resource<List<ChargingStation>>>()
    val stations: LiveData<Resource<List<ChargingStation>>> = _stations
    
    // Alternative: UI State using StateFlow
    private val _stationsFlow = MutableStateFlow<Resource<List<ChargingStation>>>(Resource.Loading)
    val stationsFlow: StateFlow<Resource<List<ChargingStation>>> = _stationsFlow.asStateFlow()
    
    // Current user location
    private val _currentLocation = MutableLiveData<Location?>()
    val currentLocation: LiveData<Location?> = _currentLocation
    
    // Selected station for detail view
    private val _selectedStation = MutableLiveData<ChargingStation?>()
    val selectedStation: LiveData<ChargingStation?> = _selectedStation
    
    // Search parameters
    private val _searchRadius = MutableLiveData(Constants.DEFAULT_SEARCH_RADIUS)
    val searchRadius: LiveData<Int> = _searchRadius
    
    private val _resultCount = MutableLiveData(Constants.DEFAULT_RESULT_COUNT)
    val resultCount: LiveData<Int> = _resultCount
    
    // View mode (map or list)
    private val _viewMode = MutableLiveData(ViewMode.MAP)
    val viewMode: LiveData<ViewMode> = _viewMode
    
    // Loading state
    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading
    
    // Error message
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage
    
    // Ad counter for interstitial ads
    private var stationDetailViewCount = 0
    
    /**
     * Fetch charging stations for given location
     */
    fun fetchChargingStations(
        latitude: Double,
        longitude: Double,
        radius: Int = _searchRadius.value ?: Constants.DEFAULT_SEARCH_RADIUS,
        count: Int = _resultCount.value ?: Constants.DEFAULT_RESULT_COUNT
    ) {
        viewModelScope.launch {
            try {
                Timber.d("Fetching stations for location: $latitude, $longitude")
                _isLoading.value = true
                _stations.value = Resource.Loading
                _stationsFlow.value = Resource.Loading
                
                val result = repository.getChargingStations(
                    latitude = latitude,
                    longitude = longitude,
                    radius = radius,
                    count = count
                )
                
                _stations.value = result
                _stationsFlow.value = result
                _isLoading.value = false
                
                when (result) {
                    is Resource.Success -> {
                        Timber.d("Successfully loaded ${result.data.size} stations")
                        _errorMessage.value = null
                    }
                    is Resource.Error -> {
                        Timber.e("Error loading stations: ${result.message}")
                        _errorMessage.value = result.message
                    }
                    is Resource.Loading -> {
                        // Already handled
                    }
                }
                
            } catch (e: Exception) {
                Timber.e(e, "Exception in fetchChargingStations")
                _isLoading.value = false
                _errorMessage.value = e.localizedMessage ?: Constants.ERROR_GENERIC
                _stations.value = Resource.error(e.localizedMessage ?: Constants.ERROR_GENERIC)
                _stationsFlow.value = Resource.error(e.localizedMessage ?: Constants.ERROR_GENERIC)
            }
        }
    }
    
    /**
     * Refresh stations with current location
     */
    fun refreshStations() {
        _currentLocation.value?.let { location ->
            fetchChargingStations(location.latitude, location.longitude)
        } ?: run {
            _errorMessage.value = Constants.ERROR_NO_LOCATION
        }
    }
    
    /**
     * Update current location
     */
    fun updateCurrentLocation(location: Location) {
        _currentLocation.value = location
        Timber.d("Current location updated: ${location.latitude}, ${location.longitude}")
    }
    
    /**
     * Select a station to view details
     */
    fun selectStation(station: ChargingStation) {
        _selectedStation.value = station
        stationDetailViewCount++
        Timber.d("Station selected: ${station.name}, view count: $stationDetailViewCount")
    }
    
    /**
     * Clear selected station
     */
    fun clearSelectedStation() {
        _selectedStation.value = null
    }
    
    /**
     * Check if should show interstitial ad
     */
    fun shouldShowInterstitialAd(): Boolean {
        return stationDetailViewCount % Constants.INTERSTITIAL_SHOW_AFTER_VIEWS == 0 &&
               stationDetailViewCount > 0
    }
    
    /**
     * Reset ad counter
     */
    fun resetAdCounter() {
        stationDetailViewCount = 0
    }
    
    /**
     * Toggle view mode between map and list
     */
    fun toggleViewMode() {
        _viewMode.value = when (_viewMode.value) {
            ViewMode.MAP -> ViewMode.LIST
            ViewMode.LIST -> ViewMode.MAP
            null -> ViewMode.MAP
        }
    }
    
    /**
     * Set view mode explicitly
     */
    fun setViewMode(mode: ViewMode) {
        _viewMode.value = mode
    }
    
    /**
     * Update search radius
     */
    fun updateSearchRadius(radius: Int) {
        _searchRadius.value = radius
        Timber.d("Search radius updated: $radius miles")
    }
    
    /**
     * Update result count
     */
    fun updateResultCount(count: Int) {
        _resultCount.value = count.coerceIn(1, Constants.MAX_RESULT_COUNT)
        Timber.d("Result count updated: $_resultCount")
    }
    
    /**
     * Filter stations by criteria
     */
    fun filterStations(
        showDcFastOnly: Boolean = false,
        showLevel2Only: Boolean = false,
        maxDistance: Double = Double.MAX_VALUE
    ) {
        val currentStations = _stations.value?.getOrNull() ?: return
        
        val filtered = repository.filterStations(
            stations = currentStations,
            showDcFastOnly = showDcFastOnly,
            showLevel2Only = showLevel2Only,
            maxDistance = maxDistance
        )
        
        _stations.value = Resource.success(filtered)
        _stationsFlow.value = Resource.success(filtered)
        Timber.d("Stations filtered: ${filtered.size} results")
    }
    
    /**
     * Sort stations
     */
    fun sortStations(sortBy: ChargingStationRepository.SortCriteria) {
        val currentStations = _stations.value?.getOrNull() ?: return
        
        val sorted = repository.sortStations(currentStations, sortBy)
        _stations.value = Resource.success(sorted)
        _stationsFlow.value = Resource.success(sorted)
        Timber.d("Stations sorted by: $sortBy")
    }
    
    /**
     * Get station by ID
     */
    fun getStationById(id: String): ChargingStation? {
        return _stations.value?.getOrNull()?.find { it.id == id }
    }
    
    /**
     * Clear error message
     */
    fun clearError() {
        _errorMessage.value = null
    }
    
    /**
     * Get stations count
     */
    fun getStationsCount(): Int {
        return _stations.value?.getOrNull()?.size ?: 0
    }
    
    /**
     * Check if any stations are available
     */
    fun hasStations(): Boolean {
        return getStationsCount() > 0
    }
    
    enum class ViewMode {
        MAP,
        LIST
    }
}
