package com.carvolf.carvolfbms.app.ghostm.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.carvolf.carvolfbms.app.ghostm.GmIcons
import com.carvolf.carvolfbms.app.ghostm.GmTheme
import com.carvolf.carvolfbms.app.ghostm.tokens.GmIconSize
import com.carvolf.carvolfbms.app.ghostm.tokens.GmRadius
import com.carvolf.carvolfbms.app.ghostm.tokens.GmSpacing
import com.carvolf.carvolfbms.app.ghostm.tokens.GmType

/*
 * Record cards: one card per vehicle, customer or service job, for lists and the top of a detail screen.
 * They take plain values; the screen passes its status badge (from Status.kt) through `status`.
 */

/**
 * A vehicle, in a list and at the top of its page, as design/car-card.svg: the name with its [status] badge, the
 * registration, [owner] with the [makeYear] at the end, then [facts] in [factColumns] equal columns: three in a list
 * (Last Service, Fuel Type, Mileage), two on the vehicle's page, where the card holds every detail and a long value
 * (a VIN) wraps. Null values are left out; give a list the same facts on every card so its columns line up.
 */
@Composable
fun GmVehicleCard(
    model: String,
    registration: String,
    modifier: Modifier = Modifier,
    owner: String? = null,
    makeYear: String? = null,
    facts: List<Pair<String, String>> = emptyList(),
    factColumns: Int = 3,
    status: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = GmTheme.colors
    GmCard(modifier, onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                CardTitle(model, Modifier.weight(1f))
                status?.invoke()
            }
            Registration(registration)
            if (owner != null || makeYear != null) {
                // The year keeps its width; a long name wraps beside it.
                Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Box(Modifier.weight(1f)) { if (owner != null) Fact("Owner Name", owner, valueWeight = FontWeight.Medium, maxLines = 2) }
                    if (makeYear != null) Fact("Make Year", makeYear, valueWeight = FontWeight.Medium)
                }
            }
        }
        facts.chunked(factColumns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                row.forEach { (label, value) ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                        Text(label, style = GmType.bodySmall, color = colors.textMuted, maxLines = 1)
                        Text(value, style = GmType.label, color = colors.textPrimary, maxLines = if (factColumns > 2) 1 else 2, overflow = TextOverflow.Ellipsis)
                    }
                }
                // A short last row keeps its columns under the ones above.
                repeat(factColumns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Registration(text: String) {
    Text(text, style = GmType.label, color = GmTheme.colors.textLink, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
 * A service job in a list, as design/service-card.svg: its number, [time] and [registration] with the [status] at the
 * end; the service ([title]) over [facts] (Vehicle, Owner); then [people] (Engineer, Advisor) with [tag] at the end
 * (Assigned). Null values are left out, and so is a part of the card with nothing in it.
 */
@Composable
fun GmServiceCard(
    jobNumber: String,
    title: String?,
    modifier: Modifier = Modifier,
    time: String? = null,
    registration: String? = null,
    status: (@Composable () -> Unit)? = null,
    facts: List<Pair<String, String?>> = emptyList(),
    people: List<Pair<String, String?>> = emptyList(),
    tag: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = GmTheme.colors
    GmCard(modifier, onClick = onClick) {
        Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
            Row(horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                // Wraps when a long number, the time and the registration don't fit beside the status.
                FlowRow(
                    Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(GmSpacing.xs), itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(jobNumber, style = GmType.label.copy(fontWeight = FontWeight.SemiBold), color = colors.textLink, maxLines = 1)
                    if (time != null) Text(time, style = GmType.label, color = colors.textLink, maxLines = 1)
                    if (registration != null) Tag(registration)
                }
                status?.invoke()
            }
            val main = facts.known()
            if (title != null || main.isNotEmpty()) {
                GmDivider()
                Column(verticalArrangement = Arrangement.spacedBy(GmSpacing.xxs)) {
                    if (title != null) CardTitle(title)
                    if (main.isNotEmpty()) FactLine(main, GmType.body, valueWeight = FontWeight.Medium)
                }
            }
            val team = people.known()
            if (team.isNotEmpty() || tag != null) {
                GmDivider()
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(GmSpacing.sm)) {
                    Box(Modifier.weight(1f)) { if (team.isNotEmpty()) FactLine(team, GmType.bodySmall) }
                    tag?.invoke()
                }
            }
        }
    }
}

private fun List<Pair<String, String?>>.known(): List<Pair<String, String>> = mapNotNull { (label, value) -> value?.let { label to it } }

/** "Vehicle: Hyundai Creta • Owner: Sufiyan Jin", the labels muted. A fact that doesn't fit moves to the next line whole. */
@Composable
private fun FactLine(facts: List<Pair<String, String>>, style: TextStyle, valueWeight: FontWeight = FontWeight.Normal) {
    val colors = GmTheme.colors
    FlowRow(horizontalArrangement = Arrangement.spacedBy(GmSpacing.xs)) {
        facts.forEachIndexed { i, (label, value) ->
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = colors.textMuted)) { append("$label: ") }
                    withStyle(SpanStyle(color = colors.textPrimary, fontWeight = valueWeight)) { append(value) }
                    if (i < facts.lastIndex) withStyle(SpanStyle(color = colors.textMuted)) { append(" •") }
                },
                style = style, maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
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
private fun Fact(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    small: Boolean = false,
    valueWeight: FontWeight = FontWeight.Normal,
    maxLines: Int = 1,
) {
    val colors = GmTheme.colors
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = colors.textMuted)) { append("$label: ") }
            withStyle(SpanStyle(color = colors.textPrimary, fontWeight = valueWeight)) { append(value) }
        },
        style = if (small) GmType.bodySmall else GmType.body,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** A small blue label: a vehicle count, a registration. */
@Composable
private fun Tag(text: String) {
    val colors = GmTheme.colors
    Box(Modifier.background(colors.primarySubtle, GmRadius.xsShape).padding(horizontal = GmSpacing.sm, vertical = GmSpacing.xxs)) {
        Text(text, style = GmType.labelSmall, color = colors.textLink, maxLines = 1)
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
