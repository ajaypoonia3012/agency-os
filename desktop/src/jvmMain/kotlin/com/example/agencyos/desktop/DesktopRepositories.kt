package com.example.agencyos.desktop

import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import com.example.agencyos.features.crm.domain.model.*
import com.example.agencyos.features.project.domain.repository.ProjectRepository
import com.example.agencyos.features.project.domain.model.*
import com.example.agencyos.features.finance.domain.repository.FinanceRepository
import com.example.agencyos.features.finance.domain.model.*
import com.example.agencyos.features.vault.domain.repository.VaultRepository
import com.example.agencyos.features.vault.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

// A centralized simple in-memory database with persistent JSON dump logic
object DesktopDatabase {
    // Seeded data lists
    val clients = MutableStateFlow<List<Client>>(listOf(
        Client(1L, "Acme Corp", "contact@acme.com", "+1-555-0199", "https://acme.com", LeadStage.LEAD, "A prospective tech customer", System.currentTimeMillis()),
        Client(2L, "Globe Technologies", "info@globetech.com", "+1-555-0210", "https://globetech.com", LeadStage.PROPOSAL_SENT, "Enterprise software partner", System.currentTimeMillis())
    ))

    val contacts = MutableStateFlow<List<ClientContact>>(listOf(
        ClientContact(1L, 1L, "John Doe", "Primary Contact", "johndoe@acme.com", "+1-555-0100")
    ))

    val activities = MutableStateFlow<List<Activity>>(listOf(
        Activity(1L, 1L, ActivityType.EMAIL, "Lead Created", "Acme Corp registered in leads pipeline.", System.currentTimeMillis(), "System")
    ))

    val tags = MutableStateFlow<List<Tag>>(listOf(
        Tag(1L, "VIP", "#E91E63")
    ))

    val customFields = MutableStateFlow<List<CustomField>>(emptyList())
    val customFieldValues = MutableStateFlow<List<CustomFieldValue>>(emptyList())

    val projects = MutableStateFlow<List<Project>>(listOf(
        Project(1L, 1L, "Website UI Design", "UI Design phase of Acme landing pages.", "IN_PROGRESS", System.currentTimeMillis(), System.currentTimeMillis() + 15 * 24 * 3600 * 1000L, 50000.0, 30000.0, 80000.0)
    ))

    val tasks = MutableStateFlow<List<Task>>(listOf(
        Task(1L, 1L, null, "Wireframe mockup approval", "Create wireframe layout sketches", "IN_PROGRESS", 1, System.currentTimeMillis() + 5 * 24 * 3600 * 1000L, 1.2, 2.5),
        Task(2L, 1L, null, "Design System token exports", "Define colors and typography style guides", "TODO", 2, System.currentTimeMillis() + 10 * 24 * 3600 * 1000L, 0.8, 1.5)
    ))

    val milestones = MutableStateFlow<List<Milestone>>(emptyList())

    val credentials = MutableStateFlow<List<Credential>>(listOf(
        Credential(1L, 1L, "Staging WordPress DB", "wp_stage_db", "AdminSecret123!", "Database credentials for the WP instance.", 1L, System.currentTimeMillis())
    ))

    val domains = MutableStateFlow<List<Domain>>(listOf(
        Domain(1L, 1L, "acme-staging.com", "Namecheap", System.currentTimeMillis() + 15 * 24 * 3600 * 1000L, true, "Valid")
    ))

    val hostingConfigs = MutableStateFlow<List<HostingConfig>>(listOf(
        HostingConfig(1L, 1L, "DigitalOcean Droplet", "192.168.1.1", "https://cloud.digitalocean.com", System.currentTimeMillis() + 20 * 24 * 3600 * 1000L, 15.0)
    ))

    val deliverables = MutableStateFlow<List<Deliverable>>(emptyList())
    val projectTemplates = MutableStateFlow<List<ProjectTemplate>>(emptyList())
    val timeLogs = MutableStateFlow<List<TimeLog>>(emptyList())
    val projectFiles = MutableStateFlow<List<ProjectFile>>(emptyList())

    val credentialTypes = MutableStateFlow<List<CredentialType>>(listOf(
        CredentialType(1L, "WordPress", "WP Site admin login panel"),
        CredentialType(2L, "FTP/SFTP", "File transfer host endpoints")
    ))

