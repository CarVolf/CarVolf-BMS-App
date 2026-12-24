package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.VehicleStatusFilter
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VehicleApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = InMemorySessionStore().apply {
        saveToken("tok.sig")
        selectGarage("g1", "b1")
    }
    private val page = """{"data":{"rows":[{"id":"v1","registrationNo":"MH 12 AB 3456","make":"Maruti","model":"Swift","variant":null,"year":2021,
        "fuel":"petrol","fuelName":"Petrol","status":"in_workshop","owner":{"id":"c1","name":"Priya Kulkarni","phone":"+919822012345"},
        "lastService":"2026-11-02T04:30:00.000Z","odometerKm":45210}],"total":1,"page":1,"size":25}}"""

    private fun client(engine: MockEngine) = ApiClient(ApiConfig("https://garage.example"), session, engine)

    @Test
    fun theListIsAGetWithTheFiltersAndNoSearch() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            assertEquals("/api/v1/vehicles", request.url.encodedPath)
            assertEquals("in_workshop", request.url.parameters["status"])
            assertEquals("2", request.url.parameters["page"])
            assertNull(request.url.parameters["q"])
            assertEquals("Bearer tok.sig", request.headers[HttpHeaders.Authorization])
            respond(page, HttpStatusCode.OK, jsonHeaders)
        }
        val result = client(engine).vehicles(status = VehicleStatusFilter.InWorkshop, page = 2)
        assertEquals(1, result.total)
        val row = result.rows.single()
        assertEquals("Priya Kulkarni", row.owner.name)
        assertEquals("in_workshop", row.status)
        assertNull(row.variant)
        assertEquals(45210, row.odometerKm)
    }

    @Test
    fun aSearchGoesInThePostBodyNotTheUrl() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/vehicles/search", request.url.encodedPath)
            assertTrue(request.url.parameters.isEmpty(), request.url.toString())
            val sent = request.body.toByteArray().decodeToString()
            assertTrue("\"q\":\"98220\"" in sent, sent)
            assertTrue("\"status\":\"active\"" in sent, sent)
            respond(page, HttpStatusCode.OK, jsonHeaders)
        }
        assertEquals(1, client(engine).vehicles(query = "  98220 ", status = VehicleStatusFilter.Active).rows.size)
    }

    @Test
    fun theVehiclePageReadsItsNestedFields() = runTest {
        val engine = MockEngine { request ->
            assertEquals("/api/v1/vehicles/v1", request.url.encodedPath)
            respond(
                """{"data":{"id":"v1","registrationNo":"MH 12 AB 3456","make":"Maruti","model":"Swift","variant":"VXI","year":2021,"fuel":"petrol",
                "fuelName":"Petrol","transmission":"manual","transmissionName":"Manual","colour":"White","vin":null,"engineNo":null,"odometerKm":45210,
                "status":"in_workshop","openJobs":1,"lastService":"2026-12-18T05:00:00.000Z",
                "owner":{"id":"c1","name":"Priya Kulkarni","code":"CU-0001","phone":"+919822012345"},
                "insurance":{"provider":"ICICI Lombard","policyNo":"P-1","expiry":"2027-03-31"},"pucExpiry":null,"rcExpiry":null,"warrantyExpiry":null,
                "nextService":{"due":"2027-01-10","km":50000},"notes":null,
                "jobs":[{"id":"j1","jobNumber":"CVG001_0214","stage":"in_service","checkedInAt":"2026-12-18T05:00:00.000Z","complaint":"Brake noise","odometerIn":45210}]}}""",
                HttpStatusCode.OK, jsonHeaders,
            )
        }
        val v = client(engine).vehicle("v1")
        assertEquals("Manual", v.transmissionName)
        assertEquals("CU-0001", v.owner.code)
        assertEquals("2027-03-31", v.insurance.expiry)
        assertEquals(50000, v.nextService.km)
        assertEquals("CVG001_0214", v.jobs.single().jobNumber)
    }

    @Test
    fun anotherGaragesVehicleIsNotFound() = runTest {
        val engine = MockEngine {
            respond("""{"error":{"code":"not_found","message":"This vehicle isn't in your garage."}}""", HttpStatusCode.NotFound, jsonHeaders)
        }
        val e = assertFailsWith<ApiException> { client(engine).vehicle("v9") }
        assertEquals("This vehicle isn't in your garage.", e.message)
    }
}
