package com.carvolf.carvolfbms.app.create

import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
import com.carvolf.carvolfbms.shared.api.ServicePart
import com.carvolf.carvolfbms.shared.api.rupeeText
import com.carvolf.carvolfbms.shared.create.DraftLine
import com.carvolf.carvolfbms.shared.create.LineKind

/** Adds, changes and removes draft lines, giving each a key of its own. Used inside a view model's state update. */
internal class LineKeys {
    private var next = 1L

    fun service(lines: List<DraftLine>, service: CatalogueService?): List<DraftLine> =
        lines + (service?.let { DraftLine.of(next++, it) } ?: DraftLine(next++, LineKind.Service))

    fun part(lines: List<DraftLine>, part: CataloguePart?): List<DraftLine> =
        lines + (part?.let { DraftLine.of(next++, it) } ?: DraftLine(next++, LineKind.Part))

    fun charge(lines: List<DraftLine>): List<DraftLine> = lines + DraftLine(next++, LineKind.Labour)

    /**
     * Job cards: a catalogue service and the parts it uses (Settings → Service Parts), as the web's Create Job Card
     * adds them. A part already on the draft is left alone: the server refuses the same part twice.
     */
    fun serviceWithParts(lines: List<DraftLine>, service: CatalogueService): List<DraftLine> {
        val onDraft = lines.filter { it.kind == LineKind.Part }.map { it.catalogueId }.toSet()
        val parts = service.parts.filter { it.partId !in onDraft }.map { part(it) }
        return service(lines, service) + parts
    }

    private fun part(p: ServicePart) = DraftLine(
        next++, LineKind.Part, catalogueId = p.partId, description = p.name, unit = p.unit,
        quantity = p.quantity.let { if ('.' in it) it.trimEnd('0').trimEnd('.') else it },
        unitPrice = rupeeText(p.unitPrice), taxRate = p.taxRate.toString(),
    )
}

internal fun List<DraftLine>.replace(line: DraftLine) = map { if (it.key == line.key) line else it }
internal fun List<DraftLine>.without(key: Long) = filterNot { it.key == key }
