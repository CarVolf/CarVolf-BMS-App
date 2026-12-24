package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.ApiException
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import com.carvolf.carvolfbms.shared.create.ServiceForm
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ServiceApiTest {
    private val session = InMemorySessionStore().apply { saveToken("tok.sig"); selectGarage("g1", "b1") }
    private val sent = mutableListOf<Triple<HttpMethod, String, String>>()

    private fun client(answer: String, status: HttpStatusCode = HttpStatusCode.OK) = ApiClient(ApiConfig("https://garage.example"), session, MockEngine { request ->
        sent += Triple(request.method, request.url.encodedPath, request.body.toByteArray().decodeToString())
        respond(answer, status, headersOf(HttpHeaders.ContentType, "application/json"))
    })

    @Test
    fun readsTheListAndWhetherThisPersonMayEdit() = runTest {
        val row = """{"id":"s1","name":"Brake Service","category":null,"sacCode":null,"price":149950,"minutes":90,"taxRate":1800,"isActive":false,"parts":[{"partId":"p1","quantity":"3.500"}]}"""
        val answer = client("""{"data":{"canEdit":true,"services":[$row]}}""").garageServices()
        assertTrue(answer.canEdit)
        assertEquals(149_950L, answer.services.single().price)
        assertEquals("3.500", answer.services.single().parts.single().quantity)
        assertFalse(client("""{"data":{"services":[]}}""").garageServices().canEdit)
        assertEquals(HttpMethod.Get to "/api/v1/services", sent.first().first to sent.first().second)
    }

    /** The client leaves Kotlin defaults out of the JSON; the server would then keep the old parts, or refuse the form. */
    @Test
    fun everyFieldIsSentEvenWhenEmptyOrOff() = runTest {
        val form = ServiceForm(name = " Brake Service ", sacCode = "", price = "0", minutes = "45", isActive = false)
        val api = client("""{"data":{"id":"s1"},"message":"Brake Service saved."}""")
        assertEquals("Brake Service saved.", api.saveService("s1", form.toBody()).message)
        api.saveService(null, form.withPart().editPart(1) { it.copy(partId = "p1", quantity = "2") }.toBody())
        val expected = """{"name":"Brake Service","category":"","sacCode":"","price":"0","minutes":"45","timeUnit":"min","taxRate":"1800","isActive":false,"parts":[]}"""
        assertEquals(HttpMethod.Put to "/api/v1/services/s1", sent[0].first to sent[0].second)
        assertEquals(Json.parseToJsonElement(expected), Json.parseToJsonElement(sent[0].third))
        assertEquals(HttpMethod.Post to "/api/v1/services", sent[1].first to sent[1].second)
        assertTrue(""""parts":[{"partId":"p1","quantity":"2"}]""" in sent[1].third, sent[1].third)
    }

    @Test
    fun theOtherChangesReturnTheServersMessage() = runTest {
        val api = client("""{"data":null,"message":"Done."}""")
        assertEquals("Done.", api.setServiceActive("s1", false))
        assertEquals("Done.", api.renameServiceCategory("Washing", "Car Care"))
        assertEquals("Done.", api.deleteServiceCategory("Car Care"))
        assertEquals("Archived.", client("""{"data":{"archived":true},"message":"Archived."}""").deleteService("s1"))
        assertEquals(
            listOf(
                Triple(HttpMethod.Post, "/api/v1/services/s1/status", """{"active":false}"""),
                Triple(HttpMethod.Post, "/api/v1/services/categories/rename", """{"from":"Washing","to":"Car Care"}"""),
                Triple(HttpMethod.Post, "/api/v1/services/categories/delete", """{"name":"Car Care"}"""),
                Triple(HttpMethod.Delete, "/api/v1/services/s1", ""),
            ),
            sent,
        )
    }

    @Test
    fun aRefusalKeepsTheServersReason() = runTest {
        val off = assertFailsWith<ApiException> { client("""{"error":{"code":"forbidden","message":"Services aren't turned on for this garage."}}""", HttpStatusCode.Forbidden).garageServices() }
        assertEquals(403 to "Services aren't turned on for this garage.", off.status to off.message)
        val taken = assertFailsWith<ApiException> {
            client("""{"error":{"code":"validation_failed","message":"Check.","fieldErrors":{"parts.1.partId":["Choose again."]}}}""", HttpStatusCode.UnprocessableEntity).saveService(null, ServiceForm().toBody())
        }
        assertEquals(listOf("Choose again."), taken.fieldErrors["parts.1.partId"])
    }
}
