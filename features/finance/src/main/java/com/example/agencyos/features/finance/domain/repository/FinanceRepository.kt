package com.example.agencyos.features.finance.domain.repository

import com.example.agencyos.features.finance.domain.model.*
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {

    // --- Catalog Categories ---
    fun getCategories(): Flow<List<ServiceCategory>>
    suspend fun saveCategory(category: ServiceCategory): Long

    // --- Catalog Services ---
    fun getServicesByCategory(categoryId: Long): Flow<List<Service>>
    fun getAllServices(): Flow<List<Service>>
    suspend fun getServiceById(id: Long): Service?
    suspend fun saveService(service: Service): Long
    suspend fun deleteService(service: Service)

    // --- Catalog Packages ---
    fun getPackages(): Flow<List<Package>>
    suspend fun getPackageById(id: Long): Package?
    suspend fun savePackage(pkg: Package, items: List<PackageItem>, pricing: PackagePricing?): Long

    // --- Quotations ---
    fun getQuotationsForClient(clientId: Long): Flow<List<Quotation>>
    suspend fun getQuotationById(id: Long): Quotation?
    suspend fun saveQuotation(quotation: Quotation, items: List<QuotationItem>): Long

    // --- Invoices ---
    fun getInvoicesForClient(clientId: Long): Flow<List<Invoice>>
    fun getInvoicesForProject(projectId: Long): Flow<List<Invoice>>
    suspend fun getInvoiceById(id: Long): Invoice?
    suspend fun saveInvoice(invoice: Invoice, items: List<InvoiceItem>): Long
    suspend fun getInvoiceByNumber(invoiceNumber: String): Invoice?

    // --- Payments ---
    fun getPaymentsForClient(clientId: Long): Flow<List<Payment>>
    suspend fun savePayment(payment: Payment, allocations: List<PaymentAllocation>): Long
    fun getAllocationsForInvoice(invoiceId: Long): Flow<List<PaymentAllocation>>

    // --- Receipts ---
    suspend fun getReceiptByPaymentId(paymentId: Long): Receipt?
    suspend fun saveReceipt(receipt: Receipt): Long

    // --- Sequences ---
    suspend fun getNextSequenceNumber(sequenceId: String, prefixDefault: String): String

    // --- Dashboard Summary ---
    fun getFinancialSummary(): Flow<FinancialSummary>
}
