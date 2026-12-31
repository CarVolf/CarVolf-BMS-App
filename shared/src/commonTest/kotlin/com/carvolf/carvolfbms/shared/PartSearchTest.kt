package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.create.searchParts
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PartSearchTest {
    private fun part(id: String, name: String, fits: String = "Universal", fitsVehicle: Boolean = true) =
        CataloguePart(id, "PN-$id", name, brand = "Bosch", unitPrice = 100, taxRate = 1800, fits = fits, fitsVehicle = fitsVehicle)

    private val parts = listOf(
        part("1", "Front Brake Pad", "Volkswagen Polo"),
        part("2", "Front Brake Pad", "Maruti Suzuki Swift", fitsVehicle = false),
        part("3", "Engine Oil 5W-30"),
    )

    private fun ids(query: String) = searchParts(parts, query).map { it.id }

    @Test
    fun nothingShowsUntilSomethingIsTyped() {
        assertTrue(ids("").isEmpty())
        assertTrue(ids("   ").isEmpty())
    }

    @Test
    fun onlyPartsThatFitTheCarShow() {
        assertEquals(listOf("1"), ids("brake"))
        assertTrue(ids("PN-2").isEmpty())
        assertEquals(listOf("3"), ids("oil"))
    }

    @Test
    fun everyTypedWordMustMatchInAnyOrder() {
        assertEquals(listOf("1"), ids(" pad FRONT bosch"))
        assertEquals(listOf("1"), ids("polo"))
        assertTrue(ids("brake disc").isEmpty())
    }

    @Test
    fun showAllPartsSearchesEveryPartWithTheFittingOnesFirst() {
        fun all(query: String, limit: Int = 50) = searchParts(parts.reversed(), query, limit, includeNonFitting = true).map { it.id }
        assertEquals(listOf("1", "2"), all("brake"))
        assertEquals(listOf("2"), all("swift"))
        assertTrue(all("").isEmpty())
        assertEquals(listOf("1"), all("brake", limit = 1))
    }

    @Test
    fun theListIsCapped() {
        assertEquals(50, searchParts(List(80) { part("$it", "Bulb") }, "bulb").size)
    }
}
