package de.thm.mni.tuthor

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import de.thm.mni.tuthor.viewModels.CalendarViewModel
import de.thm.mni.tuthor.viewModels.ChatViewModel
import de.thm.mni.tuthor.viewModels.FilterViewModel
import de.thm.mni.tuthor.viewModels.MessagesOverviewViewModel
import de.thm.mni.tuthor.viewModels.ProfileViewModel
import de.thm.mni.tuthor.viewModels.SearchViewModel
import de.thm.mni.tuthor.viewModels.SelectionViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.getKoin
import org.koin.compose.koinInject
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named

@Composable
@Preview
fun AppNav(authViewModel: AuthViewModel) {
    val navController = rememberNavController()

    val koin = getKoin()
    val userScope = remember {
        koin.getOrCreateScope("user_scope", named("USER_SCOPE"))
    }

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

                    val filterViewModel: FilterViewModel =
                        koinInject(scope = userScope)

                    val searchViewModel: SearchViewModel =
                        koinInject(scope = userScope)

                    HomeScreen(
                        filterViewModel = filterViewModel,
                        searchViewModel = searchViewModel,
                        onSearchClick = { navController.navigate(Search) },
                    )
                }

                composable<Search> {
                    val viewModel: SearchViewModel =
                        koinInject(scope = userScope)

                    SearchScreen(
                        viewModel = viewModel,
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
                    val viewModel: FilterViewModel =
                        koinInject(scope = userScope)

                    val searchViewModel: SearchViewModel =
                        koinInject(scope = userScope)

                    FilterScreen(
                        viewModel = viewModel,
                        searchViewModel = searchViewModel,
                        onBack = { navController.popBackStack() },
                        onItemClick = { filterType ->
                            navController.navigate(FilterDetails(filterType))
                        }
                    )
                }

                composable<FilterDetails> { entry ->
                    val route = entry.toRoute<FilterDetails>()

                    val viewModel: FilterViewModel =
                        koinInject(scope = userScope)

                    val selectionViewModel: SelectionViewModel =
                        koinInject(scope = userScope)

                    FilterDetailsScreen(
                        viewModel = viewModel,
                        selectionViewModel = selectionViewModel,
                        onBack = { navController.popBackStack() },
                        type = route.type
                    )
                }

                composable<Messages> {
                    val messagesViewModel: MessagesOverviewViewModel =
                        koinViewModel(scope = userScope)

                    MessagesScreen(
                        messagesViewModel= messagesViewModel,
                        onChatClick = { chatId ->
                            navController.navigate(Chat(chatId))
                        },
                        onSearchTuThorClick = { navController.navigate(Search) }
                    )
                }

                composable<PrivateUser> {
                    val profileViewModel: ProfileViewModel =
                        koinInject(scope = userScope)

                    val calendarViewModel: CalendarViewModel =
                        koinInject(scope = userScope)

                    PrivateUserScreen(
                        profileViewModel = profileViewModel,
                        calendarViewModel = calendarViewModel,
                        onEditProfile = { navController.navigate(EditProfileInfo) },
                        onSessionsClick = { navController.navigate(Sessions) },
                        onEditTuThorInfo = { navController.navigate(EditTuthorInfo) },
                        onLogout = { authViewModel.logout() }
                    )
                }

                composable<EditTuthorInfo> {
                    val profileViewModel: ProfileViewModel =
                        koinInject(scope = userScope)

                    val calendarViewModel: CalendarViewModel =
                        koinInject(scope = userScope)

                    EditTuThorInfoScreen(
                        profileViewModel = profileViewModel,
                        calendarViewModel = calendarViewModel,
                        onBack = { navController.popBackStack() },
                        onSessionsClick = { navController.navigate(Sessions) },
                        onInfoDetailsClick = { selectionType ->
                            navController.navigate(InfoDetails(selectionType))
                        }
                    )
                }

                composable<Sessions> {
                    val calendarViewModel: CalendarViewModel =
                        koinInject(scope = userScope)

                    SessionScreen(
                        calendarViewModel = calendarViewModel,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable<InfoDetails> { entry ->
                    val route = entry.toRoute<InfoDetails>()

                    val viewModel: ProfileViewModel =
                        koinInject(scope = userScope)

                    val selectionViewModel: SelectionViewModel =
                        koinInject(scope = userScope)

                    InfoDetailsScreen(
                        viewModel = viewModel,
                        selectionViewModel = selectionViewModel,
                        onBack = { navController.popBackStack() },
                        type = route.type
                    )
                }

                composable<EditProfileInfo> {
                    val profileViewModel: ProfileViewModel =
                        koinInject(scope = userScope)

                    EditProfileInformationScreen(
                        profileViewModel = profileViewModel,
                        onDeleteProfile = {userId ->
                            authViewModel.deleteProfile(userId)
                        },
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
                        scope = userScope,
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