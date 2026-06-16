package com.carhire.app.data.mock

import com.carhire.app.data.model.AppNotification
import com.carhire.app.data.model.Booking
import com.carhire.app.data.model.BookingStatus
import com.carhire.app.data.model.FaqItem
import com.carhire.app.data.model.FuelType
import com.carhire.app.data.model.NotificationType
import com.carhire.app.data.model.OnboardingPage
import com.carhire.app.data.model.Review
import com.carhire.app.data.model.Transmission
import com.carhire.app.data.model.UserProfile
import com.carhire.app.data.model.Vehicle
import com.carhire.app.data.model.VehicleCategory

object MockData {

    val locations = listOf(
        "Jomo Kenyatta International Airport",
        "Nairobi CBD",
        "Westlands, Nairobi",
        "Karen, Nairobi",
        "Mombasa CBD",
        "Kisumu City",
        "Nakuru Town",
        "Eldoret Town"
    )

    val onboardingPages = listOf(
        OnboardingPage(
            title = "Find Your Perfect Ride",
            description = "Browse popular Kenyan vehicles — from Vitz and Fielder to Prado and Hiace.",
            iconDescription = "Search cars"
        ),
        OnboardingPage(
            title = "Book in Seconds",
            description = "Pick your dates, choose your location, and confirm your rental instantly.",
            iconDescription = "Book fast"
        ),
        OnboardingPage(
            title = "Drive with Confidence",
            description = "Fully insured vehicles, 24/7 support, and transparent KSh pricing every time.",
            iconDescription = "Drive safe"
        )
    )

    val guestUser = UserProfile(
        id = "guest",
        fullName = "Guest User",
        email = "guest@carhire.co.ke",
        phone = "+254 700 000 000",
        avatarInitials = "GU",
        memberSince = "Jun 2026",
        totalTrips = 0
    )

    val sampleUser = UserProfile(
        id = "user_1",
        fullName = "James Kamau",
        email = "james.kamau@email.com",
        phone = "+254 712 345 678",
        avatarInitials = "JK",
        memberSince = "Jan 2024",
        totalTrips = 12
    )

    private fun colors(vararg hex: Long): List<Long> = hex.toList()

    private fun localCarImage(name: String): String =
        "android.resource://com.carhire.app/drawable/$name"

    private val localCarImages = listOf(
        "car_01", "car_02", "car_03", "car_04", "car_05", "car_06",
        "car_07", "car_08", "car_09", "car_10", "car_11", "car_12",
        "car_13", "car_14", "car_15", "car_16"
    )

    private fun photoPair(index: Int): List<String> {
        val first = localCarImages[index % localCarImages.size]
        val second = localCarImages[(index + 1) % localCarImages.size]
        return listOf(localCarImage(first), localCarImage(second))
    }

    private val kenyanLocations get() = locations

