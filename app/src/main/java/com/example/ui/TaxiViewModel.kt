package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed class Screen {
    object Welcome : Screen()
    object PassengerAuth : Screen()
    object PassengerHome : Screen()
    object DriverAuth : Screen()
    object DriverPendingApproval : Screen()
    object DriverHome : Screen()
    object AdminPanel : Screen()
}

class TaxiViewModel(application: Application) : AndroidViewModel(application) {
    
    private val database = TaxiDatabase.getDatabase(application)
    private val repository = TaxiRepository(database.taxiDao())

    // --- Localization ---
    private val _currentLanguage = MutableStateFlow<Language>(Language.Kazakh)
    val currentLanguage: StateFlow<Language> = _currentLanguage.asStateFlow()

    fun setLanguage(language: Language) {
        _currentLanguage.value = language
    }

    // --- Navigation ---
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Welcome)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()
    
    private val navigationStack = mutableListOf<Screen>()

    fun navigateTo(screen: Screen) {
        navigationStack.add(_currentScreen.value)
        _currentScreen.value = screen
    }

    fun navigateBack() {
        if (navigationStack.isNotEmpty()) {
            _currentScreen.value = navigationStack.removeAt(navigationStack.size - 1)
        } else {
            _currentScreen.value = Screen.Welcome
        }
    }

    // --- Authentication State ---
    private val _currentPassenger = MutableStateFlow<UserEntity?>(null)
    val currentPassenger: StateFlow<UserEntity?> = _currentPassenger.asStateFlow()

    private val _currentDriver = MutableStateFlow<DriverEntity?>(null)
    val currentDriver: StateFlow<DriverEntity?> = _currentDriver.asStateFlow()

    // --- Input Form Error States ---
    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow<String?>(null)
    val authSuccess: StateFlow<String?> = _authSuccess.asStateFlow()

    // --- Driver Live List for Admin simulated management & testing ---
    val allDriversList: StateFlow<List<DriverEntity>> = repository.getAllDrivers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Rides ---
    val availableActiveRides: StateFlow<List<RideEntity>> = repository.getAvailableActiveRides()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Flow for passenger's active ride
    val activePassengerRide: StateFlow<RideEntity?> = currentPassenger
        .flatMapLatest { user ->
            if (user != null) repository.getActivePassengerRide(user.id)
            else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Flow for driver's active ride
    val activeDriverRide: StateFlow<RideEntity?> = currentDriver
        .flatMapLatest { driver ->
            if (driver != null) repository.getActiveDriverRide(driver.id)
            else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Ride History Flows
    val passengerHistory: StateFlow<List<RideEntity>> = currentPassenger
        .flatMapLatest { user ->
            if (user != null) repository.getPassengerRides(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val driverHistory: StateFlow<List<RideEntity>> = currentDriver
        .flatMapLatest { driver ->
            if (driver != null) repository.getDriverRides(driver.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Passenger booking parameters
    val pickupQuery = MutableStateFlow("")
    val dropoffQuery = MutableStateFlow("")
    val isSearchingRoute = MutableStateFlow(false)
    val estimatedDistance = MutableStateFlow(0.0) // kms
    val estimatedPrice = MutableStateFlow(0.0) // Tenge ₸

    // Driver work features
    val isDriverOnline = MutableStateFlow(false)
    
    // Notifications banner
    private val _notificationMessage = MutableStateFlow<String?>(null)
    val notificationMessage: StateFlow<String?> = _notificationMessage.asStateFlow()

    fun clearNotification() {
        _notificationMessage.value = null
    }

    init {
        // Automatically check if driver status is updated (e.g. approved by admin) 
        // to grant dynamic entry
        viewModelScope.launch {
            currentDriver.collect { driver ->
                if (driver != null) {
                    val updated = repository.getDriverById(driver.id)
                    if (updated != null && updated.approvalStatus != driver.approvalStatus) {
                        _currentDriver.value = updated
                    }
                }
            }
        }
        
        // Listen to active passenger ride status to trigger notifications
        viewModelScope.launch {
            activePassengerRide.collect { ride ->
                if (ride != null) {
                    when (ride.status) {
                        "accepted" -> {
                            _notificationMessage.value = if (_currentLanguage.value == Language.Kazakh) {
                                "Жүргізуші ${ride.driverName} тапсырысты қабылдады!"
                            } else {
                                "Водитель ${ride.driverName} принял ваш заказ!"
                            }
                        }
                        "arrived" -> {
                            _notificationMessage.value = if (_currentLanguage.value == Language.Kazakh) {
                                "Жүргізуші келді! Төменге түсіңіз."
                            } else {
                                "Водитель прибыл! Пожалуйста, выходите."
                            }
                        }
                        "started" -> {
                            _notificationMessage.value = if (_currentLanguage.value == Language.Kazakh) {
                                "Сапар басталды! Ақ жол."
                            } else {
                                "Поездка началась! Счастливого пути."
                            }
                        }
                        "completed" -> {
                            _notificationMessage.value = if (_currentLanguage.value == Language.Kazakh) {
                                "Сапар сәтті аяқталды!"
                            } else {
                                "Поездка успешно завершена!"
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Actions: Passenger Registration and Authentication ---
    fun registerPassenger(fullName: String, phone: String, pass: String, passCheck: String) {
        _authError.value = null
        _authSuccess.value = null
        if (fullName.isBlank() || phone.isBlank() || pass.isBlank()) {
            _authError.value = "error_fields_empty"
            return
        }
        if (pass != passCheck) {
            _authError.value = "error_passwords_dont_match"
            return
        }

        viewModelScope.launch {
            val existing = repository.getUserByPhone(phone)
            if (existing != null) {
                // Auto-login if already exists with same phone / credentials
                if (existing.password == pass) {
                    _currentPassenger.value = existing
                    _authSuccess.value = "registration_success"
                    navigateTo(Screen.PassengerHome)
                } else {
                    _authError.value = "Бұл телефон нөмірі тіркелген!"
                }
            } else {
                val newId = repository.insertUser(UserEntity(fullName = fullName, phoneNumber = phone, password = pass))
                _currentPassenger.value = UserEntity(id = newId.toInt(), fullName = fullName, phoneNumber = phone, password = pass)
                _authSuccess.value = "registration_success"
                navigateTo(Screen.PassengerHome)
            }
        }
    }

    fun loginPassenger(phone: String, pass: String) {
        _authError.value = null
        _authSuccess.value = null
        if (phone.isBlank() || pass.isBlank()) {
            _authError.value = "error_fields_empty"
            return
        }

        viewModelScope.launch {
            val user = repository.getUserByPhone(phone)
            if (user != null && user.password == pass) {
                _currentPassenger.value = user
                navigateTo(Screen.PassengerHome)
            } else {
                _authError.value = "error_wrong_login"
            }
        }
    }

    // --- Actions: Driver Registration and Authentication ---
    fun registerDriver(
        fullName: String, phone: String, email: String, pass: String,
        idFront: String, idBack: String, dLicense: String, selfie: String,
        brand: String, model: String, plate: String, color: String, carPhoto: String
    ) {
        _authError.value = null
        _authSuccess.value = null

        if (fullName.isBlank() || phone.isBlank() || email.isBlank() || pass.isBlank() ||
            brand.isBlank() || model.isBlank() || plate.isBlank() || color.isBlank()
        ) {
            _authError.value = "error_fields_empty"
            return
        }

        viewModelScope.launch {
            val existingPhone = repository.getDriverByPhone(phone)
            val existingEmail = repository.getDriverByEmail(email)
            if (existingPhone != null || existingEmail != null) {
                _authError.value = "Бұл жүргізуші бұрыннан тіркелген!"
                return@launch
            }

            val newDriver = DriverEntity(
                fullName = fullName,
                phoneNumber = phone,
                email = email,
                password = pass,
                idCardFront = idFront.ifBlank { "id_front_simulated.jpg" },
                idCardBack = idBack.ifBlank { "id_back_simulated.jpg" },
                driverLicense = dLicense.ifBlank { "driver_license_simulated.jpg" },
                selfiePhoto = selfie.ifBlank { "selfie_simulated.jpg" },
                carBrand = brand,
                carModel = model,
                licensePlate = plate,
                carColor = color,
                carPhoto = carPhoto.ifBlank { "car_simulated.jpg" },
                approvalStatus = "pending"
            )

            val newId = repository.insertDriver(newDriver)
            val insertedDriver = newDriver.copy(id = newId.toInt())
            _currentDriver.value = insertedDriver
            _authSuccess.value = "registration_success"
            navigateTo(Screen.DriverPendingApproval)
        }
    }

    fun loginDriver(phone: String, pass: String) {
        _authError.value = null
        _authSuccess.value = null
        if (phone.isBlank() || pass.isBlank()) {
            _authError.value = "error_fields_empty"
            return
        }

        viewModelScope.launch {
            val driver = repository.getDriverByPhone(phone)
            if (driver != null && driver.password == pass) {
                _currentDriver.value = driver
                when (driver.approvalStatus) {
                    "approved" -> navigateTo(Screen.DriverHome)
                    "pending" -> navigateTo(Screen.DriverPendingApproval)
                    "rejected" -> {
                        _authError.value = "driver_rejected_msg"
                    }
                }
            } else {
                _authError.value = "error_wrong_login"
            }
        }
    }

    // --- Actions: Administrative Simulated Approval Controls ---
    fun setDriverStatus(driverId: Int, status: String) {
        viewModelScope.launch {
            repository.updateDriverApproval(driverId, status)
            // If the updated driver is the logged-in driver, sync status instantly
            val activeD = _currentDriver.value
            if (activeD != null && activeD.id == driverId) {
                _currentDriver.value = activeD.copy(approvalStatus = status)
                // Instantly navigate appropriately
                if (status == "approved" && _currentScreen.value == Screen.DriverPendingApproval) {
                    navigateTo(Screen.DriverHome)
                }
            }
        }
    }

    // --- Actions: Booking Rides ---
    fun calculateEstimatedRide() {
        if (pickupQuery.value.isBlank() || dropoffQuery.value.isBlank()) return
        
        isSearchingRoute.value = true
        // Make simulated distance and price
        val randomDist = Random.nextDouble(1.5, 14.5)
        // Standard rate in Tenge: 1km = 120 ₸, pickup fee = 400 ₸
        val calculatedPrice = (randomDist * 120 + 400).toInt() - ((calculatedPrice() % 50).toInt()) // round nicely
        
        viewModelScope.launch {
            kotlinx.coroutines.delay(600) // Simulated loading
            estimatedDistance.value = String.format("%.1f", randomDist).toDouble()
            estimatedPrice.value = (calculatedPrice.coerceAtLeast(500)).toDouble()
            isSearchingRoute.value = false
        }
    }
    
    private fun calculatedPrice(): Double {
        return (estimatedDistance.value * 120 + 400)
    }

    fun requestTaxi() {
        val passenger = _currentPassenger.value ?: return
        val pickup = pickupQuery.value
        val dropoff = dropoffQuery.value
        val dist = estimatedDistance.value
        val price = estimatedPrice.value

        if (pickup.isBlank() || dropoff.isBlank() || price <= 0) return

        viewModelScope.launch {
            val newRide = RideEntity(
                passengerId = passenger.id,
                passengerName = passenger.fullName,
                passengerPhone = passenger.phoneNumber,
                fromAddress = pickup,
                toAddress = dropoff,
                distanceKm = dist,
                priceTenge = price,
                status = "pending"
            )
            repository.insertRide(newRide)
        }
    }

    fun cancelRide(ride: RideEntity) {
        viewModelScope.launch {
            repository.updateRide(ride.copy(status = "cancelled"))
            clearPickupDropoff()
        }
    }

    private fun clearPickupDropoff() {
        pickupQuery.value = ""
        dropoffQuery.value = ""
        estimatedDistance.value = 0.0
        estimatedPrice.value = 0.0
    }

    // --- Actions: Driving Actions (Accept, Arrive, Start, Complete) ---
    fun acceptRide(ride: RideEntity) {
        val driver = _currentDriver.value ?: return
        viewModelScope.launch {
            repository.updateRide(
                ride.copy(
                    status = "accepted",
                    driverId = driver.id,
                    driverName = driver.fullName,
                    driverCarInfo = "${driver.carColor} ${driver.carBrand} ${driver.carModel} (${driver.licensePlate})"
                )
            )
        }
    }

    fun arrivedAtPickup(ride: RideEntity) {
        viewModelScope.launch {
            repository.updateRide(ride.copy(status = "arrived"))
        }
    }

    fun startRide(ride: RideEntity) {
        viewModelScope.launch {
            repository.updateRide(ride.copy(status = "started"))
        }
    }

    fun completeRide(ride: RideEntity) {
        viewModelScope.launch {
            repository.updateRide(ride.copy(status = "completed"))
            // Log Payment simulation
            repository.insertPayment(
                PaymentEntity(
                    rideId = ride.id,
                    amount = ride.priceTenge,
                    paymentMethod = "Cash"
                )
            )
        }
    }

    // --- Act: Rate / Review ---
    fun submitTripReview(rideId: Int, rating: Int, comment: String) {
        viewModelScope.launch {
            repository.insertReview(
                ReviewEntity(
                    rideId = rideId,
                    rating = rating,
                    comment = comment
                )
            )
            // Clean up passenger booking query
            clearPickupDropoff()
        }
    }

    // --- Actions: Global state logs ---
    fun logout() {
        _currentPassenger.value = null
        _currentDriver.value = null
        _currentScreen.value = Screen.Welcome
        navigationStack.clear()
        _authError.value = null
        _authSuccess.value = null
    }
}
