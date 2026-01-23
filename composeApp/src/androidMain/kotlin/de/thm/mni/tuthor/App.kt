package de.thm.mni.tuthor

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.intl.Locale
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
sealed interface Route
@Serializable object Home : Route
@Serializable object Login : Route
@Serializable object Register : Route
@Serializable object Search : Route
@Serializable object Filter : Route
@Serializable object Messages : Route
@Serializable object PrivateUser : Route
@Serializable object EditTuthorInfo : Route
@Serializable object Sessions : Route
@Serializable object EditProfileInfo : Route

@Serializable
data class Booking(val userId: Int) : Route

@Serializable
data class FilterDetails(val type: SelectionType) : Route


@Serializable
data class InfoDetails(val type: SelectionType) : Route


@Serializable
data class PublicUser(val userId: Int) : Route


@Serializable
data class Chat(val chatId: Int) : Route


@Composable
@Preview
fun App() {
    val navController = rememberNavController()

    val authViewModel: AuthViewModel = koinInject()

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        authViewModel.loadTokenOnAppStart(context)
    }

    val isLoading by LoadingManager.isLoading.collectAsState()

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
                        onLoginSuccess = { redirect ->
                            navController.navigate(redirect) {
                                popUpTo(Login) { inclusive = true }
                            }
                        },
                        onRegisterClick = {navController.navigate(Register)}
                    )
                }
                composable<Register> {
                    RegisterScreenMultiStep(
                        onRegisterSuccess = { redirect ->
                            navController.navigate(redirect) {
                                popUpTo(Register) { inclusive = true }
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
                        onBack = {navController.navigate(Home)},
                        onFilterClick = { navController.navigate(Filter) },
                        onUserClick = { userId ->
                            navController.navigate(PublicUser(userId))}
                    )
                }

                composable<Filter> { backStackEntry ->
                    FilterScreen(
                        onBack = {navController.navigate(Search)},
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
                    PrivateScreen(authViewModel, navController, Messages) {
                        MessagesScreen(
                            onChatClick = {chatId ->
                                navController.navigate(Chat(chatId))
                            }
                        )
                    }
                }

                composable<PrivateUser> {
                    PrivateScreen(authViewModel, navController, PrivateUser) {
                        PrivateUserScreen(
                            onEditProfile = {navController.navigate(EditProfileInfo)},
                            onSessionsClick = {navController.navigate(Sessions)},
                            onEditTuThorInfo = {navController.navigate(EditTuthorInfo)}
                        )
                    }
                }

                composable<EditTuthorInfo> {
                    PrivateScreen(authViewModel, navController, EditTuthorInfo) {
                        EditTuThorInfoScreen(
                            onBack = {navController.navigate(PrivateUser)},
                            onSessionsClick = {navController.navigate(Sessions)},
                            onInfoDetailsClick = { selectionType ->
                                navController.navigate(InfoDetails(selectionType))
                            }
                        )
                    }
                }

                composable<Sessions> {
                    PrivateScreen(authViewModel, navController, Sessions) {
                        SessionScreen(
                            onBack = {navController.popBackStack()}
                        )
                    }
                }

                composable<InfoDetails> { entry ->
                    val route = entry.toRoute<InfoDetails>()

                    InfoDetailsScreen(
                        onBack = { navController.popBackStack() },
                        type = route.type
                    )
                }

                composable<EditProfileInfo> {
                    PrivateScreen(authViewModel, navController, EditProfileInfo) {
                        EditProfileInformationScreen(
                            onBack = {navController.navigate(PrivateUser)}
                        )
                    }
                }

                composable<PublicUser> { entry ->
                    val route = entry.toRoute<PublicUser>()

                    PrivateScreen(authViewModel, navController, route) {
                        PublicUserScreen(
                            onBack = { navController.navigate(Search) },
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

                    PrivateScreen(authViewModel, navController, route) {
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

                    PrivateScreen(authViewModel, navController, route) {
                        ChatScreen(
                            chatViewModel = chatViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PrivateScreen(authViewModel: AuthViewModel, navController: NavController, targetRoute: Route, content: @Composable () -> Unit) {
    if (authViewModel.isLoggedIn) {
        content()
    } else {
        authViewModel.redirectRoute = targetRoute
        navController.navigate(Login) {
            popUpTo(Home) { inclusive = false }
        }
    }
}
