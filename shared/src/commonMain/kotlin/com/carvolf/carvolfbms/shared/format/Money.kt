package com.carvolf.carvolfbms.shared.format

/** Indian grouping: 1,23,456. */
fun groupIndian(value: Long): String {
    val negative = value < 0
    val digits = (if (negative) -value else value).toString()
    val grouped = if (digits.length <= 3) digits else {
        val head = digits.dropLast(3).reversed().chunked(2).joinToString(",").reversed()
        "$head,${digits.takeLast(3)}"
    }
    return if (negative) "-$grouped" else grouped
}

/** Paise as the web's catalogue shows them: "₹4,999" for whole rupees, "₹4,999.50" otherwise. */
fun formatRupees(paise: Long): String {
    val negative = paise < 0
    val abs = if (negative) -paise else paise
    val rupees = groupIndian(abs / 100)
    val rest = abs % 100
    val text = if (rest == 0L) "₹$rupees" else "₹$rupees.${rest.toString().padStart(2, '0')}"
    return if (negative) "-$text" else text
}

/** A chart's value in lakh of rupees (₹1,00,000), from paise. */
fun lakh(paise: Long): Float = (paise / 100.0 / 100_000.0).toFloat()

/** 4.25 → "4.3": one decimal place, as the web's ratings and rates. */
fun formatOneDecimal(value: Double): String {
    // Halves round up (4.25 → 4.3), as the web; kotlin.math.round would round them to even.
    val tenths = kotlin.math.floor(value * 10 + 0.5).toLong()
    val sign = if (tenths < 0) "-" else ""
    val abs = kotlin.math.abs(tenths)
    return "$sign${abs / 10}.${abs % 10}"
}

/** "3 invoices", "1 invoice", "1,204 receipts". */
fun plural(n: Int, word: String): String = "${groupIndian(n.toLong())} $word${if (n == 1) "" else "s"}"

/** Average turnaround as "5h 20m" or "45m"; "—" when nothing was timed. */
fun formatTurnaround(minutes: Double?): String {
    val m = minutes?.let { kotlin.math.floor(it + 0.5).toLong() } ?: return "—"
    return if (m < 60) "${m}m" else "${m / 60}h ${(m % 60).toString().padStart(2, '0')}m"
}

/** The web's Rework Rate, failed QC attempts out of all: "5.6% (1/18)"; "—" with no attempts. */
fun formatRework(fails: Int, attempts: Int): String =
    if (attempts == 0) "—" else "${formatOneDecimal(fails * 100.0 / attempts)}% ($fails/$attempts)"
