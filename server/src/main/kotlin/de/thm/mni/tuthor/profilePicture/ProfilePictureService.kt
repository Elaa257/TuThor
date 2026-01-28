package de.thm.mni.tuthor.profilePicture

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.user.UserRepo
import de.thm.mni.tuthor.user.UserUpdateDTO
import io.ktor.utils.io.core.Input
import io.ktor.utils.io.core.endOfInput
import io.ktor.utils.io.core.readAvailable
import java.io.File
import java.io.InputStream

import io.ktor.utils.io.*
import io.ktor.utils.io.jvm.javaio.* // For toInputStream() if needed
import org.jetbrains.exposed.v1.jdbc.transactions.transaction


class ProfilePictureService {
    val userRepo = UserRepo()
    private val storagePath = "uploads"

    suspend fun saveImage(userId: Int, channel: ByteReadChannel) {
        transaction{
            userRepo.getById(userId)?: throw IdNotFoundException(userId, "User")
        }
        val rootDir = File(storagePath, userId.toString())
        if (!rootDir.exists()) rootDir.mkdirs()

        val file = File(rootDir, "profileImage.jpg")

        // Ktor provides a helpful extension to stream a channel to a file
        file.outputStream().use { output ->
            channel.copyTo(output)
        }
        userRepo.update(UserUpdateDTO(id = userId, profilePicture = true))

    }
}