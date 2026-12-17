package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.CreateJobCardBody
import com.carvolf.carvolfbms.shared.api.rupeeText
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.EstimateLines
import com.carvolf.carvolfbms.shared.create.InvoiceLines
import com.carvolf.carvolfbms.shared.create.LineKind
import com.carvolf.carvolfbms.shared.create.quantityMilli
import com.carvolf.carvolfbms.shared.create.rupeesToPaise
import com.carvolf.carvolfbms.shared.create.subtotalPaise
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

class CreateApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = InMemorySessionStore().apply {
        saveToken("tok.sig")
        selectGarage("g1", "b1")
    }
    private val body = CreateJobCardBody(
        "v1", "45210", "walk_in", "Brake noise", "s1", "", "", allowSecondOpenJob = false,
        services = emptyList(), parts = emptyList(), charges = emptyList(), discountMode = "amount", discountValue = "", withGst = true, notes = "",
    )

    @Test
    fun createJobCardPostsEveryFieldAndReadsTheMessage() = runTest {
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/job-cards", request.url.encodedPath)
            assertEquals("Bearer tok.sig", request.headers[HttpHeaders.Authorization])
            val sent = request.body.toByteArray().decodeToString()
            // Defaults aren't encoded by the client, so every field must be sent explicitly.
            for (field in listOf("\"engineerStaffId\":\"\"", "\"expectedDate\":\"\"", "\"allowSecondOpenJob\":false")) assertTrue(field in sent, sent)
            // The app no longer records fuel level (optional on the server).
            assertTrue("fuelIn" !in sent, sent)
            respond("""{"data":{"id":"w1","number":"CVG001_0215","jobNumber":"CVG001_J0215"},"message":"Created."}""", HttpStatusCode.Created, jsonHeaders)
        }
        val saved = ApiClient(ApiConfig("https://garage.example"), session, engine).createJobCard(body)
        assertEquals("w1", saved.data.id)
        assertEquals("Created.", saved.message)
        assertNull(saved.data.openJob)
    }

    @Test
    fun createJobCardReportsAnOpenJobWithoutCreating() = runTest {
        val engine = MockEngine { respond("""{"data":{"openJob":{"jobNumber":"CVG001_J0200"}}}""", HttpStatusCode.OK, jsonHeaders) }
        val saved = ApiClient(ApiConfig("https://garage.example"), session, engine).createJobCard(body)
        assertEquals("CVG001_J0200", saved.data.openJob?.jobNumber)
        assertNull(saved.data.id)
    }

    @Test
    fun aRefusedCreateCarriesTheFieldErrors() = runTest {
        val engine = MockEngine {
            respond("""{"error":{"code":"validation_failed","message":"Check the highlighted fields.","fieldErrors":{"parts.0.unitPrice":["Enter the price."]}}}""", HttpStatusCode.UnprocessableEntity, jsonHeaders)
        }
        val e = assertFailsWith<ApiException> { ApiClient(ApiConfig("https://garage.example"), session, engine).createJobCard(body) }
        assertEquals(422, e.status)
        assertEquals(listOf("Enter the price."), e.fieldErrors["parts.0.unitPrice"])
    }

    @Test
    fun vehicleSearchSendsTheTextInTheBody() = runTest {
        val engine = MockEngine { request ->
            assertEquals("/api/v1/check-ins/vehicle-search", request.url.encodedPath)
            assertEquals("", request.url.encodedQuery)
            assertEquals("""{"q":"MH12"}""", request.body.toByteArray().decodeToString())
            respond("""{"data":[{"id":"v1","registrationNo":"MH 12 AB 3456","make":"Maruti","model":"Swift","customerName":"Priya","customerPhone":"+919822012345","lastOdometerKm":45000,"openJob":null,"customerId":"c1"}]}""", HttpStatusCode.OK, jsonHeaders)
        }
        val found = ApiClient(ApiConfig("https://garage.example"), session, engine).searchVehicles("MH12")
        assertEquals(45000L, found.single().lastOdometerKm)
    }

    @Test
    fun readsMoneyAndQuantitiesAsTheWebDoes() {
        assertEquals(45050L, rupeesToPaise("450.50"))
        assertEquals(45000L, rupeesToPaise("₹ 450"))
        assertNull(rupeesToPaise("450.505"))
        assertEquals(1500L, quantityMilli("1.5"))
        assertNull(quantityMilli("0"))
        assertEquals("450.50", rupeeText(45050))
        assertEquals("450.05", rupeeText(45005))
        assertEquals("450", rupeeText(45000))
    }

    @Test
    fun splitsAnEstimateIntoServicesPartsAndCharges() {
        val service = DraftLine.of(1, CatalogueService(id = "svc", name = "Brake service", minutes = 45, unitPrice = 120000, taxRate = 1800))
        val outside = DraftLine(2, LineKind.Service, description = "Wheel alignment", unitPrice = "600")
        val part = DraftLine.of(3, CataloguePart(id = "p1", partNumber = "BP-1", name = "Brake pads", unitPrice = 145000, taxRate = 2800)).copy(quantity = "2")
        val charge = DraftLine(4, LineKind.Other, description = "Towing", unitPrice = "1500")
        val lines = EstimateLines(listOf(service, outside, part, charge))
        assertEquals(listOf(false, true), lines.services.map { it.custom })
        assertEquals("svc", lines.services[0].garageServiceId)
        assertEquals("1200", lines.services[0].unitPrice)
        assertEquals("45", lines.services[0].minutes)
        assertEquals("p1", lines.parts.single().partId)
        assertEquals("2", lines.parts.single().quantity)
        assertEquals("other", lines.charges.single().kind)
        // The server's errors land on the line they're about.
        assertEquals(mapOf(2L to "Enter the service name.", 3L to "Enter a quantity."), lines.lineErrors(mapOf(
            "services.1.description" to listOf("Enter the service name."),
            "parts.0.quantity" to listOf("Enter a quantity."),
            "discountValue" to listOf("Too much."),
        )))
        assertEquals(120000L + 60000L + 290000L + 150000L, subtotalPaise(listOf(service, outside, part, charge)))
    }

    @Test
    fun aCounterSaleSendsCatalogueIdsOnlyForTheirKind() {
        val part = DraftLine.of(1, CataloguePart(id = "p1", partNumber = "BP-1", name = "Brake pads", hsnCode = "8708", unitPrice = 145000, taxRate = 2800))
        val labour = DraftLine(2, LineKind.Labour, description = "Fitting", unitPrice = "300")
        val lines = InvoiceLines(listOf(part, labour))
        assertEquals(listOf("p1", ""), lines.lines.map { it.partId })
        assertEquals(listOf("", ""), lines.lines.map { it.garageServiceId })
        assertEquals(listOf(false, true), lines.lines.map { it.custom })
        assertEquals("8708", lines.lines[0].hsnSac)
        assertEquals(mapOf(2L to "Describe the item."), lines.lineErrors(mapOf("lines.1.description" to listOf("Describe the item."))))
    }
}
