package com.senac.travelapp.ui.navigation

sealed class Screen(val route: String) {
    // Agrupa configuracoes ou rotas estaticas de Login.
    object Login : Screen("login")
    // Agrupa configuracoes ou rotas estaticas de Register.
    object Register : Screen("register")
    // Agrupa configuracoes ou rotas estaticas de ForgotPassword.
    object ForgotPassword : Screen("forgot_password")
    // Agrupa configuracoes ou rotas estaticas de Menu.
    object Menu : Screen("menu")
    // Agrupa configuracoes ou rotas estaticas de NewTrip.
    object NewTrip : Screen("new_trip")
    // Agrupa configuracoes ou rotas estaticas de MyTrips.
    object MyTrips : Screen("my_trips")
    // Agrupa configuracoes ou rotas estaticas de Itinerary.
    object Itinerary : Screen("itinerary")
    // Agrupa configuracoes ou rotas estaticas de Report.
    object Report : Screen("report")
    // Agrupa configuracoes ou rotas estaticas de Photos.
    object Photos : Screen("photos/{tripId}") {
        // Monta a rota de navegacao para uma viagem especifica.
        fun createRoute(tripId: Int) = "photos/$tripId"
    }
}
