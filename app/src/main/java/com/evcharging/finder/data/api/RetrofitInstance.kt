package com.evcharging.finder.data.api

import com.evcharging.finder.BuildConfig
import com.evcharging.finder.utils.Constants
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * Singleton object for Retrofit instance creation
 */
object RetrofitInstance {
    
    /**
     * Lazy initialization of Retrofit instance
     */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(Constants.BASE_URL)
            .client(getOkHttpClient())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    /**
     * API service instance
     */
    val apiService: EVChargerApiService by lazy {
        retrofit.create(EVChargerApiService::class.java)
    }
    
    /**
     * Configure OkHttpClient with interceptors and timeouts
     */
    private fun getOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(getLoggingInterceptor())
            .addInterceptor(getHeaderInterceptor())
            .connectTimeout(Constants.NETWORK_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(Constants.NETWORK_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(Constants.NETWORK_TIMEOUT, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
    
    /**
     * Logging interceptor for debugging network calls
     */
    private fun getLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor { message ->
            Timber.tag("OkHttp").d(message)
        }.apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
    }
    
    /**
     * Header interceptor for adding common headers
     */
    private fun getHeaderInterceptor() = okhttp3.Interceptor { chain ->
        val original = chain.request()
        val request = original.newBuilder()
            .header("Accept", "application/json")
            .header("Content-Type", "application/json")
            .method(original.method, original.body)
            .build()
        
        chain.proceed(request)
    }
    
    /**
     * Cache configuration (optional, for offline support)
     */
    private fun getCache(cacheDir: File?): Cache? {
        return try {
            cacheDir?.let {
                val httpCacheDirectory = File(it, "http-cache")
                Cache(httpCacheDirectory, Constants.CACHE_SIZE)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error creating cache")
            null
        }
    }
}
