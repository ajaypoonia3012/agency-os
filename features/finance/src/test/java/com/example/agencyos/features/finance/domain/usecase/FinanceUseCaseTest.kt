package com.example.agencyos.features.finance.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.finance.domain.model.*
import com.example.agencyos.features.finance.domain.repository.FinanceRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeFinanceRepository : FinanceRepository {
    private val categories = mutableListOf<ServiceCategory>()
    private val services = mutableListOf<Service>()
    private val packages = mutableListOf<Package>()
    private val quotations = mutableListOf<Quotation>()
    private val invoices = mutableListOf<Invoice>()
    private val payments = mutableListOf<Payment>()
    private val allocations = mutableListOf<PaymentAllocation>()
    private val receipts = mutableListOf<Receipt>()

    override fun getCategories(): Flow<List<ServiceCategory>> = flowOf(categories)
    override suspend fun saveCategory(category: ServiceCategory): Long {
        val final = if (category.id == 0L) category.copy(id = (categories.size + 1).toLong()) else category
        categories.add(final)
        return final.id
    }

    override fun getServicesByCategory(categoryId: Long): Flow<List<Service>> =
        flowOf(services.filter { it.categoryId == categoryId })

    override fun getAllServices(): Flow<List<Service>> = flowOf(services)

    override suspend fun getServiceById(id: Long): Service? = services.find { it.id == id }

    override suspend fun saveService(service: Service): Long {
        val final = if (service.id == 0L) service.copy(id = (services.size + 1).toLong()) else service
        services.add(final)
        return final.id
    }

    override suspend fun deleteService(service: Service) {
        services.removeIf { it.id == service.id }
    }

    override fun getPackages(): Flow<List<Package>> = flowOf(packages)

    override suspend fun getPackageById(id: Long): Package? = packages.find { it.id == id }

    override suspend fun savePackage(pkg: Package, items: List<PackageItem>, pricing: PackagePricing?): Long {
        val finalPkg = if (pkg.id == 0L) pkg.copy(id = (packages.size + 1).toLong(), items = items, pricing = pricing) else pkg.copy(items = items, pricing = pricing)
        packages.add(finalPkg)
        return finalPkg.id
    }

    override fun getQuotationsForClient(clientId: Long): Flow<List<Quotation>> =
        flowOf(quotations.filter { it.clientId == clientId })

    override suspend fun getQuotationById(id: Long): Quotation? = quotations.find { it.id == id }

    override suspend fun saveQuotation(quotation: Quotation, items: List<QuotationItem>): Long {
        val finalQuote = if (quotation.id == 0L) quotation.copy(id = (quotations.size + 1).toLong(), items = items) else quotation.copy(items = items)
        quotations.removeIf { it.id == finalQuote.id }
        quotations.add(finalQuote)
        return finalQuote.id
    }

    override fun getInvoicesForClient(clientId: Long): Flow<List<Invoice>> =
        flowOf(invoices.filter { it.clientId == clientId })

    override fun getInvoicesForProject(projectId: Long): Flow<List<Invoice>> =
        flowOf(invoices.filter { it.projectId == projectId })

    override suspend fun getInvoiceById(id: Long): Invoice? = invoices.find { it.id == id }

    override suspend fun saveInvoice(invoice: Invoice, items: List<InvoiceItem>): Long {
        val finalInv = if (invoice.id == 0L) invoice.copy(id = (invoices.size + 1).toLong(), items = items) else invoice.copy(items = items)
        invoices.removeIf { it.id == finalInv.id }
        invoices.add(finalInv)
        return finalInv.id
    }

    override suspend fun getInvoiceByNumber(invoiceNumber: String): Invoice? =
        invoices.find { it.invoiceNumber == invoiceNumber }

    override fun getPaymentsForClient(clientId: Long): Flow<List<Payment>> =
        flowOf(payments.filter { it.clientId == clientId })

    override suspend fun savePayment(payment: Payment, allocationsList: List<PaymentAllocation>): Long {
        val finalPay = payment.copy(id = (payments.size + 1).toLong())
        payments.add(finalPay)
        allocationsList.forEach { alloc ->
            allocations.add(alloc.copy(paymentId = finalPay.id))
        }
        return finalPay.id
    }

    override fun getAllocationsForInvoice(invoiceId: Long): Flow<List<PaymentAllocation>> =
        flowOf(allocations.filter { it.invoiceId == invoiceId })

    override suspend fun getReceiptByPaymentId(paymentId: Long): Receipt? = receipts.find { it.paymentId == paymentId }

    override suspend fun saveReceipt(receipt: Receipt): Long {
        val final = receipt.copy(id = (receipts.size + 1).toLong())
        receipts.add(final)
        return final.id
    }

    override suspend fun getNextSequenceNumber(sequenceId: String, prefixDefault: String): String {
        return "${prefixDefault}${invoices.size + 1}"
    }

    override fun getFinancialSummary(): Flow<FinancialSummary> = flowOf(
        FinancialSummary(
            todayCollection = payments.sumOf { it.amount },
            monthlyRevenue = invoices.filter { it.status == InvoiceStatus.PAID }.sumOf { it.grandTotal },
            outstandingAmount = invoices.sumOf { it.balanceDue }
        )
    )
}

