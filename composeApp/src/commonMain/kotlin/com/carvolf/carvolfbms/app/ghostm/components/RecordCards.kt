package com.carvolf.carvolfbms.app.ghostm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmStroke
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType
import com.carvolf.carvolfbms.app.ghostm.tokens.Tone

/*
 * Record cards: one card per vehicle, customer or service job, for lists and the top of a detail screen.
 * They take plain values; the screen passes its status badge (from Status.kt) through `status`.
 */

/**
 * A vehicle in full, for the top of its page: the name with its [status] badge, registration, make year and up to
 * three [facts] in a row (Last Service, Fuel Type, Mileage).
 */
@Composable
fun GmVehicleCard(
    model: String,
    registration: String,
    modifier: Modifier = Modifier,
    makeYear: String? = null,
    facts: List<Pair<String, String>> = emptyList(),
    status: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = GmTheme.colors
    GmCard(modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                CardTitle(model)
                Registration(registration)
                if (makeYear != null) Fact("Make Year", makeYear)
            }
            status?.invoke()
        }
        if (facts.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                facts.forEach { (label, value) ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                        Text(label, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1)
                        Text(value, style = GmType.body, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

/** A vehicle in a list: the name, registration, owner, then the model year and fuel on one line. Null values are left out. */
@Composable
fun GmVehicleRowCard(
    model: String,
    registration: String,
    modifier: Modifier = Modifier,
    owner: String? = null,
    makeYear: String? = null,
    fuel: String? = null,
    onClick: (() -> Unit)? = null,
) {
    GmCard(modifier, onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
            CardTitle(model)
            Registration(registration)
            if (owner != null) Fact("Owner", owner)
            if (makeYear != null || fuel != null) {
                // The year keeps its width; a long fuel name takes what is left and ellipsizes.
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.lg)) {
                    if (makeYear != null) Fact("Model", makeYear)
                    if (fuel != null) Fact("Fuel", fuel, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Registration(text: String) {
    Text(text, style = GmType.code, color = GmTheme.colors.textLink, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/**
 * A customer: avatar, name, [tier] badge, vehicle count, last visit, then phone, email and address.
 * Lines whose value is null are left out.
 */
@Composable
fun GmCustomerCard(
    name: String,
    modifier: Modifier = Modifier,
    tier: (@Composable () -> Unit)? = null,
    vehicles: Int? = null,
    lastVisit: String? = null,
    phone: String? = null,
    email: String? = null,
    address: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = GmTheme.colors
    GmCard(modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.md)) {
            GmAvatar(name, size = AvatarSize.Large)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    CardTitle(name, Modifier.weight(1f, fill = false))
                    tier?.invoke()
                }
                if (vehicles != null || lastVisit != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        if (vehicles != null) Tag(if (vehicles == 1) "1 Vehicle" else "$vehicles Vehicles")
                        if (lastVisit != null) Fact("Last Visit", lastVisit, small = true)
                    }
                }
            }
        }
        if (phone != null || email != null || address != null) {
            GmDivider()
            phone?.let { ContactLine(GmIcons.Phone, it) }
            email?.let { ContactLine(GmIcons.Mail, it) }
            address?.let { ContactLine(GmIcons.Map, it) }
        }
    }
}

/**
 * A service job: job number, registration, [status], the service ([title], optional), the numbered [requests] in a
 * bordered "Service Requested" box, label–value facts two to a row (Owner, Vehicle, Advisor, Engineer; null values
 * are left out) and, with [timeValue], the time to completion over a bar at [progress], with [timeUnit] beside it
 * ("2:36 Hours"). [overdue] turns the time and the bar red.
 */
@Composable
fun GmServiceCard(
    jobNumber: String,
    title: String?,
    modifier: Modifier = Modifier,
    registration: String? = null,
    status: (@Composable () -> Unit)? = null,
    requests: List<String> = emptyList(),
    requestsLabel: String = "Service Requested",
    facts: List<Pair<String, String?>> = emptyList(),
    timeLabel: String = "Approx Completion Time",
    timeValue: String? = null,
    timeUnit: String? = null,
    progress: Float? = null,
    overdue: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val colors = GmTheme.colors
    GmCard(modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Text(jobNumber, style = GmType.code, color = colors.textLink, maxLines = 1)
            if (registration != null) Tag(registration, mono = true)
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { status?.invoke() }
        }
        if (title != null) CardTitle(title)
        if (requests.isNotEmpty()) {
            Column(
                Modifier.fillMaxWidth().border(GmStroke.hairline, colors.border, GmRadius.controlShape).padding(horizontal = GmSpacing.md, vertical = GmSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs),
            ) {
                Text("$requestsLabel:", style = GmType.body, color = colors.textLink)
                requests.forEachIndexed { i, r -> Text("${i + 1}.  $r", style = GmType.body, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis) }
            }
            GmDivider()
        }
        val shown = facts.mapNotNull { (label, value) -> value?.let { label to it } }
        if (shown.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
                shown.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                        pair.forEach { (label, value) -> Fact(label, value, Modifier.weight(1f)) }
                        if (pair.size == 1) Box(Modifier.weight(1f))
                    }
                }
            }
        }
        if (timeValue != null) {
            // With a requests box the divider sits above the facts; without one it separates the time.
            if (requests.isEmpty()) GmDivider()
            Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(timeLabel, style = GmType.bodySmall, color = colors.textSecondary, modifier = Modifier.weight(1f))
                    Text(timeValue, style = GmType.label, color = if (overdue) colors.errorText else colors.textLink, maxLines = 1)
                    if (timeUnit != null) Text(" $timeUnit", style = GmType.caption, color = colors.textMuted, maxLines = 1)
                }
                if (progress != null) GmProgressBar(progress, "$timeLabel: $timeValue${timeUnit?.let { " $it" }.orEmpty()}", tone = if (overdue) Tone.Error else null)
            }
        }
    }
}

@Composable
private fun CardTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text, style = GmType.h3, color = GmTheme.colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() },
    )
}

/** "Owner: Sufiyan Jin", the label muted. */
@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier, small: Boolean = false) {
    val colors = GmTheme.colors
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.textMuted)) { append("$label: ") }
            withStyle(SpanStyle(color = colors.textPrimary)) { append(value) }
        },
        style = if (small) GmType.bodySmall else GmType.body,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** A small blue label: a vehicle count, a registration. */
@Composable
private fun Tag(text: String, mono: Boolean = false) {
    val colors = GmTheme.colors
    Box(Modifier.background(colors.primarySubtle, GmRadius.xsShape).padding(horizontal = GmSpacing.sm, vertical = GmSpacing.xxs)) {
        Text(text, style = if (mono) GmType.code else GmType.labelSmall, color = colors.textLink, maxLines = 1)
    }
}

@Composable
private fun ContactLine(icon: ImageVector, text: String) {
    val colors = GmTheme.colors
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
        Icon(icon, contentDescription = null, tint = colors.textLink, modifier = Modifier.size(GmIconSize.md))
        Text(text, style = GmType.body, color = colors.textPrimary)
    }
}
