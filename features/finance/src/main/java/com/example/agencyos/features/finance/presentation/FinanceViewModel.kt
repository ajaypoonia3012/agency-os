package com.example.agencyos.features.finance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.agencyos.core.common.result.Result
import com.example.agencyos.features.finance.domain.model.*
import com.example.agencyos.features.finance.domain.repository.FinanceRepository
import com.example.agencyos.features.finance.domain.usecase.ApplyCatalogPackageUseCase
import com.example.agencyos.features.finance.domain.usecase.CalculateInvoiceUseCase
import com.example.agencyos.features.finance.domain.usecase.ConvertQuotationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class FinanceViewModel @Inject constructor(
    private val repository: FinanceRepository,
    private val calculateInvoiceUseCase: CalculateInvoiceUseCase,
    private val applyCatalogPackageUseCase: ApplyCatalogPackageUseCase,
    private val convertQuotationUseCase: ConvertQuotationUseCase
) : ViewModel() {

    private val _quotationsState = MutableStateFlow<List<Quotation>>(emptyList())
    val quotationsState: StateFlow<List<Quotation>> = _quotationsState.asStateFlow()

    private val _invoicesState = MutableStateFlow<List<Invoice>>(emptyList())
    val invoicesState: StateFlow<List<Invoice>> = _invoicesState.asStateFlow()

    private val _paymentsState = MutableStateFlow<List<Payment>>(emptyList())
    val paymentsState: StateFlow<List<Payment>> = _paymentsState.asStateFlow()

    private val _categoriesState = MutableStateFlow<List<ServiceCategory>>(emptyList())
    val categoriesState: StateFlow<List<ServiceCategory>> = _categoriesState.asStateFlow()

    private val _servicesState = MutableStateFlow<List<Service>>(emptyList())
    val servicesState: StateFlow<List<Service>> = _servicesState.asStateFlow()

    private val _packagesState = MutableStateFlow<List<Package>>(emptyList())
    val packagesState: StateFlow<List<Package>> = _packagesState.asStateFlow()

    private val _financialSummaryState = MutableStateFlow<FinancialSummary>(FinancialSummary())
    val financialSummaryState: StateFlow<FinancialSummary> = _financialSummaryState.asStateFlow()

    private var activeClientId: Long? = null
    private var activeProjectId: Long? = null

    fun loadClientFinance(clientId: Long) {
        activeClientId = clientId
        viewModelScope.launch {
            repository.getQuotationsForClient(clientId).collectLatest {
                _quotationsState.value = it
            }
        }
        viewModelScope.launch {
            repository.getInvoicesForClient(clientId).collectLatest {
                _invoicesState.value = it
            }
        }
        viewModelScope.launch {
            repository.getPaymentsForClient(clientId).collectLatest {
                _paymentsState.value = it
            }
        }
    }

    fun loadProjectFinance(projectId: Long) {
        activeProjectId = projectId
        viewModelScope.launch {
            repository.getInvoicesForProject(projectId).collectLatest {
                _invoicesState.value = it
            }
        }
    }

    fun loadCatalog() {
        viewModelScope.launch {
            repository.getCategories().collectLatest {
                _categoriesState.value = it
            }
        }
        viewModelScope.launch {
            repository.getAllServices().collectLatest {
                _servicesState.value = it
            }
        }
        viewModelScope.launch {
            repository.getPackages().collectLatest {
                _packagesState.value = it
            }
        }
    }

    fun loadDashboard() {
        viewModelScope.launch {
            repository.getFinancialSummary().collectLatest {
                _financialSummaryState.value = it
            }
        }
    }

    fun createQuotation(clientId: Long, subject: String, items: List<QuotationItem>) {
        viewModelScope.launch {
            val calcSub = items.sumOf { it.rate * it.quantity - it.discountAmount }
            val calcTax = items.sumOf { (it.rate * it.quantity - it.discountAmount) * (it.taxRate / 100.0) }
            val quotation = Quotation(
                clientId = clientId,
                projectId = activeProjectId,
                subject = subject,
                status = QuotationStatus.DRAFT,
                validUntil = System.currentTimeMillis() + 86400000 * 30, // 30 days valid
                subtotal = calcSub,
                taxTotal = calcTax,
                grandTotal = Math.round(calcSub + calcTax).toDouble()
            )
            repository.saveQuotation(quotation, items)
            loadClientFinance(clientId)
        }
    }

    fun createInvoice(clientId: Long, items: List<InvoiceItem>) {
        viewModelScope.launch {
            val calc = calculateInvoiceUseCase(items)
            val nextNumber = repository.getNextSequenceNumber("INVOICE", "INV-${System.currentTimeMillis()}-")
            val invoice = Invoice(
                clientId = clientId,
                projectId = activeProjectId,
                invoiceNumber = nextNumber,
                status = InvoiceStatus.DRAFT,
                dueDate = System.currentTimeMillis() + 86400000 * 7,
                subtotal = calc.subtotal,
                taxTotal = calc.taxTotal,
                grandTotal = calc.grandTotal,
                balanceDue = calc.grandTotal
            )
            repository.saveInvoice(invoice, items)
            loadClientFinance(clientId)
        }
    }

    fun recordPayment(clientId: Long, method: String, amount: Double, refNum: String?) {
        viewModelScope.launch {
            val payment = Payment(
                clientId = clientId,
                paymentMethod = method,
                amount = amount,
                transactionId = "TXN-${System.currentTimeMillis()}",
                referenceNumber = refNum,
                paymentProofUri = null,
                notes = "Received collection"
            )
            
            // Allocate to open invoices
            val openInvoices = _invoicesState.value.filter { it.balanceDue > 0.0 }.sortedBy { it.dueDate }
            var remainingAmt = amount
            val allocations = mutableListOf<PaymentAllocation>()
            
            for (inv in openInvoices) {
                if (remainingAmt <= 0.0) break
                val alloc = Math.min(inv.balanceDue, remainingAmt)
                allocations.add(PaymentAllocation(paymentId = 0L, invoiceId = inv.id, allocatedAmount = alloc))
                remainingAmt -= alloc
            }
            
            repository.savePayment(payment, allocations)
            loadClientFinance(clientId)
        }
    }

    fun convertQuotationToInvoice(clientId: Long, quotationId: Long) {
        viewModelScope.launch {
            val result = convertQuotationUseCase(quotationId)
            if (result is Result.Success) {
                loadClientFinance(clientId)
            }
        }
    }

    fun applyPackageToInvoice(packageId: Long, onItemsLoaded: (List<InvoiceItem>) -> Unit) {
        viewModelScope.launch {
            val result = applyCatalogPackageUseCase(packageId)
            if (result is Result.Success) {
                onItemsLoaded(result.data)
            }
        }
    }
}
