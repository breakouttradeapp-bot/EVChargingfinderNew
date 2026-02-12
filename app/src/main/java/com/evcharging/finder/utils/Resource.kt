package com.evcharging.finder.utils

/**
 * A generic class that holds a value with its loading status.
 * Used to wrap network responses for better state management.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val exception: Exception? = null) : Resource<Nothing>()
    object Loading : Resource<Nothing>()
    
    /**
     * Returns true if this is a Success instance
     */
    val isSuccess: Boolean
        get() = this is Success
    
    /**
     * Returns true if this is an Error instance
     */
    val isError: Boolean
        get() = this is Error
    
    /**
     * Returns true if this is a Loading instance
     */
    val isLoading: Boolean
        get() = this is Loading
    
    /**
     * Returns data if Success, null otherwise
     */
    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }
    
    /**
     * Returns data if Success, throws exception if Error, null if Loading
     */
    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Error -> throw exception ?: Exception(message)
        is Loading -> throw IllegalStateException("Resource is still loading")
    }
    
    companion object {
        /**
         * Helper function to create Success instance
         */
        fun <T> success(data: T): Resource<T> = Success(data)
        
        /**
         * Helper function to create Error instance
         */
        fun error(message: String, exception: Exception? = null): Resource<Nothing> = 
            Error(message, exception)
        
        /**
         * Helper function to create Loading instance
         */
        fun loading(): Resource<Nothing> = Loading
    }
}

/**
 * Extension function to map Resource data
 */
inline fun <T, R> Resource<T>.map(transform: (T) -> R): Resource<R> {
    return when (this) {
        is Resource.Success -> Resource.Success(transform(data))
        is Resource.Error -> Resource.Error(message, exception)
        is Resource.Loading -> Resource.Loading
    }
}

/**
 * Extension function to perform action on Success
 */
inline fun <T> Resource<T>.onSuccess(action: (T) -> Unit): Resource<T> {
    if (this is Resource.Success) {
        action(data)
    }
    return this
}

/**
 * Extension function to perform action on Error
 */
inline fun <T> Resource<T>.onError(action: (String, Exception?) -> Unit): Resource<T> {
    if (this is Resource.Error) {
        action(message, exception)
    }
    return this
}

/**
 * Extension function to perform action on Loading
 */
inline fun <T> Resource<T>.onLoading(action: () -> Unit): Resource<T> {
    if (this is Resource.Loading) {
        action()
    }
    return this
}
