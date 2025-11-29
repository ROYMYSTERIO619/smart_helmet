# Smart Helmet Companion – Idea-O-Meter

An Android companion application for a smart helmet system that detects accidents and sends emergency alerts.

## 🎯 Project Overview

The Smart Helmet Companion app works with a smart helmet equipped with:
- **ESP32 microcontroller** - Main processing unit
- **NEO-6 GPS module** - Location tracking
- **SIM800L GSM module** - SMS emergency alerts
- **MPU6050** - Gyroscope + accelerometer for accident detection
- **Type-C charging** + **LiPo battery** (3.7V, 2000mAh)

### Core Features
- ✅ **Accident Detection**: Automatic detection using IMU sensor data
- ✅ **Dual-Mode Alerts**: Online (internet) and Offline (GSM/SMS fallback)
- ✅ **GPS Tracking**: Real-time location monitoring
- ✅ **Emergency Contacts**: Manage contacts for automatic alerts
- ✅ **Accident Logs**: Historical record of detected incidents
- ✅ **Project Information**: Hardware details, features, and funding pitch

---

## 🏗️ Tech Stack

### Core Technologies
- **Language**: Kotlin 100%
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Architecture**: MVVM + Repository Pattern + Clean Architecture
- **Dependency Injection**: Hilt
- **Database**: Room (SQLite)
- **Networking**: Retrofit + OkHttp
- **Async**: Kotlin Coroutines + Flow
- **Navigation**: Compose Navigation
- **Maps**: Google Maps Compose

### Key Dependencies
```gradle
- Compose BOM 2024.02.00
- Hilt 2.48
- Room 2.6.1
- Retrofit 2.9.0
- Coroutines 1.7.3
- Maps Compose 4.3.0
```

---

## 📱 Features & Screens

### 1. Splash & Onboarding
- App logo and tagline
- First-launch onboarding explaining key features

### 2. Home/Dashboard
- Helmet connection status
- Battery level (percentage and voltage)
- GPS lock status
- GSM signal strength
- Online/Offline mode indicator
- Quick action buttons

### 3. Live Ride View
- Real-time GPS location on map
- Current speed
- Helmet orientation/tilt
- Accident detection status
- Test accident trigger button

### 4. Emergency Contacts
- Add/Edit/Delete contacts
- Set primary contact for offline alerts
- Phone number validation

### 5. Accident Logs
- List of past accident events
- Detailed view with map, sensor data, alert status
- Export logs to JSON

### 6. Helmet Info
- **Hardware Tab**: Component details (ESP32, GPS, GSM, MPU6050, battery)
- **Features Tab**: Accident detection, GPS, GSM, dual modes
- **Pricing Tab**: Cost comparison (traditional vs smart helmet)
- **Funding Tab**: Why invest in this project

### 7. Settings
- Enable/disable notifications
- Test mode toggle
- Dark/Light theme
- Auto-export logs
- Export logs manually

---

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK with API 34
- Google Maps API key

### Steps

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd smart_helmet
   ```

2. **Get a Google Maps API Key**
   - Go to [Google Cloud Console](https://console.cloud.google.com/)
   - Create a new project or select existing
   - Enable "Maps SDK for Android"
   - Create credentials → API Key
   - Restrict the key to Android apps (recommended)

3. **Add API Key**
   
   Create or edit `local.properties` in the project root:
   ```properties
   MAPS_API_KEY=YOUR_API_KEY_HERE
   ```

4. **Open in Android Studio**
   - Open Android Studio
   - File → Open → Select the `smart_helmet` directory
   - Wait for Gradle sync to complete

5. **Build and Run**
   - Connect an Android device or start an emulator (API 24+)
   - Click Run (▶️) or press Shift+F10
   - Select your device
   - App will install and launch

---

## 🔄 Data Flow & Architecture

### Current Implementation (Mock/Simulated)
```
MockHelmetService → Repository → ViewModel → UI
      ↓
  Room Database
