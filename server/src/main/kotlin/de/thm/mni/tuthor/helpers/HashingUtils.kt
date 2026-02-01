package de.thm.mni.tuthor.helpers

import org.mindrot.jbcrypt.BCrypt

class HashingUtils {
    companion object {
        fun hashPW(password: String): String {
            return BCrypt.hashpw(password, BCrypt.gensalt())
        }

        fun comparePW(password: String, hashedPassword: String): Boolean {
            return BCrypt.checkpw(password, hashedPassword)
        }
    }
}