package com.example.a211588_aisyah_drnorizal_project2

import android.annotation.SuppressLint
import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Default location (used before GPS is allowed): UKM Bangi
const val DEFAULT_LATITUDE = 2.9290
const val DEFAULT_LONGITUDE = 101.7774
const val DEFAULT_PLACE = "UKM Bangi (default)"

/**
 * VIEWMODEL (Lab 5, Part 2.5)
 * AndroidViewModel gives us "application" (a Context), which we need to open the database.
 * The ViewModel calls the REPOSITORY, never the DAO directly.
 */
class SmartBillViewModel(application: Application) : AndroidViewModel(application) {

    // ViewModel -> Repository -> DAO -> Room database
    private val repository = BillRepository(
        SmartBillDatabase.getDatabase(application).billDao()
    )

    // ViewModel -> WeatherRepository -> Retrofit -> Open-Meteo API (internet)
    private val weatherRepository = WeatherRepository()

    // SENSOR (Project 2): Google's location client. It uses GPS / Wi-Fi / mobile network
    // to find where the phone is.
    private val locationClient = LocationServices.getFusedLocationProviderClient(application)

    // FIREBASE (Project 2): ViewModel -> CommunityRepository -> Firestore (cloud)
    private val communityRepository = CommunityRepository()
    private var communityListener: ListenerRegistration? = null

    // Community Board state. Starts as Loading until Firestore sends the first list.
    var communityUiState: CommunityUiState by mutableStateOf(CommunityUiState())
        private set

    // Remember the last place we loaded, so "Refresh" reloads the same place
    private var lastLatitude = DEFAULT_LATITUDE
    private var lastLongitude = DEFAULT_LONGITUDE
    private var lastPlace = DEFAULT_PLACE

    // Starts empty. The bills list is filled from Room in init {} below.
    private val _uiState = MutableStateFlow(SmartBillUiState(bills = emptyList()))
    val uiState: StateFlow<SmartBillUiState> = _uiState.asStateFlow()

    // Weather screen state (Loading / Success / Error). "private set" = only the ViewModel changes it.
    var weatherUiState: WeatherUiState by mutableStateOf(WeatherUiState.Loading)
        private set

    init {
        // Load live weather once when the app starts
        getWeather()

        // Start listening to the Firestore "community_savings" collection (real time)
        communityListener = communityRepository.listenToPosts(
            onChange = { posts ->
                communityUiState = CommunityUiState(posts = posts, isLoading = false)
            },
            onError = { message ->
                communityUiState = communityUiState.copy(isLoading = false, errorMessage = message)
            }
        )

        // Listen to Room. Every time the "bills" table changes (insert/update/delete),
        // Room sends the new list here, and we put it into uiState so all screens update.
        viewModelScope.launch {
            repository.getAllBills().collect { billsFromRoom ->
                _uiState.update { it.copy(bills = billsFromRoom) }
            }
        }
    }

    /**
     * Screen 2 (Meter Reading) -> Screen 3 (Calculation)
     * Makes a draft bill (NOT saved yet). Returns false if input is invalid.
     */
    fun calculateDraft(period: String, kwhText: String): Boolean {
        val kwh = kwhText.trim().toIntOrNull()
        if (period.isBlank() || kwh == null || kwh <= 0) {
            return false
        }
        // id = 0 means "new": Room will give the real id when we insert it
        _uiState.update { current ->
            current.copy(draftBill = calculateBill(0, period.trim(), kwh))
        }
        return true
    }

    /** Screen 3: SAVE the draft into Room (INSERT). */
    fun saveDraft() {
        val draft = _uiState.value.draftBill ?: return
        viewModelScope.launch {
            val newId = repository.insertBill(draft)
            _uiState.update { it.copy(selectedBillId = newId.toInt()) }
        }
    }

    /** Home / History: remember which bill to show on Screen 5. */
    fun selectBill(id: Int) {
        _uiState.update { it.copy(selectedBillId = id) }
    }

    /** Screen 5: change isPaid to true in Room (UPDATE). */
    fun markAsPaid(id: Int) {
        val bill = _uiState.value.bills.find { it.id == id } ?: return
        viewModelScope.launch {
            repository.updateBill(bill.copy(isPaid = true))
        }
    }

    /**
     * Screen 6: get LIVE weather from the internet (Open-Meteo API).
     * Runs in a coroutine because a network call is slow.
     */
    fun getWeather(
        latitude: Double = DEFAULT_LATITUDE,
        longitude: Double = DEFAULT_LONGITUDE,
        placeName: String = DEFAULT_PLACE
    ) {
        lastLatitude = latitude
        lastLongitude = longitude
        lastPlace = placeName

        viewModelScope.launch {
            weatherUiState = WeatherUiState.Loading
            weatherUiState = try {
                val response = weatherRepository.getWeather(latitude, longitude)
                val current = response.current
                if (current != null) {
                    WeatherUiState.Success(current, placeName, latitude, longitude)
                } else {
                    WeatherUiState.Error("No weather data received.")
                }
            } catch (e: IOException) {
                WeatherUiState.Error("No internet connection. Please check and try again.")
            } catch (e: HttpException) {
                WeatherUiState.Error("Server error (${e.code()}). Please try again later.")
            }
        }
    }

    /** "Refresh" button: load the weather again for the last place. */
    fun refreshWeather() {
        getWeather(lastLatitude, lastLongitude, lastPlace)
    }

    @SuppressLint("MissingPermission")
    fun useMyLocation() {
        weatherUiState = WeatherUiState.Loading
        locationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { location ->
                if (location != null) {
                    // Got latitude & longitude from the sensor -> send them to the API
                    getWeather(location.latitude, location.longitude, "My location")
                } else {
                    weatherUiState = WeatherUiState.Error("Could not get your location. Turn on Location and try again.")
                }
            }
            .addOnFailureListener { error ->
                weatherUiState = WeatherUiState.Error("Location error: ${error.message}")
            }
    }

    /** Called when the user says "Don't allow" for location. */
    fun onLocationPermissionDenied() {
        weatherUiState = WeatherUiState.Error("Location permission denied. Tap Refresh to see the default location.")
    }

    /** Screen 5: remove the bill from Room (DELETE). */
    fun deleteBill(id: Int) {
        val bill = _uiState.value.bills.find { it.id == id } ?: return
        viewModelScope.launch {
            repository.deleteBill(bill)
        }
    }

    /** Screen 7: change the user's display name (used on Home and when sharing). */
    fun updateCustomerName(newName: String) {
        if (newName.isNotBlank()) {
            _uiState.update { it.copy(customerName = newName.trim()) }
        }
    }

    /** Screen 5: SHARE one bill to the Firestore Community Board (cloud). */
    fun shareBill(id: Int) {
        val bill = _uiState.value.bills.find { it.id == id } ?: return
        val post = CommunityPost(
            name = _uiState.value.customerName,
            period = bill.period,
            usageKwh = bill.usageKwh,
            usageLevel = usageLevel(bill.usageKwh),
            totalRm = bill.total,
            timestamp = System.currentTimeMillis()
        )
        communityRepository.addPost(post) { success ->
            val message = if (success) "Shared to Community! 🌍" else "Share failed. Check your internet."
            Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
        }
    }

    /** Called when the ViewModel is destroyed: stop listening to Firestore. */
    override fun onCleared() {
        communityListener?.remove()
        super.onCleared()
    }
}
