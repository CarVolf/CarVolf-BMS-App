package com.carvolf.carvolfbms.shared.create

import com.carvolf.carvolfbms.shared.api.GarageService
import com.carvolf.carvolfbms.shared.api.ServiceBody
import com.carvolf.carvolfbms.shared.api.ServicePartRow
import com.carvolf.carvolfbms.shared.api.rupeeText

/** A part row being edited; [key] tells rows apart while they are added and removed. */
data class ServicePartDraft(val key: Int, val partId: String? = null, val quantity: String = "1")

/**
 * A service as typed, for Add Service and Edit Service. The limits and messages are the server's
 * (`garageServiceSchema` in packages/core/src/features/services/schemas.ts), which checks everything again.
 */
data class ServiceForm(
    val name: String = "",
    /** "" is Other Services. */
    val category: String = "",
    /** Typing a new category instead of picking one in use. */
    val newCategory: Boolean = false,
    val sacCode: String = "9987",
    val price: String = "",
    val minutes: String = "",
    val timeUnit: String = MINUTES,
    val taxRate: String = "1800",
    val isActive: Boolean = true,
    val parts: List<ServicePartDraft> = emptyList(),
) {
    /** The typed time in minutes, or null when it isn't a number or doesn't come to whole minutes. */
    val totalMinutes: Int? get() = toMinutes(minutes, timeUnit)

    fun withPart() = copy(parts = parts + ServicePartDraft((parts.maxOfOrNull { it.key } ?: 0) + 1))

    fun withoutPart(key: Int) = copy(parts = parts.filter { it.key != key })

    fun editPart(key: Int, change: (ServicePartDraft) -> ServicePartDraft) = copy(parts = parts.map { if (it.key == key) change(it) else it })

    /** What to fix before saving, by the server's field names ("parts.1.quantity"); empty when it can be sent. */
    fun errors(): Map<String, String> = buildMap {
        when {
            name.isBlank() -> put("name", "Enter the service name.")
            name.trim().length > 100 -> put("name", "Keep the service name under 100 characters.")
        }
        if (newCategory && category.isBlank()) put("category", "Enter the category name.")
        else if (category.trim().length > 60) put("category", "Keep the category under 60 characters.")
        if (sacCode.isNotBlank() && !SAC.matches(sacCode.trim())) put("sacCode", "SAC is 4 to 8 digits, e.g. 9987.")
        when {
            price.isBlank() -> put("price", "Enter the price.")
            !PRICE.matches(price.trim().replace(",", "")) -> put("price", "Enter an amount in rupees, e.g. 1499 or 1499.50.")
        }
        val total = totalMinutes
        when {
            minutes.isBlank() -> put("minutes", "Enter the time.")
            total == null -> put("minutes", if (timeUnit == HOURS) "Enter hours as a number, e.g. 2 or 1.5." else "Enter whole minutes, e.g. 45.")
            total !in 5..14_400 -> put("minutes", "Enter a time between 5 minutes and 240 hours.")
        }
        if (parts.size > MAX_PARTS) put("parts", "Keep it to $MAX_PARTS parts.")
        val seen = mutableSetOf<String>()
        parts.forEachIndexed { i, p ->
            if (p.partId == null) put("parts.$i.partId", "Choose a part.")
            else if (!seen.add(p.partId)) put("parts.$i.partId", "This part is already listed.")
            if (!QUANTITY.matches(p.quantity.trim()) || p.quantity.none { it in '1'..'9' }) put("parts.$i.quantity", "Enter a quantity above 0, e.g. 1 or 3.5.")
        }
    }

    fun toBody() = ServiceBody(
        name = name.trim(), category = category.trim(), sacCode = sacCode.trim(), price = price.trim(),
        minutes = minutes.trim(), timeUnit = timeUnit, taxRate = taxRate, isActive = isActive,
        parts = parts.map { ServicePartRow(it.partId.orEmpty(), it.quantity.trim()) },
    )

    companion object {
        const val MINUTES = "min"
        const val HOURS = "hr"
        const val MAX_PARTS = 30
        private val SAC = Regex("[0-9]{4,8}")
        private val PRICE = Regex("[0-9]{1,7}(\\.[0-9]{1,2})?")
        private val QUANTITY = Regex("[0-9]{1,6}(\\.[0-9]{1,3})?")
        private val WHOLE = Regex("[0-9]{1,8}")
        private val HOUR = Regex("[0-9]{1,6}(\\.[0-9]{1,2})?")

        /** "90" min → 90; "1.5" hr → 90. In whole numbers, so no hour is lost to rounding. */
        fun toMinutes(value: String, unit: String): Int? {
            val s = value.trim()
            if (unit == MINUTES) return if (WHOLE.matches(s)) s.toInt() else null
            if (!HOUR.matches(s)) return null
            val hundredths = (s.substringBefore('.') + s.substringAfter('.', "").padEnd(2, '0')).toInt() * 60
            return if (hundredths % 100 == 0) hundredths / 100 else null
        }

        /** The saved service, ready to edit: whole hours in hours, anything else in minutes. */
        fun of(s: GarageService): ServiceForm {
            val hours = s.minutes >= 60 && s.minutes % 60 == 0
            return ServiceForm(
                name = s.name, category = s.category.orEmpty(), sacCode = s.sacCode.orEmpty(), price = rupeeText(s.price),
                minutes = (if (hours) s.minutes / 60 else s.minutes).toString(), timeUnit = if (hours) HOURS else MINUTES,
                taxRate = s.taxRate.toString(), isActive = s.isActive,
                parts = s.parts.mapIndexed { i, p -> ServicePartDraft(i + 1, p.partId, if ('.' in p.quantity) p.quantity.trimEnd('0').trimEnd('.') else p.quantity) },
            )
        }
    }
}

/** The services whose name, category or SAC has [query] in it, as the web's search. */
fun searchServices(services: List<GarageService>, query: String): List<GarageService> {
    val q = query.trim()
    if (q.isEmpty()) return services
    return services.filter { s -> listOfNotNull(s.name, s.category, s.sacCode).any { it.contains(q, ignoreCase = true) } }
}

/** Categories in use, by name. */
fun serviceCategories(services: List<GarageService>): List<String> = services.mapNotNull { it.category }.distinct().sortedBy { it.lowercase() }

/** Services by category, in name order; those without one last, under a null key. */
fun servicesByCategory(services: List<GarageService>): List<Pair<String?, List<GarageService>>> {
    val groups = services.groupBy { it.category }
    return (serviceCategories(services) + null).mapNotNull { c -> groups[c]?.let { c to it } }
}
