package com.example.agencyos.features.finance.data.mapper

import com.example.agencyos.core.database.entity.*
import com.example.agencyos.features.finance.domain.model.*

fun ServiceCategoryEntity.toDomain() = ServiceCategory(id = id, name = name, description = description)
fun ServiceCategory.toEntity() = ServiceCategoryEntity(id = id, name = name, description = description)

fun ServiceEntity.toDomain() = Service(
    id = id, categoryId = categoryId, name = name, description = description, hsnSac = hsnSac,
    defaultPrice = defaultPrice, defaultTax = defaultTax, unit = unit, duration = duration,
    status = status, defaultNotes = defaultNotes, defaultDeliverables = defaultDeliverables,
    defaultTimeline = defaultTimeline, imageIcon = imageIcon
)
fun Service.toEntity() = ServiceEntity(
    id = id, categoryId = categoryId, name = name, description = description, hsnSac = hsnSac,
    defaultPrice = defaultPrice, defaultTax = defaultTax, unit = unit, duration = duration,
    status = status, defaultNotes = defaultNotes, defaultDeliverables = defaultDeliverables,
    defaultTimeline = defaultTimeline, imageIcon = imageIcon
)

fun PackageEntity.toDomain(items: List<PackageItem> = emptyList(), pricing: PackagePricing? = null) = Package(
    id = id, name = name, description = description, isActive = isActive, items = items, pricing = pricing
)
fun Package.toEntity() = PackageEntity(id = id, name = name, description = description, isActive = isActive)

fun PackageItemEntity.toDomain(serviceName: String = "") = PackageItem(
    id = id, packageId = packageId, serviceId = serviceId, serviceName = serviceName, quantity = quantity, customRate = customRate
)
fun PackageItem.toEntity() = PackageItemEntity(
    id = id, packageId = packageId, serviceId = serviceId, quantity = quantity, customRate = customRate
)

fun PackagePricingEntity.toDomain() = PackagePricing(
    id = id, packageId = packageId, standardPrice = standardPrice, offerPrice = offerPrice,
    costPrice = costPrice, minimumPrice = minimumPrice, maxDiscount = maxDiscount, validFrom = validFrom, validTo = validTo
)
fun PackagePricing.toEntity() = PackagePricingEntity(
    id = id, packageId = packageId, standardPrice = standardPrice, offerPrice = offerPrice,
    costPrice = costPrice, minimumPrice = minimumPrice, maxDiscount = maxDiscount, validFrom = validFrom, validTo = validTo
)

fun QuotationEntity.toDomain(items: List<QuotationItem> = emptyList()) = Quotation(
    id = id, clientId = clientId, projectId = projectId, subject = subject, status = QuotationStatus.fromString(status),
    validUntil = validUntil, subtotal = subtotal, taxTotal = taxTotal, discountTotal = discountTotal,
    grandTotal = grandTotal, approvedAt = approvedAt, createdAt = createdAt, items = items
)
fun Quotation.toEntity() = QuotationEntity(
    id = id, clientId = clientId, projectId = projectId, subject = subject, status = status.name,
    validUntil = validUntil, subtotal = subtotal, taxTotal = taxTotal, discountTotal = discountTotal,
    grandTotal = grandTotal, approvedAt = approvedAt, createdAt = createdAt
)

fun QuotationItemEntity.toDomain() = QuotationItem(
    id = id, quotationId = quotationId, serviceId = serviceId, name = name, description = description,
    hsnSac = hsnSac, quantity = quantity, unit = unit, rate = rate, discountAmount = discountAmount,
    taxRate = taxRate, taxAmount = taxAmount, subtotal = subtotal, grandTotal = grandTotal, sortOrder = sortOrder
)
fun QuotationItem.toEntity(quotationId: Long) = QuotationItemEntity(
    id = id, quotationId = quotationId, serviceId = serviceId, name = name, description = description,
    hsnSac = hsnSac, quantity = quantity, unit = unit, rate = rate, discountAmount = discountAmount,
    taxRate = taxRate, taxAmount = taxAmount, subtotal = subtotal, grandTotal = grandTotal, sortOrder = sortOrder
)

fun InvoiceEntity.toDomain(items: List<InvoiceItem> = emptyList()) = Invoice(
    id = id, clientId = clientId, projectId = projectId, invoiceNumber = invoiceNumber,
    status = InvoiceStatus.fromString(status), dueDate = dueDate, subtotal = subtotal, taxTotal = taxTotal,
    discountTotal = discountTotal, grandTotal = grandTotal, balanceDue = balanceDue, createdAt = createdAt, items = items
)
fun Invoice.toEntity() = InvoiceEntity(
    id = id, clientId = clientId, projectId = projectId, invoiceNumber = invoiceNumber,
    status = status.name, dueDate = dueDate, subtotal = subtotal, taxTotal = taxTotal,
    discountTotal = discountTotal, grandTotal = grandTotal, balanceDue = balanceDue, createdAt = createdAt
)

fun InvoiceItemEntity.toDomain() = InvoiceItem(
    id = id, invoiceId = invoiceId, serviceId = serviceId, name = name, description = description,
    hsnSac = hsnSac, quantity = quantity, unit = unit, rate = rate, discountAmount = discountAmount,
    taxRate = taxRate, taxAmount = taxAmount, subtotal = subtotal, grandTotal = grandTotal, sortOrder = sortOrder
)
fun InvoiceItem.toEntity(invoiceId: Long) = InvoiceItemEntity(
    id = id, invoiceId = invoiceId, serviceId = serviceId, name = name, description = description,
    hsnSac = hsnSac, quantity = quantity, unit = unit, rate = rate, discountAmount = discountAmount,
    taxRate = taxRate, taxAmount = taxAmount, subtotal = subtotal, grandTotal = grandTotal, sortOrder = sortOrder
)

fun PaymentEntity.toDomain() = Payment(
    id = id, clientId = clientId, paymentMethod = paymentMethod, amount = amount, transactionId = transactionId,
    referenceNumber = referenceNumber, paymentProofUri = paymentProofUri, notes = notes, paymentDate = paymentDate, createdAt = createdAt
)
fun Payment.toEntity() = PaymentEntity(
    id = id, clientId = clientId, paymentMethod = paymentMethod, amount = amount, transactionId = transactionId,
    referenceNumber = referenceNumber, paymentProofUri = paymentProofUri, notes = notes, paymentDate = paymentDate, createdAt = createdAt
)

fun PaymentAllocationEntity.toDomain() = PaymentAllocation(
    id = id, paymentId = paymentId, invoiceId = invoiceId, allocatedAmount = allocatedAmount, allocatedAt = allocatedAt
)
fun PaymentAllocation.toEntity() = PaymentAllocationEntity(
    id = id, paymentId = paymentId, invoiceId = invoiceId, allocatedAmount = allocatedAmount, allocatedAt = allocatedAt
)

fun ReceiptEntity.toDomain() = Receipt(
    id = id, paymentId = paymentId, receiptNumber = receiptNumber, pdfUri = pdfUri, createdAt = createdAt
)
fun Receipt.toEntity() = ReceiptEntity(
    id = id, paymentId = paymentId, receiptNumber = receiptNumber, pdfUri = pdfUri, createdAt = createdAt
)
