package com.example.agencyos.core.common.notification

import com.example.agencyos.core.common.event.EventBus
import com.example.agencyos.core.common.event.SystemEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

data class SystemNotification(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Singleton
class NotificationManager @Inject constructor(
    private val eventBus: EventBus,
    private val notificationHandler: PlatformNotificationHandler
) {
    private val _notifications = MutableSharedFlow<SystemNotification>(extraBufferCapacity = 32)
    val notifications: SharedFlow<SystemNotification> = _notifications.asSharedFlow()

    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        eventBus.events.onEach { event ->
            handleEvent(event)
        }.launchIn(scope)
    }

    private suspend fun handleEvent(event: SystemEvent) {
        val notification = when (event) {
            is SystemEvent.TaskCompleted -> {
                SystemNotification(
                    title = "Task Completed",
                    message = "Task \"${event.title}\" has been completed successfully."
                )
            }
            is SystemEvent.PaymentReceived -> {
                SystemNotification(
                    title = "Payment Received",
                    message = "Received payment of INR ${event.amount}."
                )
            }
            is SystemEvent.HostingRenewed -> {
                SystemNotification(
                    title = "Hosting Renewed",
                    message = "Hosting provider \"${event.providerName}\" has been renewed."
                )
            }
            is SystemEvent.DomainRenewed -> {
                SystemNotification(
                    title = "Domain Renewed",
                    message = "Domain \"${event.domainName}\" has been renewed."
                )
            }
            is SystemEvent.ProjectCreated -> {
                SystemNotification(
                    title = "Project Created",
                    message = "New project \"${event.name}\" has been initialized."
                )
            }
            else -> null
        }

        notification?.let {
            _notifications.emit(it)
            notificationHandler.showNotification(it.title, it.message)
        }
    }
}
