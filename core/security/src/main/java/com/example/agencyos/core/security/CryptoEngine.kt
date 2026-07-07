package com.example.agencyos.core.security

interface CryptoEngine {
    fun encrypt(plainText: String): String
    fun decrypt(encryptedText: String): String
}
