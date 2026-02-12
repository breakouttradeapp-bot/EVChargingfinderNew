package com.evcharging.finder.ui.main

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.evcharging.finder.R
import com.evcharging.finder.data.model.ChargingStation
import com.evcharging.finder.utils.formatDistance

/**
 * RecyclerView adapter for displaying charging stations in a list
 */
class StationAdapter(
    private val onStationClick: (ChargingStation) -> Unit,
    private val onNavigateClick: (ChargingStation) -> Unit
) : ListAdapter<ChargingStation, StationAdapter.StationViewHolder>(StationDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_charging_station, parent, false)
        return StationViewHolder(view, onStationClick, onNavigateClick)
    }
    
    override fun onBindViewHolder(holder: StationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
    
    /**
     * ViewHolder for charging station item
     */
    class StationViewHolder(
        itemView: View,
        private val onStationClick: (ChargingStation) -> Unit,
        private val onNavigateClick: (ChargingStation) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {
        
        private val stationName: TextView = itemView.findViewById(R.id.tvStationName)
        private val stationAddress: TextView = itemView.findViewById(R.id.tvStationAddress)
        private val stationDistance: TextView = itemView.findViewById(R.id.tvStationDistance)
        private val chargerInfo: TextView = itemView.findViewById(R.id.tvChargerInfo)
        private val networkBadge: TextView = itemView.findViewById(R.id.tvNetworkBadge)
        private val statusIndicator: View = itemView.findViewById(R.id.viewStatusIndicator)
        private val iconChargerType: ImageView = itemView.findViewById(R.id.iconChargerType)
        private val btnNavigate: View = itemView.findViewById(R.id.btnNavigate)
        
        fun bind(station: ChargingStation) {
            // Station name
            stationName.text = station.name ?: "Unknown Station"
            
            // Address
            stationAddress.text = station.getShortAddress()
            
            // Distance
            stationDistance.text = formatDistance(station.distanceFromUser, useMetric = false)
            
            // Charger info
            chargerInfo.text = station.getChargerTypeSummary()
            
            // Network badge
            if (!station.evNetwork.isNullOrEmpty()) {
                networkBadge.visibility = View.VISIBLE
                networkBadge.text = station.evNetwork
            } else {
                networkBadge.visibility = View.GONE
            }
            
            // Status indicator color
            val statusColor = when (station.getStatusType()) {
                "available" -> itemView.context.getColor(R.color.status_available)
                "limited" -> itemView.context.getColor(R.color.status_limited)
                else -> itemView.context.getColor(R.color.status_unavailable)
            }
            statusIndicator.setBackgroundColor(statusColor)
            
            // Charger type icon
            when {
                station.hasDcFastCharging() -> {
                    iconChargerType.setImageResource(R.drawable.ic_flash_on)
                    iconChargerType.setColorFilter(
                        itemView.context.getColor(R.color.charger_dc_fast)
                    )
                }
                station.hasLevel2Charging() -> {
                    iconChargerType.setImageResource(R.drawable.ic_ev_station)
                    iconChargerType.setColorFilter(
                        itemView.context.getColor(R.color.charger_level2)
                    )
                }
                else -> {
                    iconChargerType.setImageResource(R.drawable.ic_power)
                    iconChargerType.setColorFilter(
                        itemView.context.getColor(R.color.charger_level1)
                    )
                }
            }
            
            // Click listeners
            itemView.setOnClickListener {
                onStationClick(station)
            }
            
            btnNavigate.setOnClickListener {
                onNavigateClick(station)
            }
        }
    }
    
    /**
     * DiffUtil callback for efficient list updates
     */
    class StationDiffCallback : DiffUtil.ItemCallback<ChargingStation>() {
        override fun areItemsTheSame(
            oldItem: ChargingStation,
            newItem: ChargingStation
        ): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(
            oldItem: ChargingStation,
            newItem: ChargingStation
        ): Boolean {
            return oldItem == newItem
        }
    }
}