class TestDispatcherProvider : DispatcherProvider {
    override val main: CoroutineDispatcher = Dispatchers.Unconfined
    override val io: CoroutineDispatcher = Dispatchers.Unconfined
    override val default: CoroutineDispatcher = Dispatchers.Unconfined
    override val unconfined: CoroutineDispatcher = Dispatchers.Unconfined
}

class FinanceUseCaseTest {

    private lateinit var repository: FinanceRepository
    private lateinit var calculateInvoiceUseCase: CalculateInvoiceUseCase
    private lateinit var applyCatalogPackageUseCase: ApplyCatalogPackageUseCase
    private lateinit var convertQuotationUseCase: ConvertQuotationUseCase

    @Before
    fun setUp() {
        repository = FakeFinanceRepository()
        val dispatchers = TestDispatcherProvider()
        calculateInvoiceUseCase = CalculateInvoiceUseCase(dispatchers)
        applyCatalogPackageUseCase = ApplyCatalogPackageUseCase(repository, dispatchers)
        convertQuotationUseCase = ConvertQuotationUseCase(repository, dispatchers)
    }

    @Test
    fun testInvoiceCalculations() {
        val items = listOf(
            InvoiceItem(name = "Website UI Design", quantity = 1.0, rate = 50000.0, taxRate = 18.0),
            InvoiceItem(name = "Cloud Server Hosting Setup", quantity = 1.0, rate = 10000.0, taxRate = 12.0)
        )
        val result = calculateInvoiceUseCase(items)
        assertEquals(60000.0, result.subtotal, 0.0)
        assertEquals(10200.0, result.taxTotal, 0.0) // 18% of 50000 = 9000; 12% of 10000 = 1200
        assertEquals(70200.0, result.grandTotal, 0.0)
    }

    @Test
    fun testApplyPackageCatalogExpansion() = runTest {
        val serviceId1 = repository.saveService(
            Service(categoryId = 1L, name = "SEO Optimization", description = "Onpage setup", hsnSac = "998311", defaultPrice = 15000.0, defaultTax = 18.0, unit = "Month", duration = "1 month", status = "ACTIVE", defaultNotes = null, defaultDeliverables = null, defaultTimeline = null)
        )
        val packageId = repository.savePackage(
            Package(name = "Organic Booster Pack", description = "Boost search ranking"),
            listOf(PackageItem(serviceId = serviceId1, quantity = 1.0)),
            null
        )

        val result = applyCatalogPackageUseCase(packageId)
        assertTrue(result is Result.Success)
        val lineItems = (result as Result.Success).data
        assertEquals(1, lineItems.size)
        assertEquals("SEO Optimization", lineItems.first().name)
        assertEquals(15000.0, lineItems.first().rate, 0.0)
    }

    @Test
    fun testConvertQuotationToInvoice() = runTest {
        val quoteId = repository.saveQuotation(
            Quotation(
                clientId = 1L,
                projectId = null,
                subject = "Logo Branding & Identity Pitch",
                grandTotal = 40000.0
            ),
            listOf(QuotationItem(serviceId = null, name = "Logo Retainer Pitch", quantity = 1.0, rate = 40000.0))
        )

        val conversionResult = convertQuotationUseCase(quoteId)
        assertTrue(conversionResult is Result.Success)
        
        val quote = repository.getQuotationById(quoteId)
        assertEquals(QuotationStatus.APPROVED, quote?.status)

        val invoice = repository.getInvoiceById((conversionResult as Result.Success).data)
        assertTrue(invoice?.invoiceNumber?.startsWith("INV-") == true)
        assertEquals(40000.0, invoice?.grandTotal ?: 0.0, 0.0)
    }
}
