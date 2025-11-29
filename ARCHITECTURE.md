# Smart Helmet Companion - Architecture Documentation

## Table of Contents
1. [Architecture Overview](#architecture-overview)
2. [Layer Responsibilities](#layer-responsibilities)
3. [Data Flow](#data-flow)
4. [Dependency Injection](#dependency-injection)
5. [State Management](#state-management)
6. [Database Design](#database-design)
7. [Extension Points](#extension-points)

---

## Architecture Overview

The Smart Helmet Companion app follows **Clean Architecture** principles combined with **MVVM (Model-View-ViewModel)** pattern and **Repository** pattern.

### Architecture Layers

```
┌─────────────────────────────────────────┐
│         Presentation Layer              │
│  (UI - Jetpack Compose + ViewModels)    │
└──────────────┬──────────────────────────┘
               │
               ↓
┌─────────────────────────────────────────┐
│          Domain Layer                   │
│    (Business Logic + Use Cases)         │
└──────────────┬──────────────────────────┘
               │
               ↓
┌─────────────────────────────────────────┐
│           Data Layer                    │
│  (Repositories + Data Sources)          │
│                                         │
│  ┌─────────────┐    ┌────────────────┐ │
│  │    Local    │    │     Remote     │ │
│  │   (Room)    │    │   (Retrofit)   │ │
│  └─────────────┘    └────────────────┘ │
└─────────────────────────────────────────┘
```

### Key Principles

1. **Separation of Concerns**: Each layer has a single, well-defined responsibility
2. **Dependency Inversion**: High-level modules depend on abstractions (interfaces), not concrete implementations
3. **Unidirectional Data Flow**: Data flows from data layer → domain → presentation
4. **Reactive Programming**: Using Kotlin Flow for reactive, asynchronous data streams
5. **Testability**: Interfaces and dependency injection make testing easy

---

## Layer Responsibilities

### 1. Presentation Layer (`ui/`)

**Components:**
- **Screens**: Composable functions that render UI
- **ViewModels**: Hold UI state and handle user interactions
- **Theme**: Colors, typography, shapes
- **Navigation**: Screen routes and navigation logic

**Responsibilities:**
- Display data to the user
- Handle user input (clicks, text entry)
- Observe ViewModel state and recompose when it changes
- NO business logic or data manipulation

**Example:**
```kotlin
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    
    // UI recomposes automatically when uiState changes
    StatusCard(
        title = "Battery",
        value = "${uiState.helmetStatus?.batteryPercentage}%"
    )
}
```

### 2. Domain Layer (`domain/`)

**Components:**
- **Models**: Business entities (different from database entities)
- **Use Cases**: Encapsulate business logic for specific operations

**Responsibilities:**
- Define business rules
- Coordinate between repositories
- Transform data for presentation
- NO Android dependencies (pure Kotlin)

**Example:**
```kotlin
class DetectAccidentUseCase @Inject constructor(
    private val logsRepository: AccidentLogsRepository,
    private val statusRepository: HelmetStatusRepository
) {
    suspend fun detectAndLog(
        accelerationMagnitude: Float,
        tiltAngle: Float
    ): AccidentEvent {
        // Business logic: determine if this is a real accident
        // Create event, log it, send alerts
    }
}
```

### 3. Data Layer (`data/`)

**Components:**
- **Repositories**: Single source of truth for data
- **Local Data Sources**: Room database (DAOs + Entities)
- **Remote Data Sources**: Retrofit API services
- **DTOs**: Data Transfer Objects for API communication

**Responsibilities:**
- Fetch data from local or remote sources
- Cache data locally
- Provide data as Flow for reactive updates
- Handle data synchronization

**Example:**
```kotlin
class HelmetStatusRepositoryImpl @Inject constructor(
    private val helmetStatusDao: HelmetStatusDao,
    private val mockHelmetService: MockHelmetService
) : HelmetStatusRepository {
    
    override fun getHelmetStatus(): Flow<HelmetStatus?> {
        // Return data from local database as Flow
        return helmetStatusDao.getHelmetStatus()
    }
    
    override suspend fun updateHelmetStatus(status: HelmetStatus) {
        // Update local database
        helmetStatusDao.updateHelmetStatus(status)
    }
}
```

---

## Data Flow

### Read Flow (Display Data)

```
User opens screen
       ↓
Composable collects ViewModel's StateFlow
       ↓
ViewModel observes Repository's Flow
       ↓
Repository queries DAO
       ↓
DAO returns Flow<Data> from Room database
       ↓
Data flows back up: DAO → Repository → ViewModel → UI
       ↓
UI recomposes with new data
```

### Write Flow (User Action)

```
User clicks button
       ↓
Composable calls ViewModel function
       ↓
ViewModel calls Repository suspend function
       ↓
Repository calls DAO suspend function
       ↓
DAO inserts/updates database
       ↓
Room triggers Flow emission
       ↓
New data flows back up (Read Flow)
```

### Example: Adding an Emergency Contact

```
1. User fills form and clicks "Save"
   ↓
2. ContactsScreen calls: viewModel.addContact(contact)
   ↓
3. ContactsViewModel calls: repository.addContact(contact)
   ↓
4. ContactsRepository calls: contactDao.insertContact(contact)
   ↓
5. Room inserts into database
   ↓
6. DAO's Flow<List<Contact>> emits new list
   ↓
7. Repository's Flow emits
   ↓
8. ViewModel's StateFlow updates
   ↓
9. UI recomposes with new contact in list
```

---

## Dependency Injection

We use **Hilt** (built on Dagger) for dependency injection.

### Why Dependency Injection?

1. **Decoupling**: Classes don't create their dependencies
2. **Testability**: Easy to inject mocks/fakes for testing
3. **Lifecycle Management**: Hilt manages object lifecycles
4. **Compile-Time Safety**: Errors caught at compile time

### Hilt Modules

#### DatabaseModule
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SmartHelmetDatabase
    
    @Provides
    @Singleton
    fun provideEmergencyContactDao(db: SmartHelmetDatabase): EmergencyContactDao
    // ... other DAOs
}
```

**What it does:**
- Creates a single Room database instance for the entire app
- Provides all DAOs from that database
- `@Singleton` ensures only one instance exists

#### NetworkModule
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit
    
    @Provides
    @Singleton
    fun provideHelmetApiService(retrofit: Retrofit): HelmetApiService
}
```

**What it does:**
- Creates Retrofit instance with OkHttp client
- Provides API service interfaces
- Configures logging, timeouts, converters

#### RepositoryModule
```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindContactsRepository(
        impl: ContactsRepositoryImpl
    ): ContactsRepository
}
```

**What it does:**
- Binds repository interfaces to implementations
- Uses `@Binds` (more efficient than `@Provides` for simple mappings)

### Injection Points

#### In ViewModels
```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val helmetStatusRepository: HelmetStatusRepository
) : ViewModel() {
    // Hilt automatically provides the repository
}
```

#### In Composables
```kotlin
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    // hiltViewModel() gets the ViewModel from Hilt
}
```

---

## State Management

### StateFlow vs Flow

- **Flow**: Cold stream, starts emitting when collected
- **StateFlow**: Hot stream, always has a current value, caches last emission

### ViewModel State Pattern

```kotlin
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: HelmetStatusRepository
) : ViewModel() {
    
    // UI State data class
    data class HomeUiState(
        val helmetStatus: HelmetStatus? = null,
        val isLoading: Boolean = true,
        val error: String? = null
    )
    
    // Private mutable state (only ViewModel can modify)
    private val _uiState = MutableStateFlow(HomeUiState())
    
    // Public immutable state (UI can only observe)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        // Collect repository Flow and update UI state
        viewModelScope.launch {
            repository.getHelmetStatus()
                .collect { status ->
                    _uiState.update { it.copy(
                        helmetStatus = status,
                        isLoading = false
                    )}
                }
        }
    }
}
```

### UI Observation

```kotlin
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    // Collect state as Compose State
    val uiState by viewModel.uiState.collectAsState()
    
    // UI automatically recomposes when uiState changes
    if (uiState.isLoading) {
        LoadingIndicator()
    } else {
        StatusCard(value = uiState.helmetStatus?.batteryPercentage)
    }
}
```

---

## Database Design

### Room Database Architecture

```
SmartHelmetDatabase (RoomDatabase)
    ├── EmergencyContactDao
    ├── AccidentEventDao
    ├── HelmetStatusDao
    └── AppSettingsDao
```

### Entity Relationships

```
┌─────────────────────┐
│  emergency_contacts │
│  (Many contacts)    │
└─────────────────────┘

┌─────────────────────┐
│  accident_events    │
│  (Many events)      │
└─────────────────────┘

┌─────────────────────┐
│  helmet_status      │
│  (Single row)       │
└─────────────────────┘

┌─────────────────────┐
│  app_settings       │
│  (Single row)       │
└─────────────────────┘
```

### Migration Strategy

**Current Version**: 1

**When to Migrate:**
- Adding new columns
- Changing column types
- Adding new tables
- Removing tables/columns

**Example Migration (v1 → v2):**
```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Add email column to emergency_contacts
        database.execSQL(
            "ALTER TABLE emergency_contacts ADD COLUMN email TEXT"
        )
    }
}

// In DatabaseModule
Room.databaseBuilder(...)
    .addMigrations(MIGRATION_1_2)
    .build()
```

---

## Extension Points

### 1. Bluetooth Integration

**Current**: `MockHelmetService` generates fake data

**Replace with**: `BluetoothHelmetService`

```kotlin
class BluetoothHelmetService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var bluetoothGatt: BluetoothGatt? = null
    
    fun connect(macAddress: String) {
        val device = bluetoothAdapter.getRemoteDevice(macAddress)
        bluetoothGatt = device.connectGatt(context, false, gattCallback)
    }
    
    private val gattCallback = object : BluetoothGattCallback() {
        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic
        ) {
            // Parse incoming data
            val data = characteristic.value
            val helmetStatus = parseHelmetData(data)
            
            // Update repository
            viewModelScope.launch {
                repository.updateHelmetStatus(helmetStatus)
            }
        }
    }
}
```

**ESP32 Side (Arduino/C++):**
```cpp
#include <BLEDevice.h>
#include <BLEServer.h>

BLECharacteristic *pCharacteristic;

void setup() {
    BLEDevice::init("SmartHelmet");
    BLEServer *pServer = BLEDevice::createServer();
    BLEService *pService = pServer->createService(SERVICE_UUID);
    
    pCharacteristic = pService->createCharacteristic(
        CHARACTERISTIC_UUID,
        BLECharacteristic::PROPERTY_READ | 
        BLECharacteristic::PROPERTY_NOTIFY
    );
    
    pService->start();
}

void loop() {
    // Read sensors
    float batteryVoltage = readBattery();
    float lat = gps.latitude();
    float lon = gps.longitude();
    
    // Create JSON
    String json = "{\"battery\":" + String(batteryVoltage) + 
                  ",\"lat\":" + String(lat) + 
                  ",\"lon\":" + String(lon) + "}";
    
    // Send via BLE
    pCharacteristic->setValue(json.c_str());
    pCharacteristic->notify();
    
    delay(1000);
}
```

### 2. Cloud API Integration

**Current**: API calls are logged but not executed

**Replace with**: Real API implementation

```kotlin
class AccidentLogsRepositoryImpl @Inject constructor(
    private val accidentEventDao: AccidentEventDao,
    private val apiService: HelmetApiService
) : AccidentLogsRepository {
    
    override suspend fun sendAccidentAlert(
        event: AccidentEvent,
        emergencyContacts: List<String>
    ): Boolean {
        return try {
            // Create API request
            val request = AccidentAlertRequest(...)
            
            // Make actual API call
            val response = apiService.sendAccidentAlert(request)
            
            // Check if successful
            response.isSuccessful && response.body()?.success == true
        } catch (e: Exception) {
            Log.e(TAG, "API call failed", e)
            false
        }
    }
}
```

**Backend (Node.js/Express example):**
```javascript
app.post('/api/v1/accident-alert', async (req, res) => {
    const { timestamp, latitude, longitude, emergencyContacts } = req.body;
    
    // Store in database
    await db.accidents.insert({
        timestamp,
        location: { lat: latitude, lon: longitude }
    });
    
    // Send push notifications to emergency contacts
    for (const contact of emergencyContacts) {
        await sendPushNotification(contact, {
            title: "Accident Detected!",
            body: `Location: ${latitude}, ${longitude}`
        });
    }
    
    res.json({ success: true, alertId: generatedId });
});
```

### 3. Machine Learning for Accident Detection

**Add TensorFlow Lite model:**

```kotlin
class AccidentDetectionML @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private lateinit var interpreter: Interpreter
    
    init {
        // Load TFLite model
        val model = loadModelFile("accident_detection.tflite")
        interpreter = Interpreter(model)
    }
    
    fun predictAccident(
        accelX: Float, accelY: Float, accelZ: Float,
        gyroX: Float, gyroY: Float, gyroZ: Float
    ): Float {
        // Prepare input
        val input = arrayOf(floatArrayOf(accelX, accelY, accelZ, gyroX, gyroY, gyroZ))
        
        // Run inference
        val output = Array(1) { FloatArray(1) }
        interpreter.run(input, output)
        
        // Return probability (0.0 - 1.0)
        return output[0][0]
    }
}
```

**Training the Model (Python/TensorFlow):**
```python
import tensorflow as tf

# Collect real accident data from MPU6050
# Label: 1 = accident, 0 = normal riding

model = tf.keras.Sequential([
    tf.keras.layers.Dense(64, activation='relu', input_shape=(6,)),
    tf.keras.layers.Dropout(0.2),
    tf.keras.layers.Dense(32, activation='relu'),
    tf.keras.layers.Dense(1, activation='sigmoid')
])

model.compile(optimizer='adam', loss='binary_crossentropy', metrics=['accuracy'])
model.fit(X_train, y_train, epochs=50, validation_data=(X_val, y_val))

# Convert to TFLite
converter = tf.lite.TFLiteConverter.from_keras_model(model)
tflite_model = converter.convert()

# Save model
with open('accident_detection.tflite', 'wb') as f:
    f.write(tflite_model)
```

---

## Summary

This architecture provides:

✅ **Separation of Concerns**: Each layer has clear responsibilities  
✅ **Testability**: Interfaces and DI make testing easy  
✅ **Scalability**: Easy to add new features without breaking existing code  
✅ **Maintainability**: Code is organized and well-documented  
✅ **Extensibility**: Clear extension points for real hardware integration  
✅ **Type Safety**: Kotlin's type system prevents many runtime errors  
✅ **Reactive**: Flow-based architecture for automatic UI updates  

The current implementation uses mock data, but the architecture is designed to seamlessly integrate with real hardware, cloud services, and advanced features like machine learning.
