package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.Serializable

/*
 * The read-only dashboards: GET /api/v1/overview, /payments, /payments/outstanding and /parts, each for the chosen
 * branch and the same numbers as the web pages. Money is integer paise; dates are "YYYY-MM-DD" and times ISO.
 */

@Serializable data class DateRange(val from: String, val to: String)

@Serializable data class BranchRef(val id: String, val name: String)

@Serializable data class AmountCount(val value: Long = 0, val n: Int = 0)

// ---------- GET /api/v1/overview ----------

@Serializable
data class Overview(
    val period: String,
    val range: DateRange,
    val branch: BranchRef,
    val headline: Headline,
    val rating: RatingSummary = RatingSummary(),
    /** The last six months, oldest first. */
    val revenue: List<MonthRevenue> = emptyList(),
    val engineers: List<EngineerRow> = emptyList(),
    /** Null when the person can't view Payments; the web hides the card then. */
    val pending: List<PendingInvoice>? = null,
    /** Null unless the person sees every branch: the activity log is garage-wide. */
    val activity: List<ActivityRow>? = null,
)

@Serializable
data class Headline(
    val revenue: Revenue,
    val activeJobs: ActiveJobs,
    val workshop: Workshop,
    val pending: PendingTotals,
) {
    @Serializable data class Revenue(val value: Long = 0, val invoices: Int = 0)
    @Serializable data class ActiveJobs(val value: Int = 0, val awaitingParts: Int = 0)
    @Serializable data class Workshop(val value: Int = 0, val ready: Int = 0, val byStage: List<StageCount> = emptyList())
    @Serializable data class PendingTotals(val value: Long = 0, val invoices: Int = 0, val overdue: Int = 0)
}

/** stage: checked_in, inspection, estimate, in_service, quality_check or ready_for_delivery. */
@Serializable data class StageCount(val stage: String, val n: Int)

@Serializable data class RatingSummary(val garage: Double? = null, val service: Double? = null, val count: Int = 0)

/** month: "YYYY-MM". */
@Serializable data class MonthRevenue(val month: String, val invoiced: Long = 0, val collected: Long = 0)

@Serializable
data class EngineerRow(
    val staffId: String,
    val name: String,
    val completed: Int = 0,
    val active: Int = 0,
    val turnaroundMinutes: Double? = null,
    val qcAttempts: Int = 0,
    val qcFails: Int = 0,
)

@Serializable
data class PendingInvoice(
    val id: String,
    val number: String? = null,
    val customerName: String,
    val dueDate: String? = null,
    val daysOverdue: Int = 0,
    val due: Long = 0,
)

@Serializable data class ActivityRow(val id: String, val actor: String? = null, val summary: String, val createdAt: String)

/** Periods of GET /api/v1/overview, labelled as on the web. */
enum class OverviewPeriod(val key: String, val label: String) {
    Today("today", "Today"),
    Yesterday("yesterday", "Yesterday"),
    Last7Days("7d", "Last 7 Days"),
    Month("month", "This Month"),
    LastMonth("last_month", "Last Month"),
    Quarter("quarter", "This Quarter"),
    Year("year", "This Financial Year"),
}

// ---------- GET /api/v1/payments ----------

@Serializable
data class PaymentsOverview(
    val period: String,
    val range: DateRange,
    val collected: AmountCount = AmountCount(),
    val today: AmountCount = AmountCount(),
    /** Percent of the period's issued invoices paid, or null with none issued. */
    val rate: Double? = null,
    val issuedValue: Long = 0,
    val pending: AmountCount = AmountCount(),
    val trend: List<MonthAmount> = emptyList(),
    val methods: List<MethodAmount> = emptyList(),
    val recent: List<ReceiptRow> = emptyList(),
)

@Serializable data class MonthAmount(val month: String, val value: Long = 0)

/** method: cash, upi, card, bank_transfer, cheque… */
@Serializable data class MethodAmount(val method: String, val value: Long = 0, val n: Int = 0)

@Serializable
data class ReceiptRow(
    val id: String,
    val receiptNumber: String? = null,
    val method: String,
    val amount: Long,
    val receivedAt: String,
    val customerName: String,
    val invoices: List<String> = emptyList(),
)

/** Periods of GET /api/v1/payments, labelled as on the web. */
enum class PaymentsPeriod(val key: String, val label: String) {
    Month("month", "This Month"),
    LastMonth("last_month", "Last Month"),
    FinancialYear("fy", "This Financial Year"),
}

// ---------- GET /api/v1/payments/outstanding ----------