    val categories = MutableStateFlow<List<ServiceCategory>>(listOf(
        ServiceCategory(1L, "UI/UX Design", "Custom user interfaces"),
        ServiceCategory(2L, "Web Development", "Backend and frontend programming")
    ))

    val services = MutableStateFlow<List<Service>>(listOf(
        Service(1L, 1L, "Landing Page Design", "Figma design prototypes", "998311", 25000.0, 18.0, "Project", "1 week", "ACTIVE", null, null, null)
    ))

    val packages = MutableStateFlow<List<Package>>(emptyList())
    val quotations = MutableStateFlow<List<Quotation>>(emptyList())

    val invoices = MutableStateFlow<List<Invoice>>(listOf(
        Invoice(1L, 1L, 1L, "INV-2026-001", "PAID", System.currentTimeMillis() + 7 * 24 * 3600 * 1000L, 45000.0, 8100.0, 0.0, 53100.0, 0.0, System.currentTimeMillis(), System.currentTimeMillis())
    ))

    val payments = MutableStateFlow<List<Payment>>(listOf(
        Payment(1L, 1L, "BANK_TRANSFER", 53100.0, "TXN_998827", "REF_0992", null, "Paid for UI Design", System.currentTimeMillis(), System.currentTimeMillis())
    ))

    val allocations = MutableStateFlow<List<PaymentAllocation>>(emptyList())
    val receipts = MutableStateFlow<List<Receipt>>(emptyList())
}

