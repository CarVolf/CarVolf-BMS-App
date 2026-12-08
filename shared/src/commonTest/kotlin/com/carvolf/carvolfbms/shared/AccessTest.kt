package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.Access
import com.carvolf.carvolfbms.shared.api.Right
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AccessTest {
    private fun access(json: String) = Access.from(Json.parseToJsonElement(json).jsonObject)

    @Test
    fun nullAccessGrantsNothing() {
        assertFalse(Access.from(null).can("dashboard"))
        assertFalse(Access.None.can("job_sheets"))
    }

    @Test
    fun needsBothTheGarageModuleAndTheRoleRight() {
        val a = access("""{"modules":["dashboard","inventory"],"permissions":{"dashboard":["view"],"delivery":["view","edit"]}}""")
        assertTrue(a.can("dashboard"))
        // Role grants delivery, but the garage doesn't have it.
        assertFalse(a.can("delivery"))
        // Garage has inventory, but the role grants nothing on it.
        assertFalse(a.can("inventory"))
    }

    @Test
    fun checksTheRequestedRight() {
        val a = access("""{"modules":["delivery"],"permissions":{"delivery":["view"]}}""")
        assertTrue(a.can("delivery", Right.View))
        assertFalse(a.can("delivery", Right.Edit))
    }

    @Test
    fun malformedPartsGrantNothing() {
        val a = access("""{"modules":["dashboard","job_sheets",7],"permissions":{"dashboard":"view","job_sheets":[1,"view",null]},"extra":true}""")
        // A right list that isn't a list grants nothing.
        assertFalse(a.can("dashboard"))
        // Valid rights in a mixed list still count, as the web's sanitizePermissions keeps them.
        assertTrue(a.can("job_sheets"))
        assertFalse(a.can("job_sheets", Right.Edit))
        // A modules value that isn't a list grants nothing.
        assertFalse(access("""{"modules":"job_sheets","permissions":{"job_sheets":["view"]}}""").can("job_sheets"))
        assertFalse(Access.from(JsonObject(emptyMap())).can("dashboard"))
    }
}
