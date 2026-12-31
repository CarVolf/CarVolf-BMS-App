package com.carvolf.carvolfbms.shared.api

import kotlinx.serialization.Serializable

/**
 * Today on GET /api/v1/attendance/me. [next] is what the button does: in, out, done (checked out) or on_leave.
 * [requireQr] and [requireLocation] are what the garage asks for at check-in; [qrReady] is false until the garage has
 * made its QR code. Times are ISO instants, [workedMinutes] counts up to now while still checked in.
 */
@Serializable
data class AttendanceToday(
    val day: String,
    val kind: String,
    val holiday: String? = null,
    val leaveType: String? = null,
    val shift: String,
    val checkIn: String? = null,
    val checkOut: String? = null,
    val workedMinutes: Int? = null,
    val lateMinutes: Int = 0,
    val next: String,
    val requireQr: Boolean = false,
    val requireLocation: Boolean = false,
    val qrReady: Boolean = true,
) {
    val canCheck: Boolean get() = (next == "in" || next == "out") && !(requireQr && !qrReady)
}

/** One day of the month. [kind]: present, late, overtime, half_day, absent, leave, week_off, holiday, open or not_employed. */
@Serializable
data class AttendanceDay(
    val day: String,
    val kind: String,
    val holiday: String? = null,
    val leaveType: String? = null,
    val checkIn: String? = null,
    val checkOut: String? = null,
    val workedMinutes: Int? = null,
    val lateMinutes: Int = 0,
    val overtimeMinutes: Int = 0,
)

/** The month's totals; a half day of leave counts 0.5. */
@Serializable
data class AttendanceSummary(
    val present: Int = 0,
    val late: Int = 0,
    val halfDay: Int = 0,
    val absent: Int = 0,
    val leave: Double = 0.0,
    val overtimeMinutes: Int = 0,
    val percent: Int = 0,
)

/** GET /api/v1/attendance/me: the signed-in person's own month ("YYYY-MM") and today's check-in. */
@Serializable
data class MyAttendance(
    val name: String,
    val employeeCode: String,
    val month: String,
    val today: AttendanceToday,
    val days: List<AttendanceDay>,
    val summary: AttendanceSummary = AttendanceSummary(),
) {
    /** The days to list: up to today, newest first, without days that have nothing to say yet. */
    val shownDays: List<AttendanceDay>
        get() = days.filter { it.day <= today.day && it.kind != "open" && it.kind != "not_employed" }.asReversed()
}

/** Where the phone is, sent only when the garage asks for it. The server keeps the distance, not the place. */
data class Place(val latitude: Double, val longitude: Double)

@Serializable
internal data class SelfCheckBody(val code: String? = null, val latitude: Double? = null, val longitude: Double? = null)

/**
 * A refused check-in or check-out the person can put right and send again: a wrong code or the wrong place. After
 * anything else (no answer, already checked in, too many tries) the day may have changed, so they start over from what
 * the server now says; sending again blindly could check out someone who has just checked in.
 */
val ApiException.canRetryCheck: Boolean get() = status == 422 && ("code" in fieldErrors || "location" in fieldErrors)

/** Reading the garage's attendance QR poster. */
object AttendanceQr {
    private val CODE = Regex("^[A-Z0-9]{6,12}$")
    private val CODE_PARAM = Regex("[?&]code=([^&#]+)")

    /**
     * The poster's code in what the camera saw or a person typed: the QR holds `https://…/attendance/me?code=ABCD2345`,
     * and the code is printed under it. Null for anything else, such as a gate pass.
     */
    fun codeFrom(text: String): String? {
        val trimmed = text.trim()
        val raw = if (trimmed.contains("/attendance/me")) CODE_PARAM.find(trimmed)?.groupValues?.get(1) ?: return null else trimmed
        return raw.uppercase().takeIf { CODE.matches(it) }
    }
}
