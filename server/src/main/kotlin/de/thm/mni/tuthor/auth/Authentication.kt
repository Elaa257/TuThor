package de.thm.mni.tuthor.auth



import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import de.thm.mni.tuthor.helpers.NotAuthenticatedException
import de.thm.mni.tuthor.helpers.NotAuthorizedException
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.routing.*
import io.ktor.server.websocket.DefaultWebSocketServerSession
import java.security.interfaces.RSAPrivateKey
import java.util.Date


data class AuthenticatedUser(val id: Int, val role: Role)

enum class Role(val value: String) {
    ADMIN("admin"),
    USER("user");

    companion object {
        fun from(value: String): Role =
            entries.find { it.value == value } ?: throw IllegalArgumentException("Invalid role: $value")
    }
}
//returns the role of a user from a call via jwt
fun RoutingContext.requireRole(vararg allowed: Role): String {

    val principal = call.principal<JWTPrincipal>()
        ?: throw NotAuthenticatedException()

    val role = principal.payload.getClaim("role").asString()
        ?: throw NotAuthorizedException()

    if (Role.from(role) !in allowed) {
        throw NotAuthorizedException()
    }

    return role
}

 fun RoutingContext.getAuthenticatedUser(): AuthenticatedUser {
    // Get the JWTPrincipal
    val principal = call.principal<JWTPrincipal>()
        ?: throw NotAuthenticatedException()

    // Read userId claim
    val userId = principal.payload.getClaim("userId").asString()?.toIntOrNull()
        ?: throw NotAuthorizedException()

    // Read role claim
    val role = principal.payload.getClaim("role").asString()
        ?: throw NotAuthenticatedException()

    return AuthenticatedUser(userId, Role.from(role))
}

fun DefaultWebSocketServerSession.getAuthenticatedUser(): AuthenticatedUser  {
    // Get the JWTPrincipal
    val principal = call.principal<JWTPrincipal>()
        ?: throw NotAuthenticatedException()

    // Read userId claim
    val userId = principal.payload.getClaim("userId").asString()?.toIntOrNull()
        ?: throw NotAuthorizedException()

    val role = principal.payload.getClaim("role").asString()
        ?: throw NotAuthenticatedException()

    return AuthenticatedUser(userId, Role.from(role))
}

fun RoutingContext.requireSameIdOrAdmin( ids : List<Int> , message : String? = null) {
    val principal = call.principal<JWTPrincipal>()
    ?: throw NotAuthenticatedException()
    val role = principal.payload.getClaim("role").asString()
    ?: throw NotAuthorizedException()
    val userId = principal.payload.getClaim("userId").asString()?.toIntOrNull()
    ?: throw NotAuthenticatedException()
    if(userId in ids || role == Role.ADMIN.value){
        return
    }
    throw NotAuthorizedException(message)


}

fun createJWT(userId : Int, role : String, privateKey: RSAPrivateKey) : String {
    return JWT.create()
        .withIssuer("de.thm.mni.tuthor")
        .withAudience("tuthor-users")
        .withClaim("userId", userId.toString())
        .withClaim("role", role)
        .withExpiresAt(Date(System.currentTimeMillis() + 3_600_000)) // 1 hour TODO maybe refresh tokens
        .sign(Algorithm.RSA256(null, privateKey))
}
