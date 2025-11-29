package com.smarthelmet.companion

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smarthelmet.companion.ui.navigation.Screen
import com.smarthelmet.companion.ui.screens.home.HomeScreen
import com.smarthelmet.companion.ui.screens.splash.SplashScreen
import com.smarthelmet.companion.ui.theme.SmartHelmetTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity for the Smart Helmet Companion app.
 * 
 * This is the single activity that hosts all Compose screens.
 * It handles:
 * - Permission requests (location, notifications)
 * - Navigation setup
 * - Theme application
 * 
 * @AndroidEntryPoint enables Hilt dependency injection in this activity.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    /**
     * Permission launcher for requesting runtime permissions.
     * 
     * We need:
     * - Location permissions for GPS tracking
     * - Notification permission (Android 13+) for accident alerts
     */
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Handle permission results
        permissions.entries.forEach { entry ->
            val permission = entry.key
            val isGranted = entry.value
            
            // Log permission status (in production, handle denials appropriately)
            if (!isGranted) {
                // User denied permission - could show explanation dialog
                android.util.Log.w("MainActivity", "Permission denied: $permission")
            }
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request necessary permissions
        requestPermissions()
        
        setContent {
            // Get theme preference from settings (default to system)
            var darkTheme by remember { mutableStateOf(false) }
            
            SmartHelmetTheme(darkTheme = darkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Set up navigation
                    AppNavigation()
                }
            }
        }
    }
    
    /**
     * Request runtime permissions required by the app.
     * 
     * Permissions needed:
     * - ACCESS_FINE_LOCATION: For precise GPS tracking
     * - ACCESS_COARSE_LOCATION: Fallback for approximate location
     * - POST_NOTIFICATIONS: For showing accident alerts (Android 13+)
     */
    private fun requestPermissions() {
        val permissionsToRequest = mutableListOf<String>()
        
        // Location permissions
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
            permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        
        // Notification permission (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        // Request permissions if needed
        if (permissionsToRequest.isNotEmpty()) {
            permissionLauncher.launch(permissionsToRequest.toTypedArray())
        }
    }
}

/**
 * Main navigation composable.
 * 
 * Sets up the NavHost with all app screens and navigation logic.
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash screen
        composable(Screen.Splash.route) {
            SplashScreen(
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                },
                onNavigateToHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Onboarding screen
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }
        
        // Home screen
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToLiveRide = { navController.navigate(Screen.LiveRide.route) },
                onNavigateToContacts = { navController.navigate(Screen.Contacts.route) },
                onNavigateToLogs = { navController.navigate(Screen.Logs.route) },
                onNavigateToInfo = { navController.navigate(Screen.Info.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
            )
        }
        
        // Additional screens will be added here
        // For now, create placeholder screens to make the app functional
    }
}

/**
 * Placeholder onboarding screen.
 * Full implementation will be added in the complete version.
 */
@Composable
fun OnboardingScreen(onComplete: () -> Unit) {
    // Simplified implementation - auto-complete for now
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(1000)
        onComplete()
    }
}
