package com.evcharging.finder.ui.details

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.evcharging.finder.R
import com.evcharging.finder.databinding.BottomSheetStationDetailsBinding
import com.evcharging.finder.data.model.ChargingStation
import com.evcharging.finder.utils.formatDistance
import com.evcharging.finder.utils.toast
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

/**
 * Bottom sheet dialog for displaying detailed station information
 */
class StationDetailsBottomSheet : BottomSheetDialogFragment() {
    
    private var _binding: BottomSheetStationDetailsBinding? = null
    private val binding get() = _binding!!
    
    private var station: ChargingStation? = null
    
    companion object {
        const val TAG = "StationDetailsBottomSheet"
        private const val ARG_STATION = "arg_station"
        
        fun newInstance(station: ChargingStation): StationDetailsBottomSheet {
            return StationDetailsBottomSheet().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_STATION, station)
                }
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        station = arguments?.getParcelable(ARG_STATION)
    }
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetStationDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        station?.let { setupStationDetails(it) }
        setupClickListeners()
    }
    
    private fun setupStationDetails(station: ChargingStation) {
        with(binding) {
            // Station name
            tvStationName.text = station.name ?: getString(R.string.unknown_station)
            
            // Network badge
            if (!station.evNetwork.isNullOrEmpty()) {
                tvNetworkBadge.visibility = View.VISIBLE
                tvNetworkBadge.text = station.evNetwork
            } else {
                tvNetworkBadge.visibility = View.GONE
            }
            
            // Full address
            tvAddress.text = station.getFullAddress()
            
            // Distance
            tvDistance.text = getString(
                R.string.distance_away,
                formatDistance(station.distanceFromUser, useMetric = false)
            )
            
            // Status
            val statusText = station.status ?: getString(R.string.status_unknown)
            val statusColor = when (station.getStatusType()) {
                "available" -> requireContext().getColor(R.color.status_available)
                "limited" -> requireContext().getColor(R.color.status_limited)
                else -> requireContext().getColor(R.color.status_unavailable)
            }
            tvStatus.text = statusText
            tvStatus.setTextColor(statusColor)
            
            // Charger types
            setupChargerTypes(station)
            
            // Connector types
            if (!station.evConnectorTypes.isNullOrEmpty()) {
                tvConnectorTypes.visibility = View.VISIBLE
                tvConnectorTypes.text = getString(
                    R.string.connectors,
                    station.getConnectorTypesString()
                )
            } else {
                tvConnectorTypes.visibility = View.GONE
            }
            
            // Pricing
            if (!station.evPricing.isNullOrEmpty()) {
                tvPricing.visibility = View.VISIBLE
                tvPricing.text = station.getPricingInfo()
            } else {
                tvPricing.visibility = View.GONE
            }
            
            // Hours
            if (!station.accessDaysTime.isNullOrEmpty()) {
                tvHours.visibility = View.VISIBLE
                tvHours.text = station.getOpeningHours()
            } else {
                tvHours.visibility = View.GONE
            }
            
            // Phone
            if (!station.phone.isNullOrEmpty()) {
                tvPhone.visibility = View.VISIBLE
                tvPhone.text = station.phone
            } else {
                tvPhone.visibility = View.GONE
            }
            
            // Facility type
            if (!station.facilityType.isNullOrEmpty()) {
                tvFacilityType.visibility = View.VISIBLE
                tvFacilityType.text = getString(R.string.facility, station.facilityType)
            } else {
                tvFacilityType.visibility = View.GONE
            }
        }
    }
    
    private fun setupChargerTypes(station: ChargingStation) {
        with(binding) {
            // DC Fast Charging
            if (station.evDcFastNum != null && station.evDcFastNum!! > 0) {
                layoutDcFast.visibility = View.VISIBLE
                tvDcFastCount.text = station.evDcFastNum.toString()
            } else {
                layoutDcFast.visibility = View.GONE
            }
            
            // Level 2 Charging
            if (station.evLevel2EvseNum != null && station.evLevel2EvseNum!! > 0) {
                layoutLevel2.visibility = View.VISIBLE
                tvLevel2Count.text = station.evLevel2EvseNum.toString()
            } else {
                layoutLevel2.visibility = View.GONE
            }
            
            // Level 1 Charging
            if (station.evLevel1EvseNum != null && station.evLevel1EvseNum!! > 0) {
                layoutLevel1.visibility = View.VISIBLE
                tvLevel1Count.text = station.evLevel1EvseNum.toString()
            } else {
                layoutLevel1.visibility = View.GONE
            }
        }
    }
    
    private fun setupClickListeners() {
        station?.let { currentStation ->
            // Navigate button
            binding.btnNavigate.setOnClickListener {
                navigateToStation(currentStation)
            }
            
            // Call button
            binding.btnCall.setOnClickListener {
                callStation(currentStation)
            }
            
            // Share button
            binding.btnShare.setOnClickListener {
                shareStation(currentStation)
            }
            
            // Close button
            binding.btnClose.setOnClickListener {
                dismiss()
            }
        }
    }
    
    private fun navigateToStation(station: ChargingStation) {
        if (station.hasValidCoordinates()) {
            val uri = "google.navigation:q=${station.latitude},${station.longitude}"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
            intent.setPackage("com.google.android.apps.maps")
            
            if (intent.resolveActivity(requireActivity().packageManager) != null) {
                startActivity(intent)
            } else {
                // Fallback to browser
                val browserUri = "https://www.google.com/maps/dir/?api=1&destination=${station.latitude},${station.longitude}"
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(browserUri)))
            }
        } else {
            requireContext().toast(getString(R.string.error_invalid_coordinates))
        }
    }
    
    private fun callStation(station: ChargingStation) {
        if (!station.phone.isNullOrEmpty()) {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:${station.phone}")
            }
            startActivity(intent)
        } else {
            requireContext().toast(getString(R.string.no_phone_available))
        }
    }
    
    private fun shareStation(station: ChargingStation) {
        val shareText = buildString {
            append(getString(R.string.check_out_station))
            append("\n\n")
            append(station.name)
            append("\n")
            append(station.getFullAddress())
            if (station.hasValidCoordinates()) {
                append("\n\n")
                append("https://www.google.com/maps/search/?api=1&query=${station.latitude},${station.longitude}")
            }
        }
        
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, station.name)
        }
        
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_station)))
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
