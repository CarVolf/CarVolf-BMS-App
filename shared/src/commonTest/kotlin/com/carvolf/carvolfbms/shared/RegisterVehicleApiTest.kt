package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.api.CustomerVehicleBody
import com.carvolf.carvolfbms.shared.api.NewCustomerBody
import com.carvolf.carvolfbms.shared.api.NewVehicleBody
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

/** Register Vehicle in Create Job Card: GET /api/v1/options/customer-vehicle and POST /api/v1/customer-vehicles. */
class RegisterVehicleApiTest {
    private val json = headersOf(HttpHeaders.ContentType, "application/json")
    private val session = InMemorySessionStore().apply {
        saveToken("tok.sig")
        selectGarage("g1", "b1")
    }
    private val vehicle = NewVehicleBody("RJ14-UF-9666", "Maruti Suzuki", "Swift", "VXi", "va1", "petrol", "manual", "", "2022", "42500", "", "")
    private val customer = NewCustomerBody("individual", "Ravi Sharma", "", "", "9829012345", true, "", "", "whatsapp", "", "st1", "ci1", "302004")

    private fun api(handler: suspend io.ktor.client.engine.mock.MockRequestHandleScope.(io.ktor.client.request.HttpRequestData) -> io.ktor.client.request.HttpResponseData) =
        ApiClient(ApiConfig("https://garage.example"), session, MockEngine(handler))

    @Test
    fun readsTheVehicleMasterAndLocations() = runTest {
        val options = api { request ->
            assertEquals("/api/v1/options/customer-vehicle", request.url.encodedPath)
            respond(
                """{"data":{"master":{"makes":[{"id":"m1","name":"Maruti Suzuki"}],"models":[{"id":"mo1","makeId":"m1","name":"Swift"}],
                "variants":[{"id":"va1","modelId":"mo1","name":"VXi","fuel":"petrol","transmission":"manual"}],
                "fuels":[{"code":"petrol","name":"Petrol","active":true},{"code":"lpg","name":"LPG","active":false}],"transmissions":[]},
                "locations":{"states":[{"id":"st1","name":"Rajasthan","code":"RJ","gstCode":"08"}],"cities":[{"id":"ci1","stateId":"st1","name":"Jaipur"}]}}}""",
                HttpStatusCode.OK, json,
            )
        }.customerVehicleOptions()
        assertEquals("petrol", options.master.variants.single().fuel)
        assertFalse(options.master.fuels[1].active)
        assertEquals("Jaipur", options.locations.cities.single().name)
    }

    @Test
    fun registersForANewCustomerAndReadsBackAVehicleToPick() = runTest {
        val saved = api { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/api/v1/customer-vehicles", request.url.encodedPath)
            val sent = request.body.toByteArray().decodeToString()
            for (field in listOf("\"existingCustomerId\":\"\"", "\"registrationNo\":\"RJ14-UF-9666\"", "\"odometerKm\":\"42500\"", "\"phone\":\"9829012345\"", "\"whatsappSame\":true", "\"stateId\":\"st1\"")) {
                assertTrue(field in sent, sent)
            }
            respond(
                """{"data":{"customerId":"c1","customerName":"Ravi Sharma","customerCode":"CU-0007","customerPhone":"+919829012345","vehicleId":"v1",
                "registrationNo":"RJ14-UF-9666","make":"Maruti Suzuki","model":"Swift","modelId":null,"odometerKm":42500},"message":"Ravi Sharma (CU-0007) and RJ14-UF-9666 added."}""",
                HttpStatusCode.Created, json,
            )
        }.registerVehicle(CustomerVehicleBody("", vehicle, customer))
        val picked = saved.data.asVehicleOption()!!
        assertEquals("v1", picked.id)
        assertEquals("c1", picked.customerId)
        assertEquals(42500L, picked.lastOdometerKm)
        assertEquals("Ravi Sharma (CU-0007) and RJ14-UF-9666 added.", saved.message)
    }

    @Test
    fun anExistingOwnerSendsNoCustomer() = runTest {
        api { request ->
            val sent = request.body.toByteArray().decodeToString()
            assertTrue("\"existingCustomerId\":\"c9\"" in sent, sent)
            assertFalse("\"customer\"" in sent, sent)
            respond("""{"data":{"vehicleId":"v2","customerId":"c9"}}""", HttpStatusCode.Created, json)
        }.registerVehicle(CustomerVehicleBody("c9", vehicle))
    }

    @Test
    fun aUsedMobileOrAKnownRegistrationCreatesNothing() = runTest {
        val dup = api { respond("""{"data":{"duplicates":[{"id":"c2","name":"Ravi S.","code":"CU-0002"}]}}""", HttpStatusCode.OK, json) }
            .registerVehicle(CustomerVehicleBody("", vehicle, customer)).data
        assertEquals("Ravi S.", dup.duplicates!!.single().name)
        assertNull(dup.asVehicleOption())

        val existing = api { respond("""{"data":{"existing":{"id":"v9","registrationNo":"RJ14-UF-9666","make":"Maruti Suzuki","model":"Swift","ownerName":"Priya"}}}""", HttpStatusCode.OK, json) }
            .registerVehicle(CustomerVehicleBody("c1", vehicle)).data
        assertEquals("v9", existing.existing!!.id)
        assertNull(existing.asVehicleOption())
    }

    @Test
    fun fieldErrorsKeepTheServersKeys() = runTest {
        val e = assertFailsWith<ApiException> {
            api {
                respond("""{"error":{"code":"validation_failed","message":"Check the highlighted fields.","fieldErrors":{"vehicle.fuel":["Choose the fuel type."],"customer.pincode":["Enter the 6-digit PIN code."]}}}""", HttpStatusCode.UnprocessableEntity, json)
            }.registerVehicle(CustomerVehicleBody("", vehicle, customer))
        }
        assertEquals(listOf("Choose the fuel type."), e.fieldErrors["vehicle.fuel"])
        assertEquals(listOf("Enter the 6-digit PIN code."), e.fieldErrors["customer.pincode"])
    }
}
