package com.carvolf.carvolfbms.app.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.carvolf.carvolfbms.app.ui.Loader
import com.carvolf.carvolfbms.app.ui.followBranch
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.AttendanceQr
import com.carvolf.carvolfbms.shared.api.MyAttendance
import com.carvolf.carvolfbms.shared.api.Place
import com.carvolf.carvolfbms.shared.api.canRetryCheck
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.format.shiftMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Checking in or out: whether it is running, and how the last try ended. */
data class CheckState(
    val busy: Boolean = false,
    /** Busy with the phone's location, before anything is sent. */
    val locating: Boolean = false,
    /** Checking out, not in: fixed when the person starts, whatever the day looks like by the time it is sent. */
    val out: Boolean = false,
    /** The code sheet is open. */
    val scanning: Boolean = false,
    /** What went wrong with the code, shown on its field. */
    val codeError: String? = null,
    val error: String? = null,
    /** The server's confirmation, such as "Ravi Patil checked in at 9:05 AM." */
    val done: String? = null,
)

/**
 * The Attendance tab, as the web's My Attendance: the signed-in person's own month, and checking in and out. The
 * garage's settings decide whether the poster's code and the phone's location are needed; the server checks both.
 */
class AttendanceViewModel(private val api: ApiClient, auth: AuthRepository) : ViewModel() {
    private val loader = Loader<MyAttendance>(viewModelScope)
    val attendance = loader.state

    private val _check = MutableStateFlow(CheckState())
    val check: StateFlow<CheckState> = _check

    /** Null follows the current month, so a new month shows by itself. */
    private var month: String? = null
    /** The code waiting for the phone's location. */
    private var pendingCode: String? = null
    /** The last QR read, so one held in front of the camera isn't sent again and again: tries are limited. */
    private var lastScanned: String? = null

    init {
        viewModelScope.followBranch(auth) { first ->
            month = null
            _check.value = CheckState()
            load(clear = !first)
        }
    }

    fun refresh() = load(refreshing = true)

    /** Back on the tab: the day may have changed, or a manager may have marked it. */
    fun reloadQuietly() {
        val now = attendance.value
        if (now.data != null && !now.loading && !now.refreshing && !_check.value.busy) load()
    }

    fun showMonth(by: Int) {
        val data = attendance.value.data ?: return
        val current = data.today.day.take(7)
        val next = shiftMonth(data.month, by)
        if (next > current) return
        month = next.takeIf { it != current }
        load()
    }

    /** Starts a check-in, or a check-out when already checked in; [scan] opens the code sheet. */
    fun start(scan: Boolean) {
        val today = attendance.value.data?.today ?: return
        lastScanned = null
        pendingCode = null
        _check.value = CheckState(out = today.next == "out", scanning = scan)
    }

    /** The sheet is gone. A check already sent carries on, and says how it went on the screen below. */
    fun closeScanner() = _check.update { it.copy(scanning = false, codeError = null, error = null) }

    /**
     * Text from a QR the camera saw: the code to send, or null when there is nothing to do. The same QR is taken once;
     * after a refusal the person tries again with the button, with the code filled in.
     */
    fun onScanned(text: String): String? {
        val s = _check.value
        if (!s.scanning || s.busy || text == lastScanned) return null
        lastScanned = text
        val code = AttendanceQr.codeFrom(text)
        _check.update { it.copy(codeError = null, error = if (code == null) "That isn't the garage's attendance QR. Scan the poster at the entrance." else null) }
        pendingCode = code
        return code
    }

    /** The code as typed. True when it can be sent. */
    fun useCode(text: String): Boolean {
        val code = AttendanceQr.codeFrom(text)
        _check.update { it.copy(codeError = if (code == null) "Enter the code printed under the QR, such as ABCD2345." else null, error = null) }
        pendingCode = code
        return code != null
    }

    /** The phone's location is being read; [failed] ends that with the reason, [stopLocating] without one. */
    fun locating() = _check.update { it.copy(busy = true, locating = true, codeError = null, error = null, done = null) }
    fun failed(message: String) = _check.update { it.copy(busy = false, locating = false, error = message) }

    /** The screen went away while the location was being read, so no answer will come. */
    fun stopLocating() {
        if (_check.value.locating) _check.update { it.copy(busy = false, locating = false) }
    }

    /** Sends what [start] began. Never retried here. */
    fun submit(place: Place? = null) {
        val out = _check.value.out
        val code = pendingCode
        _check.update { it.copy(busy = true, locating = false, codeError = null, error = null, done = null) }
        viewModelScope.launch {
            try {
                val message = if (out) api.checkOut(code, place) else api.checkIn(code, place)
                _check.value = CheckState(done = message ?: if (out) "Checked out." else "Checked in.")
                pendingCode = null
            } catch (e: ApiException) {
                val aboutCode = e.fieldErrors["code"]?.firstOrNull()
                val message = aboutCode ?: e.fieldErrors["location"]?.firstOrNull() ?: e.message
                // On the code's field while the sheet is open, otherwise on the screen.
                _check.update {
                    if (it.scanning && aboutCode != null) it.copy(busy = false, codeError = message)
                    else it.copy(busy = false, error = message, scanning = it.scanning && e.canRetryCheck)
                }
            }
            // After an error too: a lost answer may still have been recorded, and the button must match.
            month = null
            load()
        }
    }

    private fun load(refreshing: Boolean = false, clear: Boolean = false) {
        val wanted = month
        loader.load(refreshing, clear) { api.myAttendance(wanted) }
    }
}
