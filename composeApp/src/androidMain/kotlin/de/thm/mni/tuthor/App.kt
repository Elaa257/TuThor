package de.thm.mni.tuthor

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.thm.mni.tuthor.components.BottomNavBar
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun App() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavBar(
                onSearchClick = { navController.navigate("home") },
                onChatClick = { navController.navigate("messages") },
                onUserClick = { navController.navigate("privateUser") }
            )
        }
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { HomeScreen(navController) }
            composable("search") { SearchScreen(navController) }
            composable(
                route = "user/{id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments!!.getInt("id")
                PublicUserScreen(navController)
            }
            composable("filter") { /*TODO: filter screen*/ }
            composable("messages") { MessagesScreen(navController) }
            composable("privateUser") { PrivateUserScreen(navController) }
            composable ("chat"){/*TODO: navigate to specific chat*/ }
            composable("login") { LoginScreen(navController = navController) }
            composable("register") { RegisterScreenMultiStep(navController = navController) }
        }
    }
}