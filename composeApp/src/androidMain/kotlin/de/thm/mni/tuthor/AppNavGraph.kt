package de.thm.mni.tuthor

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import de.thm.mni.tuthor.components.BookingDialog
import de.thm.mni.tuthor.components.BottomNavBar
import de.thm.mni.tuthor.components.LoadingOverlay
import de.thm.mni.tuthor.screens.ChatScreen
import de.thm.mni.tuthor.screens.EditProfileInformationScreen
import de.thm.mni.tuthor.screens.EditTuThorInfoScreen
import de.thm.mni.tuthor.screens.FilterDetailsScreen
import de.thm.mni.tuthor.screens.FilterScreen
import de.thm.mni.tuthor.screens.HomeScreen
import de.thm.mni.tuthor.screens.InfoDetailsScreen
import de.thm.mni.tuthor.screens.LoginScreen
import de.thm.mni.tuthor.screens.MessagesScreen
import de.thm.mni.tuthor.screens.PrivateUserScreen
import de.thm.mni.tuthor.screens.PublicUserScreen
import de.thm.mni.tuthor.screens.RegisterScreenMultiStep
import de.thm.mni.tuthor.screens.SearchScreen
import de.thm.mni.tuthor.screens.SessionScreen
import de.thm.mni.tuthor.types.SelectionType
import de.thm.mni.tuthor.util.LoadingManager
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.ChatViewModel
import kotlinx.serialization.Serializable
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf

@Serializable
sealed interface Route {
    val requiresAuth: Boolean
}

@Serializable object Home : Route {
    override val requiresAuth = false
}

@Serializable object Login : Route {
    override val requiresAuth = false
}

@Serializable object Register : Route {
    override val requiresAuth = false
}

@Serializable object Search : Route {
    override val requiresAuth = false
}

@Serializable object Filter : Route {
    override val requiresAuth = false
}

@Serializable object Messages : Route {
    override val requiresAuth = true
}

@Serializable object PrivateUser : Route {
    override val requiresAuth = true
}

@Serializable object EditTuthorInfo : Route {
    override val requiresAuth = true
}

@Serializable object Sessions : Route {
    override val requiresAuth = true
}

@Serializable object EditProfileInfo : Route {
    override val requiresAuth = true
}

@Serializable
data class Booking(val userId: Int) : Route {
    override val requiresAuth = true
}

@Serializable
data class FilterDetails(val type: SelectionType) : Route {
    override val requiresAuth = false
}

@Serializable
data class InfoDetails(val type: SelectionType) : Route {
    override val requiresAuth = true
}

@Serializable
data class PublicUser(val userId: Int) : Route {
    override val requiresAuth = true
}

@Serializable
data class Chat(val chatId: Int) : Route {
    override val requiresAuth = true
}

fun NavController.navigateTopLevel(route: Route) {
    navigate(route) {
        popUpTo(route) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = false
    }
}

