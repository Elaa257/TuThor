package de.thm.mni.tuthor

import androidx.navigation.NavController
import de.thm.mni.tuthor.types.SelectionType
import kotlinx.serialization.Serializable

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