package com.smarthelmet.companion.ui.navigation

/**
 * Sealed class representing all navigation destinations in the app.
 * 
 * Using a sealed class ensures type safety and makes it easy to handle
 * all possible navigation destinations in a when expression.
 * 
 * Each screen has a route (string identifier) used by Compose Navigation.
 */
sealed class Screen(val route: String) {
    /**
     * Splash screen - shown on app launch
     */
    object Splash : Screen("splash")
    
    /**
     * Onboarding screen - shown on first launch
     */
    object Onboarding : Screen("onboarding")
    
    /**
     * Home/Dashboard screen - main screen
     */
    object Home : Screen("home")
    
    /**
     * Live Ride View screen - shows current ride data and map
     */
    object LiveRide : Screen("live_ride")
    
    /**
     * Emergency Contacts screen - manage emergency contacts
     */
    object Contacts : Screen("contacts")
    
    /**
     * Accident Logs screen - list of past accidents
     */
    object Logs : Screen("logs")
    
    /**
     * Accident Log Detail screen - details of a specific accident
     * Takes a log ID as a parameter
     */
    object LogDetail : Screen("log_detail/{logId}") {
        fun createRoute(logId: Long) = "log_detail/$logId"
    }
    
    /**
     * Helmet Info screen - project details and hardware info
     */
    object Info : Screen("info")
    
    /**
     * Settings screen - app settings and preferences
     */
    object Settings : Screen("settings")
}
