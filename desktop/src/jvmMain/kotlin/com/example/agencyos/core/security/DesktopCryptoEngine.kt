package com.example.agencyos.core.security

import java.util.Base64

class DesktopCryptoEngine : CryptoEngine {
    override fun encrypt(plainText: String): String {
        return Base64.getEncoder().encodeToString(plainText.toByteArray(Charsets.UTF_8))
    }

    override fun decrypt(encryptedText: String): String {
        return String(Base64.getDecoder().decode(encryptedText), Charsets.UTF_8)
    }
}
