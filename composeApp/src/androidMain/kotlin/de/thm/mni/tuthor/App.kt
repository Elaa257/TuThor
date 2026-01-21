package de.thm.mni.tuthor

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.thm.mni.tuthor.components.BottomNavBar
import de.thm.mni.tuthor.components.LoadingOverlay
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.util.LoadingManager
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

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

    val filterViewModel: FilterViewModel = koinViewModel()
    val authViewModel: AuthViewModel = koinInject()
    val searchViewModel: SearchViewModel = koinViewModel()

    val isLoading by LoadingManager.isLoading.collectAsState()

    LoadingOverlay(isLoading = isLoading) {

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
                        navController = navController
                    )
                }
                composable("register") {
                    RegisterScreenMultiStep(
                        navController = navController
                    )
                }

                composable("home") {
                    filterViewModel.reset()
                    HomeScreen(navController)
                }

                composable("search") {
                    SearchScreen(
                        navController = navController
                    )
                }

                composable("filter") { backStackEntry ->
                    FilterScreen(
                        navController = navController
                    )
                }

                composable("filter_details/{type}") { backStackEntry ->
                    val type = SelectionType.valueOf(
                        backStackEntry.arguments?.getString("type")!!
                    )
                    FilterDetailsScreen(
                        navController = navController,
                        type = type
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

                composable("editTuthorInfo") {
                    PrivateScreen(authViewModel, navController, "editTuthorInfo") {
                        EditTuThorInfoScreen(navController)
                    }
                }

                composable("sessions") {
                    PrivateScreen(authViewModel, navController, "sessions") {
                        SessionScreen(navController)
                    }
                }

                composable("info_details/{type}") { backStackEntry ->
                    val type = SelectionType.valueOf(
                        backStackEntry.arguments?.getString("type")!!
                    )
                    InfoDetailsScreen(
                        navController = navController,
                        type = type
                    )
                }

                composable("editProfileInfo") {
                    PrivateScreen(authViewModel, navController, "editProfileInfo") {
                        EditProfileInformationScreen(navController)
                    }
                }

                composable(
                    route = "user/{userId}",
                    arguments = listOf(navArgument("userId") { type = NavType.IntType })
                ) { entry ->
                    val id = entry.arguments!!.getInt("userId")

                    PrivateScreen(authViewModel, navController, "user/${id}") {
                        PublicUserScreen(
                            navController = navController
                        )
                    }
                }

                composable (
                    route = "chat/{chatId}",
                    arguments = listOf(navArgument("chatId") { type = NavType.IntType })
                ){ entry ->
                    val id = entry.arguments!!.getInt("chatId")

                    PrivateScreen(authViewModel, navController, "chat/${id}") {
                        ChatScreen(navController = navController)
                    }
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
