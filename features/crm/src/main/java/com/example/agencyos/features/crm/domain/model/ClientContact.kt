package com.example.agencyos.features.crm.domain.model

data class ClientContact(
    val id: Long = 0,
    val clientId: Long,
    val name: String,
    val role: String,
    val phone: String,
    val whatsapp: String? = null,
    val email: String,
    val birthday: Long? = null,
    val notes: String? = null,
    val isActive: Boolean = true
)
