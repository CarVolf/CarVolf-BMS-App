package com.carvolf.carvolfbms.shared

import com.carvolf.carvolfbms.shared.api.GarageService
import com.carvolf.carvolfbms.shared.api.ServicePartRow
import com.carvolf.carvolfbms.shared.create.ServiceForm
import com.carvolf.carvolfbms.shared.create.ServicePartDraft
import com.carvolf.carvolfbms.shared.create.searchServices
import com.carvolf.carvolfbms.shared.create.serviceCategories
import com.carvolf.carvolfbms.shared.create.servicesByCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The same limits and messages as the server's garageServiceSchema. */
class ServiceFormTest {
    private val valid = ServiceForm(name = "Wheel Alignment", price = "799", minutes = "45")
    private fun service(id: String, name: String, category: String? = null, sac: String? = "9987") = GarageService(id, name, category, sac, 79_900, 45, 1800, true)

    @Test
    fun timeComesToWholeMinutes() {
        assertEquals(90, ServiceForm.toMinutes("90", "min"))
        assertEquals(90, ServiceForm.toMinutes(" 1.5 ", "hr"))
        assertEquals(75, ServiceForm.toMinutes("1.25", "hr"))
        assertEquals(69, ServiceForm.toMinutes("1.15", "hr"))
        assertNull(ServiceForm.toMinutes("1.5", "min"))
        assertNull(ServiceForm.toMinutes("1.33", "hr"))
        assertNull(ServiceForm.toMinutes("1.333", "hr"))
        assertNull(ServiceForm.toMinutes("1.", "hr"))
        assertNull(ServiceForm.toMinutes("", "hr"))
        assertNull(ServiceForm.toMinutes("99999999999999", "min"))
    }

    @Test
    fun aValidFormHasNoErrors() {
        assertEquals(emptyMap(), valid.errors())
        assertEquals(emptyMap(), valid.copy(sacCode = "", price = "1,499.50", minutes = "240", timeUnit = "hr").errors())
        assertEquals(emptyMap(), valid.copy(parts = listOf(ServicePartDraft(1, "p1", "3.5"), ServicePartDraft(2, "p2", "0.001"))).errors())
    }

    @Test
    fun eachFieldSaysWhatToFix() {
        assertEquals(
            mapOf("name" to "Enter the service name.", "price" to "Enter the price.", "minutes" to "Enter the time."),
            ServiceForm().errors(),
        )
        assertEquals("Keep the service name under 100 characters.", valid.copy(name = "a".repeat(101)).errors()["name"])
        assertEquals("Keep the category under 60 characters.", valid.copy(category = "a".repeat(61)).errors()["category"])
        assertEquals("Enter the category name.", valid.copy(newCategory = true).errors()["category"])
        assertEquals("SAC is 4 to 8 digits, e.g. 9987.", valid.copy(sacCode = "998").errors()["sacCode"])
        assertEquals("Enter an amount in rupees, e.g. 1499 or 1499.50.", valid.copy(price = "1.999").errors()["price"])
        assertEquals("Enter an amount in rupees, e.g. 1499 or 1499.50.", valid.copy(price = "12345678").errors()["price"])
        assertEquals("Enter whole minutes, e.g. 45.", valid.copy(minutes = "4.5").errors()["minutes"])
        assertEquals("Enter hours as a number, e.g. 2 or 1.5.", valid.copy(minutes = "1.33", timeUnit = "hr").errors()["minutes"])
        for ((time, unit) in listOf("4" to "min", "14401" to "min", "241" to "hr")) {
            assertEquals("Enter a time between 5 minutes and 240 hours.", valid.copy(minutes = time, timeUnit = unit).errors()["minutes"])
        }
    }

    @Test
    fun partErrorsNameTheirPlaceInTheList() {
        val form = valid.copy(parts = listOf(ServicePartDraft(4, "p1", "0"), ServicePartDraft(5, "p1", "1"), ServicePartDraft(6, null, "1.2345")))
        assertEquals(
            mapOf(
                "parts.0.quantity" to "Enter a quantity above 0, e.g. 1 or 3.5.",
                "parts.1.partId" to "This part is already listed.",
                "parts.2.partId" to "Choose a part.",
                "parts.2.quantity" to "Enter a quantity above 0, e.g. 1 or 3.5.",
            ),
            form.errors(),
        )
        assertEquals("Keep it to 30 parts.", valid.copy(parts = List(31) { ServicePartDraft(it, "p$it") }).errors()["parts"])
    }

    @Test
    fun partRowsAreAddedEditedAndRemovedByKey() {
        val two = valid.withPart().withPart()
        assertEquals(listOf(1, 2), two.parts.map { it.key })
        val one = two.withoutPart(1).editPart(2) { it.copy(partId = "p9", quantity = "2") }
        assertEquals(listOf(ServicePartDraft(2, "p9", "2")), one.parts)
        assertEquals(3, one.withPart().parts.last().key)
    }

    @Test
    fun aSavedServiceOpensAsItWasTyped() {
        val saved = GarageService("s1", "Full Service", "Mechanical", null, 149_950, 120, 500, false, listOf(ServicePartRow("p1", "3.500"), ServicePartRow("p2", "10.000")))
        val form = ServiceForm.of(saved)
        assertEquals(ServiceForm("Full Service", "Mechanical", false, "", "1499.50", "2", "hr", "500", false, listOf(ServicePartDraft(1, "p1", "3.5"), ServicePartDraft(2, "p2", "10"))), form)
        assertEquals(emptyMap(), form.errors())
        assertEquals("90" to "min", ServiceForm.of(saved.copy(minutes = 90)).let { it.minutes to it.timeUnit })
    }

    @Test
    fun theListIsSearchedAndGroupedAsOnTheWeb() {
        val all = listOf(service("1", "Foam Wash", "washing"), service("2", "Brake Service", "Mechanical", "998714"), service("3", "Battery Check"), service("4", "Oil Change", "Mechanical", null))
        assertEquals(listOf("1"), searchServices(all, " WASH ").map { it.id })
        assertEquals(listOf("2", "4"), searchServices(all, "mechan").map { it.id })
        assertEquals(listOf("2"), searchServices(all, "8714").map { it.id })
        assertEquals(all, searchServices(all, " "))
        assertEquals(listOf("Mechanical", "washing"), serviceCategories(all))
        assertEquals(listOf("Mechanical" to listOf("2", "4"), "washing" to listOf("1"), null to listOf("3")), servicesByCategory(all).map { (c, s) -> c to s.map { it.id } })
        assertEquals(emptyList(), servicesByCategory(emptyList()))
    }
}
