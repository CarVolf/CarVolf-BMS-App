package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.AgeBucket
import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.CreatePartBody
import com.carvolf.carvolfbms.shared.api.OverviewPeriod
import com.carvolf.carvolfbms.shared.api.PartRow
import com.carvolf.carvolfbms.shared.api.PaymentsPeriod
import com.carvolf.carvolfbms.shared.api.StockFilter
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import com.carvolf.carvolfbms.shared.format.formatRupees
import com.carvolf.carvolfbms.shared.format.groupIndian
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpMethod
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DashboardApiTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = InMemorySessionStore().apply { saveToken("t.s") }
    private fun client(body: String, check: (io.ktor.client.request.HttpRequestData) -> Unit) =
        ApiClient(ApiConfig("https://garage.example"), session, MockEngine { request -> check(request); respond(body, HttpStatusCode.OK, jsonHeaders) })

    @Test
    fun readsTheOverview() = runTest {
        val body = """{"data":{"period":"7d","range":{"from":"2027-01-09","to":"2027-01-16"},"branch":{"id":"b1","name":"Baner"},
            "headline":{"revenue":{"value":124500000,"invoices":86},"activeJobs":{"value":24,"awaitingParts":3},
            "workshop":{"value":16,"ready":4,"byStage":[{"stage":"checked_in","n":5},{"stage":"ready_for_delivery","n":4}]},
            "pending":{"value":42500000,"invoices":21,"overdue":6}},"rating":{"garage":4.3,"service":4.1,"count":38},
            "revenue":[{"month":"2027-01","invoiced":124500000,"collected":82000000}],
            "engineers":[{"staffId":"s1","name":"Imran","completed":18,"active":3,"turnaroundMinutes":320.5,"qcAttempts":18,"qcFails":1}],
            "pending":null,"activity":[{"id":"a1","actor":"Neha","summary":"Checked in","createdAt":"2027-01-15T05:00:00.000Z"}]}}"""
        val o = client(body) {
            assertEquals("/api/v1/overview", it.url.encodedPath)
            assertEquals("7d", it.url.parameters["period"])
            assertEquals("Bearer t.s", it.headers[HttpHeaders.Authorization])
        }.overview(OverviewPeriod.Last7Days)
        assertEquals(124500000, o.headline.revenue.value)
        assertEquals(4, o.headline.workshop.ready)
        assertEquals(320.5, o.engineers.single().turnaroundMinutes)
        assertNull(o.pending)
        assertEquals("Neha", o.activity!!.single().actor)
    }

    @Test
    fun readsPaymentsAndOutstanding() = runTest {
        val payments = client(
            """{"data":{"period":"fy","range":{"from":"2026-04-01","to":"2027-04-01"},"collected":{"value":500000,"n":2},"today":{"value":0,"n":0},
            "rate":null,"issuedValue":0,"pending":{"value":125000,"n":1},"trend":[{"month":"2027-01","value":500000}],
            "methods":[{"method":"upi","value":500000,"n":2}],"recent":[{"id":"p1","receiptNumber":"RCPT-1","method":"upi","amount":250000,
            "receivedAt":"2027-01-10T05:00:00.000Z","customerName":"Priya","invoices":["INV-1"]}]}}""",
        ) { assertEquals("fy", it.url.parameters["period"]) }.payments(PaymentsPeriod.FinancialYear)
        assertNull(payments.rate)
        assertEquals("upi", payments.methods.single().method)

        val page = client(
            """{"data":{"rows":[{"id":"i1","number":"INV-7","customerName":"Priya","vehicle":"Maruti Swift","registrationNo":"MH 12 AB 3456",
            "dueDate":"2026-12-01","daysOverdue":45,"bucket":"31-60","total":300000,"amountPaid":100000,"due":200000,"payLater":false}],
            "total":1,"ageing":[{"bucket":"31-60","value":200000,"n":1}],"page":1,"size":50}}""",
        ) {
            assertEquals("/api/v1/payments/outstanding", it.url.encodedPath)
            assertEquals("31-60", it.url.parameters["age"])
            assertNull(it.url.parameters["q"])
        }.outstanding(AgeBucket.Upto60)
        assertEquals(200000, page.rows.single().due)
    }

    @Test
    fun readsPartsAndWorksOutStock() = runTest {
        val page = client(
            """{"data":{"rows":[{"id":"pt1","name":"Brake pads","partNumber":"BP-1","category":"Brakes","brand":null,"unit":"set",
            "sellingPrice":145050,"onHand":"4.000","available":"2.000","reorderLevel":"2.000","isUniversal":false,"models":["Swift"]}],
            "total":1,"categories":["Brakes"],"page":1,"size":50}}""",
        ) {
            assertEquals("/api/v1/parts", it.url.encodedPath)
            assertEquals("brake", it.url.parameters["q"])
            assertEquals("low_stock", it.url.parameters["stock"])
        }.parts(query = " brake ", stock = StockFilter.LowStock)
        assertEquals("low_stock", page.rows.single().stockStatus)
        assertEquals("out_of_stock", PartRow("p", "x", "n", unit = "pc", available = "0.000").stockStatus)
        assertEquals("in_stock", PartRow("p", "x", "n", unit = "pc", available = "5", reorderLevel = null).stockStatus)
    }

    @Test
    fun olderServersStillCountStock() = runTest {
        val page = client("""{"data":{"rows":[{"id":"pt1","name":"Pads","partNumber":"BP-1","unit":"set","available":"3"},
            {"id":"pt2","name":"Disc","partNumber":"BD-1","unit":"pc","available":"0"}],"total":2}}""") {}.parts()
        assertTrue(page.trackQuantity)
        assertTrue(page.rows[0].isInStock)
        assertFalse(page.rows[1].isInStock)
        assertEquals("out_of_stock", page.rows[1].stockStatus)

        val options = client("""{"data":{"job":{"id":"j1","jobNumber":"JC-1"},"services":[],
            "parts":[{"id":"pt1","partNumber":"BP-1","name":"Pads","unitPrice":100,"taxRate":18,"available":"2.000"}]}}""") {}
            .estimateFormOptions("j1")
        assertTrue(options.trackQuantity)
        assertTrue(options.parts.single().isInStock)
    }

    @Test
    fun estimateOptionsSayWhenTheBrandIsNotInTheVehicleMaster() = runTest {
        suspend fun options(field: String) = client("""{"data":{"job":{"id":"j1","jobNumber":"JC-1"},"services":[],"parts":[]$field}}""") {}.estimateFormOptions("j1")
        assertTrue(options(""","vehicleInMaster":false""").brandNotInMaster)
        assertFalse(options(""","vehicleInMaster":true""").brandNotInMaster)
        // An older server doesn't send it, and nothing else in its answer says so.
        val older = options("")
        assertEquals(null, older.vehicleInMaster)
        assertFalse(older.brandNotInMaster)
    }

    @Test
    fun readsStockWithoutQuantities() = runTest {
        val page = client("""{"data":{"rows":[{"id":"pt1","name":"Pads","partNumber":"BP-1","unit":"set","onHand":"0","available":"0",
            "reorderLevel":null,"status":"in_stock","inStock":true},{"id":"pt2","name":"Disc","partNumber":"BD-1","unit":"pc",
            "onHand":"0","available":"0","reorderLevel":null,"status":"out_of_stock","inStock":false}],"total":2,"trackQuantity":false}}""") {}.parts()
        assertFalse(page.trackQuantity)
        // available is "0" when the garage doesn't count, so the server's flag and status win.
        assertTrue(page.rows[0].isInStock)
        assertEquals("in_stock", page.rows[0].stockStatus)
        assertFalse(page.rows[1].isInStock)

        val options = client("""{"data":{"services":[],"states":[],"trackQuantity":false,
            "parts":[{"id":"pt1","partNumber":"BP-1","name":"Pads","unitPrice":100,"taxRate":18,"available":"0","inStock":true}]}}""") {}
            .invoiceFormOptions()
        assertFalse(options.trackQuantity)
        assertTrue(options.parts.single().isInStock)
    }

    @Test
    fun formatsRupeesFromPaise() {
        assertEquals("₹12,45,000", formatRupees(124500000))
        assertEquals("₹1,450.50", formatRupees(145050))
        assertEquals("₹0", formatRupees(0))
        assertEquals("1,23,456", groupIndian(123456))
        assertEquals("999", groupIndian(999))
    }

    @Test
    fun addsAPartWithEveryFieldTheFormNeeds() = runTest {
        var sent = ""
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/parts", request.url.encodedPath)
            sent = request.body.toByteArray().decodeToString()
            respond("""{"data":{"id":"pt9"},"message":"Cabin filter added as CF-001."}""", HttpStatusCode.Created, jsonHeaders)
        }
        val saved = ApiClient(ApiConfig("https://garage.example"), session, engine)
            .createPart(CreatePartBody.universal(" Cabin filter ", "", "part", "nos", "1800", "450", "", "4"))
        assertEquals("pt9", saved.data.id)
        assertEquals("Cabin filter added as CF-001.", saved.message)
        // Universal and no models are sent even though they are the usual values: the server's form requires them.
        assertEquals(
            """{"name":"Cabin filter","partNumber":"","type":"part","unit":"nos","taxRate":"1800","sellingPrice":"450","purchasePrice":"","openingStock":"4","isUniversal":true,"modelIds":[]}""",
            sent,
        )
    }
}