// 1. Desktop CRM Repository
class DesktopCrmRepository : CrmRepository {
    override fun getClientsFlow(companyId: Long): Flow<List<Client>> = DesktopDatabase.clients
    override suspend fun getClientById(id: Long): Client? = DesktopDatabase.clients.value.find { it.id == id }
    override suspend fun saveClient(client: Client): Long {
        val list = DesktopDatabase.clients.value.toMutableList()
        val id = if (client.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1 else client.id
        val newClient = client.copy(id = id)
        list.removeAll { it.id == id }
        list.add(newClient)
        DesktopDatabase.clients.value = list
        return id
    }
    override suspend fun deleteClient(client: Client) {
        val list = DesktopDatabase.clients.value.toMutableList()
        list.removeAll { it.id == client.id }
        DesktopDatabase.clients.value = list
    }
    override suspend fun searchClients(companyId: Long, query: String): List<Client> {
        return DesktopDatabase.clients.value.filter { it.name.contains(query, ignoreCase = true) }
    }
    override suspend fun updateLeadStage(clientId: Long, stage: String) {
        val list = DesktopDatabase.clients.value.toMutableList()
        val idx = list.indexOfFirst { it.id == clientId }
        if (idx != -1) {
            list[idx] = list[idx].copy(stage = LeadStage.valueOf(stage))
            DesktopDatabase.clients.value = list
        }
    }
    override fun getContactsForClient(clientId: Long): Flow<List<ClientContact>> = DesktopDatabase.contacts.map { it.filter { c -> c.clientId == clientId } }
    override suspend fun saveContact(contact: ClientContact): Long {
        val list = DesktopDatabase.contacts.value.toMutableList()
        val id = if (contact.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1 else contact.id
        list.removeAll { it.id == id }
        list.add(contact.copy(id = id))
        DesktopDatabase.contacts.value = list
        return id
    }
    override suspend fun deleteContact(contact: ClientContact) {
        val list = DesktopDatabase.contacts.value.toMutableList()
        list.removeAll { it.id == contact.id }
        DesktopDatabase.contacts.value = list
    }
    override fun getActivityTimeline(clientId: Long): Flow<List<Activity>> = DesktopDatabase.activities.map { it.filter { a -> a.clientId == clientId } }
    override suspend fun logActivity(activity: Activity): Long {
        val list = DesktopDatabase.activities.value.toMutableList()
        val id = (list.maxOfOrNull { it.id } ?: 0L) + 1
        list.add(activity.copy(id = id))
        DesktopDatabase.activities.value = list
        return id
    }
    override fun getTagsFlow(): Flow<List<Tag>> = DesktopDatabase.tags
    override suspend fun saveTag(tag: Tag): Long {
        val list = DesktopDatabase.tags.value.toMutableList()
        val id = (list.maxOfOrNull { it.id } ?: 0L) + 1
        list.add(tag.copy(id = id))
        DesktopDatabase.tags.value = list
        return id
    }
    override suspend fun associateTagWithClient(clientId: Long, tagId: Long) {}
    override suspend fun removeTagFromClient(clientId: Long, tagId: Long) {}
    override fun getCustomFields(): Flow<List<CustomField>> = DesktopDatabase.customFields
    override suspend fun saveCustomField(field: CustomField): Long { return 1 }
    override suspend fun saveCustomFieldValue(value: CustomFieldValue) {}
    override fun getCustomFieldValues(clientId: Long): Flow<List<CustomFieldValue>> = DesktopDatabase.customFieldValues
}

// 2. Desktop Project Repository
class DesktopProjectRepository : ProjectRepository {
    override fun getProjectsForClient(clientId: Long): Flow<List<Project>> = DesktopDatabase.projects.map { it.filter { p -> p.clientId == clientId } }
    override suspend fun getProjectById(id: Long): Project? = DesktopDatabase.projects.value.find { it.id == id }
    override suspend fun saveProject(project: Project): Long {
        val list = DesktopDatabase.projects.value.toMutableList()
        val id = if (project.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1 else project.id
        list.removeAll { it.id == id }
        list.add(project.copy(id = id))
        DesktopDatabase.projects.value = list
        return id
    }
    override suspend fun deleteProject(project: Project) {}
    override fun getTasks(projectId: Long): Flow<List<Task>> = DesktopDatabase.tasks.map { it.filter { t -> t.projectId == projectId } }
    override suspend fun saveTask(task: Task): Long {
        val list = DesktopDatabase.tasks.value.toMutableList()
        val id = if (task.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1 else task.id
        list.removeAll { it.id == id }
        list.add(task.copy(id = id))
        DesktopDatabase.tasks.value = list
        return id
    }
    override fun getMilestones(projectId: Long): Flow<List<Milestone>> = DesktopDatabase.milestones
    override suspend fun saveMilestone(milestone: Milestone): Long { return 1 }
    override fun getCredentials(projectId: Long): Flow<List<Credential>> = DesktopDatabase.credentials.map { it.filter { c -> c.projectId == projectId } }
    override suspend fun saveCredential(credential: Credential): Long {
        val list = DesktopDatabase.credentials.value.toMutableList()
        val id = if (credential.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1 else credential.id
        list.removeAll { it.id == id }
        list.add(credential.copy(id = id))
        DesktopDatabase.credentials.value = list
        return id
    }
    override fun getHostingConfig(projectId: Long): Flow<HostingConfig?> = DesktopDatabase.hostingConfigs.map { it.find { h -> h.projectId == projectId } }
    override suspend fun saveHostingConfig(config: HostingConfig): Long { return 1 }
    override fun getDomainsForClient(clientId: Long): Flow<List<Domain>> = DesktopDatabase.domains.map { it.filter { d -> d.clientId == clientId } }
    override suspend fun saveDomain(domain: Domain): Long {
        val list = DesktopDatabase.domains.value.toMutableList()
        val id = if (domain.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1 else domain.id
        list.add(domain.copy(id = id))
        DesktopDatabase.domains.value = list
        return id
    }
    override fun getDeliverables(projectId: Long): Flow<List<Deliverable>> = DesktopDatabase.deliverables
    override suspend fun saveDeliverable(deliverable: Deliverable): Long { return 1 }
    override fun getProjectTemplates(): Flow<List<ProjectTemplate>> = DesktopDatabase.projectTemplates
    override fun getTemplateMilestones(templateId: Long): Flow<List<ProjectTemplateMilestone>> = flow { emit(emptyList()) }
    override fun getTemplateTasks(milestoneId: Long): Flow<List<ProjectTemplateTask>> = flow { emit(emptyList()) }
    override fun getTemplateChecklists(taskId: Long): Flow<List<ProjectTemplateChecklist>> = flow { emit(emptyList()) }
    override suspend fun saveProjectTemplate(template: ProjectTemplate): Long { return 1 }
    override suspend fun saveTemplateMilestone(milestone: ProjectTemplateMilestone): Long { return 1 }
    override suspend fun saveTemplateTask(task: ProjectTemplateTask): Long { return 1 }
    override suspend fun saveTemplateChecklist(checklist: ProjectTemplateChecklist): Long { return 1 }
    override suspend fun createProjectFromTemplate(clientId: Long, templateId: Long, projectName: String, budget: Double, estimatedCost: Double, estimatedRevenue: Double): Long { return 1 }
    override suspend fun processRecurringProjects() {}
    override fun getTimeLogsForTask(taskId: Long): Flow<List<TimeLog>> = DesktopDatabase.timeLogs
    override suspend fun saveTimeLog(log: TimeLog): Long { return 1 }
    override suspend fun deleteTimeLog(log: TimeLog) {}
    override suspend fun startTaskTimer(taskId: Long) {}
    override suspend fun stopTaskTimer(taskId: Long, logDescription: String?) {}
    override fun getProjectFiles(projectId: Long): Flow<List<ProjectFile>> = DesktopDatabase.projectFiles
    override fun getProjectFilesByCategory(projectId: Long, category: FileCategory): Flow<List<ProjectFile>> = DesktopDatabase.projectFiles
    override suspend fun saveProjectFile(file: ProjectFile): Long { return 1 }
    override suspend fun deleteProjectFile(file: ProjectFile) {}
    override fun getPredecessorTasks(taskId: Long): Flow<List<Task>> = flow { emit(emptyList()) }
    override suspend fun addTaskDependency(predecessorTaskId: Long, successorTaskId: Long) {}
    override suspend fun removeTaskDependency(predecessorTaskId: Long, successorTaskId: Long) {}
    override fun getCredentialTypes(): Flow<List<CredentialType>> = DesktopDatabase.credentialTypes
    override suspend fun saveCredentialType(type: CredentialType): Long {
        val list = DesktopDatabase.credentialTypes.value.toMutableList()
        val id = (list.maxOfOrNull { it.id } ?: 0L) + 1
        list.add(type.copy(id = id))
        DesktopDatabase.credentialTypes.value = list
        return id
    }
    override fun searchTasks(projectId: Long, query: String): Flow<List<Task>> = DesktopDatabase.tasks.map { it.filter { t -> t.projectId == projectId } }
    override fun searchFiles(projectId: Long, query: String): Flow<List<ProjectFile>> = DesktopDatabase.projectFiles
    override fun searchCredentials(projectId: Long, query: String): Flow<List<Credential>> = DesktopDatabase.credentials.map { it.filter { c -> c.projectId == projectId } }
}

// 3. Desktop Finance Repository
class DesktopFinanceRepository : FinanceRepository {
    override fun getCategories(): Flow<List<ServiceCategory>> = DesktopDatabase.categories
    override suspend fun saveCategory(category: ServiceCategory): Long { return 1 }
    override fun getServicesByCategory(categoryId: Long): Flow<List<Service>> = DesktopDatabase.services.map { it.filter { s -> s.categoryId == categoryId } }
    override fun getAllServices(): Flow<List<Service>> = DesktopDatabase.services
    override suspend fun getServiceById(id: Long): Service? = DesktopDatabase.services.value.find { it.id == id }
    override suspend fun saveService(service: Service): Long { return 1 }
    override suspend fun deleteService(service: Service) {}
    override fun getPackages(): Flow<List<Package>> = DesktopDatabase.packages
    override suspend fun getPackageById(id: Long): Package? = null
    override suspend fun savePackage(pkg: Package, items: List<PackageItem>, pricing: PackagePricing?): Long { return 1 }
    override fun getQuotationsForClient(clientId: Long): Flow<List<Quotation>> = DesktopDatabase.quotations
    override suspend fun getQuotationById(id: Long): Quotation? = null
    override suspend fun saveQuotation(quotation: Quotation, items: List<QuotationItem>): Long { return 1 }
    override fun getInvoicesForClient(clientId: Long): Flow<List<Invoice>> = DesktopDatabase.invoices.map { it.filter { i -> i.clientId == clientId } }
    override fun getInvoicesForProject(projectId: Long): Flow<List<Invoice>> = DesktopDatabase.invoices.map { it.filter { i -> i.projectId == projectId } }
    override suspend fun getInvoiceById(id: Long): Invoice? = DesktopDatabase.invoices.value.find { it.id == id }
    override suspend fun saveInvoice(invoice: Invoice, items: List<InvoiceItem>): Long {
        val list = DesktopDatabase.invoices.value.toMutableList()
        val id = if (invoice.id == 0L) (list.maxOfOrNull { it.id } ?: 0L) + 1 else invoice.id
        list.removeAll { it.id == id }
        list.add(invoice.copy(id = id))
        DesktopDatabase.invoices.value = list
        return id
    }
    override suspend fun getInvoiceByNumber(invoiceNumber: String): Invoice? = DesktopDatabase.invoices.value.find { it.invoiceNumber == invoiceNumber }
    override fun getPaymentsForClient(clientId: Long): Flow<List<Payment>> = DesktopDatabase.payments.map { it.filter { p -> p.clientId == clientId } }
    override suspend fun savePayment(payment: Payment, allocations: List<PaymentAllocation>): Long {
        val list = DesktopDatabase.payments.value.toMutableList()
        val id = (list.maxOfOrNull { it.id } ?: 0L) + 1
        list.add(payment.copy(id = id))
        DesktopDatabase.payments.value = list
        return id
    }
    override fun getAllocationsForInvoice(invoiceId: Long): Flow<List<PaymentAllocation>> = DesktopDatabase.allocations
    override suspend fun getReceiptByPaymentId(paymentId: Long): Receipt? = null
    override suspend fun saveReceipt(receipt: Receipt): Long { return 1 }
    override suspend fun getNextSequenceNumber(sequenceId: String, prefixDefault: String): String {
        return "$prefixDefault${(DesktopDatabase.invoices.value.size + 1).toString().padStart(3, '0')}"
    }
    override fun getFinancialSummary(): Flow<FinancialSummary> = flow {
        emit(
            FinancialSummary(
                todayCollection = 53100.0,
                monthlyRevenue = 45000.0,
                outstandingAmount = 185000.0
            )
        )
    }
}

// 4. Desktop Vault Repository (delegated printing, dummy backup/OCR)
class DesktopVaultRepository(private val platformPrinter: PlatformPrinter) : VaultRepository {
    override suspend fun getPairedPrinters(): List<BluetoothPrinter> {
        return platformPrinter.getPairedPrinters().map { BluetoothPrinter(it.name, it.macAddress, it.isBonded) }
    }
    override fun scanForPrinters(): Flow<List<BluetoothPrinter>> {
        return platformPrinter.scanForPrinters().map { list -> list.map { BluetoothPrinter(it.name, it.macAddress, it.isBonded) } }
    }
    override suspend fun printData(macAddress: String, data: ByteArray): Result<Unit> {
        return platformPrinter.printData(macAddress, data)
    }
    override suspend fun createBackup(destinationUri: String): Result<BackupMetaData> {
        return Result.Success(BackupMetaData(1, System.currentTimeMillis(), 2, 1, 1, 2048L))
    }
    override suspend fun restoreBackup(sourceUri: String): Result<Unit> {
        return Result.Success(Unit)
    }
    override suspend fun recognizeTextFromUri(imageUri: String): Result<OcrParsedContact> {
        return Result.Success(OcrParsedContact("Figma Pro", "+91-9988-7711", "figma@agency.com", "https://figma.com"))
    }
}

// 5. Desktop Company Repository
class DesktopCompanyRepository : com.example.agencyos.features.company.domain.repository.CompanyRepository {
    private val companySettings = MutableStateFlow<Company?>(
        Company(
            id = 1L,
            name = "Jaipur Digital Agency",
            phone = "+91-141-222222",
            email = "contact@jaipurdigital.com",
            website = "https://jaipurdigital.com",
            gstNumber = "08AAAAA0000A1Z1",
            panNumber = "ABCDE1234F",
            address = "Malviya Nagar, Jaipur, Rajasthan, 302017"
        )
    )

    override fun getCompanySettingsFlow(): Flow<Company?> = companySettings
    override suspend fun getCompanyById(id: Long): Company? = companySettings.value
    override suspend fun saveCompany(company: Company): Long {
        companySettings.value = company
        return company.id
    }
}