/*
@Composable
@Preview
fun App() {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = koinInject()
    val authState by authViewModel.authState.collectAsState()

    val isLoading by LoadingManager.isLoading.collectAsState()

    /*
    LaunchedEffect(authState) {
        if (authState == AuthState.LoggedOut) {
            navController.navigate(Login) {
                popUpTo(0) { inclusive = true }
            }
        }
    }*/


    LoadingOverlay(isLoading = isLoading) {

        Scaffold(
            bottomBar = {
                BottomNavBar(
                    onSearchClick = { navController.navigate(Home) },
                    onChatClick = { navController.navigate(Messages) },
                    onUserClick = { navController.navigate(PrivateUser) }
                )
            }
        ) { padding ->

            NavHost(
                navController = navController,
                startDestination = Home,
                modifier = Modifier.padding(padding)
            ) {
                composable<Login> {
                    LoginScreen(
                        onLoginSuccess = { email, password ->
                            authViewModel.login(email, password) {
                                val routeToNavigate = authViewModel.pendingRoute ?: Home

                                navController.navigate(Home) {
                                    popUpTo(Home) { inclusive = false }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        onRegisterClick = {navController.navigate(Register)}
                    )
                }
                composable<Register> {
                    RegisterScreenMultiStep(
                        onRegisterSuccess = { input, url ->
                            authViewModel.register(input, url) {
                                val routeToNavigate = authViewModel.pendingRoute ?: Home

                                navController.navigate(routeToNavigate) {
                                    popUpTo(routeToNavigate) { inclusive = false }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        onLoginClick = {navController.navigate(Login)}
                    )
                }

                composable<Home> {
                    HomeScreen(
                        onSearchClick = {navController.navigate(Search)},
                    )
                }

                composable<Search> {
                    SearchScreen(
                        onBack = {
                            navController.popBackStack()
                        },
                        onFilterClick = { navController.navigate(Filter) },
                        onUserClick = { userId ->
                            navController.navigate(PublicUser(userId))}
                    )
                }

                composable<Filter> { backStackEntry ->
                    FilterScreen(
                        onBack = {navController.popBackStack()},
                        onItemClick = { filterType ->
                            navController.navigate(FilterDetails(filterType))}
                    )
                }

                composable<FilterDetails> {entry ->
                    val route = entry.toRoute<FilterDetails>()

                    FilterDetailsScreen(
                        onBack = { navController.popBackStack() },
                        type = route.type
                    )
                }

                /*Routes for logged in users*/

                composable<Messages> {
                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            authViewModel.requireLogin(Messages)
                            navController.navigate(Login)
                        }
                    ) {
                        MessagesScreen(
                            onChatClick = { chatId ->
                                navController.navigate(Chat(chatId))
                            },
                            onSearchTuThorClick = { navController.navigate(Search) }
                        )
                    }
                }

                composable<PrivateUser> {
                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(PrivateUser) { inclusive = false }
                            }
                        }
                    ) {
                        PrivateUserScreen(
                            authViewModel = ,
                            onEditProfile = {navController.navigate(EditProfileInfo)},
                            onSessionsClick = {navController.navigate(Sessions)},
                            onEditTuThorInfo = {navController.navigate(EditTuthorInfo)}
                        )
                    }
                }

                composable<EditTuthorInfo> {
                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(EditTuthorInfo) { inclusive = false }
                            }
                        }
                    ) {
                        EditTuThorInfoScreen(
                            onBack = {navController.popBackStack()},
                            onSessionsClick = {navController.navigate(Sessions)},
                            onInfoDetailsClick = { selectionType ->
                                navController.navigate(InfoDetails(selectionType))
                            }
                        )
                    }
                }

                composable<Sessions> {
                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(Sessions) { inclusive = false }
                            }
                        }
                    ) {
                        SessionScreen(
                            onBack = {navController.popBackStack()}
                        )
                    }
                }

                composable<InfoDetails> { entry ->
                    val route = entry.toRoute<InfoDetails>()

                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(route) { inclusive = false }
                            }
                        }
                    ) {
                        InfoDetailsScreen(
                            onBack = { navController.popBackStack() },
                            type = route.type
                        )
                    }
                }

                composable<EditProfileInfo> {
                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(EditProfileInfo) { inclusive = false }
                            }
                        }
                    ) {
                        EditProfileInformationScreen(
                            onBack = {navController.popBackStack()}
                        )
                    }
                }

                composable<PublicUser> { entry ->
                    val route = entry.toRoute<PublicUser>()

                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(route) { inclusive = false }
                            }
                    }) {
                        PublicUserScreen(
                            onBack = { navController.popBackStack() },
                            onBookingClick = {userId ->
                                navController.navigate(Booking(userId))},
                            onChatClick = {chatId ->
                                navController.navigate(Chat(chatId))
                            }
                        )
                    }
                }

                dialog<Booking> {entry ->
                    val route = entry.toRoute<Booking>()
                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(route) { inclusive = false }
                            }
                    }) {
                        BookingDialog(
                            onDismissRequest = { navController.popBackStack() },
                            onConfirmation = {chatId ->
                                navController.navigate(Chat(chatId))
                            }
                        )
                    }
                }

                composable<Chat> { entry ->
                    val route = entry.toRoute<Chat>()

                    val chatViewModel: ChatViewModel = koinViewModel(
                        parameters = { parametersOf(entry.savedStateHandle) }
                    )
                    AuthGuard(
                        authState = authState,
                        onNotLoggedIn = {
                            navController.navigate(Login) {
                                popUpTo(route) { inclusive = false }
                            }
                    }) {
                        ChatScreen(
                            chatViewModel = chatViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}*/