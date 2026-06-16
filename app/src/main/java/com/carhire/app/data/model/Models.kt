package com.carhire.app.data.model

enum class VehicleCategory(val displayName: String) {
    ECONOMY("Economy"),
    SEDAN("Sedan"),
    WAGON("Station Wagon"),
    SUV("SUV"),
    LUXURY("Luxury"),
    VAN("Van"),
    ALL("All")
}

enum class FuelType(val displayName: String) {
    PETROL("Petrol"),
    DIESEL("Diesel"),
    HYBRID("Hybrid"),
    ELECTRIC("Electric")
}

enum class Transmission(val displayName: String) {
    AUTOMATIC("Automatic"),
    MANUAL("Manual")
}

enum class BookingStatus {
    UPCOMING,
    COMPLETED,
    CANCELLED
}

enum class NotificationType {
    BOOKING,
    PROMOTION,
    SYSTEM
}

enum class SortOption(val displayName: String) {
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    RATING("Top Rated"),
    NAME("Name A-Z")
}

data class Vehicle(
    val id: String,
    val name: String,
    val brand: String,
    val model: String,
    val year: Int,
    val category: VehicleCategory,
    val rating: Double,
    val reviewCount: Int,
    val pricePerDay: Double,
    val isAvailable: Boolean,
    val fuelType: FuelType,
    val transmission: Transmission,
    val seats: Int,
    val doors: Int,
    val mileage: String,
    val features: List<String>,
    val imageUrls: List<String>,
    val imageColors: List<Long> = emptyList(),
    val location: String,
    val isFeatured: Boolean = false,
    val isPopular: Boolean = false
)

data class Review(
    val id: String,
    val userName: String,
    val rating: Double,
    val comment: String,
    val date: String
)

data class UserProfile(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val avatarInitials: String,
    val memberSince: String,
    val totalTrips: Int
)

data class Booking(
    val id: String,
    val vehicle: Vehicle,
    val pickupLocation: String,
    val dropoffLocation: String,
    val pickupDate: String,
    val dropoffDate: String,
    val pickupTime: String,
    val dropoffTime: String,
    val totalPrice: Double,
    val status: BookingStatus,
    val promoCode: String? = null,
    val discount: Double = 0.0
)

data class AppNotification(
    val id: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: String,
    val isRead: Boolean
)

data class OnboardingPage(
    val title: String,
    val description: String,
    val iconDescription: String
)

data class FaqItem(
    val question: String,
    val answer: String
)

data class BookingDraft(
    val vehicleId: String = "",
    val pickupLocation: String = "Jomo Kenyatta International Airport",
    val dropoffLocation: String = "Nairobi CBD",
    val pickupDate: String = "Jun 15, 2026",
    val dropoffDate: String = "Jun 18, 2026",
    val pickupTime: String = "10:00 AM",
    val dropoffTime: String = "10:00 AM",
    val promoCode: String = "",
    val promoApplied: Boolean = false,
    val discount: Double = 0.0
)

data class FilterState(
    val categories: Set<VehicleCategory> = emptySet(),
    val minPrice: Float = 0f,
    val maxPrice: Float = 50_000f,
    val fuelTypes: Set<FuelType> = emptySet(),
    val transmissions: Set<Transmission> = emptySet(),
    val availableOnly: Boolean = false
)
