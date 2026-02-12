package com.evcharging.finder.ui.main

import android.Manifest
import android.content.Intent
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.evcharging.finder.R
import com.evcharging.finder.databinding.ActivityMainBinding
import com.evcharging.finder.data.model.ChargingStation
import com.evcharging.finder.ui.details.StationDetailsBottomSheet
import com.evcharging.finder.ui.utils.LocationHelper
import com.evcharging.finder.ui.utils.PermissionHelper
import com.evcharging.finder.ui.utils.hasLocationPermission
import com.evcharging.finder.utils.*
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class MainActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()
    private lateinit var locationHelper: LocationHelper
    private lateinit var stationAdapter: StationAdapter

    private var googleMap: GoogleMap? = null
    private val markers = mutableMapOf<String, Marker>()

    private var adView: AdView? = null
    private var interstitialAd: InterstitialAd? = null

    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        when {
            permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true -> onLocationPermissionGranted()
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true -> onLocationPermissionGranted()
            else -> onLocationPermissionDenied()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupLocationHelper()
        setupRecyclerView()
        setupMap()
        setupObservers()
        setupClickListeners()
        setupAds()

        checkLocationPermissionAndFetchStations()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
    }

    private fun setupLocationHelper() {
        locationHelper = LocationHelper(this)
    }

    private fun setupRecyclerView() {
        stationAdapter = StationAdapter(
            onStationClick = { showStationDetails(it) },
            onNavigateClick = { navigateToStation(it) }
        )

        binding.recyclerViewStations.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = stationAdapter
        }
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.mapFragment) as? SupportMapFragment
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        googleMap?.uiSettings?.apply {
            isZoomControlsEnabled = true
            isCompassEnabled = true
            isMyLocationButtonEnabled = true
        }

        enableMyLocation()
    }

    private fun enableMyLocation() {
        if (hasLocationPermission()) {
            try {
                googleMap?.isMyLocationEnabled = true
            } catch (e: SecurityException) {
                Timber.e(e)
            }
        }
    }

    private fun setupObservers() {
        viewModel.stations.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> showLoading(true)
                is Resource.Success -> {
                    showLoading(false)
                    updateStationsList(resource.data)
                    updateMapMarkers(resource.data)
                }
                is Resource.Error -> {
                    showLoading(false)
                    showError(resource.message)
                }
            }
        }
    }

    private fun setupClickListeners() {
        binding.fabMyLocation.setOnClickListener {
            getCurrentLocationAndFetchStations()
        }

        binding.fabToggleView.setOnClickListener {
            viewModel.toggleViewMode()
        }
    }

    private fun setupAds() {
        adView = binding.adView
        adView?.loadAd(AdRequest.Builder().build())
        loadInterstitialAd()
    }

    private fun loadInterstitialAd() {
        InterstitialAd.load(
            this,
            Constants.ADMOB_INTERSTITIAL_ID,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitialAd = ad
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    interstitialAd = null
                }
            }
        )
    }

    private fun checkLocationPermissionAndFetchStations() {
        if (hasLocationPermission()) {
            getCurrentLocationAndFetchStations()
        } else {
            requestLocationPermission()
        }
    }

    private fun requestLocationPermission() {
        locationPermissionLauncher.launch(PermissionHelper.LOCATION_PERMISSIONS)
    }

    private fun onLocationPermissionGranted() {
        enableMyLocation()
        getCurrentLocationAndFetchStations()
    }

    private fun onLocationPermissionDenied() {
        showError(getString(R.string.permission_denied_message))
    }

    private fun getCurrentLocationAndFetchStations() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                showLoading(true)
                val location = locationHelper.getLastKnownLocation()

                if (location != null) {
                    viewModel.fetchChargingStations(location.latitude, location.longitude)
                    moveCamera(location)
                } else {
                    showError(Constants.ERROR_NO_LOCATION)
                }
            } catch (e: Exception) {
                showError(e.localizedMessage ?: Constants.ERROR_NO_LOCATION)
            } finally {
                showLoading(false)
            }
        }
    }

    private fun moveCamera(location: Location) {
        googleMap?.animateCamera(
            CameraUpdateFactory.newLatLngZoom(
                LatLng(location.latitude, location.longitude),
                Constants.DEFAULT_ZOOM_LEVEL
            )
        )
    }

    private fun updateStationsList(stations: List<ChargingStation>) {
        stationAdapter.submitList(stations)
    }

    private fun updateMapMarkers(stations: List<ChargingStation>) {
        googleMap?.clear()
        markers.clear()

        stations.forEach { station ->
            if (station.hasValidCoordinates()) {
                val marker = googleMap?.addMarker(
                    MarkerOptions()
                        .position(LatLng(station.latitude!!, station.longitude!!))
                        .title(station.name)
                )
                marker?.let { station.id?.let { id -> markers[id] = it } }
            }
        }
    }

    private fun showStationDetails(station: ChargingStation) {
        StationDetailsBottomSheet
            .newInstance(station)
            .show(supportFragmentManager, StationDetailsBottomSheet.TAG)
    }

    private fun navigateToStation(station: ChargingStation) {
        if (station.hasValidCoordinates()) {
            val uri = "google.navigation:q=${station.latitude},${station.longitude}"
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)))
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        binding.root.snackbar(message, Snackbar.LENGTH_LONG)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_refresh -> {
                viewModel.refreshStations()
                true
            }
            R.id.action_filter -> {
                showFilterDialog()
                true
            }
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showFilterDialog() {
        toast("Filter feature coming soon!")
    }

    override fun onResume() {
        super.onResume()
        adView?.resume()
    }

    override fun onPause() {
        adView?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        adView?.destroy()
        super.onDestroy()
    }
}

