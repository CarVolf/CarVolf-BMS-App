package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.Serializable

/** One row of GET /api/v1/deliveries: a vehicle at Ready for Delivery with its bill cleared. */
@Serializable
data class DeliveryRow(
    val jobId: String,
    val jobNumber: String,
    val customerName: String,
    val vehicle: String,
    val registrationNo: String,
    val woNumber: String? = null,
    /** paid, partial, unpaid, pay_later or not_issued. */
    val bill: String,
    /** Paise still due on the issued invoice. */
    val balance: Long? = null,
    /** ready, gate_pass_issued or delivered. */
    val status: String,
    val gatePassNumber: String? = null,
    val readyAt: String? = null,
    val deliveredAt: String? = null,
)

@Serializable
data class DeliveryCounts(val ready: Int = 0, val gate_pass_issued: Int = 0)

@Serializable
data class DeliveryPage(
    val rows: List<DeliveryRow>,
    val total: Int,
    val counts: DeliveryCounts = DeliveryCounts(),
    val page: Int = 1,
    val size: Int = 25,
)

/** Tabs of GET /api/v1/deliveries, as on the web's Delivery list. */
enum class DeliveryTab(val key: String) { GatePassIssued("gate_pass_issued"), Ready("ready"), All("all") }

/**
 * POST /api/v1/gate-passes/lookup: who may take which vehicle. [state] is active, used, revoked or
 * not_ready; only an active pass can be released. The scan token is never returned.
 */
@Serializable
data class GatePassLookup(
    val id: String,
    val number: String,
    val state: String,
    val jobId: String,
    val jobNumber: String,
    val vehicle: String,
    val registrationNo: String,
    val colour: String? = null,
    val customerName: String,
    val receiverName: String,
    val receiverPhone: String,
    /** owner, family, driver, company_representative or other. */
    val relation: String,
    val idProofType: String? = null,
    val idProofLast4: String? = null,
    val issuedAt: String,
    val verifiedAt: String? = null,
    val otpExpiresAt: String,
    val otpAttemptsLeft: Int = 0,
    val otpLocked: Boolean = false,
) {
    val isActive: Boolean get() = state == "active"
}

/**
 * The gate's answer to a release. A refusal (used, revoked, expired, locked, mismatch, not_ready,
 * unpaid, not_found) comes back as [released] false with a [message] to show, not as an error.
 */
@Serializable
data class GateOutcome(
    val released: Boolean,
    val number: String? = null,
    val jobId: String? = null,
    val jobNumber: String? = null,
    /** scan or otp, when released. */
    val method: String? = null,
    val reason: String? = null,
    val message: String? = null,
    val attemptsLeft: Int? = null,
)

@Serializable
internal data class TokenBody(val token: String)

@Serializable
internal data class NumberBody(val number: String)

@Serializable
internal data class OtpBody(val otp: String)

/** Reading what the camera saw on a printed gate pass. */
object GatePassQr {
    private val TOKEN = Regex("^[A-Za-z0-9_-]{20,100}$")
    private val TOKEN_PARAM = Regex("[?&]token=([^&#]+)")

    /**
     * The scan token in a QR's text: the printed pass encodes `https://…/delivery/gate?token=…`; a bare
     * token is accepted too. Null for anything else (a different QR, a pass number).
     */
    fun tokenFrom(text: String): String? {
        val trimmed = text.trim()
        if (TOKEN.matches(trimmed)) return trimmed
        if (!trimmed.contains("/delivery/gate")) return null
        val raw = TOKEN_PARAM.find(trimmed)?.groupValues?.get(1) ?: return null
        val decoded = raw.replace("%2D", "-", ignoreCase = true).replace("%5F", "_", ignoreCase = true)
        return decoded.takeIf { TOKEN.matches(it) }
    }

    /** Gate pass numbers as printed, e.g. GP-0077 (the prefix can change per garage). */
    private val NUMBER = Regex("^[A-Z0-9]{1,6}-\\d{4,6}$")

    fun normaliseNumber(text: String): String = text.trim().uppercase()

    fun isPassNumber(text: String): Boolean = NUMBER.matches(normaliseNumber(text))

    fun isOtp(text: String): Boolean = text.length == 6 && text.all { it in '0'..'9' }
}
