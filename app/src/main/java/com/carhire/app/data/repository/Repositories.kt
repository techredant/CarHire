package com.carhire.app.data.repository

import com.carhire.app.data.mock.MockData
import com.carhire.app.data.model.AppNotification
import com.carhire.app.data.model.Booking
import com.carhire.app.data.model.BookingStatus
import com.carhire.app.data.model.FilterState
import com.carhire.app.data.model.Review
import com.carhire.app.data.model.SortOption
import com.carhire.app.data.model.Vehicle
import com.carhire.app.data.model.VehicleCategory

class VehicleRepository {
    fun getAllVehicles(): List<Vehicle> = MockData.vehicles

    fun getVehicleById(id: String): Vehicle? = MockData.vehicles.find { it.id == id }

    fun getFeaturedVehicles(): List<Vehicle> = MockData.vehicles.filter { it.isFeatured }

    fun getPopularVehicles(): List<Vehicle> = MockData.vehicles.filter { it.isPopular }

    fun getVehiclesByCategory(category: VehicleCategory): List<Vehicle> {
        if (category == VehicleCategory.ALL) return MockData.vehicles
        return MockData.vehicles.filter { it.category == category }
    }

    fun searchVehicles(query: String): List<Vehicle> {
        if (query.isBlank()) return MockData.vehicles
        val lower = query.lowercase()
        return MockData.vehicles.filter {
            it.name.lowercase().contains(lower) ||
                it.brand.lowercase().contains(lower) ||
                it.category.displayName.lowercase().contains(lower) ||
                it.location.lowercase().contains(lower)
        }
    }

    fun filterAndSort(
        vehicles: List<Vehicle>,
        filter: FilterState,
        sort: SortOption
    ): List<Vehicle> {
        var result = vehicles

        if (filter.categories.isNotEmpty()) {
            result = result.filter { it.category in filter.categories }
        }
        result = result.filter { it.pricePerDay in filter.minPrice.toDouble()..filter.maxPrice.toDouble() }
        if (filter.fuelTypes.isNotEmpty()) {
            result = result.filter { it.fuelType in filter.fuelTypes }
        }
        if (filter.transmissions.isNotEmpty()) {
            result = result.filter { it.transmission in filter.transmissions }
        }
        if (filter.availableOnly) {
            result = result.filter { it.isAvailable }
        }

        return when (sort) {
            SortOption.PRICE_LOW -> result.sortedBy { it.pricePerDay }
            SortOption.PRICE_HIGH -> result.sortedByDescending { it.pricePerDay }
            SortOption.RATING -> result.sortedByDescending { it.rating }
            SortOption.NAME -> result.sortedBy { it.name }
        }
    }

    fun getReviews(vehicleId: String): List<Review> =
        MockData.reviews[vehicleId] ?: MockData.defaultReviews
}

class BookingRepository {
    private val bookings = MockData.bookings.toMutableList()

    fun getBookings(): List<Booking> = bookings.toList()

    fun getBookingsByStatus(status: BookingStatus): List<Booking> =
        bookings.filter { it.status == status }

    fun addBooking(booking: Booking) {
        bookings.add(0, booking)
    }

    fun calculatePrice(vehicle: Vehicle, days: Int, discount: Double = 0.0): Double {
        val subtotal = vehicle.pricePerDay * days
        val serviceFee = subtotal * 0.05
        val insurance = 2_000.0 * days
        val total = subtotal + serviceFee + insurance
        return total * (1 - discount)
    }
}

class UserRepository {
    fun getLocations(): List<String> = MockData.locations

    fun validatePromoCode(code: String): Double? =
        MockData.promoCodes[code.uppercase()]
}

class NotificationRepository {
    private val notifications = MockData.notifications.toMutableList()

    fun getNotifications(): List<AppNotification> = notifications.toList()

    fun markAsRead(id: String) {
        val index = notifications.indexOfFirst { it.id == id }
        if (index >= 0) {
            notifications[index] = notifications[index].copy(isRead = true)
        }
    }

    fun markAllAsRead() {
        notifications.replaceAll { it.copy(isRead = true) }
    }

    fun getUnreadCount(): Int = notifications.count { !it.isRead }
}
