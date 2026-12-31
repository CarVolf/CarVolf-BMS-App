package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.AttendanceQr
import com.carvolf.carvolfbms.shared.api.LastTab
import com.carvolf.carvolfbms.shared.api.Me
import com.carvolf.carvolfbms.shared.api.Place
import com.carvolf.carvolfbms.shared.api.Staff
import com.carvolf.carvolfbms.shared.api.StaffStatusFilter
import com.carvolf.carvolfbms.shared.api.User
import com.carvolf.carvolfbms.shared.api.canRetryCheck
import com.carvolf.carvolfbms.shared.api.lastTab
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import com.carvolf.carvolfbms.shared.format.monthLabel
import com.carvolf.carvolfbms.shared.format.shiftMonth
import com.carvolf.carvolfbms.shared.format.weekdayLabel
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StaffAttendanceTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = InMemorySessionStore().apply { saveToken("t.s") }
    private fun api(engine: MockEngine) = ApiClient(ApiConfig("https://garage.example"), session, engine)

    private fun me(roleKey: String?, modules: String, permissions: String = "{}") = Me(
        user = User("u1", "Ravi Patil", "ravi@example.test"),
        staff = roleKey?.let { Staff("s1", "Ravi Patil", it, it) },
        access = Json.parseToJsonElement("""{"modules":[$modules],"permissions":$permissions}""").jsonObject,
    )

    @Test
    fun garageAdminsGetStaffAndEveryoneElseAttendance() {
        val both = "\"staff\",\"attendance\""
        assertEquals(LastTab.Staff, me("garage_admin", both, """{"staff":["view"]}""").lastTab)
        assertEquals(LastTab.Staff, me("owner", both).lastTab)
        // Attendance is self-service: it needs no right, and a manager who may view staff still gets it.
        assertEquals(LastTab.Attendance, me("technician", both).lastTab)
        assertEquals(LastTab.Attendance, me("manager", both, """{"staff":["view"],"attendance":["view"]}""").lastTab)
    }

    @Test
    fun keepsProfileWhenTheGarageHasNeither() {
        assertEquals(LastTab.Profile, me("technician", "\"staff\"").lastTab)
        assertEquals(LastTab.Profile, me("garage_admin", "", """{"staff":["view"]}""").lastTab)
        assertEquals(LastTab.Attendance, me("garage_admin", "\"attendance\"").lastTab)
        assertEquals(LastTab.Profile, me(null, "\"attendance\"").lastTab)
    }

    @Test
    fun readsTheCodeFromThePosterOrTyping() {
        assertEquals("ABCD2345", AttendanceQr.codeFrom("https://garage.carvolf.com/attendance/me?code=ABCD2345"))
        assertEquals("ABCD2345", AttendanceQr.codeFrom("http://localhost:3000/attendance/me?x=1&code=abcd2345#top"))
        assertEquals("ABCD2345", AttendanceQr.codeFrom("  abcd2345\n"))
        assertNull(AttendanceQr.codeFrom("https://garage.carvolf.com/attendance/me"))
        assertNull(AttendanceQr.codeFrom("https://garage.carvolf.com/delivery/gate?token=Zm9vYmFyYmF6cXV4cXV1eA"))
        assertNull(AttendanceQr.codeFrom("ABC"))
        assertNull(AttendanceQr.codeFrom(""))
    }

    @Test
    fun readsAMonthAndHidesDaysWithNothingToSay() = runTest {
        val engine = MockEngine { request ->
            assertEquals("/api/v1/attendance/me", request.url.encodedPath)
            assertEquals("2026-12", request.url.parameters["month"])
            respond(
                """{"data":{"name":"Ravi Patil","employeeCode":"EMP-1","month":"2026-12",
                "today":{"day":"2026-12-03","kind":"late","holiday":null,"leaveType":null,"shift":"9:00 AM – 6:00 PM","checkIn":"2026-12-03T04:00:00.000Z","checkOut":null,"workedMinutes":95,"lateMinutes":30,"next":"out","requireQr":true,"requireLocation":false,"qrReady":true},
                "days":[{"day":"2026-12-01","kind":"not_employed","checkIn":null,"checkOut":null,"workedMinutes":null,"lateMinutes":0,"overtimeMinutes":0},
                {"day":"2026-12-02","kind":"half_day","leaveType":"casual","checkIn":null,"checkOut":null,"workedMinutes":null,"lateMinutes":0,"overtimeMinutes":0},
                {"day":"2026-12-03","kind":"late","checkIn":"2026-12-03T04:00:00.000Z","checkOut":null,"workedMinutes":null,"lateMinutes":30,"overtimeMinutes":0},
                {"day":"2026-12-04","kind":"open","checkIn":null,"checkOut":null,"workedMinutes":null,"lateMinutes":0,"overtimeMinutes":0},
                {"day":"2026-12-06","kind":"week_off","checkIn":null,"checkOut":null,"workedMinutes":null,"lateMinutes":0,"overtimeMinutes":0}],
                "summary":{"present":1,"late":1,"halfDay":1,"absent":0,"leave":0.5,"overtimeMinutes":0,"percent":75}}}""",
                HttpStatusCode.OK,
                jsonHeaders,
            )
        }
        val month = api(engine).myAttendance("2026-12")
        assertEquals(listOf("2026-12-03", "2026-12-02"), month.shownDays.map { it.day })
        assertEquals(0.5, month.summary.leave)
        assertTrue(month.today.canCheck)
        assertFalse(month.today.copy(qrReady = false).canCheck)
        assertTrue(month.today.copy(qrReady = false, requireQr = false).canCheck)
        assertFalse(month.today.copy(next = "on_leave").canCheck)
    }

    @Test
    fun sendsOnlyWhatTheGarageAsksFor() = runTest {
        val sent = mutableListOf<String>()
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            sent += request.url.encodedPath.substringAfterLast('/') + " " + request.body.toByteArray().decodeToString()
            respond("""{"data":null,"message":"Ravi Patil checked in at 9:05 AM."}""", HttpStatusCode.OK, jsonHeaders)
        }
        assertEquals("Ravi Patil checked in at 9:05 AM.", api(engine).checkIn("ABCD2345", null))
        api(engine).checkOut(null, Place(18.5, 73.75))
        assertEquals(listOf("""check-in {"code":"ABCD2345"}""", """check-out {"latitude":18.5,"longitude":73.75}"""), sent)
    }

    @Test
    fun aWrongCodeNamesTheField() = runTest {
        val engine = MockEngine {
            respond("""{"error":{"code":"validation_failed","message":"That code doesn't match.","fieldErrors":{"code":["That code doesn't match."]}}}""", HttpStatusCode.UnprocessableEntity, jsonHeaders)
        }
        val e = assertFailsWith<ApiException> { api(engine).checkIn("WRONG234", null) }
        assertEquals(listOf("That code doesn't match."), e.fieldErrors["code"])
    }

    @Test
    fun onlyAWrongCodeOrPlaceCanBeSentAgain() {
        fun refused(status: Int, code: String, vararg fields: String) = ApiException(status, code, "No.", fields.associateWith { listOf("No.") }).canRetryCheck
        assertTrue(refused(422, "validation_failed", "code"))
        assertTrue(refused(422, "validation_failed", "location"))
        // The first try may have been recorded: sending again could check the person out.
        assertFalse(refused(0, ApiException.NETWORK))
        assertFalse(refused(200, ApiException.UNEXPECTED))
        assertFalse(refused(409, "rejected"))
        assertFalse(refused(429, "rate_limited"))
        assertFalse(refused(500, "internal"))
    }

    @Test
    fun searchesStaffInTheBodyNotTheUrl() = runTest {
        val seen = mutableListOf<String>()
        val engine = MockEngine { request ->
            seen += "${request.method.value} ${request.url.encodedPathAndQuery} ${request.body.toByteArray().decodeToString()}".trim()
            respond(
                """{"data":{"rows":[{"id":"s1","name":"Ravi Patil","employeeCode":"EMP-1","roleName":"Technician","designation":null,"department":null,"phone":"+919811111101","branches":null,"status":"active"}],"total":1,"page":1,"size":50}}""",
                HttpStatusCode.OK,
                jsonHeaders,
            )
        }
        assertEquals("Technician", api(engine).staff(status = StaffStatusFilter.Active).rows.single().roleName)
        api(engine).staff(" ravi ")
        assertEquals(listOf("GET /api/v1/staff?status=active&page=1&size=50", """POST /api/v1/staff/search {"q":"ravi","size":50}"""), seen)
    }

    @Test
    fun movesAndNamesMonths() {
        assertEquals("2027-01", shiftMonth("2026-12", 1))
        assertEquals("2025-12", shiftMonth("2026-01", -1))
        assertEquals("December 2026", monthLabel("2026-12"))
        assertEquals("Thu, 31 Dec", weekdayLabel("2026-12-31"))
    }
}
