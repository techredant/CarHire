package com.carhire.app.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.carhire.app.data.model.AppNotification
import com.carhire.app.data.model.Booking
import com.carhire.app.data.model.BookingDraft
import com.carhire.app.data.model.BookingStatus
import com.carhire.app.data.model.FilterState
import com.carhire.app.data.model.SortOption
import com.carhire.app.data.model.UserProfile
import com.carhire.app.data.model.Vehicle
import com.carhire.app.data.model.VehicleCategory
import com.carhire.app.data.mock.MockData
import com.carhire.app.data.repository.BookingRepository
import com.carhire.app.data.repository.NotificationRepository
import com.carhire.app.data.repository.UserRepository
import com.carhire.app.data.repository.VehicleRepository
import java.util.UUID

class AppViewModel : ViewModel() {
    var isDarkMode by mutableStateOf(false)
        private set

    var isGuest by mutableStateOf(true)
        private set

    var currentUser by mutableStateOf(MockData.guestUser)
        private set

    var selectedLocation by mutableStateOf(MockData.locations.first())
        private set

    var favoriteIds by mutableStateOf(setOf<String>())
        private set

    var selectedLanguage by mutableStateOf("English")
        private set

    var pushNotificationsEnabled by mutableStateOf(true)
        private set

    var emailNotificationsEnabled by mutableStateOf(true)
        private set

    var marketingEnabled by mutableStateOf(false)
        private set

    var bookingDraft by mutableStateOf(BookingDraft())
        private set

    var lastCompletedBooking by mutableStateOf<Booking?>(null)
        private set

    var selectedPaymentMethod by mutableStateOf("card")
        private set

    var vehicleListSearchQuery by mutableStateOf("")
        private set

    fun updateVehicleListSearchQuery(query: String) {
        vehicleListSearchQuery = query
    }

    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
    }

    fun updateDarkMode(enabled: Boolean) {
        isDarkMode = enabled
    }

    fun signInAsUser(email: String) {
        isGuest = false
        currentUser = MockData.sampleUser.copy(email = email.ifBlank { MockData.sampleUser.email })
    }

    fun continueAsGuest() {
        isGuest = true
        currentUser = MockData.guestUser
    }

    fun updateProfile(name: String, email: String, phone: String) {
        currentUser = currentUser.copy(
            fullName = name,
            email = email,
            phone = phone,
            avatarInitials = name.split(" ")
                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                .take(2)
                .joinToString("")
                .ifBlank { "U" }
        )
    }

    fun setLocation(location: String) {
        selectedLocation = location
    }

    fun toggleFavorite(vehicleId: String) {
        favoriteIds = if (vehicleId in favoriteIds) {
            favoriteIds - vehicleId
        } else {
            favoriteIds + vehicleId
        }
    }

    fun isFavorite(vehicleId: String): Boolean = vehicleId in favoriteIds

    fun updateBookingDraft(update: BookingDraft.() -> BookingDraft) {
        bookingDraft = bookingDraft.update()
    }

    fun setPaymentMethod(method: String) {
        selectedPaymentMethod = method
    }

    fun completeBooking(vehicle: Vehicle, bookingRepository: BookingRepository, userRepository: UserRepository): Booking {
        val days = 3
        val discount = if (bookingDraft.promoApplied) bookingDraft.discount else 0.0
        val total = bookingRepository.calculatePrice(vehicle, days, discount)
        val booking = Booking(
            id = "b_${UUID.randomUUID().toString().take(8)}",
            vehicle = vehicle,
            pickupLocation = bookingDraft.pickupLocation,
            dropoffLocation = bookingDraft.dropoffLocation,
            pickupDate = bookingDraft.pickupDate,
            dropoffDate = bookingDraft.dropoffDate,
            pickupTime = bookingDraft.pickupTime,
            dropoffTime = bookingDraft.dropoffTime,
            totalPrice = total,
            status = BookingStatus.UPCOMING,
            promoCode = bookingDraft.promoCode.takeIf { bookingDraft.promoApplied },
            discount = discount
        )
        bookingRepository.addBooking(booking)
        lastCompletedBooking = booking
        if (!isGuest) {
            currentUser = currentUser.copy(totalTrips = currentUser.totalTrips + 1)
        }
        return booking
    }

    fun applyPromoCode(code: String, userRepository: UserRepository): Boolean {
        val discount = userRepository.validatePromoCode(code)
        return if (discount != null) {
            bookingDraft = bookingDraft.copy(
                promoCode = code.uppercase(),
                promoApplied = true,
                discount = discount
            )
            true
        } else {
            false
        }
    }

    fun resetBookingDraft(vehicleId: String) {
        bookingDraft = BookingDraft(vehicleId = vehicleId)
    }

    fun logout() {
        isGuest = true
        currentUser = MockData.guestUser
    }

    fun setLanguage(language: String) {
        selectedLanguage = language
    }

    fun setPushNotifications(enabled: Boolean) {
        pushNotificationsEnabled = enabled
    }

    fun setEmailNotifications(enabled: Boolean) {
        emailNotificationsEnabled = enabled
    }

    fun setMarketing(enabled: Boolean) {
        marketingEnabled = enabled
    }
}

