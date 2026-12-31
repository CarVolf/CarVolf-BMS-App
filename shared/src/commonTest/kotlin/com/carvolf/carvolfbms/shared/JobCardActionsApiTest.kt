package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.AddLineBody
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiJson
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CreateJobCardBody
import com.carvolf.carvolfbms.shared.api.JobCardDetail
import com.carvolf.carvolfbms.shared.api.PhotoUpload
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.ServicePart
import com.carvolf.carvolfbms.shared.api.ServicePartBody
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.EstimateLines
import com.carvolf.carvolfbms.shared.create.LineKind
import com.carvolf.carvolfbms.shared.create.serviceParts
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/*
 * Job card lines, requests and inspection points (server: docs/architecture/mobile-api-v1.md, "Job card lines,
 * requests and inspection points"). The bodies must match the web's addLineSchema and createServiceOrderSchema
 * key for key; the server's mobile-api-create-contract test holds the same shapes.
 */
class JobCardActionsApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = InMemorySessionStore().apply {
        saveToken("tok.sig")
        selectGarage("g1", "b1")
    }
    private val ok = """{"data":null,"message":"Done."}"""

    private fun client(handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData) =
        ApiClient(ApiConfig("https://garage.example"), session, MockEngine(handler))

    private fun MockRequestHandleScope.answer(text: String = ok, status: HttpStatusCode = HttpStatusCode.OK) = respond(text, status, jsonHeaders)

    private suspend fun HttpRequestData.json(): JsonObject = Json.parseToJsonElement(body.toByteArray().decodeToString()).jsonObject

    private fun HttpRequestData.assertSession() {
        assertEquals("Bearer tok.sig", headers[HttpHeaders.Authorization])
        assertEquals("g1", headers[ApiClient.GARAGE_HEADER])
        assertEquals("b1", headers[ApiClient.BRANCH_HEADER])
    }

    @Test
    fun addRequestPostsTheText() = runTest {
        val message = client { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/job-cards/w1/requests", request.url.encodedPath)
            request.assertSession()
            assertEquals("""{"text":"AC not cooling"}""", request.body.toByteArray().decodeToString())
            answer()
        }.addRequest("w1", "AC not cooling")
        assertEquals("Done.", message)
    }

    @Test
    fun assignEngineerPutsOnlyTheEngineer() = runTest {
        val sent = mutableListOf<String>()
        val api = client { request ->
            assertEquals(HttpMethod.Put, request.method)
            assertEquals("/api/v1/job-cards/w1/engineer", request.url.encodedPath)
            request.assertSession()
            sent += request.body.toByteArray().decodeToString()
            answer()
        }
        assertEquals("Done.", api.assignEngineer("w1", "s1"))
        api.assignEngineer("w1", "")
        // "" must reach the server: that is how the engineer is cleared.
        assertEquals(listOf("""{"engineerStaffId":"s1"}""", """{"engineerStaffId":""}"""), sent)
    }

    @Test
    fun engineerOptionsListsTheStaff() = runTest {
        val staff = client { request ->
            assertEquals("/api/v1/options/job-card-engineers", request.url.encodedPath)
            request.assertSession()
            answer("""{"data":{"staff":[{"id":"s1","name":"Imran Shaikh"}]}}""")
        }.engineerOptions().staff
        assertEquals("Imran Shaikh", staff.single().name)
    }

    @Test
    fun eachLineKindSendsExactlyTheFieldsTheServerExpects() = runTest {
        val sent = mutableListOf<Set<String>>()
        val api = client { request ->
            assertEquals("/api/v1/job-cards/w1/lines", request.url.encodedPath)
            sent += request.json().keys
            answer()
        }
        api.addLine("w1", AddLineBody.service("s1", "1", "1200", "", listOf(ServicePartBody("p1", "2"))))
        api.addLine("w1", AddLineBody.inventoryPart("p1", "2", "1450", ""))
        api.addLine("w1", AddLineBody.outsidePart("Wiper blade", "1", "300", "", "1800"))
        api.addLine("w1", AddLineBody.charge("labour", "Fitting", "500", "", "1800"))
        api.addLine("w1", AddLineBody.charge("other", "Towing", "1500", "", "0"))
        assertEquals(
            listOf(
                setOf("kind", "garageServiceId", "quantity", "unitPrice", "discount", "parts"),
                setOf("kind", "partId", "quantity", "unitPrice", "discount"),
                setOf("kind", "partId", "description", "quantity", "unitPrice", "discount", "taxRate"),
                setOf("kind", "description", "unitPrice", "discount", "taxRate"),
                setOf("kind", "description", "unitPrice", "discount", "taxRate"),
            ),
            sent,
        )
    }

    @Test
    fun anOutsidePartSendsAnEmptyPartId() = runTest {
        client { request ->
            val body = request.json()
            assertEquals("\"\"", body["partId"].toString())
            assertEquals("\"Wiper blade\"", body["description"].toString())
            answer()
        }.addLine("w1", AddLineBody.outsidePart(" Wiper blade ", "1", "300", "", "1800"))
    }

    @Test
    fun aRefusedLineCarriesTheServersFieldErrors() = runTest {
        val e = assertFailsWith<ApiException> {
            client {
                answer("""{"error":{"code":"validation_failed","message":"Check the highlighted fields.","fieldErrors":{"unitPrice":["Enter rupees, e.g. 450 or 450.50."]}}}""", HttpStatusCode.UnprocessableEntity)
            }.addLine("w1", AddLineBody.charge("other", "Towing", "x", "", "0"))
        }
        assertEquals(422, e.status)
        assertEquals(listOf("Enter rupees, e.g. 450 or 450.50."), e.fieldErrors["unitPrice"])
    }

    @Test
    fun removalsUseDelete() = runTest {
        val paths = mutableListOf<String>()
        val api = client { request ->
            assertEquals(HttpMethod.Delete, request.method)
            request.assertSession()
            paths += request.url.encodedPath
            answer()
        }
        api.removeLine("w1", "l1")
        api.removeInspectionPoint("w1", "p1")
        assertEquals(listOf("/api/v1/job-cards/w1/lines/l1", "/api/v1/job-cards/w1/inspection-points/p1"), paths)
    }

    @Test
    fun anInspectionPointGoesUpAsMultipartWithThePhotoAsAFile() = runTest {
        val message = client { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/job-cards/w1/inspection-points", request.url.encodedPath)
            request.assertSession()
            assertTrue(request.body.contentType.toString().startsWith("multipart/form-data"), request.body.contentType.toString())
            val sent = request.body.toByteArray().decodeToString()
            assertTrue("name=\"title\"" in sent && "Front brake pads" in sent, sent)
            assertTrue("name=\"result\"" in sent && "issue" in sent, sent)
            assertTrue("name=\"photo\"" in sent && "filename=\"inspection.jpg\"" in sent, sent)
            assertTrue("Content-Type: image/jpeg" in sent, sent)
            answer("""{"data":{"id":"p9"},"message":"Added to CVG001_0214."}""", HttpStatusCode.Created)
        }.addInspectionPoint("w1", "Front brake pads", "issue", "2 mm left", PhotoUpload(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte())))
        assertEquals("Added to CVG001_0214.", message)
    }

    @Test
    fun anInspectionPointWithoutAPhotoSendsNoFilePart() = runTest {
        client { request ->
            val sent = request.body.toByteArray().decodeToString()
            assertFalse("name=\"photo\"" in sent, sent)
            answer("""{"data":{"id":"p9"},"message":"Added."}""", HttpStatusCode.Created)
        }.addInspectionPoint("w1", "Tyres", "ok", "", null)
    }

    @Test
    fun lineOptionsAskForTheJobCardOrTheVehicle() = runTest {
        val queries = mutableListOf<String>()
        val response = """{"data":{"jobCard":{"id":"w1","number":"CVG001_0214"},"servicesEnabled":false,
            "services":[{"id":"s1","name":"Brake service","category":"Brakes","minutes":45,"unitPrice":120000,"taxRate":1800,
              "parts":[{"partId":"p1","name":"Brake pads — front","partNumber":"BP-SW-1","unit":"set","quantity":"1","unitPrice":145000,"taxRate":2800,"available":"4"}]}],
            "parts":[{"id":"p1","partNumber":"BP-SW-1","name":"Brake pads — front","brand":"Bosch","unit":"set","unitPrice":145000,"taxRate":2800,"available":"4"}],
            "chargeKinds":[{"key":"labour","label":"Labour"},{"key":"other","label":"Other"}],"gstRates":[0,500,1200,1800,2800]}}"""
        val api = client { request ->
            assertEquals("/api/v1/options/job-card-lines", request.url.encodedPath)
            queries += request.url.encodedQuery
            answer(response)
        }
        val options = api.jobCardLineOptions("w1")
        api.createJobCardLineOptions("v1")
        assertEquals(listOf("jobCardId=w1", "vehicleId=v1"), queries)
        assertEquals("CVG001_0214", options.jobCard?.number)
        assertFalse(options.servicesEnabled)
        assertEquals("p1", options.services.single().parts.single().partId)
        assertEquals("4", options.parts.single().available)
        assertEquals(listOf("labour", "other"), options.chargeKinds.map { it.key })
    }

    @Test
    fun showAllPartsAsksForEveryPart() = runTest {
        val queries = mutableListOf<String>()
        val api = client { request ->
            queries += request.url.encodedQuery
            answer("""{"data":{"filteredByVehicle":false,"vehicleInMaster":true,"parts":[
                {"id":"p1","partNumber":"F-1","name":"Filter","unitPrice":20000,"taxRate":1800,"fits":"Volkswagen Polo","fitsVehicle":true},
                {"id":"p2","partNumber":"F-2","name":"Filter","unitPrice":20000,"taxRate":1800,"fits":"Maruti Suzuki Swift","fitsVehicle":false}]}}""")
        }
        val options = api.jobCardLineOptions("w1", allParts = true)
        api.createJobCardLineOptions("v1", allParts = true)
        assertEquals(listOf("jobCardId=w1&all=1", "vehicleId=v1&all=1"), queries)
        assertEquals(listOf(true, false), options.parts.map { it.fitsVehicle })
        assertFalse(options.brandNotInMaster)
    }

    @Test
    fun lineOptionsSayWhenTheBrandIsNotInTheVehicleMaster() = runTest {
        suspend fun options(fields: String) = client { answer("""{"data":{$fields}}""") }.jobCardLineOptions("w1")
        // A server that sends vehicleInMaster cuts the list to universal parts for such a car, so filteredByVehicle is true.
        val missing = options(""""filteredByVehicle":true,"vehicleInMaster":false""")
        assertEquals(false, missing.vehicleInMaster)
        assertTrue(missing.brandNotInMaster)
        assertFalse(options(""""filteredByVehicle":true,"vehicleInMaster":true""").brandNotInMaster)
        // An older server doesn't send it: a list it didn't cut means it couldn't tell what fits.
        val older = options(""""filteredByVehicle":false""")
        assertEquals(null, older.vehicleInMaster)
        assertTrue(older.brandNotInMaster)
        assertFalse(options(""""filteredByVehicle":true""").brandNotInMaster)
        assertFalse(options(""""filteredByVehicle":true,"vehicleInMaster":null""").brandNotInMaster)
    }

    @Test
    fun lineOptionsSayWhetherAPartIsInStock() = runTest {
        // An older server sends no trackQuantity or inStock: it counts stock, and a part is in stock when any is available.
        val older = client {
            answer("""{"data":{"services":[{"id":"s1","name":"Oil change","unitPrice":50000,"taxRate":1800,
                "parts":[{"partId":"p1","name":"Oil","unitPrice":10000,"taxRate":1800,"available":"0.000"}]}],
                "parts":[{"id":"p2","partNumber":"F-1","name":"Filter","unitPrice":20000,"taxRate":1800,"available":"2"}]}}""")
        }.jobCardLineOptions("w1")
        assertTrue(older.trackQuantity)
        assertFalse(older.services.single().parts.single().isInStock)
        assertTrue(older.parts.single().isInStock)
        assertTrue(older.parts.single().fitsVehicle && older.filteredByVehicle)

        // The garage doesn't count stock: available is "0" everywhere, so the server's flag decides.
        val untracked = client {
            answer("""{"data":{"trackQuantity":false,"services":[{"id":"s1","name":"Oil change","unitPrice":50000,"taxRate":1800,
                "parts":[{"partId":"p1","name":"Oil","unitPrice":10000,"taxRate":1800,"available":"0","inStock":true}]}],
                "parts":[{"id":"p2","partNumber":"F-1","name":"Filter","unitPrice":20000,"taxRate":1800,"available":"0","inStock":true},
                  {"id":"p3","partNumber":"F-2","name":"Belt","unitPrice":20000,"taxRate":1800,"available":"0","inStock":false}]}}""")
        }.jobCardLineOptions("w1")
        assertFalse(untracked.trackQuantity)
        assertTrue(untracked.services.single().parts.single().isInStock)
        assertEquals(listOf(true, false), untracked.parts.map { it.isInStock })
    }

    @Test
    fun createJobCardSendsItsLinesInTheEstimateShape() = runTest {
        val lines = EstimateLines(
            listOf(
                DraftLine(1, LineKind.Service, catalogueId = "s1", description = "Brake service", unitPrice = "1200", minutes = "45"),
                DraftLine(2, LineKind.Part, catalogueId = "p1", description = "Brake pads", quantity = "2", unitPrice = "1450", taxRate = "2800"),
                DraftLine(3, LineKind.Other, description = "Towing", unitPrice = "1500", taxRate = "0"),
            ),
        )
        client { request ->
            val body = request.json()
            for (key in listOf("services", "parts", "charges", "discountMode", "discountValue", "withGst", "notes")) assertTrue(key in body, "$key missing")
            assertEquals("""[{"kind":"other","description":"Towing","unitPrice":"1500","taxRate":"0"}]""", body["charges"].toString())
            answer("""{"data":{"id":"w1","number":"N","jobNumber":"J"},"message":"Created."}""", HttpStatusCode.Created)
        }.createJobCard(
            CreateJobCardBody(
                "v1", "45210", "walk_in", "", "s1", "", "", allowSecondOpenJob = false,
                services = lines.services, parts = lines.parts, charges = lines.charges,
                discountMode = "amount", discountValue = "", withGst = true, notes = "",
            ),
        )
    }

    @Test
    fun theDetailReadsTheNewButtonsAndAChargeLine() {
        val detail = ApiJson.decodeFromString(
            JobCardDetail.serializer(),
            """{"id":"w1","number":"CVG001_0214","status":"paused","job":{"id":"j1","jobNumber":"J"},"customer":{"name":"Priya Kulkarni","phone":"+919822012345"},
               "vehicle":{"registrationNo":"MH 12 AB 3456","make":"Maruti","model":"Swift"},
               "lines":[{"id":"l1","kind":"other","description":"Towing","partNumber":null,"quantity":"1","unit":"nos","availability":null}],
               "actions":{"start":false,"pause":false,"resume":true,"complete":false,"updateTasks":false,"editLines":true,"inspect":true}}""",
        )
        assertTrue(detail.actions.editLines)
        assertTrue(detail.actions.inspect)
        assertEquals("other", detail.lines.single().kind)
    }

    @Test
    fun aServiceBringsOnlyThePartsNotOnTheDraftAtTheirSellingPrice() {
        val pads = ServicePart("p1", "Brake pads — front", "BP-SW-1", "set", "1.000", 145050, 2800, "4")
        val fluid = ServicePart("p2", "Brake fluid DOT 4", null, "ltr", "0.500", 32000, 1800, "10")
        val service = CatalogueService("s1", "Brake service", unitPrice = 120000, taxRate = 1800, parts = listOf(pads, fluid))
        val draft = listOf(DraftLine(1, LineKind.Part, catalogueId = "p2", description = "Brake fluid DOT 4"))
        val added = serviceParts(draft, service).map { DraftLine.of(9, it) }
        assertEquals(listOf("p1"), added.map { it.catalogueId })
        val line = added.single()
        assertEquals("1", line.quantity)
        assertEquals("1450.50", line.unitPrice)
        assertEquals("2800", line.taxRate)
        assertEquals("set", line.unit)
        assertEquals("0.5", DraftLine.of(10, fluid).quantity)
    }
}
