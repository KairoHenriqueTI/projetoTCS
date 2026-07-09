package com.senac.travelapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.senac.travelapp.ui.Splash.SplashScreen
import com.senac.travelapp.ui.screen.login.forgotpassword.ForgotPasswordScreen
import com.senac.travelapp.ui.screen.login.LoginScreen
import com.senac.travelapp.ui.screen.login.itinerary.ItineraryScreen
import com.senac.travelapp.ui.screen.login.menu.MenuScreen
import com.senac.travelapp.ui.screen.login.mytrips.MyTripsScreen
import com.senac.travelapp.ui.screen.login.newtrip.NewTripScreen
import com.senac.travelapp.ui.screen.login.photos.PhotoScreen
import com.senac.travelapp.ui.screen.login.register.RegisterScreen
import com.senac.travelapp.ui.screen.login.report.ReportScreen

// Configura o grafo de navegacao entre as telas do app.
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            SplashScreen(navController)
        }
        composable(Screen.Login.route) {
            LoginScreen(navController = navController)
        }
        composable(Screen.Register.route) {
            RegisterScreen(navController = navController)
        }
        composable(Screen.ForgotPassword.route) {
            ForgotPasswordScreen(navController = navController)
        }
        composable(Screen.Menu.route) {
            MenuScreen(navController = navController)
        }
        composable(Screen.NewTrip.route) {
            NewTripScreen(navController = navController)
        }
        composable(Screen.MyTrips.route) {
            MyTripsScreen(navController = navController)
        }
        composable(Screen.Itinerary.route) {
            ItineraryScreen(navController = navController)
        }
        composable(Screen.Report.route) {
            ReportScreen(navController = navController)
        }
        composable(
            Screen.Photos.route,
            arguments = listOf(navArgument("tripId") { type = NavType.IntType })
        ) { backStackEntry ->
            val tripId = backStackEntry.arguments?.getInt("tripId") ?: 0
            PhotoScreen(navController = navController, tripId = tripId)
        }
    }
}
