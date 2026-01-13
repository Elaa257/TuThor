package de.thm.mni.tuthor

import android.util.Log
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.thm.mni.tuthor.api.UserRepository
import de.thm.mni.tuthor.components.BottomNavBar
import de.thm.mni.tuthor.testData.FakeUserApi
import de.thm.mni.tuthor.types.FilterType
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModelFactory
import org.jetbrains.compose.ui.tooling.preview.Preview

val preservedRoutesForQuery = setOf(
    "search",
    "filter",
    "filter_details",
    "user",
    "login",
    "register"
)

@Composable
@Preview
fun App() {
    val navController = rememberNavController()

    // ---- API / Repository Wiring ----
    val userApi = remember { FakeUserApi() } /*TODO: Replace*/
    //val userApi = RealUserApi(retrofitService)
    val userRepository = remember { UserRepository(userApi) }

    // ---- ViewModels ----
    val filterViewModel: FilterViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()

    val searchViewModel: SearchViewModel = viewModel(
        factory = SearchViewModelFactory(userRepository)
    )

    Scaffold(
        bottomBar = {
            BottomNavBar(
                onSearchClick = { navController.navigate("home") },
                onChatClick = { navController.navigate("messages") },
                onUserClick = { navController.navigate("privateUser") }
            )
        }
    ) { padding ->
        LaunchedEffect(navController) {
            navController.currentBackStackEntryFlow.collect { backStackEntry ->
                val route = backStackEntry.destination.route ?: ""

                Log.d("NavigationDebug", "Current route: $route")

                val preserveQuery = route.substringBefore("/") in preservedRoutesForQuery
                searchViewModel.onRouteChanged(preserveQuery)
            }
        }

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("login") {
                LoginScreen(
                    navController = navController,
                    authViewModel = authViewModel
                )
            }
            composable("register") {
                RegisterScreenMultiStep(
                    navController = navController,
                    authViewModel = authViewModel
                )
            }

            composable("home") {
                filterViewModel.reset()
                HomeScreen(navController)
            }

            composable("search") {
                SearchScreen(
                    navController = navController,
                    viewModel = searchViewModel
                )
            }

            composable("filter") { backStackEntry ->
                FilterScreen(
                    navController = navController,
                    viewModel = filterViewModel
                )
            }

            composable("filter_details/{type}") { backStackEntry ->
                val type = FilterType.valueOf(
                    backStackEntry.arguments?.getString("type")!!
                )
                FilterDetailsScreen(
                    navController = navController,
                    type = type,
                    viewModel = filterViewModel
                )
            }

            /*Routes for logged in users*/

            composable("messages") {
                PrivateScreen(authViewModel, navController, "messages") {
                    MessagesScreen(navController)
                }
            }

            composable("privateUser") {
                PrivateScreen(authViewModel, navController, "privateUser") {
                    PrivateUserScreen(navController)
                }
            }

            composable(
                route = "user/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments!!.getInt("id")

                PrivateScreen(authViewModel, navController, "user/${id}") {
                    PublicUserScreen(navController)
                }
            }

            composable ("chat"){
                PrivateScreen(authViewModel, navController, "chat") {
                    /*TODO: navigate to specific chat*/
                }
            }
            composable(
                route = "booking/{id}",
                arguments = listOf(navArgument("id"){type = NavType.IntType})
            ){ entry ->
                val id = entry.arguments!!.getInt("id")

                PrivateScreen(authViewModel, navController, "booking/${id}"){
                    BookingScreen(navController)
                }

            }

        }
    }
}

@Composable
fun PrivateScreen(authViewModel: AuthViewModel, navController: NavController, targetRoute: String, content: @Composable () -> Unit) {
    if (authViewModel.isLoggedIn) {
        content()
    } else {
        authViewModel.redirectRoute = targetRoute
        navController.navigate("login") {
            popUpTo("home") { inclusive = false }
        }
    }
}
