package com.example.agencyos.core.security

import java.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object HashUtils {
    private const val ITERATIONS = 10000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16
    private const val DELIMITER = ":"

    fun hashPassword(password: String): String {
        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)
        
        val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val hash = factory.generateSecret(spec).encoded
        
        val saltBase64 = Base64.getEncoder().encodeToString(salt)
        val hashBase64 = Base64.getEncoder().encodeToString(hash)
        
        return "$saltBase64$DELIMITER$hashBase64"
    }

    fun verifyPassword(password: String, storedHash: String): Boolean {
        try {
            if (storedHash.isEmpty()) return false
            val parts = storedHash.split(DELIMITER)
            if (parts.size != 2) return false
            
            val saltBytes = Base64.getDecoder().decode(parts[0])
            val storedHashBytes = Base64.getDecoder().decode(parts[1])
            
            val spec = PBEKeySpec(password.toCharArray(), saltBytes, ITERATIONS, KEY_LENGTH)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val testHashBytes = factory.generateSecret(spec).encoded
            
            return testHashBytes.contentEquals(storedHashBytes)
        } catch (e: Exception) {
            return false
        }
    }
}
