package com.smarthelmet.companion.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.smarthelmet.companion.ui.theme.*
import com.smarthelmet.companion.util.ConnectionMode
import com.smarthelmet.companion.util.ConnectionModeManager

/**
 * Home/Dashboard screen.
 * 
 * Displays:
 * - Helmet connection status
 * - Battery level
 * - GPS status
 * - GSM signal strength
 * - Online/Offline mode indicator
 * - Quick action buttons to navigate to other screens
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToLiveRide: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToLogs: () -> Unit,
    onNavigateToInfo: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Update connection mode
    LaunchedEffect(Unit) {
        val mode = ConnectionModeManager.getCurrentMode(context)
        viewModel.updateConnectionMode(mode)
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Helmet Dashboard") },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Connection Mode Indicator
            ConnectionModeCard(uiState.connectionMode)
            
            // Status Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCard(
                    title = "Helmet",
                    value = if (uiState.helmetStatus?.isConnected == true) "Connected" else "Disconnected",
                    icon = Icons.Default.Bluetooth,
                    color = if (uiState.helmetStatus?.isConnected == true) Success else Error,
                    modifier = Modifier.weight(1f)
                )
                
                StatusCard(
                    title = "Battery",
                    value = "${uiState.helmetStatus?.batteryPercentage ?: 0}%",
                    icon = Icons.Default.BatteryFull,
                    color = getBatteryColor(uiState.helmetStatus?.batteryPercentage ?: 0),
                    modifier = Modifier.weight(1f)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusCard(
                    title = "GPS",
                    value = if (uiState.helmetStatus?.hasGpsLock == true) "Locked" else "Searching",
                    icon = Icons.Default.LocationOn,
                    color = if (uiState.helmetStatus?.hasGpsLock == true) Success else Warning,
                    modifier = Modifier.weight(1f)
                )
                
                StatusCard(
                    title = "GSM",
                    value = "Signal ${uiState.helmetStatus?.gsmSignalStrength ?: 0}/31",
                    icon = Icons.Default.SignalCellularAlt,
                    color = Info,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Quick Actions
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            ActionButton(
                title = "Live Ride View",
                subtitle = "Track your current ride",
                icon = Icons.Default.Map,
                onClick = onNavigateToLiveRide
            )
            
            ActionButton(
                title = "Emergency Contacts",
                subtitle = "Manage your emergency contacts",
                icon = Icons.Default.Contacts,
                onClick = onNavigateToContacts
            )
            
            ActionButton(
                title = "Accident Logs",
                subtitle = "View accident history",
                icon = Icons.Default.History,
                onClick = onNavigateToLogs
            )
            
            ActionButton(
                title = "Helmet Info",
                subtitle = "Learn about the smart helmet",
                icon = Icons.Default.Info,
                onClick = onNavigateToInfo
            )
        }
    }
}

@Composable
fun ConnectionModeCard(mode: ConnectionMode) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (mode == ConnectionMode.ONLINE) Success else OfflineMode
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (mode == ConnectionMode.ONLINE) Icons.Default.CloudDone else Icons.Default.CloudOff,
                contentDescription = null,
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = if (mode == ConnectionMode.ONLINE) "Online Mode" else "Offline Mode",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (mode == ConnectionMode.ONLINE) 
                        "Alerts via app and internet" 
                    else 
                        "Alerts via GSM/SMS only",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
fun StatusCard(
    title: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            )
        }
    }
}

fun getBatteryColor(percentage: Int): Color {
    return when {
        percentage > 50 -> BatteryGood
        percentage > 20 -> BatteryMedium
        else -> BatteryLow
    }
}
