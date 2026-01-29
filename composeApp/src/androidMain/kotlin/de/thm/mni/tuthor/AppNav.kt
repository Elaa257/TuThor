package de.thm.mni.tuthor

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import de.thm.mni.tuthor.components.BookingDialog
import de.thm.mni.tuthor.components.BottomNavBar
import de.thm.mni.tuthor.screens.ChatScreen
import de.thm.mni.tuthor.screens.EditProfileInformationScreen
import de.thm.mni.tuthor.screens.EditTuThorInfoScreen
import de.thm.mni.tuthor.screens.FilterDetailsScreen
import de.thm.mni.tuthor.screens.FilterScreen
import de.thm.mni.tuthor.screens.HomeScreen
import de.thm.mni.tuthor.screens.InfoDetailsScreen
import de.thm.mni.tuthor.screens.MessagesScreen
import de.thm.mni.tuthor.screens.PrivateUserScreen
import de.thm.mni.tuthor.screens.PublicUserScreen
import de.thm.mni.tuthor.screens.SearchScreen
import de.thm.mni.tuthor.screens.SessionScreen
import de.thm.mni.tuthor.viewModels.AuthViewModel
import de.thm.mni.tuthor.viewModels.ChatViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
@Preview
fun AppNav(authViewModel: AuthViewModel) {
        val navController = rememberNavController()

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                BottomNavBar(
                    modifier = Modifier.windowInsetsPadding(
                        WindowInsets.navigationBars
                    ),
                    onSearchClick = { navController.navigateTopLevel(Home) },
                    onChatClick = { navController.navigateTopLevel(Messages) },
                    onUserClick = { navController.navigateTopLevel(PrivateUser) }
                )
            }
        ) { padding ->

            NavHost(
                navController = navController,
                startDestination = Home,
                modifier = Modifier.padding(padding)
            ) {

                composable<Home> {
                    HomeScreen(
                        onSearchClick = { navController.navigate(Search) },
                    )
                }

                composable<Search> {
                    SearchScreen(
                        onBack = {
                            navController.popBackStack()
                        },
                        onFilterClick = { navController.navigate(Filter) },
                        onUserClick = { userId ->
                            navController.navigate(PublicUser(userId))
                        }
                    )
                }

                composable<Filter> { backStackEntry ->
                    FilterScreen(
                        onBack = { navController.popBackStack() },
                        onItemClick = { filterType ->
                            navController.navigate(FilterDetails(filterType))
                        }
                    )
                }

                composable<FilterDetails> { entry ->
                    val route = entry.toRoute<FilterDetails>()

                    FilterDetailsScreen(
                        onBack = { navController.popBackStack() },
                        type = route.type
                    )
                }

                composable<Messages> {
                    MessagesScreen(
                        onChatClick = { chatId ->
                            navController.navigate(Chat(chatId))
                        },
                        onSearchTuThorClick = { navController.navigate(Search) }
                    )
                }

                composable<PrivateUser> {
                    PrivateUserScreen(
                        authViewModel = authViewModel,
                        onEditProfile = { navController.navigate(EditProfileInfo) },
                        onSessionsClick = { navController.navigate(Sessions) },
                        onEditTuThorInfo = { navController.navigate(EditTuthorInfo) }
                    )
                }

                composable<EditTuthorInfo> {
                    EditTuThorInfoScreen(
                        onBack = { navController.popBackStack() },
                        onSessionsClick = { navController.navigate(Sessions) },
                        onInfoDetailsClick = { selectionType ->
                            navController.navigate(InfoDetails(selectionType))
                        }
                    )
                }

                composable<Sessions> {
                    SessionScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<InfoDetails> { entry ->
                    val route = entry.toRoute<InfoDetails>()

                    InfoDetailsScreen(
                        onBack = { navController.popBackStack() },
                        type = route.type
                    )
                }

                composable<EditProfileInfo> {
                    EditProfileInformationScreen(
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<PublicUser> { entry ->
                    PublicUserScreen(
                        onBack = { navController.popBackStack() },
                        onBookingClick = { userId ->
                            navController.navigate(Booking(userId))
                        },
                        onChatClick = { chatId ->
                            navController.navigate(Chat(chatId))
                        }
                    )
                }

                dialog<Booking> { entry ->
                    BookingDialog(
                        onDismissRequest = { navController.popBackStack() },
                        onConfirmation = { chatId ->
                            navController.navigate(Chat(chatId))
                        }
                    )
                }

                composable<Chat> { entry ->
                    val chatViewModel: ChatViewModel = koinViewModel(
                        parameters = { parametersOf(entry.savedStateHandle) }
                    )

                    ChatScreen(
                        chatViewModel = chatViewModel,
                        onBack = { navController.popBackStack() },
                        onTopBarClick = { userId ->
                            navController.navigate(PublicUser(userId))
                        }
                    )
                }
            }
        }
}