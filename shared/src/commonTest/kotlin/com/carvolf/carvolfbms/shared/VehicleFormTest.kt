package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.MasterMake
import com.carvolf.carvolfbms.shared.api.MasterModel
import com.carvolf.carvolfbms.shared.api.MasterVariant
import com.carvolf.carvolfbms.shared.api.VehicleDetail
import com.carvolf.carvolfbms.shared.api.VehicleInsurance
import com.carvolf.carvolfbms.shared.api.VehicleMaster
import com.carvolf.carvolfbms.shared.api.VehicleOwnerRef
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import com.carvolf.carvolfbms.shared.create.VehicleForm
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
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Add and Edit Vehicle's form, and PATCH /api/v1/vehicles/{id}. */
class VehicleFormTest {
    private val master = VehicleMaster(
        makes = listOf(MasterMake("m1", "Maruti Suzuki"), MasterMake("m2", "Kia")),
        models = listOf(MasterModel("mo1", "m1", "Swift"), MasterModel("mo2", "m2", "Seltos")),
        variants = listOf(MasterVariant("va1", "mo1", "VXi", "petrol", "manual"), MasterVariant("va2", "mo1", "ZXi", "petrol", "amt")),
    )
    private val saved = VehicleDetail(
        id = "v1", registrationNo = "RJ14-UF-0666", make = "MARUTI SUZUKI", model = "Swift", variant = "VXi", year = 2020, fuel = "diesel",
        transmission = "manual", odometerKm = 32968, status = "active", owner = VehicleOwnerRef("c1", "Sufiyan Jin", "+919999999999"),
        insurance = VehicleInsurance("ICICI Lombard", "P-1", "2027-03-31"),
    )

    @Test
    fun aSavedCarInTheMasterIsPickedInTheListsAndUnchanged() {
        val form = VehicleForm.of(saved, master)
        assertFalse(form.manual)
        assertEquals(listOf("m1", "mo1", "va1"), listOf(form.makeId, form.modelId, form.variantId))
        assertEquals("2027-03-31", form.insuranceExpiry)
        assertTrue(form.changesFrom(form, master).isEmpty())
    }

    @Test
    fun aCarOrVariantOutsideTheMasterIsTypedByHand() {
        val gurkha = VehicleForm.of(saved.copy(make = "Force", model = "Gurkha", variant = null), master)
        assertTrue(gurkha.manual)
        assertEquals("Force" to "Gurkha", gurkha.make to gurkha.model)
        val odd = VehicleForm.of(saved.copy(variant = "Special"), master)
        assertTrue(odd.manual)
        assertEquals("Special", odd.variant)
        assertFalse(VehicleForm.of(saved.copy(variant = null), master).manual)
    }

    @Test
    fun onlyChangedFieldsAreSent() {
        val before = VehicleForm.of(saved, master)
        assertEquals(mapOf("odometerKm" to "33100", "insurancePolicyNo" to ""), before.copy(odometer = "33100 ", insurancePolicyNo = "").changesFrom(before, master))
    }

    @Test
    fun aChangedCarCarriesItsMasterVariant() {
        val before = VehicleForm.of(saved, master)
        assertEquals(
            mapOf("variant" to "ZXi", "fuel" to "petrol", "transmission" to "amt", "variantId" to "va2"),
            before.withVariant("va2", master).changesFrom(before, master),
        )
        val typed = before.withManual(true).copy(make = "Force", model = "Gurkha").changesFrom(before, master)
        assertEquals(mapOf("make" to "Force", "model" to "Gurkha", "variant" to "", "variantId" to ""), typed)
    }

    @Test
    fun anotherBrandClearsTheModelAndVariant() {
        val form = VehicleForm.of(saved, master).withMake("m2")
        assertNull(form.modelId)
        assertNull(form.variantId)
        assertEquals("", form.variant)
    }

    private fun api(answer: String, check: suspend (io.ktor.client.request.HttpRequestData) -> Unit = {}) = ApiClient(
        ApiConfig("https://garage.example"), InMemorySessionStore().apply { saveToken("tok.sig"); selectGarage("g1", "b1") },
        MockEngine { request -> check(request); respond(answer, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json")) },
    )

    @Test
    fun anEditIsAPatchWithTheChanges() = runTest {
        val answer = api("""{"data":{"id":"v1"},"message":"Vehicle updated."}""") { request ->
            assertEquals(HttpMethod.Patch, request.method)
            assertEquals("/api/v1/vehicles/v1", request.url.encodedPath)
            assertEquals("""{"colour":"Red"}""", request.body.toByteArray().decodeToString())
        }.updateVehicle("v1", mapOf("colour" to "Red"))
        assertEquals("Vehicle updated.", answer.message)
        assertNull(answer.data.existing)
    }

    @Test
    fun aTakenRegistrationComesBackAsTheOtherVehicle() = runTest {
        val answer = api("""{"data":{"existing":{"id":"v2","registrationNo":"RJ60-CC-8904","make":"Kia","model":"Seltos","ownerName":"Salman"}}}""")
            .updateVehicle("v1", mapOf("registrationNo" to "RJ60-CC-8904"))
        assertEquals("v2", answer.data.existing?.id)
    }
}
