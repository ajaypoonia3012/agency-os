package com.example.agencyos.features.crm.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.crm.domain.model.Activity
import com.example.agencyos.features.crm.domain.model.ActivityType
import com.example.agencyos.features.crm.domain.model.Client
import com.example.agencyos.features.crm.domain.model.ClientContact
import com.example.agencyos.features.crm.domain.model.CustomField
import com.example.agencyos.features.crm.domain.model.CustomFieldValue
import com.example.agencyos.features.crm.domain.model.LeadStage
import com.example.agencyos.features.crm.domain.model.Tag
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeCrmRepository : CrmRepository {
    private val clients = mutableListOf<Client>()
    private val activities = mutableListOf<Activity>()
    private val contacts = mutableListOf<ClientContact>()

    override fun getClientsFlow(companyId: Long): Flow<List<Client>> = flowOf(clients.filter { it.companyId == companyId })

    override suspend fun getClientById(id: Long): Client? = clients.find { it.id == id }

    override suspend fun saveClient(client: Client): Long {
        val finalClient = if (client.id == 0L) client.copy(id = (clients.size + 1).toLong()) else client
        clients.removeIf { it.id == finalClient.id }
        clients.add(finalClient)
        return finalClient.id
    }

    override suspend fun deleteClient(client: Client) {
        clients.removeIf { it.id == client.id }
    }

    override suspend fun searchClients(companyId: Long, query: String): List<Client> =
        clients.filter { it.companyId == companyId && it.name.contains(query, ignoreCase = true) }

    override suspend fun updateLeadStage(clientId: Long, stage: String) {
        val client = getClientById(clientId)
        if (client != null) {
            saveClient(client.copy(status = LeadStage.fromString(stage)))
        }
    }

    override fun getContactsForClient(clientId: Long): Flow<List<ClientContact>> = flowOf(contacts.filter { it.clientId == clientId })

    override suspend fun saveContact(contact: ClientContact): Long {
        val finalContact = if (contact.id == 0L) contact.copy(id = (contacts.size + 1).toLong()) else contact
        contacts.removeIf { it.id == finalContact.id }
        contacts.add(finalContact)
        return finalContact.id
    }

    override suspend fun deleteContact(contact: ClientContact) {
        contacts.removeIf { it.id == contact.id }
    }

    override fun getActivityTimeline(clientId: Long): Flow<List<Activity>> = flowOf(activities.filter { it.clientId == clientId })

    override suspend fun logActivity(activity: Activity): Long {
        val finalActivity = if (activity.id == 0L) activity.copy(id = (activities.size + 1).toLong()) else activity
        activities.add(finalActivity)
        return finalActivity.id
    }

    override fun getTagsFlow(): Flow<List<Tag>> = flowOf(emptyList())
    override suspend fun saveTag(tag: Tag): Long = 0L
    override suspend fun associateTagWithClient(clientId: Long, tagId: Long) {}
    override suspend fun removeTagFromClient(clientId: Long, tagId: Long) {}

    override fun getCustomFields(): Flow<List<CustomField>> = flowOf(emptyList())
    override suspend fun saveCustomField(field: CustomField): Long = 0L
    override suspend fun saveCustomFieldValue(value: CustomFieldValue) {}
    override fun getCustomFieldValues(clientId: Long): Flow<List<CustomFieldValue>> = flowOf(emptyList())
}

class TestDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
    override val unconfined: CoroutineDispatcher = Dispatchers.Unconfined
}

class CrmUseCaseTest {

    private lateinit var crmRepository: CrmRepository
    private lateinit var saveClientLeadUseCase: SaveClientLeadUseCase
    private lateinit var logActivityUseCase: LogActivityUseCase

    @Before
    fun setUp() {
        crmRepository = FakeCrmRepository()
        val dispatchers = TestDispatcherProvider()
        saveClientLeadUseCase = SaveClientLeadUseCase(crmRepository, dispatchers)
        logActivityUseCase = LogActivityUseCase(crmRepository, dispatchers)
    }

    @Test
    fun testSaveClientAndPipelineUpdates() = runTest {
        val client = Client(
            companyId = 1L,
            name = "ABC Jewellers",
            status = LeadStage.LEAD,
            leadSource = "Google Ads",
            estimatedValue = 50000.0
        )
        val result = saveClientLeadUseCase(client)
        assertTrue(result is Result.Success)
        val clientId = (result as Result.Success).data
        assertEquals(1L, clientId)

        val retrieved = crmRepository.getClientById(clientId)
        assertEquals("ABC Jewellers", retrieved?.name)
        assertEquals(LeadStage.LEAD, retrieved?.status)

        // Update pipeline stage
        crmRepository.updateLeadStage(clientId, LeadStage.ACTIVE_CLIENT.name)
        val updated = crmRepository.getClientById(clientId)
        assertEquals(LeadStage.ACTIVE_CLIENT, updated?.status)
    }

    @Test
    fun testTimelineLogging() = runTest {
        val activity = Activity(
            clientId = 1L,
            userId = 1L,
            type = ActivityType.CALL,
            content = "Called client regarding pricing contract updates."
        )
        val result = logActivityUseCase(activity)
        assertTrue(result is Result.Success)
        val activityId = (result as Result.Success).data
        assertEquals(1L, activityId)

        val timeline = mutableListOf<Activity>()
        crmRepository.getActivityTimeline(1L).collect { timeline.addAll(it) }
        assertEquals(1, timeline.size)
        assertEquals("Called client regarding pricing contract updates.", timeline.first().content)
    }
}
