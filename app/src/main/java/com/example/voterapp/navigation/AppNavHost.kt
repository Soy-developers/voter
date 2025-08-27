package com.example.voterapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.voterapp.ui.theme.screens.SplashScreen
import com.example.voterapp.ui.theme.screens.dashboard.DashboardScreen
import com.example.voterapp.ui.theme.screens.login.loginScreen
import com.example.voterapp.ui.theme.screens.register.registerScreen
import com.example.voterapp.ui.theme.screens.voter.AddVoterScreen
import com.example.voterapp.ui.theme.screens.voter.CompaniesScreen
import com.example.voterapp.ui.theme.screens.voter.ServicesScreen
import com.example.voterapp.ui.theme.screens.voter.UpdateVoterScreen
import com.example.voterapp.ui.theme.screens.voter.VoterListScreen
import com.example.voterapp.ui.theme.screens.voter.VoterListScreen

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController(), startDestination:String= ROUTE_SPLASH){
    NavHost(navController=navController, startDestination = startDestination){
        composable(ROUTE_SPLASH){ SplashScreen { navController.navigate(ROUTE_REGISTER)
        {popUpTo(ROUTE_SPLASH){inclusive=true} } } }
        composable(ROUTE_REGISTER) { registerScreen(navController) }
        composable(ROUTE_LOGIN) { loginScreen(navController) }
        composable(ROUTE_DASHBOARD) { DashboardScreen(navController) }
        composable(ROUTE_ADD_VOTER){ AddVoterScreen(navController) }
        composable(ROUTE_VIEW_VOTER){ VoterListScreen (navController) }
        composable(ROUTE_COMPANIES){ CompaniesScreen(navController) }
        composable(
            ROUTE_UPDATE_VOTER,
            arguments = listOf(
                navArgument("voterId")
            {type = NavType.StringType})) {
                backStackEntry ->
            val voterId = backStackEntry.arguments?.getString("voterId")!!
            UpdateVoterScreen(navController, voterId)
        }
        composable(ROUTE_SERVICES){ ServicesScreen(navController) }


    }}