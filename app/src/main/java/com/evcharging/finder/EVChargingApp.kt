package com.evcharging.finder

import android.app.Application
import com.google.android.gms.ads.MobileAds
import timber.log.Timber

/**
 * Application class for global initialization
 */
class EVChargingApp : Application() {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize Timber for logging
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        
        // Initialize AdMob
        initializeAdMob()
        
        Timber.d("EVChargingApp initialized")
    }

    private fun initializeAdMob() {
        try {
            MobileAds.initialize(this) { initializationStatus ->
                val statusMap = initializationStatus.adapterStatusMap
                for (adapterClass in statusMap.keys) {
                    val status = statusMap[adapterClass]
                    Timber.d(
                        "Adapter name: ${adapterClass}, " +
                        "Description: ${status?.description}, " +
                        "Latency: ${status?.latency}"
                    )
                }
                Timber.d("AdMob initialization complete")
            }
        } catch (e: Exception) {
            Timber.e(e, "Error initializing AdMob")
        }
    }
}