    val vehicles: List<Vehicle> = listOf(
        // Small & economy — most popular for hire in Kenya
        Vehicle("v1", "Toyota Vitz", "Toyota", "Vitz", 2019, VehicleCategory.ECONOMY, 4.8, 312, 2800.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Fuel Efficient", "Bluetooth", "Backup Camera", "Air Conditioning"), photoPair(0), colors(0xFFC62828, 0xFF8E0000), kenyanLocations[1], true, true),
        Vehicle("v2", "Mazda Demio", "Mazda", "Demio", 2018, VehicleCategory.ECONOMY, 4.7, 245, 2600.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Compact", "Easy Parking", "USB Charging", "ABS"), photoPair(1), colors(0xFF1565C0, 0xFF0D47A1), kenyanLocations[2], false, true),
        Vehicle("v3", "Nissan Note", "Nissan", "Note", 2019, VehicleCategory.ECONOMY, 4.6, 198, 2700.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Spacious Cabin", "Rear Camera", "Bluetooth", "Keyless Entry"), photoPair(2), colors(0xFF546E7A, 0xFF37474F), kenyanLocations[0], false, true),
        Vehicle("v4", "Honda Fit", "Honda", "Fit", 2020, VehicleCategory.ECONOMY, 4.7, 176, 2900.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Magic Seats", "Fuel Efficient", "Apple CarPlay", "Cruise Control"), photoPair(3), colors(0xFF43A047, 0xFF2E7D32), kenyanLocations[3], false, true),
        Vehicle("v5", "Toyota Passo", "Toyota", "Passo", 2018, VehicleCategory.ECONOMY, 4.5, 142, 2500.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Low Running Cost", "City Friendly", "Air Conditioning", "Power Windows"), photoPair(4), colors(0xFFE53935, 0xFFC62828), kenyanLocations[4], false, false),
        Vehicle("v6", "Suzuki Alto", "Suzuki", "Alto", 2017, VehicleCategory.ECONOMY, 4.4, 189, 2200.0, true, FuelType.PETROL, Transmission.MANUAL, 4, 4, "Unlimited km", listOf("Very Cheap to Run", "Ideal for City", "Lightweight", "Economical"), photoPair(5), colors(0xFF8E24AA, 0xFF6A1B9A), kenyanLocations[5], false, false),

        // Sedans — business, airport transfers, longer trips
        Vehicle("v7", "Toyota Corolla Axio", "Toyota", "Corolla Axio", 2019, VehicleCategory.SEDAN, 4.7, 156, 4500.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Comfortable Ride", "Bluetooth", "Backup Camera", "Spacious Boot"), photoPair(6), colors(0xFF1E88E5, 0xFF1565C0), kenyanLocations[0], false, true),
        Vehicle("v8", "Toyota Premio", "Toyota", "Premio", 2018, VehicleCategory.SEDAN, 4.6, 134, 5000.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Executive Comfort", "Leather Seats", "Sunroof", "Navigation"), photoPair(7), colors(0xFF37474F, 0xFF263238), kenyanLocations[1], false, false),
        Vehicle("v9", "Toyota Axio", "Toyota", "Axio", 2020, VehicleCategory.SEDAN, 4.8, 287, 4200.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Nairobi Favourite", "Reliable", "Fuel Efficient", "USB Ports"), photoPair(8), colors(0xFFC62828, 0xFF8E0000), kenyanLocations[2], true, true),
        Vehicle("v10", "Nissan Sylphy", "Nissan", "Sylphy", 2019, VehicleCategory.SEDAN, 4.5, 98, 4800.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Smooth Drive", "Rear AC Vents", "Cruise Control", "Parking Sensors"), photoPair(9), colors(0xFF00695C, 0xFF004D40), kenyanLocations[3], false, false),
        Vehicle("v11", "Toyota Belta", "Toyota", "Belta", 2018, VehicleCategory.SEDAN, 4.4, 112, 4000.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Affordable Sedan", "Low Maintenance", "Air Conditioning", "ABS"), photoPair(0), colors(0xFFEF6C00, 0xFFE65100), kenyanLocations[4], false, false),
        Vehicle("v12", "Toyota Mark X", "Toyota", "Mark X", 2017, VehicleCategory.SEDAN, 4.7, 64, 7500.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Premium Sedan", "V6 Engine", "Leather Interior", "Push Start"), photoPair(1), colors(0xFF212121, 0xFF424242), kenyanLocations[1], false, true),

        // Station wagons — family, luggage, Uber Select
        Vehicle("v13", "Toyota Fielder", "Toyota", "Fielder", 2019, VehicleCategory.WAGON, 4.9, 356, 5500.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Most Hired Wagon", "Large Boot", "Uber Select Ready", "Fuel Efficient"), photoPair(2), colors(0xFFC62828, 0xFF8E0000), kenyanLocations[0], true, true),
        Vehicle("v14", "Nissan Wingroad", "Nissan", "Wingroad", 2018, VehicleCategory.WAGON, 4.5, 143, 5200.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Family Friendly", "Extra Luggage Space", "Rear Camera", "Bluetooth"), photoPair(3), colors(0xFF558B2F, 0xFF33691E), kenyanLocations[2], false, false),
        Vehicle("v15", "Subaru Outback", "Subaru", "Outback", 2019, VehicleCategory.WAGON, 4.6, 72, 8500.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("AWD", "Premium Wagon", "Roof Rails", "EyeSight Safety"), photoPair(4), colors(0xFF37474F, 0xFF263238), kenyanLocations[6], false, false),

        // SUVs — upcountry, safari, family travel
        Vehicle("v16", "Toyota RAV4", "Toyota", "RAV4", 2020, VehicleCategory.SUV, 4.8, 203, 9500.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 5, "Unlimited km", listOf("AWD", "Safari Ready", "Roof Rails", "Safety Sense"), photoPair(5), colors(0xFF00695C, 0xFF004D40), kenyanLocations[0], false, true),
        Vehicle("v17", "Nissan X-Trail", "Nissan", "X-Trail", 2019, VehicleCategory.SUV, 4.6, 167, 9000.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 7, 5, "Unlimited km", listOf("7 Seater Option", "4WD", "360 Camera", "Hill Assist"), photoPair(6), colors(0xFF1565C0, 0xFF0D47A1), kenyanLocations[4], false, false),
        Vehicle("v18", "Subaru Forester", "Subaru", "Forester", 2019, VehicleCategory.SUV, 4.7, 134, 8800.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 5, "Unlimited km", listOf("Symmetrical AWD", "Rough Road Capable", "X-Mode", "Spacious"), photoPair(7), colors(0xFF455A64, 0xFF37474F), kenyanLocations[7], false, true),
        Vehicle("v19", "Mazda CX-5", "Mazda", "CX-5", 2020, VehicleCategory.SUV, 4.6, 118, 9200.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 5, "Unlimited km", listOf("Premium Interior", "Head-Up Display", "Adaptive Cruise", "BOSE Audio"), photoPair(8), colors(0xFFB71C1C, 0xFF880E4F), kenyanLocations[1], false, false),
        Vehicle("v20", "Toyota Harrier", "Toyota", "Harrier", 2019, VehicleCategory.SUV, 4.7, 89, 11000.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 5, "Unlimited km", listOf("Luxury SUV Feel", "Panoramic Roof", "Leather Seats", "Power Tailgate"), photoPair(9), colors(0xFF212121, 0xFF424242), kenyanLocations[2], true, false),

        // Luxury / executive — weddings, VIP, corporate
        Vehicle("v21", "Toyota Prado", "Toyota", "Land Cruiser Prado", 2020, VehicleCategory.LUXURY, 4.9, 198, 18000.0, true, FuelType.DIESEL, Transmission.AUTOMATIC, 7, 5, "Unlimited km", listOf("Kenya Favourite", "4WD", "Leather Seats", "Rear Entertainment"), photoPair(0), colors(0xFF37474F, 0xFF263238), kenyanLocations[0], true, true),
        Vehicle("v22", "Toyota Land Cruiser", "Toyota", "Land Cruiser", 2019, VehicleCategory.LUXURY, 4.9, 145, 22000.0, true, FuelType.DIESEL, Transmission.AUTOMATIC, 8, 5, "Unlimited km", listOf("Safari Legend", "Full 4WD", "Premium Sound", "Third Row Seating"), photoPair(1), colors(0xFF212121, 0xFF424242), kenyanLocations[3], true, true),
        Vehicle("v23", "Range Rover", "Land Rover", "Range Rover", 2020, VehicleCategory.LUXURY, 4.8, 56, 35000.0, true, FuelType.DIESEL, Transmission.AUTOMATIC, 5, 5, "Unlimited km", listOf("VIP Transport", "Air Suspension", "Panoramic Roof", "Meridian Audio"), photoPair(2), colors(0xFF000000, 0xFF263238), kenyanLocations[1], true, false),
        Vehicle("v24", "Mercedes-Benz E-Class", "Mercedes-Benz", "E-Class", 2019, VehicleCategory.LUXURY, 4.8, 78, 28000.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Corporate Hire", "Ambient Lighting", "Executive Rear Seats", "Burmester Audio"), photoPair(3), colors(0xFF1A237E, 0xFF283593), kenyanLocations[0], false, true),
        Vehicle("v25", "Mercedes-Benz S-Class", "Mercedes-Benz", "S-Class", 2020, VehicleCategory.LUXURY, 4.9, 45, 42000.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 5, 4, "Unlimited km", listOf("Wedding Ready", "Massage Seats", "Chauffeur Package", "Night Vision"), photoPair(4), colors(0xFF000000, 0xFF424242), kenyanLocations[1], true, false),

        // Vans & group transport
        Vehicle("v26", "Toyota Noah", "Toyota", "Noah", 2019, VehicleCategory.VAN, 4.6, 167, 10000.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 8, 4, "Unlimited km", listOf("Sliding Doors", "Family Van", "Rear AC", "USB Charging"), photoPair(5), colors(0xFF455A64, 0xFF37474F), kenyanLocations[2], false, true),
        Vehicle("v27", "Toyota Voxy", "Toyota", "Voxy", 2018, VehicleCategory.VAN, 4.5, 134, 10500.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 8, 4, "Unlimited km", listOf("Airport Transfers", "Comfortable Seating", "Dual Sliding Doors", "Bluetooth"), photoPair(6), colors(0xFF1565C0, 0xFF0D47A1), kenyanLocations[0], false, false),
        Vehicle("v28", "Nissan Serena", "Nissan", "Serena", 2019, VehicleCategory.VAN, 4.5, 112, 9800.0, true, FuelType.PETROL, Transmission.AUTOMATIC, 8, 4, "Unlimited km", listOf("Group Travel", "Spacious Interior", "Rear Camera", "Cruise Control"), photoPair(7), colors(0xFF558B2F, 0xFF33691E), kenyanLocations[4], false, false),
        Vehicle("v29", "Toyota Hiace", "Toyota", "Hiace", 2018, VehicleCategory.VAN, 4.4, 189, 12000.0, true, FuelType.DIESEL, Transmission.MANUAL, 14, 4, "Unlimited km", listOf("Tour Groups", "High Roof", "Luggage Space", "Fleet Ready"), photoPair(8), colors(0xFFECEFF1, 0xFFCFD8DC), kenyanLocations[5], false, true),
        Vehicle("v30", "Toyota Coaster", "Toyota", "Coaster", 2017, VehicleCategory.VAN, 4.6, 89, 25000.0, true, FuelType.DIESEL, Transmission.MANUAL, 29, 2, "Unlimited km", listOf("Large Groups", "Events & Tours", "Air Conditioning", "Professional Driver Option"), photoPair(9), colors(0xFF263238, 0xFF37474F), kenyanLocations[0], false, false)
    )

    val reviews: Map<String, List<Review>> = mapOf(
        "v1" to listOf(
            Review("r1", "Grace W.", 5.0, "Perfect Nairobi city car — very fuel efficient and clean.", "May 2026"),
            Review("r2", "Peter O.", 4.8, "Smooth drive, easy pickup at JKIA.", "Apr 2026")
        ),
        "v9" to listOf(
            Review("r3", "Brian M.", 5.0, "Classic Nairobi rental — reliable Axio, would hire again.", "Jun 2026"),
            Review("r4", "Faith N.", 4.7, "Great for daily commute in Westlands.", "May 2026")
        ),
        "v13" to listOf(
            Review("r5", "David K.", 5.0, "Fielder is the best for airport runs with luggage.", "Jun 2026"),
            Review("r6", "Lucy A.", 4.9, "Spacious boot, comfortable for family trips.", "May 2026")
        ),
        "v21" to listOf(
            Review("r7", "Michael R.", 5.0, "Prado handled Maasai Mara roads perfectly.", "Jun 2026"),
            Review("r8", "Sarah L.", 4.9, "Premium safari experience, immaculate condition.", "May 2026")
        ),
        "v25" to listOf(
            Review("r9", "James K.", 5.0, "Used for a wedding — outstanding luxury service.", "Jun 2026")
        )
    )

    val defaultReviews = listOf(
        Review("default", "Verified Renter", 4.5, "Great vehicle, would rent again.", "Recent")
    )

    val bookings: List<Booking> = listOf(
        Booking(
            id = "b1",
            vehicle = vehicles[20],
            pickupLocation = "Jomo Kenyatta International Airport",
            dropoffLocation = "Nairobi CBD",
            pickupDate = "Jun 20, 2026",
            dropoffDate = "Jun 25, 2026",
            pickupTime = "9:00 AM",
            dropoffTime = "6:00 PM",
            totalPrice = 104_500.0,
            status = BookingStatus.UPCOMING
        ),
        Booking(
            id = "b2",
            vehicle = vehicles[8],
            pickupLocation = "Westlands, Nairobi",
            dropoffLocation = "Westlands, Nairobi",
            pickupDate = "May 10, 2026",
            dropoffDate = "May 14, 2026",
            pickupTime = "10:00 AM",
            dropoffTime = "10:00 AM",
            totalPrice = 21_900.0,
            status = BookingStatus.COMPLETED
        ),
        Booking(
            id = "b3",
            vehicle = vehicles[12],
            pickupLocation = "Nairobi CBD",
            dropoffLocation = "Mombasa CBD",
            pickupDate = "Apr 5, 2026",
            dropoffDate = "Apr 8, 2026",
            pickupTime = "8:00 AM",
            dropoffTime = "5:00 PM",
            totalPrice = 19_800.0,
            status = BookingStatus.CANCELLED
        )
    )

    val notifications = listOf(
        AppNotification("n1", "Booking Confirmed", "Your Toyota Prado rental is confirmed for Jun 20.", NotificationType.BOOKING, "2 hours ago", false),
        AppNotification("n2", "Weekend Offer", "Get 15% off station wagons this weekend!", NotificationType.PROMOTION, "1 day ago", false),
        AppNotification("n3", "Trip Completed", "Thanks for renting the Toyota Axio. Rate your experience.", NotificationType.BOOKING, "3 days ago", true),
        AppNotification("n4", "App Update", "New features: faster booking and improved search.", NotificationType.SYSTEM, "1 week ago", true),
        AppNotification("n5", "Price Drop", "Toyota Vitz now available from KSh 2,200/day.", NotificationType.PROMOTION, "2 days ago", false)
    )

    val faqItems = listOf(
        FaqItem("How do I modify my booking?", "Go to My Bookings, select your reservation, and tap Modify. Changes depend on availability."),
        FaqItem("What documents do I need?", "A valid Kenyan driving licence (or international permit), national ID or passport, and a payment method at pickup."),
        FaqItem("Is insurance included?", "Basic insurance is included. Premium coverage can be added during checkout."),
        FaqItem("What is the cancellation policy?", "Free cancellation up to 24 hours before pickup. Late cancellations may incur a fee."),
        FaqItem("Can I add an additional driver?", "Yes, additional drivers can be added during booking for a small daily fee.")
    )

    val promoCodes = mapOf(
        "NAIROBI20" to 0.20,
        "WELCOME10" to 0.10,
        "SAFARI15" to 0.15
    )

    val languages = listOf("English", "Swahili", "French", "Arabic")
}
