package com.example.agencyos.features.finance.data.repository

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.database.dao.CatalogDao
import com.example.agencyos.core.database.dao.FinanceDao
import com.example.agencyos.core.database.entity.DocumentSequenceEntity
import com.example.agencyos.core.database.entity.ServiceCategoryEntity
import com.example.agencyos.core.database.entity.ServiceEntity
import com.example.agencyos.features.finance.data.mapper.*
import com.example.agencyos.features.finance.domain.model.*
import com.example.agencyos.features.finance.domain.repository.FinanceRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FinanceRepositoryImpl @Inject constructor(
    private val financeDao: FinanceDao,
    private val catalogDao: CatalogDao,
    private val dispatchers: DispatcherProvider
) : FinanceRepository {

    private val repositoryScope = CoroutineScope(SupervisorJob() + dispatchers.io)

    init {
        // Pre-seed default categories if empty
        repositoryScope.launch {
            seedDefaultCategories()
        }
    }

    private suspend fun seedDefaultCategories() {
        catalogDao.getCategoriesFlow().map { it.isEmpty() }.collect { isEmpty ->
            if (isEmpty) {
                val defaults = listOf(
                    ServiceCategoryEntity(name = "Website Development", description = "Corporate websites, Custom CMS portals, E-commerce"),
                    ServiceCategoryEntity(name = "Mobile Apps", description = "Android and iOS native app development"),
                    ServiceCategoryEntity(name = "SEO", description = "Search Engine Optimization monthly marketing campaigns"),
                    ServiceCategoryEntity(name = "Google Ads", description = "PPC ads Setup & Optimization management"),
                    ServiceCategoryEntity(name = "Meta Ads", description = "Facebook and Instagram campaign management"),
                    ServiceCategoryEntity(name = "Hosting", description = "High-performance virtual private servers and SSLs"),
                    ServiceCategoryEntity(name = "Branding", description = "Logo design, color schemes, and brand style guides"),
                    ServiceCategoryEntity(name = "Consultation", description = "Tech stack planning and digital roadmap advice")
                )
                defaults.forEach { catalogDao.insertCategory(it) }

                // Insert default Starter Services
                val seoCat = catalogDao.getCategoriesFlow().map { it.find { c -> c.name == "SEO" } }.collect { cat ->
                    if (cat != null) {
                        catalogDao.insertService(
                            ServiceEntity(
                                categoryId = cat.id,
                                name = "Monthly SEO retainer - Starter",
                                description = "On-page updates, keyword tracker, 5 articles monthly",
                                hsnSac = "998311",
                                defaultPrice = 25000.0,
                                defaultTax = 18.0,
                                unit = "Month",
                                duration = "1 month",
                                defaultNotes = "Billed retainer monthly in advance",
                                defaultDeliverables = "Monthly keyword position rankings sheet",
                                defaultTimeline = "Delivered on 30th of each month"
                            )
                        )
                    }
                }
            }
        }
    }

    // --- Catalog Categories ---
    override fun getCategories(): Flow<List<ServiceCategory>> =
        catalogDao.getCategoriesFlow().map { list -> list.map { it.toDomain() } }.flowOn(dispatchers.io)

    override suspend fun saveCategory(category: ServiceCategory): Long = withContext(dispatchers.io) {
        catalogDao.insertCategory(category.toEntity())
    }

    // --- Catalog Services ---
    override fun getServicesByCategory(categoryId: Long): Flow<List<Service>> =
        catalogDao.getServicesByCategoryFlow(categoryId).map { list -> list.map { it.toDomain() } }.flowOn(dispatchers.io)

    override fun getAllServices(): Flow<List<Service>> =
        catalogDao.getAllServicesFlow().map { list -> list.map { it.toDomain() } }.flowOn(dispatchers.io)

    override suspend fun getServiceById(id: Long): Service? = withContext(dispatchers.io) {
        catalogDao.getServiceById(id)?.toDomain()
    }

    override suspend fun saveService(service: Service): Long = withContext(dispatchers.io) {
        catalogDao.insertService(service.toEntity())
    }

    override suspend fun deleteService(service: Service) = withContext(dispatchers.io) {
        catalogDao.deleteService(service.toEntity())
    }

    // --- Catalog Packages ---
    override fun getPackages(): Flow<List<Package>> =
        catalogDao.getPackagesFlow().map { list ->
            list.map { pkg ->
                val items = catalogDao.getPackageItems(pkg.id).map {
                    val sName = catalogDao.getServiceById(it.serviceId)?.name ?: ""
                    it.toDomain(sName)
                }
                val pricing = catalogDao.getPackagePricing(pkg.id)?.toDomain()
                pkg.toDomain(items, pricing)
            }
        }.flowOn(dispatchers.io)

    override suspend fun getPackageById(id: Long): Package? = withContext(dispatchers.io) {
        val entity = catalogDao.getPackageById(id) ?: return@withContext null
        val items = catalogDao.getPackageItems(id).map {
            val sName = catalogDao.getServiceById(it.serviceId)?.name ?: ""
            it.toDomain(sName)
        }
        val pricing = catalogDao.getPackagePricing(id)?.toDomain()
        entity.toDomain(items, pricing)
    }

    override suspend fun savePackage(pkg: Package, items: List<PackageItem>, pricing: PackagePricing?): Long = withContext(dispatchers.io) {
        val pkgId = catalogDao.insertPackage(pkg.toEntity())
        catalogDao.deletePackageItems(pkgId)
        catalogDao.insertPackageItems(items.map { it.copy(packageId = pkgId).toEntity() })
        if (pricing != null) {
            catalogDao.insertPackagePricing(pricing.copy(packageId = pkgId).toEntity())
        }
        pkgId
    }

    // --- Quotations ---
    override fun getQuotationsForClient(clientId: Long): Flow<List<Quotation>> =
        financeDao.getQuotationsForClientFlow(clientId).map { list ->
            list.map { quote ->
                // Collect items synchronously inside the map flow map
                val itemsList = mutableListOf<QuotationItem>()
                financeDao.getQuotationItemsFlow(quote.id).collect { items ->
                    itemsList.addAll(items.map { it.toDomain() })
                }
                quote.toDomain(itemsList)
            }
        }.flowOn(dispatchers.io)

    override suspend fun getQuotationById(id: Long): Quotation? = withContext(dispatchers.io) {
        val entity = financeDao.getQuotationById(id) ?: return@withContext null
        val itemsList = mutableListOf<QuotationItem>()
        financeDao.getQuotationItemsFlow(id).collect { items ->
            itemsList.addAll(items.map { it.toDomain() })
        }
        entity.toDomain(itemsList)
    }

    override suspend fun saveQuotation(quotation: Quotation, items: List<QuotationItem>): Long = withContext(dispatchers.io) {
        val quoteId = financeDao.insertQuotation(quotation.toEntity())
        financeDao.deleteQuotationItems(quoteId)
        financeDao.insertQuotationItems(items.map { it.toEntity(quoteId) })
        quoteId
    }

    // --- Invoices ---
    override fun getInvoicesForClient(clientId: Long): Flow<List<Invoice>> =
        financeDao.getInvoicesForClientFlow(clientId).map { list ->
            list.map { inv ->
                val itemsList = mutableListOf<InvoiceItem>()
                financeDao.getInvoiceItemsFlow(inv.id).collect { items ->
                    itemsList.addAll(items.map { it.toDomain() })
                }
                inv.toDomain(itemsList)
            }
        }.flowOn(dispatchers.io)

    override fun getInvoicesForProject(projectId: Long): Flow<List<Invoice>> =
        financeDao.getInvoicesForProjectFlow(projectId).map { list ->
            list.map { inv ->
                val itemsList = mutableListOf<InvoiceItem>()
                financeDao.getInvoiceItemsFlow(inv.id).collect { items ->
                    itemsList.addAll(items.map { it.toDomain() })
                }
                inv.toDomain(itemsList)
            }
        }.flowOn(dispatchers.io)

    override suspend fun getInvoiceById(id: Long): Invoice? = withContext(dispatchers.io) {
        val entity = financeDao.getInvoiceById(id) ?: return@withContext null
        val itemsList = mutableListOf<InvoiceItem>()
        financeDao.getInvoiceItemsFlow(id).collect { items ->
            itemsList.addAll(items.map { it.toDomain() })
        }
        entity.toDomain(itemsList)
    }

    override suspend fun saveInvoice(invoice: Invoice, items: List<InvoiceItem>): Long = withContext(dispatchers.io) {
        val invId = financeDao.insertInvoice(invoice.toEntity())
        financeDao.deleteInvoiceItems(invId)
        financeDao.insertInvoiceItems(items.map { it.toEntity(invId) })
        invId
    }

    override suspend fun getInvoiceByNumber(invoiceNumber: String): Invoice? = withContext(dispatchers.io) {
        val entity = financeDao.getInvoiceByNumber(invoiceNumber) ?: return@withContext null
        val itemsList = mutableListOf<InvoiceItem>()
        financeDao.getInvoiceItemsFlow(entity.id).collect { items ->
            itemsList.addAll(items.map { it.toDomain() })
        }
        entity.toDomain(itemsList)
    }

    // --- Payments ---
    override fun getPaymentsForClient(clientId: Long): Flow<List<Payment>> =
        financeDao.getPaymentsForClientFlow(clientId).map { list -> list.map { it.toDomain() } }.flowOn(dispatchers.io)

    override suspend fun savePayment(payment: Payment, allocations: List<PaymentAllocation>): Long = withContext(dispatchers.io) {
        val payId = financeDao.insertPayment(payment.toEntity())
        allocations.forEach {
            financeDao.insertPaymentAllocation(it.copy(paymentId = payId).toEntity())
            // Adjust balance on invoices
            val inv = financeDao.getInvoiceById(it.invoiceId)
            if (inv != null) {
                val remaining = (inv.balanceDue - it.allocatedAmount).coerceAtLeast(0.0)
                val newStatus = if (remaining <= 0.0) "PAID" else "PARTIAL"
                financeDao.insertInvoice(inv.copy(balanceDue = remaining, status = newStatus))
            }
        }
        payId
    }

    override fun getAllocationsForInvoice(invoiceId: Long): Flow<List<PaymentAllocation>> =
        financeDao.getAllocationsForInvoiceFlow(invoiceId).map { list -> list.map { it.toDomain() } }.flowOn(dispatchers.io)

    // --- Receipts ---
    override suspend fun getReceiptByPaymentId(paymentId: Long): Receipt? = withContext(dispatchers.io) {
        financeDao.getReceiptByPaymentId(paymentId)?.toDomain()
    }

    override suspend fun saveReceipt(receipt: Receipt): Long = withContext(dispatchers.io) {
        financeDao.insertReceipt(receipt.toEntity())
    }

    // --- Sequences ---
    override suspend fun getNextSequenceNumber(sequenceId: String, prefixDefault: String): String = withContext(dispatchers.io) {
        val seq = financeDao.getSequence(sequenceId)
        val next = if (seq == null) {
            val newSeq = DocumentSequenceEntity(id = sequenceId, prefix = prefixDefault, lastNumber = 1L)
            financeDao.insertSequence(newSeq)
            newSeq
        } else {
            val updated = seq.copy(lastNumber = seq.lastNumber + 1)
            financeDao.insertSequence(updated)
            updated
        }
        val paddedNum = String.format("%0${next.digits}d", next.lastNumber)
        "${next.prefix}$paddedNum"
    }

    // --- Dashboard Summary ---
    override fun getFinancialSummary(): Flow<FinancialSummary> {
        val totalCollectionsFlow = financeDao.getTotalCollectionsFlow()
        val totalRevenueFlow = financeDao.getTotalRevenueFlow()
        val totalOutstandingFlow = financeDao.getTotalOutstandingFlow()

        return combine(totalCollectionsFlow, totalRevenueFlow, totalOutstandingFlow) { coll, rev, out ->
            FinancialSummary(
                todayCollection = coll ?: 0.0,
                monthlyRevenue = rev ?: 0.0,
                outstandingAmount = out ?: 0.0
            )
        }.flowOn(dispatchers.io)
    }
}
