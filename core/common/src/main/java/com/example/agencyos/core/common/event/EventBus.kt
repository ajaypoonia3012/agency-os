package com.example.agencyos.core.common.event

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SystemEvent {
    val id: String
    val timestamp: Long

    data class ProjectCreated(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val projectId: Long,
        val name: String,
        val clientId: Long
    ) : SystemEvent

    data class ProjectUpdated(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val projectId: Long,
        val name: String,
        val status: String
    ) : SystemEvent

    data class TaskCreated(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val taskId: Long,
        val title: String,
        val projectId: Long
    ) : SystemEvent

    data class TaskCompleted(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val taskId: Long,
        val title: String,
        val projectId: Long
    ) : SystemEvent

    data class TaskAssigned(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val taskId: Long,
        val userId: Long,
        val projectId: Long
    ) : SystemEvent

    data class PaymentReceived(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val invoiceId: Long?,
        val amount: Double,
        val clientId: Long
    ) : SystemEvent

    data class InvoiceCreated(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val invoiceId: Long,
        val invoiceNumber: String,
        val clientId: Long
    ) : SystemEvent

    data class FileUploaded(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val fileId: Long,
        val name: String,
        val projectId: Long
    ) : SystemEvent

    data class HostingRenewed(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val projectId: Long,
        val providerName: String,
        val expiryDate: Long
    ) : SystemEvent

    data class DomainRenewed(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val domainName: String,
        val clientId: Long,
        val expiryDate: Long
    ) : SystemEvent

    data class FollowUpCreated(
        override val id: String = java.util.UUID.randomUUID().toString(),
        override val timestamp: Long = System.currentTimeMillis(),
        val followUpId: Long,
        val clientId: Long,
        val date: Long
    ) : SystemEvent
}

interface EventBus {
    val events: SharedFlow<SystemEvent>
    suspend fun publish(event: SystemEvent)
}

@Singleton
class EventBusImpl @Inject constructor() : EventBus {
    private val _events = MutableSharedFlow<SystemEvent>(extraBufferCapacity = 64)
    override val events: SharedFlow<SystemEvent> = _events.asSharedFlow()

    override suspend fun publish(event: SystemEvent) {
        _events.emit(event)
    }
}
