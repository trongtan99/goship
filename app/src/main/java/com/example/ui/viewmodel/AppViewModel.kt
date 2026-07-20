package com.example.ui.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.BookingEntity
import com.example.data.WalletTransactionEntity
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.random.Random

data class MapLocation(
    val name: String,
    val description: String,
    val x: Float, // Scale from 0 to 1000
    val y: Float
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: AppRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AppRepository(database.bookingDao(), database.walletDao())
        
        // Seed the database with the initial welcome deposit of 500,000 VND
        viewModelScope.launch {
            repository.seedInitialDeposit()
        }
    }

    // Reactive StateFlows from Room
    val bookingsState: StateFlow<List<BookingEntity>> = repository.allBookings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactionsState: StateFlow<List<WalletTransactionEntity>> = repository.allTransactions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val walletBalanceState: StateFlow<Double> = repository.walletBalance
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0.0
        )

    // Preset Landmarks in Hanoi for our vector canvas map
    val locations = listOf(
        MapLocation("Hồ Hoàn Kiếm", "Tràng Tiền, Hoàn Kiếm, Hà Nội", 500f, 450f),
        MapLocation("Sân bay Nội Bài", "Phú Minh, Sóc Sơn, Hà Nội", 350f, 100f),
        MapLocation("Lăng Bác", "Hùng Vương, Điện Biên, Ba Đình", 380f, 360f),
        MapLocation("Văn Miếu", "Quốc Tử Giám, Đống Đa, Hà Nội", 400f, 480f),
        MapLocation("Nhà hát Lớn", "Tràng Tiền, Hoàn Kiếm, Hà Nội", 580f, 490f),
        MapLocation("Hồ Tây (Thanh Niên)", "Thanh Niên, Tây Hồ, Hà Nội", 420f, 260f),
        MapLocation("Cầu Long Biên", "Ngọc Lâm, Long Biên, Hà Nội", 560f, 310f),
        MapLocation("Royal City", "Nguyễn Trãi, Thanh Xuân, Hà Nội", 280f, 620f),
        MapLocation("Times City", "Minh Khai, Hai Bà Trưng, Hà Nội", 660f, 640f)
    )

    // Driver Names and vehicle plates lists for high-fidelity simulations
    private val drivers = listOf(
        Pair("Nguyễn Văn Hùng", "29A - 428.59"),
        Pair("Trần Hữu Long", "30H - 889.21"),
        Pair("Phạm Minh Tuấn", "29E1 - 567.89"),
        Pair("Lê Hoàng Nam", "30F - 112.45"),
        Pair("Vũ Tiến Đạt", "29G1 - 334.56"),
        Pair("Đỗ Quốc Khánh", "30L - 999.99")
    )

    // Saved Credit Cards state (saved in runtime for simplicity and ease of use)
    var savedCards by mutableStateOf(listOf(
        Pair("VISA **** 4242", "Nguyen Van A"),
        Pair("MASTER **** 8888", "Nguyen Van A")
    ))
        private set

    fun addCreditCard(number: String, holder: String) {
        val last4 = if (number.length >= 4) number.takeLast(4) else "8888"
        savedCards = savedCards + Pair("VISA **** $last4", holder.uppercase())
    }

    // --- Active Booking Flow States ---
    var currentTab by mutableStateOf("home") // "home", "bookings", "wallet"
    var activeService by mutableStateOf("RIDE") // "RIDE" (Chở người), "DELIVERY" (Giao hàng)
    
    // Selected route coordinates
    var pickupLocation by mutableStateOf<MapLocation?>(null)
    var destinationLocation by mutableStateOf<MapLocation?>(null)
    var vehicleType by mutableStateOf("BIKE") // "BIKE" (Xe máy), "CAR" (Ô tô 4 chỗ), "PREMIUM" (Xe cao cấp 7 chỗ)
    var paymentMethod by mutableStateOf("WALLET") // "WALLET" (Ví GoShip), "CARD" (Thẻ liên kết), "CASH" (Tiền mặt)

    // Delivery-specific fields
    var senderName by mutableStateOf("")
    var senderPhone by mutableStateOf("")
    var receiverName by mutableStateOf("")
    var receiverPhone by mutableStateOf("")
    var parcelType by mutableStateOf("FOOD") // "FOOD", "DOCUMENTS", "CLOTHES", "ELECTRONICS", "OTHER"
    var parcelWeight by mutableStateOf("1.0") // in kg

    // Tracking and Simulation States
    var bookingFlowActive by mutableStateOf(false)
    var currentBookingId by mutableStateOf(-1)
    var simulationState by mutableStateOf("IDLE") // "IDLE", "SIMULATING", "ARRIVED", "RATED"
    var simulationProgress by mutableFloatStateOf(0f)
    var activeDriverName by mutableStateOf("")
    var activeDriverVehicleNo by mutableStateOf("")
    var showInsufficientBalanceAlert by mutableStateOf(false)
    var ratingDialogId by mutableStateOf<Int?>(null)

    // Calculation helpers
    val computedDistanceKm: Double
        get() {
            val p = pickupLocation ?: return 0.0
            val d = destinationLocation ?: return 0.0
            val dx = p.x - d.x
            val dy = p.y - d.y
            val units = sqrt((dx * dx + dy * dy).toDouble())
            return (units / 30.0).coerceAtLeast(1.2) // convert to mock km
        }

    val computedPriceVnd: Double
        get() {
            val dist = computedDistanceKm
            if (dist == 0.0) return 0.0
            val basePrice = when (vehicleType) {
                "BIKE" -> 15000.0
                "CAR" -> 30000.0
                "PREMIUM" -> 50000.0
                else -> 15000.0
            }
            val perKmPrice = when (vehicleType) {
                "BIKE" -> 4000.0
                "CAR" -> 11000.0
                "PREMIUM" -> 16000.0
                else -> 4000.0
            }
            return basePrice + (dist * perKmPrice)
        }

    // Coroutine job handling simulation ticker
    private var simulationJob: Job? = null

    // Reset flow parameters
    fun resetBookingForm() {
        pickupLocation = null
        destinationLocation = null
        vehicleType = "BIKE"
        paymentMethod = "WALLET"
        senderName = ""
        senderPhone = ""
        receiverName = ""
        receiverPhone = ""
        parcelType = "FOOD"
        parcelWeight = "1.0"
        bookingFlowActive = false
        simulationState = "IDLE"
        simulationProgress = 0f
    }

    // Start Ride Hailing or Delivery Booking
    fun confirmAndBook(onInsufficientBalance: () -> Unit = {}) {
        val price = computedPriceVnd
        val currentBalance = walletBalanceState.value

        if (paymentMethod == "WALLET" && currentBalance < price) {
            showInsufficientBalanceAlert = true
            onInsufficientBalance()
            return
        }

        val driver = drivers[Random.nextInt(drivers.size)]
        activeDriverName = driver.first
        activeDriverVehicleNo = driver.second

        viewModelScope.launch {
            // Deduct from wallet if using wallet payment
            if (paymentMethod == "WALLET") {
                val description = if (activeService == "RIDE") {
                    "Gọi xe di chuyển: ${pickupLocation?.name} → ${destinationLocation?.name}"
                } else {
                    "Giao hàng nhanh: ${pickupLocation?.name} → ${destinationLocation?.name}"
                }
                repository.insertTransaction(
                    WalletTransactionEntity(
                        amount = price,
                        type = if (activeService == "RIDE") "PAYMENT_RIDE" else "PAYMENT_DELIVERY",
                        description = description
                    )
                )
            }

            // Create booking record with status "SIMULATING"
            val booking = BookingEntity(
                type = activeService,
                pickupLocation = pickupLocation?.name ?: "Điểm đón",
                destinationLocation = destinationLocation?.name ?: "Điểm đến",
                vehicleType = vehicleType,
                price = price,
                paymentMethod = paymentMethod,
                paymentStatus = if (paymentMethod == "CASH") "PENDING" else "PAID",
                senderName = if (activeService == "DELIVERY") senderName else null,
                senderPhone = if (activeService == "DELIVERY") senderPhone else null,
                receiverName = if (activeService == "DELIVERY") receiverName else null,
                receiverPhone = if (activeService == "DELIVERY") receiverPhone else null,
                parcelType = if (activeService == "DELIVERY") parcelType else null,
                parcelWeight = if (activeService == "DELIVERY") parcelWeight.toDoubleOrNull() ?: 1.0 else null,
                status = "SIMULATING",
                driverName = activeDriverName,
                driverVehicleNo = activeDriverVehicleNo
            )

            val insertedId = repository.insertBooking(booking).toInt()
            currentBookingId = insertedId
            bookingFlowActive = true
            simulationState = "SIMULATING"

            // Trigger the simulation Coroutine
            startSimulation(insertedId)
        }
    }

    private fun startSimulation(bookingId: Int) {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            simulationProgress = 0f
            // Tick smoothly from 0.0 to 1.0
            val steps = 100
            for (i in 1..steps) {
                delay(120) // Smooth progress ticker
                simulationProgress = i.toFloat() / steps.toFloat()
            }
            
            // Reached destination!
            simulationState = "ARRIVED"
            repository.updateBookingStatus(bookingId, "COMPLETED")
            ratingDialogId = bookingId
        }
    }

    fun submitRating(bookingId: Int, rating: Int) {
        viewModelScope.launch {
            repository.updateBookingRating(bookingId, rating)
            ratingDialogId = null
            resetBookingForm()
            currentTab = "bookings" // Take user to history
        }
    }

    fun cancelActiveBooking() {
        simulationJob?.cancel()
        val bookingId = currentBookingId
        viewModelScope.launch {
            if (bookingId != -1) {
                repository.updateBookingStatus(bookingId, "CANCELLED")
                // Refund if payment was with e-wallet
                if (paymentMethod == "WALLET") {
                    val refundPrice = computedPriceVnd
                    repository.insertTransaction(
                        WalletTransactionEntity(
                            amount = refundPrice,
                            type = "DEPOSIT",
                            description = "Hoàn tiền hủy chuyến đơn #${bookingId}"
                        )
                    )
                }
            }
            resetBookingForm()
        }
    }

    // --- E-Wallet Actions ---
    fun depositWallet(amount: Double, sourceName: String) {
        viewModelScope.launch {
            repository.insertTransaction(
                WalletTransactionEntity(
                    amount = amount,
                    type = "DEPOSIT",
                    description = "Nạp tiền vào ví điện tử từ $sourceName"
                )
            )
        }
    }

    fun deleteBookingHistory(id: Int) {
        viewModelScope.launch {
            repository.deleteBooking(id)
        }
    }
}

class AppViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AppViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
