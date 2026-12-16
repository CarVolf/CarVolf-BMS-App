package com.carvolf.carvolfbms.app.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.carvolf.carvolfbms.app.design.theme.IconSize
import com.carvolf.carvolfbms.app.design.theme.Spacing
import com.carvolf.carvolfbms.app.design.theme.carVolf
import com.carvolf.carvolfbms.app.design.theme.mono

/*
 * Record cards: one card per vehicle, customer or service job, for lists and the top of a detail screen, on
 * SectionCard (OutlinedCard). They take plain values; the screen passes its status badge (from Status.kt) through
 * `status`.
 */

/** Width to height of the vehicle picture area. */
private const val VEHICLE_IMAGE_RATIO = 2.4f

/**
 * A vehicle: picture area, model, registration, make year and up to three facts in a row (Last Service, Fuel Type,
 * Mileage). [image] draws the photo; without one the card shows a car icon. Clickable as a whole with [onClick].
 */
@Composable
fun VehicleCard(
    model: String,
    registration: String,
    modifier: Modifier = Modifier,
    makeYear: String? = null,
    facts: List<Pair<String, String>> = emptyList(),
    status: (@Composable () -> Unit)? = null,
    showImage: Boolean = true,
    image: (@Composable BoxScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    SectionCard(modifier, onClick = onClick) {
        if (showImage) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(VEHICLE_IMAGE_RATIO)
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center,
            ) {
                if (image != null) {
                    image()
                } else {
                    Icon(
                        Icons.Outlined.DirectionsCar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(IconSize.lg),
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                CardTitle(model)
                Text(
                    registration,
                    style = MaterialTheme.typography.bodyMedium.mono(),
                    color = MaterialTheme.carVolf.textLink,
                    maxLines = 1,
                )
                if (makeYear != null) Fact("Make Year", makeYear)
            }
            status?.invoke()
        }
        if (facts.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                facts.forEach { (label, value) ->
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xxs)) {
                        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        Text(
                            value,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * A customer: avatar, name, [tier] badge, vehicle count, last visit, then phone, email and address. Lines whose
 * value is null are left out. Clickable as a whole with [onClick].
 */
@Composable
fun CustomerCard(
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
    SectionCard(modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Avatar(name, size = AvatarSize.Large)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    CardTitle(name, Modifier.weight(1f, fill = false))
                    tier?.invoke()
                }
                if (vehicles != null || lastVisit != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        if (vehicles != null) Tag(if (vehicles == 1) "1 Vehicle" else "$vehicles Vehicles")
                        if (lastVisit != null) Fact("Last Visit", lastVisit, small = true)
                    }
                }
            }
        }
        if (phone != null || email != null || address != null) {
            HorizontalDivider()
            phone?.let { ContactLine(Icons.Outlined.Phone, it) }
            email?.let { ContactLine(Icons.Outlined.Email, it) }
            address?.let { ContactLine(Icons.Outlined.LocationOn, it) }
        }
    }
}

/**
 * A service job: job number, registration, [status], the service, label–value facts two to a row (null values left
 * out) and, with [timeValue], the time to completion over a bar at [progress]. [overdue] turns the time and bar red.
 */
@Composable
fun ServiceCard(
    jobNumber: String,
    title: String,
    modifier: Modifier = Modifier,
    registration: String? = null,
    status: (@Composable () -> Unit)? = null,
    facts: List<Pair<String, String?>> = emptyList(),
    timeLabel: String = "Approx Completion Time",
    timeValue: String? = null,
    progress: Float? = null,
    overdue: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    SectionCard(modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Text(jobNumber, style = MaterialTheme.typography.bodyMedium.mono(), color = MaterialTheme.carVolf.textLink, maxLines = 1)
            if (registration != null) Tag(registration, mono = true)
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) { status?.invoke() }
        }
        CardTitle(title)
        val shown = facts.mapNotNull { (label, value) -> value?.let { label to it } }
        if (shown.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                shown.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        pair.forEach { (label, value) -> Fact(label, value, Modifier.weight(1f)) }
                        if (pair.size == 1) Box(Modifier.weight(1f))
                    }
                }
            }
        }
        if (timeValue != null) {
            HorizontalDivider()
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        timeLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        timeValue,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.carVolf.textLink,
                        maxLines = 1,
                    )
                }
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "$timeLabel: $timeValue" },
                        color = if (overdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
        }
    }
}

/** A record card's title, marked as a heading. */
@Composable
private fun CardTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier.semantics { heading() },
    )
}

/** "Owner: Sufiyan Jin", the label muted. */
@Composable
private fun Fact(label: String, value: String, modifier: Modifier = Modifier, small: Boolean = false) {
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val valueColor = MaterialTheme.colorScheme.onSurface
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = labelColor)) { append("$label: ") }
            withStyle(SpanStyle(color = valueColor)) { append(value) }
        },
        style = if (small) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

/** A small primaryContainer label: a vehicle count, a registration. */
@Composable
private fun Tag(text: String, mono: Boolean = false) {
    Surface(shape = MaterialTheme.shapes.extraSmall, color = MaterialTheme.colorScheme.primaryContainer) {
        Text(
            text,
            style = if (mono) MaterialTheme.typography.labelMedium.mono() else MaterialTheme.typography.labelMedium,
            color = MaterialTheme.carVolf.textLink,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xxs),
        )
    }
}

/** A contact line (phone, email, address) with its decorative icon. */
@Composable
private fun ContactLine(icon: ImageVector, text: String) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.carVolf.textLink, modifier = Modifier.size(IconSize.sm))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
    }
}
