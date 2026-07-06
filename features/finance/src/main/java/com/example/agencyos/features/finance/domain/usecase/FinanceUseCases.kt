package com.example.agencyos.features.finance.domain.usecase

import com.example.agencyos.core.common.coroutines.DispatcherProvider
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.finance.domain.model.*
import com.example.agencyos.features.finance.domain.repository.FinanceRepository
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CalculateInvoiceUseCase @Inject constructor(
    private val dispatchers: DispatcherProvider
) {
    operator fun invoke(items: List<InvoiceItem>, discountCouponPercent: Double = 0.0): InvoiceCalculations =
        InvoiceCalculations(
            subtotal = items.sumOf { it.rate * it.quantity - it.discountAmount },
            taxTotal = items.sumOf { (it.rate * it.quantity - it.discountAmount) * (it.taxRate / 100.0) }
        ).let { calc ->
            val subAfterCoupon = calc.subtotal * (1.0 - (discountCouponPercent / 100.0))
            val taxAfterCoupon = calc.taxTotal * (1.0 - (discountCouponPercent / 100.0))
            val grand = subAfterCoupon + taxAfterCoupon
            InvoiceCalculations(
                subtotal = subAfterCoupon,
                taxTotal = taxAfterCoupon,
                grandTotal = Math.round(grand).toDouble() // Rounding
            )
        }
}

data class InvoiceCalculations(
    val subtotal: Double = 0.0,
    val taxTotal: Double = 0.0,
    val grandTotal: Double = 0.0
)

class ApplyCatalogPackageUseCase @Inject constructor(
    private val repository: FinanceRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(packageId: Long): Result<List<InvoiceItem>> = withContext(dispatchers.io) {
        try {
            val pkg = repository.getPackageById(packageId)
                ?: return@withContext Result.Error(Exception("Package not found"))
            val serviceItems = pkg.items.map { item ->
                val service = repository.getServiceById(item.serviceId)
                InvoiceItem(
                    serviceId = item.serviceId,
                    name = item.serviceName.takeIf { it.isNotEmpty() } ?: service?.name ?: "",
                    description = service?.description,
                    hsnSac = service?.hsnSac,
                    quantity = item.quantity,
                    unit = service?.unit ?: "Qty",
                    rate = item.customRate ?: service?.defaultPrice ?: 0.0,
                    taxRate = service?.defaultTax ?: 0.0
                )
            }
            Result.Success(serviceItems)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

class ConvertQuotationUseCase @Inject constructor(
    private val repository: FinanceRepository,
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(quotationId: Long): Result<Long> = withContext(dispatchers.io) {
        try {
            val quote = repository.getQuotationById(quotationId)
                ?: return@withContext Result.Error(Exception("Quotation not found"))
            
            val nextNumber = repository.getNextSequenceNumber("INVOICE", "INV-${System.currentTimeMillis()}-")
            val invoice = Invoice(
                clientId = quote.clientId,
                projectId = quote.projectId,
                invoiceNumber = nextNumber,
                status = InvoiceStatus.DRAFT,
                dueDate = System.currentTimeMillis() + 86400000 * 7, // 7 days due
                subtotal = quote.subtotal,
                taxTotal = quote.taxTotal,
                discountTotal = quote.discountTotal,
                grandTotal = quote.grandTotal,
                balanceDue = quote.grandTotal
            )
            
            val invoiceItems = quote.items.map {
                InvoiceItem(
                    serviceId = it.serviceId,
                    name = it.name,
                    description = it.description,
                    hsnSac = it.hsnSac,
                    quantity = it.quantity,
                    unit = it.unit,
                    rate = it.rate,
                    discountAmount = it.discountAmount,
                    taxRate = it.taxRate,
                    taxAmount = it.taxAmount,
                    subtotal = it.subtotal,
                    grandTotal = it.grandTotal,
                    sortOrder = it.sortOrder
                )
            }
            
            val invId = repository.saveInvoice(invoice, invoiceItems)
            // Update Quote Status
            repository.saveQuotation(quote.copy(status = QuotationStatus.APPROVED, approvedAt = System.currentTimeMillis(), projectId = quote.projectId), quote.items)
            Result.Success(invId)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

class GeneratePdfDocumentUseCase @Inject constructor(
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(invoice: Invoice): Result<ByteArray> = withContext(dispatchers.io) {
        try {
            // Mocks the PDF builder stream content
            val builder = StringBuilder()
            builder.append("=== INVOICE: ${invoice.invoiceNumber} ===\n")
            builder.append("Client ID: ${invoice.clientId}\n")
            builder.append("Grand Total: INR ${invoice.grandTotal}\n")
            invoice.items.forEach { item ->
                builder.append("- ${item.name} (${item.quantity} ${item.unit} @ ${item.rate})\n")
            }
            Result.Success(builder.toString().toByteArray())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

class GenerateEscPosReceiptUseCase @Inject constructor(
    private val dispatchers: DispatcherProvider
) {
    suspend operator fun invoke(payment: Payment, widthMm: Int = 80): Result<ByteArray> = withContext(dispatchers.io) {
        try {
            val builder = StringBuilder()
            // ESC/POS Commands Mock representation
            builder.append("[ESC @]\n") // Initialize
            builder.append("[ALIGN CENTER] RECEIPTS PAYMENT\n")
            builder.append("Txn: ${payment.transactionId ?: "N/A"}\n")
            builder.append("Method: ${payment.paymentMethod}\n")
            builder.append("Amount: INR ${payment.amount}\n")
            builder.append("Date: ${payment.paymentDate}\n")
            builder.append("[CUT]\n")
            Result.Success(builder.toString().toByteArray())
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}
