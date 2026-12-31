package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.DeliveryTab
import com.carvolf.carvolfbms.shared.api.GATE_UNCONFIRMED
import com.carvolf.carvolfbms.shared.api.GatePassQr
import com.carvolf.carvolfbms.shared.api.deliverByScan
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GatePassApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val token = "Zm9vYmFyYmF6cXV4cXV1eGNvcmdlZ3JhdWx0Z2FyYnk"
    private val session = InMemorySessionStore().apply { saveToken("t.s") }

    private val lookupJson = """{"data":{"id":"p1","number":"GP-0077","state":"active","jobId":"j1","jobNumber":"CVG001_J0214",
        "vehicle":"Maruti Swift","registrationNo":"MH 12 AB 3456","colour":"White","customerName":"Priya Kulkarni",
        "receiverName":"Amit Kulkarni","receiverPhone":"+919822012345","relation":"family","idProofType":"driving_licence",
        "idProofLast4":"4321","issuedAt":"2027-01-02T09:00:00.000Z","verifiedAt":null,"otpExpiresAt":"2027-01-02T21:00:00.000Z",
        "otpAttemptsLeft":3,"otpLocked":false}}"""

    @Test
    fun listsDeliveriesForATab() = runTest {
        val engine = MockEngine { request ->
            assertEquals("/api/v1/deliveries", request.url.encodedPath)
            assertEquals("all", request.url.parameters["tab"])
            assertEquals("Bearer t.s", request.headers[HttpHeaders.Authorization])
            respond(
                """{"data":{"rows":[{"jobId":"j1","jobNumber":"CVG001_J0214","customerName":"Priya","vehicle":"Maruti Swift","registrationNo":"MH 12 AB 3456","woNumber":null,"bill":"paid","balance":0,"status":"gate_pass_issued","gatePassNumber":"GP-0077","readyAt":"2027-01-02T08:00:00.000Z","deliveredAt":null}],"total":1,"counts":{"ready":0,"gate_pass_issued":1},"page":1,"size":50}}""",
                HttpStatusCode.OK,
                jsonHeaders,
            )
        }
        val page = ApiClient(ApiConfig("https://garage.example"), session, engine).deliveries(DeliveryTab.All)
        assertEquals("GP-0077", page.rows.single().gatePassNumber)
        assertEquals(1, page.counts.gate_pass_issued)
    }

    @Test
    fun looksUpByTokenInTheBodyNotTheUrl() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/gate-passes/lookup", request.url.encodedPath)
            assertFalse(request.url.toString().contains(token))
            assertEquals("""{"token":"$token"}""", request.body.toByteArray().decodeToString())
            respond(lookupJson, HttpStatusCode.OK, jsonHeaders)
        }
        val pass = ApiClient(ApiConfig("https://garage.example"), session, engine).gatePassByToken(token)
        assertTrue(pass.isActive)
        assertEquals("Amit Kulkarni", pass.receiverName)
        assertEquals(3, pass.otpAttemptsLeft)
    }

    @Test
    fun looksUpByNumberUppercased() = runTest {
        val engine = MockEngine { request ->
            assertEquals("""{"number":"GP-0077"}""", request.body.toByteArray().decodeToString())
            respond(lookupJson, HttpStatusCode.OK, jsonHeaders)
        }
        ApiClient(ApiConfig("https://garage.example"), session, engine).gatePassByNumber(" gp-0077 ")
    }

    @Test
    fun unknownPassIsANotFoundError() = runTest {
        val engine = MockEngine {
            respond("""{"error":{"code":"not_found","message":"No gate pass GP-0099 at this garage. Check the number on the pass."}}""", HttpStatusCode.NotFound, jsonHeaders)
        }
        val e = assertFailsWith<ApiException> { ApiClient(ApiConfig("https://garage.example"), session, engine).gatePassByNumber("GP-0099") }
        assertEquals("not_found", e.code)
        assertEquals("No gate pass GP-0099 at this garage. Check the number on the pass.", e.message)
    }

    @Test
    fun readsAReleaseAndARefusal() = runTest {
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/gate-passes/verify-scan" -> respond(
                    """{"data":{"released":true,"number":"GP-0077","jobId":"j1","jobNumber":"CVG001_J0214","method":"scan"}}""",
                    HttpStatusCode.OK,
                    jsonHeaders,
                )
                "/api/v1/gate-passes/p1/verify-otp" -> {
                    assertEquals("""{"otp":"123456"}""", request.body.toByteArray().decodeToString())
                    respond("""{"data":{"released":false,"reason":"mismatch","message":"Wrong OTP. 2 attempts left.","attemptsLeft":2}}""", HttpStatusCode.OK, jsonHeaders)
                }
                else -> error("Unexpected ${request.url}")
            }
        }
        val api = ApiClient(ApiConfig("https://garage.example"), session, engine)
        val released = api.verifyGateScan(token)
        assertTrue(released.released)
        assertEquals("scan", released.method)
        val refused = api.verifyGateOtp("p1", "123456")
        assertFalse(refused.released)
        assertEquals("mismatch", refused.reason)
        assertEquals(2, refused.attemptsLeft)
    }

    /** A gate that answers the lookup with [lookup] and the release with [release]; [paths] records what was called. */
    private fun gate(paths: MutableList<String>, lookup: String = lookupJson, release: () -> Pair<HttpStatusCode, String>) = ApiClient(
        ApiConfig("https://garage.example"),
        session,
        MockEngine { request ->
            val path = request.url.encodedPath.substringAfterLast('/')
            paths += path
            assertEquals("""{"token":"$token"}""", request.body.toByteArray().decodeToString())
            val (status, body) = if (path == "lookup") HttpStatusCode.OK to lookup else release()
            respond(body, status, jsonHeaders)
        },
    )

    @Test
    fun oneScanDeliversTheVehicle() = runTest {
        val paths = mutableListOf<String>()
        val result = gate(paths) {
            HttpStatusCode.OK to """{"data":{"released":true,"number":"GP-0077","jobId":"j1","jobNumber":"CVG001_J0214","method":"scan"}}"""
        }.deliverByScan(token)
        assertEquals(listOf("lookup", "verify-scan"), paths)
        assertEquals(true, result.outcome?.released)
        assertEquals("MH 12 AB 3456", result.pass.registrationNo)
    }

    @Test
    fun scanningAPassThatIsNotActiveTriesNoDelivery() = runTest {
        for (state in listOf("used", "revoked", "not_ready")) {
            val paths = mutableListOf<String>()
            val result = gate(paths, lookupJson.replace("\"active\"", "\"$state\"")) { error("Must not release a $state pass") }.deliverByScan(token)
            assertEquals(listOf("lookup"), paths)
            assertEquals(state, result.pass.state)
            assertNull(result.outcome)
        }
    }

    @Test
    fun aRefusedScanKeepsThePassAndTheReason() = runTest {
        val unpaid = gate(mutableListOf()) {
            HttpStatusCode.OK to """{"data":{"released":false,"reason":"unpaid","message":"The bill isn't paid."}}"""
        }.deliverByScan(token)
        assertEquals(false, unpaid.outcome?.released)
        assertEquals("The bill isn't paid.", unpaid.outcome?.message)

        val limited = gate(mutableListOf()) {
            HttpStatusCode.TooManyRequests to """{"error":{"code":"rate_limited","message":"Too many tries. Wait a minute."}}"""
        }.deliverByScan(token)
        assertEquals("GP-0077", limited.pass.number)
        assertEquals(false, limited.outcome?.released)
        assertEquals("Too many tries. Wait a minute.", limited.outcome?.message)
    }

    @Test
    fun aLostAnswerDoesNotClaimTheVehicleStayed() = runTest {
        val result = gate(mutableListOf()) { throw IllegalStateException("connection lost") }.deliverByScan(token)
        assertEquals(false, result.outcome?.released)
        assertEquals(GATE_UNCONFIRMED, result.outcome?.reason)
        assertTrue(result.outcome?.message.orEmpty().endsWith("Go back to see whether GP-0077 was delivered."))
    }

    @Test
    fun readsTheTokenFromAPrintedQr() {
        assertEquals(token, GatePassQr.tokenFrom("https://garage.carvolf.com/delivery/gate?token=$token"))
        assertEquals(token, GatePassQr.tokenFrom("http://localhost:3000/delivery/gate?x=1&token=$token#top"))
        assertEquals(token, GatePassQr.tokenFrom("  $token\n"))
        assertNull(GatePassQr.tokenFrom("https://example.com/promo?token=$token"))
        assertNull(GatePassQr.tokenFrom("GP-0077"))
        assertNull(GatePassQr.tokenFrom("https://garage.carvolf.com/delivery/gate?token=short"))
    }

    @Test
    fun checksPassNumbersAndOtps() {
        assertTrue(GatePassQr.isPassNumber(" gp-0077"))
        assertFalse(GatePassQr.isPassNumber("GP0077"))
        assertTrue(GatePassQr.isOtp("012345"))
        assertFalse(GatePassQr.isOtp("12345"))
        assertFalse(GatePassQr.isOtp("12345a"))
    }
}