class HomeViewModel(
    private val repository: VehicleRepository = VehicleRepository()
) : ViewModel() {
    var searchQuery by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(true)
        private set

    val featuredVehicles: List<Vehicle> get() = repository.getFeaturedVehicles()
    val popularVehicles: List<Vehicle> get() = repository.getPopularVehicles()
    val categories: List<VehicleCategory> = VehicleCategory.entries.filter { it != VehicleCategory.ALL }

    init {
        simulateLoading()
    }

    private fun simulateLoading() {
        isLoading = true
        // Mock loading delay handled in UI with LaunchedEffect
    }

    fun updateLoading(loading: Boolean) {
        isLoading = loading
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun searchResults(): List<Vehicle> = repository.searchVehicles(searchQuery)
}

class VehicleListViewModel(
    private val repository: VehicleRepository = VehicleRepository()
) : ViewModel() {
    var category by mutableStateOf(VehicleCategory.ALL)
        private set

    var isGridView by mutableStateOf(true)
        private set

    var sortOption by mutableStateOf(SortOption.PRICE_LOW)
        private set

    var filterState by mutableStateOf(FilterState())
        private set

    var showFilterSheet by mutableStateOf(false)
        private set

    var showSortSheet by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(true)
        private set

    fun updateCategory(cat: VehicleCategory) {
        category = cat
    }

    fun updateLoading(loading: Boolean) {
        isLoading = loading
    }

    fun toggleViewMode() {
        isGridView = !isGridView
    }

    fun updateSortOption(option: SortOption) {
        sortOption = option
        showSortSheet = false
    }

    fun updateFilter(update: FilterState.() -> FilterState) {
        filterState = filterState.update()
    }

    fun resetFilters() {
        filterState = FilterState()
    }

    fun showFilters(show: Boolean) {
        showFilterSheet = show
    }

    fun showSort(show: Boolean) {
        showSortSheet = show
    }

    var searchQuery by mutableStateOf("")
        private set

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun getVehicles(): List<Vehicle> {
        val base = when {
            searchQuery.isNotBlank() -> repository.searchVehicles(searchQuery)
            category == VehicleCategory.ALL -> repository.getAllVehicles()
            else -> repository.getVehiclesByCategory(category)
        }
        return repository.filterAndSort(base, filterState, sortOption)
    }
}

class VehicleDetailViewModel(
    private val repository: VehicleRepository = VehicleRepository()
) : ViewModel() {
    fun getVehicle(id: String): Vehicle? = repository.getVehicleById(id)

    fun getReviews(vehicleId: String) = repository.getReviews(vehicleId)
}

class BookingsViewModel(
    private val repository: BookingRepository = BookingRepository()
) : ViewModel() {
    var selectedTab by mutableStateOf(0)
        private set

    fun updateTab(tab: Int) {
        selectedTab = tab
    }

    fun getUpcoming(): List<Booking> = repository.getBookingsByStatus(BookingStatus.UPCOMING)

    fun getCompleted(): List<Booking> = repository.getBookingsByStatus(BookingStatus.COMPLETED)

    fun getCancelled(): List<Booking> = repository.getBookingsByStatus(BookingStatus.CANCELLED)

    fun getAllBookings(): List<Booking> = repository.getBookings()
}

class NotificationsViewModel(
    private val repository: NotificationRepository = NotificationRepository()
) : ViewModel() {
    var notifications by mutableStateOf(repository.getNotifications())
        private set

    val unreadCount: Int get() = notifications.count { !it.isRead }

    fun markAsRead(id: String) {
        repository.markAsRead(id)
        notifications = repository.getNotifications()
    }

    fun markAllAsRead() {
        repository.markAllAsRead()
        notifications = repository.getNotifications()
    }
}

class AuthViewModel : ViewModel() {
    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var confirmPassword by mutableStateOf("")
        private set

    var fullName by mutableStateOf("")
        private set

    var phone by mutableStateOf("")
        private set

    var emailError by mutableStateOf<String?>(null)
        private set

    var passwordError by mutableStateOf<String?>(null)
        private set

    fun onEmailChange(value: String) {
        email = value
        emailError = null
    }

    fun onPasswordChange(value: String) {
        password = value
        passwordError = null
    }

    fun onConfirmPasswordChange(value: String) {
        confirmPassword = value
    }

    fun onFullNameChange(value: String) {
        fullName = value
    }

    fun onPhoneChange(value: String) {
        phone = value
    }

    fun validateLogin(): Boolean {
        emailError = if (email.isBlank() || !email.contains("@")) "Enter a valid email" else null
        passwordError = if (password.length < 6) "Password must be at least 6 characters" else null
        return emailError == null && passwordError == null
    }

    fun validateRegister(): Boolean {
        emailError = if (email.isBlank() || !email.contains("@")) "Enter a valid email" else null
        passwordError = when {
            password.length < 6 -> "Password must be at least 6 characters"
            password != confirmPassword -> "Passwords do not match"
            else -> null
        }
        return emailError == null && passwordError == null && fullName.isNotBlank()
    }
}

class BookingViewModel(
    private val vehicleRepository: VehicleRepository = VehicleRepository(),
    private val bookingRepository: BookingRepository = BookingRepository(),
    private val userRepository: UserRepository = UserRepository()
) : ViewModel() {
    val locations: List<String> = userRepository.getLocations()

    fun getVehicle(id: String): Vehicle? = vehicleRepository.getVehicleById(id)

    fun calculateTotal(vehicle: Vehicle, draft: BookingDraft): PriceBreakdown {
        val days = 3
        val subtotal = vehicle.pricePerDay * days
        val serviceFee = subtotal * 0.05
        val insurance = 2_000.0 * days
        val discountAmount = if (draft.promoApplied) (subtotal + serviceFee + insurance) * draft.discount else 0.0
        val total = subtotal + serviceFee + insurance - discountAmount
        return PriceBreakdown(subtotal, serviceFee, insurance, discountAmount, total, days)
    }
}

data class PriceBreakdown(
    val subtotal: Double,
    val serviceFee: Double,
    val insurance: Double,
    val discount: Double,
    val total: Double,
    val days: Int
)
