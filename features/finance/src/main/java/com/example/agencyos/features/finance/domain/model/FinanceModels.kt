package com.example.agencyos.features.finance.domain.model

enum class QuotationStatus {
    DRAFT, SENT, APPROVED, REJECTED, EXPIRED, CANCELLED;
    companion object {
        fun fromString(v: String): QuotationStatus = entries.find { it.name.equals(v, ignoreCase = true) } ?: DRAFT
    }
}

enum class InvoiceStatus {
    DRAFT, SENT, PARTIAL, PAID, OVERDUE, CANCELLED, REFUNDED;
    companion object {
        fun fromString(v: String): InvoiceStatus = entries.find { it.name.equals(v, ignoreCase = true) } ?: DRAFT
    }
}

data class Quotation(
    val id: Long = 0,
    val clientId: Long,
    val projectId: Long?,
    val subject: String,
    val status: QuotationStatus = QuotationStatus.DRAFT,
    val validUntil: Long? = null,
    val subtotal: Double = 0.0,
    val taxTotal: Double = 0.0,
    val discountTotal: Double = 0.0,
    val grandTotal: Double = 0.0,
    val approvedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val items: List<QuotationItem> = emptyList()
)

data class QuotationItem(
    val id: Long = 0,
    val quotationId: Long = 0,
    val serviceId: Long? = null,
    val name: String,
    val description: String? = null,
    val hsnSac: String? = null,
    val quantity: Double = 1.0,
    val unit: String = "Qty",
    val rate: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxRate: Double = 0.0,
    val taxAmount: Double = 0.0,
    val subtotal: Double = 0.0,
    val grandTotal: Double = 0.0,
    val sortOrder: Int = 0
)

data class Invoice(
    val id: Long = 0,
    val clientId: Long,
    val projectId: Long?,
    val invoiceNumber: String,
    val status: InvoiceStatus = InvoiceStatus.DRAFT,
    val dueDate: Long?,
    val subtotal: Double = 0.0,
    val taxTotal: Double = 0.0,
    val discountTotal: Double = 0.0,
    val grandTotal: Double = 0.0,
    val balanceDue: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis(),
    val items: List<InvoiceItem> = emptyList()
)

data class InvoiceItem(
    val id: Long = 0,
    val invoiceId: Long = 0,
    val serviceId: Long? = null,
    val name: String,
    val description: String? = null,
    val hsnSac: String? = null,
    val quantity: Double = 1.0,
    val unit: String = "Qty",
    val rate: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxRate: Double = 0.0,
    val taxAmount: Double = 0.0,
    val subtotal: Double = 0.0,
    val grandTotal: Double = 0.0,
    val sortOrder: Int = 0
)

data class Payment(
    val id: Long = 0,
    val clientId: Long,
    val paymentMethod: String,
    val amount: Double = 0.0,
    val transactionId: String?,
    val referenceNumber: String?,
    val paymentProofUri: String?,
    val notes: String?,
    val paymentDate: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

data class PaymentAllocation(
    val id: Long = 0,
    val paymentId: Long,
    val invoiceId: Long,
    val allocatedAmount: Double,
    val allocatedAt: Long = System.currentTimeMillis()
)

data class Receipt(
    val id: Long = 0,
    val paymentId: Long,
    val receiptNumber: String,
    val pdfUri: String?,
    val createdAt: Long = System.currentTimeMillis()
)

data class FinancialSummary(
    val todayCollection: Double = 0.0,
    val monthlyRevenue: Double = 0.0,
    val outstandingAmount: Double = 0.0
)
