package com.example.agencyos.core.common.event

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

data class SystemEvent(
    val id: String = java.util.UUID.randomUUID().toString(),
    val eventType: String,
    val clientId: Long,
    val projectId: Long? = null,
    val payload: Map<String, String> = emptyMap(),
    val timestamp: Long = System.currentTimeMillis()
)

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
