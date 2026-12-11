package com.carvolf.carvolfbms.shared.create

import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.EstimateChargeLine
import com.carvolf.carvolfbms.shared.api.EstimatePartLine
import com.carvolf.carvolfbms.shared.api.EstimateServiceLine
import com.carvolf.carvolfbms.shared.api.InvoiceLineBody
import com.carvolf.carvolfbms.shared.api.ServicePart
import com.carvolf.carvolfbms.shared.api.rupeeText

/** What a line bills for. Services and parts can come from the catalogue; charges are typed. */
enum class LineKind(val key: String, val label: String) {
    Service("service", "Service"),
    Part("part", "Part"),
    Labour("labour", "Labour"),
    Other("other", "Other"),
}

/**
 * One line of an estimate or counter sale as the form holds it: text, as typed. [catalogueId] is the service or
 * part picked from the catalogue, or "" for a line typed by hand. [unitPrice] is rupees before GST, [taxRate]
 * basis points ("1800").
 */
data class DraftLine(
    val key: Long,
    val kind: LineKind,
    val catalogueId: String = "",
    val description: String = "",
    val quantity: String = "1",
    val unit: String = "nos",
    val unitPrice: String = "",
    val taxRate: String = "1800",
    val minutes: String = "",
    val hsnSac: String = "",
) {
    val fromCatalogue: Boolean get() = catalogueId.isNotEmpty()

    /** Price × quantity in paise, or null while either can't be read. */
    fun amountPaise(): Long? {
        val price = rupeesToPaise(unitPrice) ?: return null
        val milli = quantityMilli(quantity) ?: return null
        return price * milli / 1000
    }

    companion object {
        fun of(key: Long, service: CatalogueService) = DraftLine(
            key, LineKind.Service, catalogueId = service.id, description = service.name,
            unitPrice = rupeeText(service.unitPrice), taxRate = service.taxRate.toString(),
            minutes = service.minutes?.toString().orEmpty(), hsnSac = service.sacCode.orEmpty(),
        )

        /** A part a job card service brings with it, at its selling price ("1.000" → "1"). */
        fun of(key: Long, part: ServicePart) = DraftLine(
            key, LineKind.Part, catalogueId = part.partId, description = part.name, unit = part.unit,
            quantity = part.quantity.let { if ('.' in it) it.trimEnd('0').trimEnd('.') else it },
            unitPrice = rupeeText(part.unitPrice), taxRate = part.taxRate.toString(),
        )

        fun of(key: Long, part: CataloguePart) = DraftLine(
            key, LineKind.Part, catalogueId = part.id, description = part.name, unit = part.unit,
            unitPrice = rupeeText(part.unitPrice), taxRate = part.taxRate.toString(), hsnSac = part.hsnCode.orEmpty(),
        )
    }
}

/** "450.50" → 45050; null when it isn't rupees with up to two decimals (₹, commas and spaces are ignored). */
fun rupeesToPaise(text: String): Long? {
    val clean = text.filterNot { it == '₹' || it == ',' || it.isWhitespace() }
    if (!Regex("""^\d{1,9}(\.\d{1,2})?$""").matches(clean)) return null
    val (whole, frac) = clean.split('.').let { it[0] to it.getOrElse(1) { "" } }
    return whole.toLong() * 100 + frac.padEnd(2, '0').toLong()
}

/** "1.5" → 1500; null unless a quantity above 0 with up to three decimals. */
fun quantityMilli(text: String): Long? {
    val clean = text.trim()
    if (!Regex("""^\d{1,7}(\.\d{1,3})?$""").matches(clean)) return null
    val (whole, frac) = clean.split('.').let { it[0] to it.getOrElse(1) { "" } }
    return (whole.toLong() * 1000 + frac.padEnd(3, '0').toLong()).takeIf { it > 0 }
}

/** The lines before discount and GST, in paise; null while any line's price or quantity can't be read. */
fun subtotalPaise(lines: List<DraftLine>): Long? = lines.fold(0L as Long?) { sum, line -> sum?.let { s -> line.amountPaise()?.let { s + it } } }

/**
 * An estimate's lines in the web's shape: services, parts and charges, with where each draft went so the server's
 * field errors ("parts.0.unitPrice") can be shown on the right line. Estimate services and charges have no quantity.
 */
class EstimateLines(lines: List<DraftLine>) {
    val services: List<EstimateServiceLine>
    val parts: List<EstimatePartLine>
    val charges: List<EstimateChargeLine>
    private val keys: Map<String, Long>

    init {
        val s = lines.filter { it.kind == LineKind.Service }
        val p = lines.filter { it.kind == LineKind.Part }
        val c = lines.filter { it.kind == LineKind.Labour || it.kind == LineKind.Other }
        services = s.map { EstimateServiceLine(!it.fromCatalogue, it.catalogueId, it.description.trim(), it.minutes.trim(), it.unitPrice.trim(), it.taxRate) }
        parts = p.map { EstimatePartLine(it.catalogueId, it.description.trim(), it.quantity.trim(), it.unitPrice.trim(), it.taxRate) }
        charges = c.map { EstimateChargeLine(it.kind.key, it.description.trim(), it.unitPrice.trim(), it.taxRate) }
        keys = buildMap {
            s.forEachIndexed { i, l -> put("services.$i", l.key) }
            p.forEachIndexed { i, l -> put("parts.$i", l.key) }
            c.forEachIndexed { i, l -> put("charges.$i", l.key) }
        }
    }

    /** The server's field errors per draft line key; errors not about a line are left out. */
    fun lineErrors(fieldErrors: Map<String, List<String>>): Map<Long, String> = errorsByLine(fieldErrors, keys)
}

/** A counter sale's lines in the web's shape, with the same error mapping ("lines.2.quantity"). */
class InvoiceLines(lines: List<DraftLine>) {
    val lines: List<InvoiceLineBody> = lines.map {
        InvoiceLineBody(
            kind = it.kind.key,
            custom = !it.fromCatalogue,
            garageServiceId = if (it.kind == LineKind.Service) it.catalogueId else "",
            partId = if (it.kind == LineKind.Part) it.catalogueId else "",
            description = it.description.trim(),
            hsnSac = it.hsnSac.trim(),
            quantity = it.quantity.trim(),
            unit = it.unit.trim(),
            unitPrice = it.unitPrice.trim(),
            discount = "",
            taxRate = it.taxRate,
        )
    }
    private val keys: Map<String, Long> = lines.mapIndexed { i, l -> "lines.$i" to l.key }.toMap()

    fun lineErrors(fieldErrors: Map<String, List<String>>): Map<Long, String> = errorsByLine(fieldErrors, keys)
}

private fun errorsByLine(fieldErrors: Map<String, List<String>>, keys: Map<String, Long>): Map<Long, String> = buildMap {
    for ((field, messages) in fieldErrors) {
        val prefix = field.split('.').take(2).joinToString(".")
        val key = keys[prefix] ?: continue
        if (key !in this) messages.firstOrNull()?.let { put(key, it) }
    }
}

/**
 * The parts of [service] to add with it on Create Job Card, as the web does: those not on the draft already,
 * because the server refuses the same part twice.
 */
fun serviceParts(lines: List<DraftLine>, service: CatalogueService): List<ServicePart> {
    val onDraft = lines.filter { it.kind == LineKind.Part }.map { it.catalogueId }.toSet()
    return service.parts.filter { it.partId !in onDraft }
}
