package de.thm.mni.tuthor.profilePicture

import de.thm.mni.tuthor.helpers.IdNotFoundException
import de.thm.mni.tuthor.user.basic.UserRepo
import de.thm.mni.tuthor.user.basic.models.UserUpdateDTO
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.jvm.javaio.copyTo
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.File
import java.nio.file.Files
import kotlin.io.path.Path


class ProfilePictureService {
    val userRepo = UserRepo()
    private val storagePath = "uploads"

    suspend fun saveImage(userId: Int, channel: ByteReadChannel) {
        transaction{
            userRepo.getById(userId)?: throw IdNotFoundException(userId, "User")
        }
        Files.deleteIfExists(Path("uploads/${userId}/profileImage.jpg"))

        val rootDir = File(storagePath, userId.toString())
        if (!rootDir.exists()) rootDir.mkdirs()

        val file = File(rootDir, "profileImage.jpg")

        file.outputStream().use { output ->
            channel.copyTo(output)
        }
        userRepo.update(UserUpdateDTO(id = userId, profilePicture = true))

    }
}