@Serializable
data class OutstandingPage(
    val rows: List<OutstandingRow>,
    val total: Int,
    val ageing: List<AgeingBucket> = emptyList(),
    val page: Int = 1,
    val size: Int = 25,
)

@Serializable
data class OutstandingRow(
    val id: String,
    val number: String? = null,
    val customerName: String,
    val vehicle: String? = null,
    val registrationNo: String? = null,
    val dueDate: String? = null,
    /** Days past the due date; 0 or less when not yet due. */
    val daysOverdue: Int = 0,
    val bucket: String,
    val total: Long = 0,
    val amountPaid: Long = 0,
    val due: Long = 0,
    val payLater: Boolean = false,
)

@Serializable data class AgeingBucket(val bucket: String, val value: Long = 0, val n: Int = 0)

/** Age buckets of GET /api/v1/payments/outstanding, labelled as on the web. */
enum class AgeBucket(val key: String, val label: String) {
    Upto30("0-30", "0–30 Days"),
    Upto60("31-60", "31–60 Days"),
    Upto90("61-90", "61–90 Days"),
    Over90("90+", "90+ Days"),
}

// ---------- GET /api/v1/parts ----------

@Serializable
data class PartsPage(
    val rows: List<PartRow>,
    val total: Int,
    val categories: List<String> = emptyList(),
    val page: Int = 1,
    val size: Int = 25,
    /**
     * false: the garage doesn't count stock (Settings → Inventory). Rows then carry only [PartRow.inStock] /
     * [PartRow.status]; never show a quantity. Older servers don't send it: they always count.
     */
    val trackQuantity: Boolean = true,
)

@Serializable
data class PartRow(
    val id: String,
    val name: String,
    val partNumber: String,
    val category: String? = null,
    val brand: String? = null,
    val unit: String,
    /** Paise. */
    val sellingPrice: Long = 0,
    /** Quantities are numeric strings ("4.000"). */
    val onHand: String = "0",
    val available: String = "0",
    val reorderLevel: String? = null,
    val isUniversal: Boolean = false,
    val models: List<String> = emptyList(),
    /** in_stock, low_stock or out_of_stock, from the server. Older servers don't send it. */
    val status: String? = null,
    /** The server's in-stock flag; the only stock fact when the garage doesn't track quantity. */
    val inStock: Boolean? = null,
) {
    /** [inStock], or for older servers anything available. */
    val isInStock: Boolean get() = inStock ?: ((available.toDoubleOrNull() ?: 0.0) > 0.0)

    /**
     * in_stock, low_stock or out_of_stock: the server's [status], else by the web's rule: nothing available, at or
     * under the reorder level, or more.
     */
    val stockStatus: String
        get() {
            status?.let { return it }
            val have = available.toDoubleOrNull() ?: 0.0
            val reorder = reorderLevel?.toDoubleOrNull() ?: 0.0
            return when {
                have <= 0.0 -> "out_of_stock"
                have <= reorder -> "low_stock"
                else -> "in_stock"
            }
        }
}

/** Stock filters of GET /api/v1/parts. */
enum class StockFilter(val key: String, val label: String) {
    InStock("in_stock", "In Stock"),
    LowStock("low_stock", "Low Stock"),
    OutOfStock("out_of_stock", "Out of Stock"),
}

/**
 * POST /api/v1/parts: the web's Add Part form, cut to what the phone asks. Amounts are rupees and quantities as
 * typed (the server checks them); [taxRate] is in basis points; a blank [partNumber] is numbered by the server.
 * Added as universal: linking the models a part fits stays on the web.
 */
@Serializable
data class CreatePartBody(
    val name: String,
    val partNumber: String,
    val type: String,
    val unit: String,
    val taxRate: String,
    val sellingPrice: String,
    val purchasePrice: String,
    val openingStock: String,
    // No defaults: the client leaves default values out of the JSON, and the server needs every field.
    val isUniversal: Boolean,
    val modelIds: List<String>,
) {
    companion object {
        fun universal(name: String, partNumber: String, type: String, unit: String, taxRate: String, sellingPrice: String, purchasePrice: String, openingStock: String) =
            CreatePartBody(name.trim(), partNumber.trim(), type, unit, taxRate, sellingPrice.trim(), purchasePrice.trim(), openingStock.trim(), isUniversal = true, modelIds = emptyList())
    }
}

@Serializable
data class CreatedPart(val id: String)

/** The part types and units the web's Add Part form offers. */
val PART_TYPES: List<Pair<String, String>> = listOf("part" to "Part", "consumable" to "Consumable", "tool" to "Tool", "other" to "Other")
val PART_UNITS: List<String> = listOf("nos", "litre", "can", "set", "pair")

