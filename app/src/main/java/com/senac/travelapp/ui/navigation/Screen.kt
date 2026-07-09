package com.senac.travelapp.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Menu : Screen("menu")
    object NewTrip : Screen("new_trip")
    object MyTrips : Screen("my_trips")
    object Itinerary : Screen("itinerary")
    object Report : Screen("report")
    object Photos : Screen("photos/{tripId}") {
        fun createRoute(tripId: Int) = "photos/$tripId"
    }
}
