package org.delcom.pam_p5_ifs23036.ui

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.delcom.pam_p5_ifs23036.helper.ConstHelper
import org.delcom.pam_p5_ifs23036.ui.components.CustomSnackbar
import org.delcom.pam_p5_ifs23036.ui.screens.HomeScreen
import org.delcom.pam_p5_ifs23036.ui.screens.ProfileScreen
import org.delcom.pam_p5_ifs23036.ui.screens.auth.AuthLoginScreen
import org.delcom.pam_p5_ifs23036.ui.screens.auth.AuthRegisterScreen
import org.delcom.pam_p5_ifs23036.ui.screens.recipes.*
import org.delcom.pam_p5_ifs23036.ui.viewmodels.AuthViewModel
import org.delcom.pam_p5_ifs23036.ui.viewmodels.RecipeViewModel

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun UIApp(
    navController: NavHostController = rememberNavController(),
    recipeViewModel: RecipeViewModel,
    authViewModel: AuthViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState){ snackbarData ->
            CustomSnackbar(snackbarData, onDismiss = { snackbarHostState.currentSnackbarData?.dismiss() })
        } },
    ) { _ ->
        NavHost(
            navController = navController,
            startDestination = ConstHelper.RouteNames.AuthLogin.path,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)

        ) {
            // Auth Login
            composable(route = ConstHelper.RouteNames.AuthLogin.path) {
                AuthLoginScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                )
            }

            // Auth Register
            composable(route = ConstHelper.RouteNames.AuthRegister.path) {
                AuthRegisterScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                )
            }

            // Home
            composable(route = ConstHelper.RouteNames.Home.path) {
                HomeScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel
                )
            }

            // Profile
            composable(route = ConstHelper.RouteNames.Profile.path) {
                ProfileScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel
                )
            }

            // Recipes (List)
            composable(route = ConstHelper.RouteNames.Recipes.path) {
                RecipesScreen(
                    navController = navController,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel
                )
            }

            // Recipes Add
            composable(route = ConstHelper.RouteNames.RecipesAdd.path) {
                RecipesAddScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel
                )
            }

            // Recipes Detail
            composable(
                route = ConstHelper.RouteNames.RecipesDetail.path,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
                RecipesDetailScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel,
                    recipeId = recipeId
                )
            }

            // Recipes Edit
            composable(
                route = ConstHelper.RouteNames.RecipesEdit.path,
                arguments = listOf(navArgument("recipeId") { type = NavType.StringType })
            ) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId") ?: ""
                RecipesEditScreen(
                    navController = navController,
                    snackbarHost = snackbarHostState,
                    authViewModel = authViewModel,
                    recipeViewModel = recipeViewModel,
                    recipeId = recipeId
                )
            }
        }
    }
}
