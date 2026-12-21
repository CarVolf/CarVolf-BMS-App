package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.CreateJobCardBody
import com.carvolf.carvolfbms.shared.api.OwnerOption
import com.carvolf.carvolfbms.shared.api.VehicleOption
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import com.carvolf.carvolfbms.shared.create.BroughtBy
import com.carvolf.carvolfbms.shared.create.Party
import com.carvolf.carvolfbms.shared.create.checkParty
import com.carvolf.carvolfbms.shared.create.defaultParty
import com.carvolf.carvolfbms.shared.create.ownerOf
import com.carvolf.carvolfbms.shared.create.partyChoices
import com.carvolf.carvolfbms.shared.create.partyLabel
import com.carvolf.carvolfbms.shared.create.sharesMobile
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Create Job Card's customer and ownership steps, as the web's visit-party.tsx and withParty. */
class VisitPartyTest {
    private val vehicle = VehicleOption("v1", "MH 12 AB 3456", "Maruti", "Swift", customerId = "c1", customerName = "Priya Kulkarni", customerPhone = "+919822012345")
    private val owner = ownerOf(vehicle)
    private val buyer = OwnerOption("c2", "Ravi Sharma", "CU-0007", "+919829012345")

    @Test
    fun theOwnerStartsAsSameOwnerAndAnyoneElseMustBeChosen() {
        assertEquals(Party.SameOwner, defaultParty(vehicle, owner))
        assertNull(defaultParty(vehicle, buyer))
        assertEquals(listOf(Party.SameOwner, Party.BroughtBy), partyChoices(vehicle, owner))
        assertEquals(listOf(Party.NewOwner, Party.BroughtBy), partyChoices(vehicle, buyer))
        assertEquals("Someone else brought it", partyLabel(Party.BroughtBy, vehicle, owner))
        assertEquals("Sold to Ravi Sharma", partyLabel(Party.NewOwner, vehicle, buyer))
        assertEquals("Brought by Ravi Sharma", partyLabel(Party.BroughtBy, vehicle, buyer))
    }

    @Test
    fun missingStepsAreReportedAsTheWebDoes() {
        assertEquals("Choose the customer for this visit.", checkParty(vehicle, null, null, false, BroughtBy()).errors["customer"])
        assertEquals("Choose how Ravi Sharma is related to MH 12 AB 3456.", checkParty(vehicle, buyer, null, false, BroughtBy()).errors["party"])
        assertEquals("Tick to confirm the new owner.", checkParty(vehicle, buyer, Party.NewOwner, false, BroughtBy()).errors["confirm"])
    }

    @Test
    fun foldsTheStepsIntoWhatIsSent() {
        val same = checkParty(vehicle, owner, Party.SameOwner, false, BroughtBy("ignored", "9829012345", "driver", true)).fields!!
        assertEquals("same_owner", same.party)
        assertEquals("c1", same.expectedOwnerId)
        assertEquals("", same.partyCustomerId)
        assertEquals("", same.broughtByName)
        assertEquals("", same.broughtByRelation)
        assertFalse(same.broughtByAuthorized)

        val sold = checkParty(vehicle, buyer, Party.NewOwner, true, BroughtBy()).fields!!
        assertEquals("new_owner", sold.party)
        assertEquals("c2", sold.partyCustomerId)

        // The owner is the customer and someone else brought it: their typed name and mobile go.
        val typed = checkParty(vehicle, owner, Party.BroughtBy, false, BroughtBy(" Suresh Kumar ", "98290 12345", "driver", true)).fields!!
        assertEquals("", typed.partyCustomerId)
        assertEquals("Suresh Kumar", typed.broughtByName)
        assertEquals("98290 12345", typed.broughtByPhone)
        assertEquals("driver", typed.broughtByRelation)
        assertTrue(typed.broughtByAuthorized)

        // Someone with a profile brought it: their profile goes, never typed fields.
        val linked = checkParty(vehicle, buyer, Party.BroughtBy, false, BroughtBy("x", "y", "friend", false)).fields!!
        assertEquals("c2", linked.partyCustomerId)
        assertEquals("", linked.broughtByName)
        assertEquals("friend", linked.broughtByRelation)
    }

    @Test
    fun warnsWhenCustomersShareAMobile() {
        assertTrue(sharesMobile(listOf(buyer, buyer.copy(id = "c3", name = "Ravi S."))))
        assertFalse(sharesMobile(listOf(buyer, owner)))
    }

    private val session = InMemorySessionStore().apply {
        saveToken("tok.sig")
        selectGarage("g1", "b1")
    }
    private val json = headersOf(HttpHeaders.ContentType, "application/json")

    @Test
    fun ownerSearchSendsTheTextInTheBody() = runTest {
        val engine = MockEngine { request ->
            assertEquals("/api/v1/vehicles/owner-search", request.url.encodedPath)
            assertEquals("", request.url.encodedQuery)
            assertEquals("""{"q":"98290"}""", request.body.toByteArray().decodeToString())
            respond("""{"data":[{"id":"c2","name":"Ravi Sharma","code":"CU-0007","phone":"+919829012345"}]}""", HttpStatusCode.OK, json)
        }
        assertEquals(listOf(buyer), ApiClient(ApiConfig("https://garage.example"), session, engine).searchOwners("98290"))
    }

    @Test
    fun createJobCardSendsTheVisitFieldsOnlyWhenSet() = runTest {
        val sent = mutableListOf<String>()
        val engine = MockEngine { request ->
            sent += request.body.toByteArray().decodeToString()
            respond("""{"data":{"id":"w1","number":"N","jobNumber":"J"}}""", HttpStatusCode.Created, json)
        }
        val api = ApiClient(ApiConfig("https://garage.example"), session, engine)
        val body = CreateJobCardBody(
            "v1", "45210", "walk_in", "", "", "", "", allowSecondOpenJob = false,
            services = emptyList(), parts = emptyList(), charges = emptyList(), discountMode = "amount", discountValue = "", withGst = true, notes = "",
        )
        api.createJobCard(body)
        api.createJobCard(body.copy(party = "brought_by", expectedOwnerId = "c1", partyCustomerId = "", broughtByName = "Suresh", broughtByPhone = "9829012345", broughtByRelation = "driver", broughtByAuthorized = true))
        assertFalse("party" in sent[0], sent[0])
        for (field in listOf("\"party\":\"brought_by\"", "\"expectedOwnerId\":\"c1\"", "\"partyCustomerId\":\"\"", "\"broughtByRelation\":\"driver\"", "\"broughtByAuthorized\":true")) {
            assertTrue(field in sent[1], sent[1])
        }
    }
}
