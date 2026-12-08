package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.ApiClient
import com.carvolf.carvolfbms.shared.api.ApiConfig
import com.carvolf.carvolfbms.shared.api.rights
import com.carvolf.carvolfbms.shared.auth.AuthRepository
import com.carvolf.carvolfbms.shared.auth.InMemorySessionStore
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthRepositoryTest {
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    /** /me answers with the garage the request asked for; garage g2 grants inventory, g1 job cards. */
    private fun repository(session: InMemorySessionStore): AuthRepository {
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/me" -> {
                    val garage = request.headers[ApiClient.GARAGE_HEADER] ?: "g1"
                    val module = if (garage == "g2") "inventory" else "job_sheets"
                    respond(
                        """{"data":{"user":{"id":"u1","name":"Ravi","email":"r@x.in"},"garage":{"id":"$garage","name":"G","code":"G","status":"active"},
                           "access":{"modules":["$module"],"permissions":{"$module":["view"]}}}}""",
                        HttpStatusCode.OK, jsonHeaders,
                    )
                }
                "/api/v1/auth/sign-in" -> respond("""{"data":{"token":"new.sig","user":{"id":"u2","name":"B","email":"b@x.in"}}}""", HttpStatusCode.OK, jsonHeaders)
                else -> respond("""{"data":null}""", HttpStatusCode.OK, jsonHeaders)
            }
        }
        return AuthRepository(ApiClient(ApiConfig("https://garage.example"), session, engine), session)
    }

    @Test
    fun meAndSwitchGarageKeepTheCurrentAccess() = runTest {
        val auth = repository(InMemorySessionStore().apply { saveToken("t.s") })
        assertNull(auth.current.value)

        auth.me()
        assertTrue(auth.current.value!!.rights.can("job_sheets"))

        auth.switchGarage("g2")
        val rights = auth.current.value!!.rights
        assertTrue(rights.can("inventory"))
        assertFalse(rights.can("job_sheets"))
    }

    @Test
    fun signOutAndForgetClearTheCurrentPerson() = runTest {
        val session = InMemorySessionStore().apply { saveToken("t.s") }
        val auth = repository(session)
        auth.me()
        auth.signOut()
        assertNull(auth.current.value)

        session.saveToken("t.s")
        auth.me()
        auth.forgetOnThisDevice()
        assertNull(auth.current.value)
    }

    @Test
    fun signInDropsThePreviousPerson() = runTest {
        val session = InMemorySessionStore().apply { saveToken("t.s") }
        val auth = repository(session)
        auth.me()
        auth.signIn("b@x.in", "pw")
        assertNull(auth.current.value)
        assertEquals("new.sig", session.token())
    }
}
