package de.thm.mni.tuthor

import androidx.navigation.NavController
import de.thm.mni.tuthor.types.SelectionType
import kotlinx.serialization.Serializable

/**
 * Sealed interface defining all navigation routes in the TuThor application.
 *
 * Uses Kotlin serialization for deep link support and navigation state persistence.
 *
 */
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

fun NavController.navigateTopLevel(route: Route) {
    navigate(route) {
        popUpTo(route) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = false
    }
}