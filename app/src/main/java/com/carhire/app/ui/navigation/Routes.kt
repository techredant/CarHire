package com.carhire.app.ui.navigation

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val WELCOME = "welcome"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val HOME = "home"
    const val VEHICLE_LIST = "vehicle_list/{category}"
    const val VEHICLE_DETAIL = "vehicle_detail/{vehicleId}"
    const val BOOKING = "booking/{vehicleId}"
    const val PAYMENT = "payment"
    const val BOOKING_SUCCESS = "booking_success"
    const val MY_BOOKINGS = "my_bookings"
    const val FAVORITES = "favorites"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val PAYMENT_METHODS = "payment_methods"
    const val NOTIFICATIONS = "notifications"
    const val SETTINGS = "settings"
    const val HELP = "help"

    fun vehicleList(category: String) = "vehicle_list/$category"
    fun vehicleDetail(vehicleId: String) = "vehicle_detail/$vehicleId"
    fun booking(vehicleId: String) = "booking/$vehicleId"
}

enum class BottomNavItem(val route: String, val label: String) {
    HOME(Routes.HOME, "Home"),
    BOOKINGS(Routes.MY_BOOKINGS, "Bookings"),
    FAVORITES(Routes.FAVORITES, "Favorites"),
    PROFILE(Routes.PROFILE, "Profile")
}
