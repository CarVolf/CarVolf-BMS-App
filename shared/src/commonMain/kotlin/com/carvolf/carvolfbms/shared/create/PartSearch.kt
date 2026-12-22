package com.carvolf.carvolfbms.shared.create

import com.carvolf.carvolfbms.shared.api.CataloguePart

/**
 * What a part picker shows for [query]: nothing until something is typed, then the parts that fit the document's car
 * and have every typed word in their name, number, brand or the cars they fit.
 */
fun searchParts(parts: List<CataloguePart>, query: String, limit: Int = 50): List<CataloguePart> {
    val words = query.lowercase().split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return emptyList()
    return parts.asSequence().filter { p ->
        val text = "${p.name} ${p.partNumber} ${p.brand.orEmpty()} ${p.fits}".lowercase()
        p.fitsVehicle && words.all { it in text }
    }.take(limit).toList()
}
