package com.example.agencyos.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.agencyos.core.database.entity.InvoiceEntity
import com.example.agencyos.core.database.entity.InvoiceItemEntity
import com.example.agencyos.core.database.entity.QuotationEntity
import com.example.agencyos.core.database.entity.QuotationItemEntity
import com.example.agencyos.core.database.entity.PaymentEntity
import com.example.agencyos.core.database.entity.PaymentAllocationEntity
import com.example.agencyos.core.database.entity.ReceiptEntity
import com.example.agencyos.core.database.entity.DocumentSequenceEntity
import com.example.agencyos.core.database.entity.FinancialTransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    // --- Quotations ---
    @Query("SELECT * FROM quotations WHERE client_id = :clientId ORDER BY created_at DESC")
    fun getQuotationsForClientFlow(clientId: Long): Flow<List<QuotationEntity>>

    @Query("SELECT * FROM quotations WHERE id = :id")
    suspend fun getQuotationById(id: Long): QuotationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotation(quotation: QuotationEntity): Long

    @Update
    suspend fun updateQuotation(quotation: QuotationEntity)

    @Query("SELECT * FROM quotation_items WHERE quotation_id = :quotationId ORDER BY sort_order ASC")
    fun getQuotationItemsFlow(quotationId: Long): Flow<List<QuotationItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotationItems(items: List<QuotationItemEntity>)

    @Query("DELETE FROM quotation_items WHERE quotation_id = :quotationId")
    suspend fun deleteQuotationItems(quotationId: Long)

    // --- Invoices ---
    @Query("SELECT * FROM invoices WHERE client_id = :clientId ORDER BY created_at DESC")
    fun getInvoicesForClientFlow(clientId: Long): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE project_id = :projectId ORDER BY created_at DESC")
    fun getInvoicesForProjectFlow(projectId: Long): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices WHERE id = :id")
    suspend fun getInvoiceById(id: Long): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE invoice_number = :invoiceNumber")
    suspend fun getInvoiceByNumber(invoiceNumber: String): InvoiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Query("SELECT * FROM invoice_items WHERE invoice_id = :invoiceId ORDER BY sort_order ASC")
    fun getInvoiceItemsFlow(invoiceId: Long): Flow<List<InvoiceItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItems(items: List<InvoiceItemEntity>)

    @Query("DELETE FROM invoice_items WHERE invoice_id = :invoiceId")
    suspend fun deleteInvoiceItems(invoiceId: Long)

    // --- Payments & Allocations ---
    @Query("SELECT * FROM payments WHERE client_id = :clientId ORDER BY payment_date DESC")
    fun getPaymentsForClientFlow(clientId: Long): Flow<List<PaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentAllocation(allocation: PaymentAllocationEntity): Long

    @Query("SELECT * FROM payment_allocations WHERE invoice_id = :invoiceId")
    fun getAllocationsForInvoiceFlow(invoiceId: Long): Flow<List<PaymentAllocationEntity>>

    @Query("SELECT * FROM payment_allocations WHERE payment_id = :paymentId")
    fun getAllocationsForPaymentFlow(paymentId: Long): Flow<List<PaymentAllocationEntity>>

    // --- Receipts ---
    @Query("SELECT * FROM receipts WHERE payment_id = :paymentId")
    suspend fun getReceiptByPaymentId(paymentId: Long): ReceiptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReceipt(receipt: ReceiptEntity): Long

    // --- Document Sequences ---
    @Query("SELECT * FROM document_sequences WHERE id = :id")
    suspend fun getSequence(id: String): DocumentSequenceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSequence(sequence: DocumentSequenceEntity)

    // --- Financial Ledger ---
    @Query("SELECT * FROM financial_transactions ORDER BY transaction_date DESC")
    fun getTransactionsFlow(): Flow<List<FinancialTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: FinancialTransactionEntity): Long

    // --- Financial Dashboard Queries ---
    @Query("SELECT SUM(amount) FROM payments")
    fun getTotalCollectionsFlow(): Flow<Double?>

    @Query("SELECT SUM(grand_total) FROM invoices WHERE status = 'PAID' OR status = 'PARTIAL'")
    fun getTotalRevenueFlow(): Flow<Double?>

    @Query("SELECT SUM(balance_due) FROM invoices")
    fun getTotalOutstandingFlow(): Flow<Double?>
}
