package com.example.agencyos.core.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HashUtilsTest {

    @Test
    fun hashPassword_generatesHashedString() {
        val password = "SecurePassword123"
        val hash = HashUtils.hashPassword(password)
        
        assertFalse(hash.isEmpty())
        assertTrue(hash.contains(":"))
    }

    @Test
    fun verifyPassword_returnsTrueForCorrectPassword() {
        val password = "MySuperSecretPassword"
        val hash = HashUtils.hashPassword(password)
        
        assertTrue(HashUtils.verifyPassword(password, hash))
    }

    @Test
    fun verifyPassword_returnsFalseForIncorrectPassword() {
        val password = "MySuperSecretPassword"
        val hash = HashUtils.hashPassword(password)
        
        assertFalse(HashUtils.verifyPassword("WrongPassword", hash))
    }

    @Test
    fun hashPassword_generatesDifferentHashesForSamePassword() {
        val password = "SamePassword"
        val hash1 = HashUtils.hashPassword(password)
        val hash2 = HashUtils.hashPassword(password)
        
        assertNotEquals(hash1, hash2)
    }
}
