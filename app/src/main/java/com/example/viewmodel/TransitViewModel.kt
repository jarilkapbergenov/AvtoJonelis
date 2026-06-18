package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.network.GeminiService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.sqrt

enum class AppScreen {
    MAP, ROUTES, CHAT, ADMIN
}

data class LocationItem(
    val name: String,
    val lat: Double,
    val lng: Double,
    val description: String
)

class TransitViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = TransitRepository(database.transitDao())
    private val geminiService = GeminiService()

    // Firebase configurations
    private val _firebaseApiKey = MutableStateFlow("")
    val firebaseApiKey: StateFlow<String> = _firebaseApiKey.asStateFlow()

    private val _firebaseProjectId = MutableStateFlow("")
    val firebaseProjectId: StateFlow<String> = _firebaseProjectId.asStateFlow()

    private val _firebaseAppId = MutableStateFlow("")
    val firebaseAppId: StateFlow<String> = _firebaseAppId.asStateFlow()

    private val _firebaseSyncEnabled = MutableStateFlow(false)
    val firebaseSyncEnabled: StateFlow<Boolean> = _firebaseSyncEnabled.asStateFlow()

    private val _firebaseConnectionState = MutableStateFlow("Unconfigured") // Unconfigured, Connected, Failed
    val firebaseConnectionState: StateFlow<String> = _firebaseConnectionState.asStateFlow()

    init {
        // Load initial Firebase configuration
        val (key, proj, app) = FirebaseService.getSavedConfig(application)
        _firebaseApiKey.value = key
        _firebaseProjectId.value = proj
        _firebaseAppId.value = app
        _firebaseSyncEnabled.value = FirebaseService.isSyncEnabled(application)

        if (FirebaseService.tryInit(application)) {
            _firebaseConnectionState.value = "Connected"
            if (_firebaseSyncEnabled.value) {
                FirebaseService.syncFromFirestore(application, database.transitDao(), viewModelScope)
            }
        } else if (FirebaseService.isConfigured(application)) {
            _firebaseConnectionState.value = "Failed"
        } else {
            _firebaseConnectionState.value = "Unconfigured"
        }
    }

    fun updateFirebaseConfig(apiKey: String, projectId: String, appId: String, enabled: Boolean) {
        val application = getApplication<Application>()
        _firebaseApiKey.value = apiKey
        _firebaseProjectId.value = projectId
        _firebaseAppId.value = appId
        _firebaseSyncEnabled.value = enabled

        val initialized = FirebaseService.updateConfig(application, apiKey, projectId, appId, enabled)
        if (initialized) {
            _firebaseConnectionState.value = "Connected"
            if (enabled) {
                FirebaseService.syncFromFirestore(application, database.transitDao(), viewModelScope)
                // Upload existing local routes to populate fresh Firestore DB!
                viewModelScope.launch {
                    val localRoutes = repository.getAllRoutes()
                    localRoutes.forEach {
                        FirebaseService.uploadRouteToFirestore(application, it)
                    }
                }
            }
        } else {
            _firebaseConnectionState.value = "Failed"
        }
    }

    fun toggleFirebaseSync(enabled: Boolean) {
        val application = getApplication<Application>()
        _firebaseSyncEnabled.value = enabled
        FirebaseService.setSyncEnabled(application, enabled)
        if (enabled) {
            if (FirebaseService.tryInit(application)) {
                _firebaseConnectionState.value = "Connected"
                FirebaseService.syncFromFirestore(application, database.transitDao(), viewModelScope)
            } else {
                _firebaseConnectionState.value = "Failed"
            }
        }
    }

    // Screen State
    private val _currentScreen = MutableStateFlow(AppScreen.MAP)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Language State
    private val _appLanguage = MutableStateFlow(AppLanguage.UZ)
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
    }

    // List of All Routes
    val allRoutes: StateFlow<List<BusRoute>> = repository.allRoutesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected Route on Map
    private val _selectedRouteForMap = MutableStateFlow<BusRoute?>(null)
    val selectedRouteForMap: StateFlow<BusRoute?> = _selectedRouteForMap.asStateFlow()

    // GPS/Simulated Location
    private val _userLatitude = MutableStateFlow<Double?>(null)
    private val _userLongitude = MutableStateFlow<Double?>(null)
    val userLatitude: StateFlow<Double?> = _userLatitude.asStateFlow()
    val userLongitude: StateFlow<Double?> = _userLongitude.asStateFlow()

    private val _userAddress = MutableStateFlow<String?>(null)
    val userAddress: StateFlow<String?> = _userAddress.asStateFlow()

    // Nearby passing routes calculated based on user's location
    val nearbyRoutes: StateFlow<List<BusRoute>> = combine(
        allRoutes,
        _userLatitude,
        _userLongitude
    ) { routes, lat, lng ->
        if (lat == null || lng == null) {
            emptyList()
        } else {
            // Find routes that have at least one stop within ~1.5km (approx 0.015 coordinate delta)
            routes.filter { route ->
                val coords = parseCoordinates(route.coordinates)
                coords.any { (rLat, rLng) ->
                    val dist = distance(lat, lng, rLat, rLng)
                    dist < 0.015 // roughly 1.5 km
                }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Chat states
    val chatHistory: StateFlow<List<ChatHistory>> = repository.chatHistoryFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // Admin Panel auth
    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn.asStateFlow()

    private val _adminError = MutableStateFlow<String?>(null)
    val adminError: StateFlow<String?> = _adminError.asStateFlow()

    // Search/Landmarks inside Nukus for user to easily navigate & place GPS
    val landmarks = listOf(
        LocationItem("Nukus Temiryo'l Vokzali", 42.4507, 59.6105, "Vokzal maydoni, transport tuguni"),
        LocationItem("Savitskiy Davlat San'at Muzeyi", 42.4645, 59.6080, "Berdaq shoh ko'chasi, madaniy markaz"),
        LocationItem("Nukus Dehqon Bozori (Eski Bozor)", 42.4582, 59.6062, "Eng yirik savdo markazi, markaziy bekatlar"),
        LocationItem("Nukus Aeroporti", 42.4842, 59.6268, "Shimoliy kirish, xalqaro aeroport darvozasi"),
        LocationItem("Yangi Bozor (Kosmonavtlar)", 42.4691, 59.6155, "Yangi savdo majmuasi")
    )

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    // Set User GPS Location
    fun simulateUserLocation(lat: Double, lng: Double, address: String) {
        _userLatitude.value = lat
        _userLongitude.value = lng
        _userAddress.value = address
    }

    fun clearUserLocation() {
        _userLatitude.value = null
        _userLongitude.value = null
        _userAddress.value = null
    }

    fun selectRouteForMap(route: BusRoute?) {
        _selectedRouteForMap.value = route
        if (route != null) {
            _currentScreen.value = AppScreen.MAP
        }
    }

    // AI logic
    fun sendChatMessage(message: String) {
        if (message.isBlank()) return

        viewModelScope.launch {
            // 1. Insert user message to local database local history
            repository.insertChat(ChatHistory(message = message, isUser = true))
            _isChatLoading.value = true

            // Send actual list of routes to Gemini as context for route recommendations
            val currentRoutes = allRoutes.value
            val currentHistory = chatHistory.value

            try {
                // 2. Query Gemini
                val aiResponse = geminiService.askGemini(
                    userMessage = message,
                    chatHistory = currentHistory,
                    routesList = currentRoutes
                )
                // 3. Insert AI response to local history
                repository.insertChat(ChatHistory(message = aiResponse, isUser = false))
            } catch (e: Exception) {
                repository.insertChat(ChatHistory(message = "Uzr, yordamchi javobi olinmadi: ${e.message}", isUser = false))
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    // Admin logic
    fun loginAdmin(username: String, passcode: String): Boolean {
        if (username == "jarilkapbergenov" && passcode == "ghost021") {
            _isAdminLoggedIn.value = true
            _adminError.value = null
            return true
        } else {
            _adminError.value = "Login yoki parol noto'g'ri!"
            return false
        }
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
    }

    // CRUD for routes
    fun addRoute(number: String, from: String, to: String, stops: String, coordinates: String, time: String, price: String) {
        viewModelScope.launch {
            val route = BusRoute(
                number = number,
                routeFrom = from,
                routeTo = to,
                stops = stops,
                coordinates = coordinates,
                timeInterval = time,
                price = price
            )
            repository.insertRoute(route)
            // also upload to Firestore
            FirebaseService.uploadRouteToFirestore(getApplication(), route)
        }
    }

    fun updateRoute(route: BusRoute) {
        viewModelScope.launch {
            repository.updateRoute(route)
            // also upload/update in Firestore
            FirebaseService.uploadRouteToFirestore(getApplication(), route)
        }
    }

    fun deleteRoute(route: BusRoute) {
        viewModelScope.launch {
            repository.deleteRoute(route)
            if (_selectedRouteForMap.value?.id == route.id) {
                _selectedRouteForMap.value = null
            }
            // also delete from Firestore
            FirebaseService.deleteRouteFromFirestore(getApplication(), route)
        }
    }

    // Utility math formulas
    private fun distance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = lat2 - lat1
        val dLon = lon2 - lon1
        return sqrt(dLat * dLat + dLon * dLon)
    }

    private fun parseCoordinates(coordsStr: String): List<Pair<Double, Double>> {
        return try {
            coordsStr.split(";").mapNotNull {
                val parts = it.split(",")
                if (parts.size == 2) {
                    val lat = parts[0].trim().toDoubleOrNull()
                    val lng = parts[1].trim().toDoubleOrNull()
                    if (lat != null && lng != null) lat to lng else null
                } else null
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
