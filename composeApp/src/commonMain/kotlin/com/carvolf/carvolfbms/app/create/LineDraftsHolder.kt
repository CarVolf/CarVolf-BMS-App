package com.carvolf.carvolfbms.app.create

import com.carvolf.carvolfbms.shared.api.CataloguePart
import com.carvolf.carvolfbms.shared.api.CatalogueService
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
}

internal fun List<DraftLine>.replace(line: DraftLine) = map { if (it.key == line.key) line else it }
internal fun List<DraftLine>.without(key: Long) = filterNot { it.key == key }
