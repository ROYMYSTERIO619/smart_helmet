package com.smarthelmet.companion.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build

/**
 * Enum representing the connection mode of the app.
 * 
 * - ONLINE: Device has internet connectivity (Wi-Fi or mobile data)
 * - OFFLINE: No internet, must rely on GSM/SMS for emergency alerts
 */
enum class ConnectionMode {
    ONLINE,
    OFFLINE
}

/**
 * Utility class for determining network connectivity status.
 * 
 * This is used to decide whether to send accident alerts via:
 * - ONLINE mode: Internet-based notifications (app notifications, cloud API)
 * - OFFLINE mode: GSM/SMS fallback (SIM800L module sends SMS directly)
 * 
 * **How This Works in Production:**
 * The app checks for internet connectivity. If available, it uses the faster,
 * more feature-rich online mode. If not, it falls back to SMS via the helmet's
 * GSM module, ensuring alerts are always sent even without data connection.
 */
object ConnectionModeManager {
    
    /**
     * Determine the current connection mode.
     * 
     * Checks if the device has an active internet connection.
     * 
     * @param context Android context
     * @return ONLINE if internet is available, OFFLINE otherwise
     */
    fun getCurrentMode(context: Context): ConnectionMode {
        return if (isNetworkAvailable(context)) {
            ConnectionMode.ONLINE
        } else {
            ConnectionMode.OFFLINE
        }
    }
    
    /**
     * Check if network is available.
     * 
     * Uses ConnectivityManager to check for active network connections.
     * Supports both old and new Android APIs.
     * 
     * @param context Android context
     * @return True if network is available, false otherwise
     */
    private fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Modern API (Android 6.0+)
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            // Legacy API (Android 5.x and below)
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.isConnected == true
        }
    }
}
