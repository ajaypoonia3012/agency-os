package com.example.agencyos.core.common.notification

interface PlatformNotificationHandler {
    fun showNotification(title: String, message: String)
}