```

All hardware interactions are currently simulated:
- Helmet status updates every 3 seconds (mock data)
- GPS coordinates use Delhi, India as default with slight drift
- Accident detection generates random realistic sensor values
- Battery slowly drains in simulation

### Future Production Flow
```
ESP32 (Bluetooth/Wi-Fi) → Android Service → Repository → ViewModel → UI
                              ↓
                         Room Database
                              ↓
                         Cloud API (optional)
```

---

## 🔌 Hardware Integration Guide

### Replacing Mock with Real Hardware

#### 1. Bluetooth Integration
Replace `MockHelmetService` with a Bluetooth service:

```kotlin
class BluetoothHelmetService @Inject constructor() {
    private var bluetoothGatt: BluetoothGatt? = null
    
    fun connect(macAddress: String) {
        // Use Android Bluetooth APIs
        // BluetoothAdapter, BluetoothGatt, BluetoothGattCallback
    }
    
    fun setupGattCharacteristics() {
        // Define custom GATT service UUID
        // Characteristics for: battery, GPS, MPU6050, GSM
    }
    
    fun parseIncomingData(data: ByteArray): HelmetStatus {
        // Parse byte array to HelmetStatus
    }
}
```

**ESP32 Side:**
- Create a BLE GATT server
- Define custom service and characteristics
- Send data as JSON or binary format
- Example: `{"battery": 3.8, "gps": {"lat": 12.34, "lon": 56.78}, ...}`

#### 2. Accident Detection Algorithm
On ESP32, implement real-time MPU6050 monitoring:

```cpp
void checkForAccident() {
    // Read MPU6050 at 100-200 Hz
    float accelMagnitude = sqrt(ax*ax + ay*ay + az*az);
    
    if (accelMagnitude > THRESHOLD) {
        // Potential accident
        // Check gyroscope for rotation
        // Apply filtering (moving average, Kalman filter)
        // Trigger alert if conditions met
    }
}
```

**Thresholds:**
- Acceleration: > 30 m/s² (3G)
- Tilt: > 45 degrees
- Duration: Sustained for > 100ms

#### 3. GSM/SMS Integration
When offline mode is detected:

```kotlin
// On ESP32 side (SIM800L)
void sendSMS(String phoneNumber, String message) {
    Serial.println("AT+CMGF=1"); // Text mode
    Serial.println("AT+CMGS=\"" + phoneNumber + "\"");
    Serial.println(message);
    Serial.write(26); // Ctrl+Z to send
}
```

**Android Side:**
- Detect offline mode (no internet)
- Send command to ESP32 via Bluetooth
- ESP32 triggers SIM800L to send SMS

---

## 📊 Database Schema

### Tables

#### emergency_contacts
| Column | Type | Description |
|--------|------|-------------|
| id | Long | Primary key (auto-increment) |
| name | String | Contact name |
| phoneNumber | String | Phone number |
| relationship | String | Relationship to user |
| isPrimary | Boolean | Primary contact flag |
| createdAt | Long | Timestamp |

#### accident_events
| Column | Type | Description |
|--------|------|-------------|
| id | Long | Primary key |
| timestamp | Long | When accident occurred |
| latitude | Double | GPS latitude |
| longitude | Double | GPS longitude |
| address | String? | Reverse geocoded address |
| accelerationMagnitude | Float | Peak acceleration (m/s²) |
| tiltAngle | Float | Helmet tilt (degrees) |
| alertType | String | ONLINE/OFFLINE_SMS/FAILED |
| status | String | SENT/FAILED/SIMULATED |
| details | String? | Additional info |

#### helmet_status
| Column | Type | Description |
|--------|------|-------------|
| id | Int | Always 1 (single row) |
| isConnected | Boolean | Helmet connection status |
| batteryPercentage | Int | Battery % (0-100) |
| batteryVoltage | Float | Voltage (3.0-4.2V) |
| hasGpsLock | Boolean | GPS lock status |
| gsmSignalStrength | Int | Signal (0-31) |
| latitude | Double? | Current latitude |
| longitude | Double? | Current longitude |
| speed | Float? | Speed in km/h |
| lastUpdated | Long | Timestamp |

#### app_settings
| Column | Type | Description |
|--------|------|-------------|
| id | Int | Always 1 |
| notificationsEnabled | Boolean | Show notifications |
| testModeEnabled | Boolean | Test mode active |
| isDarkTheme | Boolean | Dark theme preference |
| autoExportLogs | Boolean | Auto-export logs |

---

## 🧪 Testing

### Manual Testing Checklist
- [ ] App builds without errors
- [ ] Splash screen shows and navigates
- [ ] Home screen displays helmet status
- [ ] Status updates every 3 seconds
- [ ] Online/Offline mode indicator works
- [ ] Navigation to all screens works
- [ ] Emergency contacts CRUD operations
- [ ] Accident logs display correctly
- [ ] Settings persist after app restart
- [ ] Dark theme toggle works
- [ ] Export logs creates JSON file

### Test Accident Detection
1. Navigate to Live Ride View
2. Tap "Trigger Test Accident"
3. Verify notification appears
4. Check Accident Logs for new entry
5. View log details with map

---

## 📁 Project Structure

```
smart_helmet/
├── app/
│   ├── src/main/
│   │   ├── java/com/smarthelmet/companion/
│   │   │   ├── SmartHelmetApplication.kt
│   │   │   ├── MainActivity.kt
│   │   │   ├── data/
│   │   │   │   ├── local/
│   │   │   │   │   ├── entity/      # Room entities
│   │   │   │   │   ├── dao/         # Data Access Objects
│   │   │   │   │   └── database/    # Database class
│   │   │   │   ├── remote/
│   │   │   │   │   ├── api/         # Retrofit interfaces
│   │   │   │   │   ├── dto/         # Data Transfer Objects
│   │   │   │   │   └── mock/        # Mock services
│   │   │   │   └── repository/      # Repository implementations
│   │   │   ├── di/                  # Hilt modules
│   │   │   ├── ui/
│   │   │   │   ├── theme/           # Compose theme
│   │   │   │   ├── navigation/      # Navigation setup
│   │   │   │   └── screens/         # All screens
│   │   │   └── util/                # Utility classes
│   │   ├── res/                     # Resources
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── README.md
└── ARCHITECTURE.md
```

---

## 🎓 Learning Resources

### Understanding the Code
- See `ARCHITECTURE.md` for detailed architecture explanation
- Each file has comprehensive KDoc comments
- Repository pattern explained in repository classes
- MVVM pattern demonstrated in ViewModels

### Extending the Project
1. **Add Cloud Sync**: Implement real API calls in repositories
2. **Add ML Model**: Integrate TensorFlow Lite for better accident detection
3. **Add Route Tracking**: Store GPS waypoints for ride history
4. **Add Analytics**: Track ride statistics (distance, time, avg speed)
5. **Add Social Features**: Share rides with friends/family

---

## 🤝 Contributing

This project is designed for:
- Research and academic purposes
- Hackathons and expos
- Learning Android development
- Commercial scaling (with proper testing)

### Future Enhancements
- [ ] Real Bluetooth integration with ESP32
- [ ] Cloud backend with user authentication
- [ ] ML-based accident detection
- [ ] Family tracking features
- [ ] Insurance integration
- [ ] Emergency services API integration

---

## 📄 License

This project is created for educational and research purposes.

---

## 📞 Support

For questions about:
- **Hardware integration**: See `ARCHITECTURE.md` section on Bluetooth/GSM
- **Code structure**: Check inline KDoc comments
- **Database**: See database schema above
- **API integration**: See `HelmetApiService.kt` comments

---

## 🌟 Why This Project Matters

### Life-Saving Potential
- **Instant Alerts**: Automatic notification to emergency contacts
- **GPS Location**: Exact accident location sent immediately
- **Offline Capability**: Works even without internet (GSM fallback)
- **Fast Response**: Reduces emergency response time

### Innovation
- Combines IoT, mobile, and safety technology
- Scalable architecture for commercial deployment
- Open for AI/ML enhancements
- Suitable for research and development

### Market Potential
- Growing demand for smart safety equipment
- Insurance companies interested in rider safety data
- Government initiatives for road safety
- Affordable compared to traditional emergency systems

---

**Built with ❤️ for safer roads**
