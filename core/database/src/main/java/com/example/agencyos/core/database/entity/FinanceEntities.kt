package com.example.agencyos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quotations",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"])]
)
data class QuotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "project_id") val projectId: Long?,
    val subject: String,
    val status: String, // DRAFT, SENT, APPROVED, REJECTED, EXPIRED, CANCELLED
    @ColumnInfo(name = "valid_until") val validUntil: Long?,
    val subtotal: Double = 0.0,
    @ColumnInfo(name = "tax_total") val taxTotal: Double = 0.0,
    @ColumnInfo(name = "discount_total") val discountTotal: Double = 0.0,
    @ColumnInfo(name = "grand_total") val grandTotal: Double = 0.0,
    @ColumnInfo(name = "approved_at") val approvedAt: Long? = null,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "quotation_items",
    foreignKeys = [
        ForeignKey(
            entity = QuotationEntity::class,
            parentColumns = ["id"],
            childColumns = ["quotation_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quotation_id"])]
)
data class QuotationItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "quotation_id") val quotationId: Long,
    @ColumnInfo(name = "service_id") val serviceId: Long?,
    val name: String,
    val description: String?,
    @ColumnInfo(name = "hsn_sac") val hsnSac: String?,
    val quantity: Double = 1.0,
    val unit: String = "Qty",
    val rate: Double = 0.0,
    @ColumnInfo(name = "discount_amount") val discountAmount: Double = 0.0,
    @ColumnInfo(name = "tax_rate") val taxRate: Double = 0.0,
    @ColumnInfo(name = "tax_amount") val taxAmount: Double = 0.0,
    val subtotal: Double = 0.0,
    @ColumnInfo(name = "grand_total") val grandTotal: Double = 0.0,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0
)

@Entity(
    tableName = "invoices",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"]), Index(value = ["invoice_number"], unique = true)]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "project_id") val projectId: Long?,
    @ColumnInfo(name = "invoice_number") val invoiceNumber: String,
    val status: String, // DRAFT, SENT, PARTIAL, PAID, OVERDUE, CANCELLED, REFUNDED
    @ColumnInfo(name = "due_date") val dueDate: Long?,
    val subtotal: Double = 0.0,
    @ColumnInfo(name = "tax_total") val taxTotal: Double = 0.0,
    @ColumnInfo(name = "discount_total") val discountTotal: Double = 0.0,
    @ColumnInfo(name = "grand_total") val grandTotal: Double = 0.0,
    @ColumnInfo(name = "balance_due") val balanceDue: Double = 0.0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "updated_at") val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "invoice_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["invoice_id"])]
)
data class InvoiceItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "invoice_id") val invoiceId: Long,
    @ColumnInfo(name = "service_id") val serviceId: Long?,
    val name: String,
    val description: String?,
    @ColumnInfo(name = "hsn_sac") val hsnSac: String?,
    val quantity: Double = 1.0,
    val unit: String = "Qty",
    val rate: Double = 0.0,
    @ColumnInfo(name = "discount_amount") val discountAmount: Double = 0.0,
    @ColumnInfo(name = "tax_rate") val taxRate: Double = 0.0,
    @ColumnInfo(name = "tax_amount") val taxAmount: Double = 0.0,
    val subtotal: Double = 0.0,
    @ColumnInfo(name = "grand_total") val grandTotal: Double = 0.0,
    @ColumnInfo(name = "sort_order") val sortOrder: Int = 0
)

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"])]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "payment_method") val paymentMethod: String, // CASH, UPI, BANK_TRANSFER, CHEQUE, etc.
    val amount: Double = 0.0,
    @ColumnInfo(name = "transaction_id") val transactionId: String?,
    @ColumnInfo(name = "reference_number") val referenceNumber: String?,
    @ColumnInfo(name = "payment_proof_uri") val paymentProofUri: String?,
    val notes: String?,
    @ColumnInfo(name = "payment_date") val paymentDate: Long = System.currentTimeMillis(),
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payment_allocations",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["payment_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["payment_id"]), Index(value = ["invoice_id"])]
)
data class PaymentAllocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "payment_id") val paymentId: Long,
    @ColumnInfo(name = "invoice_id") val invoiceId: Long,
    @ColumnInfo(name = "allocated_amount") val allocatedAmount: Double,
    @ColumnInfo(name = "allocated_at") val allocatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "receipts",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["payment_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["payment_id"]), Index(value = ["receipt_number"], unique = true)]
)
data class ReceiptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "payment_id") val paymentId: Long,
    @ColumnInfo(name = "receipt_number") val receiptNumber: String,
    @ColumnInfo(name = "pdf_uri") val pdfUri: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "estimates",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["client_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["client_id"])]
)
data class EstimateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    val subject: String,
    val status: String,
    @ColumnInfo(name = "valid_until") val validUntil: Long?,
    @ColumnInfo(name = "grand_total") val grandTotal: Double = 0.0,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "credit_notes",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["invoice_id"])]
)
data class CreditNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "invoice_id") val invoiceId: Long,
    @ColumnInfo(name = "credit_note_number") val creditNoteNumber: String,
    val amount: Double = 0.0,
    val reason: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "recurring_invoices",
    indices = [Index(value = ["client_id"])]
)
data class RecurringInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "client_id") val clientId: Long,
    @ColumnInfo(name = "project_id") val projectId: Long?,
    @ColumnInfo(name = "package_id") val packageId: Long?,
    val interval: String, // MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY, CUSTOM
    @ColumnInfo(name = "next_billing_date") val nextBillingDate: Long,
    @ColumnInfo(name = "last_billing_date") val lastBillingDate: Long?,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true
)

@Entity(
    tableName = "reminders",
    indices = [Index(value = ["invoice_id"])]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "invoice_id") val invoiceId: Long,
    @ColumnInfo(name = "trigger_type") val triggerType: String, // BEFORE_DUE, DUE_TODAY, AFTER_DUE
    val days: Int,
    @ColumnInfo(name = "last_sent_at") val lastSentAt: Long? = null
)

@Entity(tableName = "document_sequences")
data class DocumentSequenceEntity(
    @PrimaryKey val id: String, // INVOICE, QUOTATION, RECEIPT, etc.
    val prefix: String,
    @ColumnInfo(name = "last_number") val lastNumber: Long,
    val digits: Int = 4
)

@Entity(
    tableName = "financial_transactions",
    indices = [Index(value = ["reference_id"])]
)
data class FinancialTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // DEBIT, CREDIT
    val amount: Double = 0.0,
    @ColumnInfo(name = "reference_type") val referenceType: String, // INVOICE, PAYMENT, REFUND
    @ColumnInfo(name = "reference_id") val referenceId: Long,
    @ColumnInfo(name = "transaction_date") val transactionDate: Long = System.currentTimeMillis(),
    val description: String?
)

@Entity(
    tableName = "refunds",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["id"],
            childColumns = ["payment_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["payment_id"])]
)
data class RefundEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "payment_id") val paymentId: Long,
    val amount: Double = 0.0,
    val reason: String?,
    @ColumnInfo(name = "refund_date") val refundDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "currencies")
data class CurrencyEntity(
    @PrimaryKey val id: String, // INR, USD, EUR
    val name: String,
    val symbol: String,
    @ColumnInfo(name = "exchange_rate") val exchangeRate: Double = 1.0
)
