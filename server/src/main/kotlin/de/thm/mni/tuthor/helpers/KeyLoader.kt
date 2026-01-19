package de.thm.mni.tuthor.helpers

import java.io.File
import java.security.KeyFactory
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

class  KeyLoader{
    companion object {


        fun loadPublicKey(path: String): RSAPublicKey {
            val pem = File(path).readText()
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replace("\\s".toRegex(), "")
            val decode = Base64.getDecoder().decode(pem)
            return KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(decode)) as RSAPublicKey
        }

        fun loadPrivateKey(path: String): RSAPrivateKey {
            val pem = File(path).readText()
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("\\s".toRegex(), "")
            val decode = Base64.getDecoder().decode(pem)
            return KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(decode)) as RSAPrivateKey
        }
    }
}