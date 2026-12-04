package com.carvolf.carvolfgarage.app.designsystem.showcase

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.carvolf.carvolfgarage.app.designsystem.CarVolfTheme
import com.carvolf.carvolfgarage.app.designsystem.CvIcons
import com.carvolf.carvolfgarage.app.designsystem.CvTheme
import com.carvolf.carvolfgarage.app.designsystem.components.AvatarSize
import com.carvolf.carvolfgarage.app.designsystem.components.BrandLogo
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonSize
import com.carvolf.carvolfgarage.app.designsystem.components.ButtonVariant
import com.carvolf.carvolfgarage.app.designsystem.components.CellAlign
import com.carvolf.carvolfgarage.app.designsystem.components.CvAlert
import com.carvolf.carvolfgarage.app.designsystem.components.CvAvatar
import com.carvolf.carvolfgarage.app.designsystem.components.CvAvatarGroup
import com.carvolf.carvolfgarage.app.designsystem.components.CvBottomSheet
import com.carvolf.carvolfgarage.app.designsystem.components.CvButton
import com.carvolf.carvolfgarage.app.designsystem.components.CvButtonRow
import com.carvolf.carvolfgarage.app.designsystem.components.CvCard
import com.carvolf.carvolfgarage.app.designsystem.components.CvCheckbox
import com.carvolf.carvolfgarage.app.designsystem.components.CvColumn
import com.carvolf.carvolfgarage.app.designsystem.components.CvConfirmDialog
import com.carvolf.carvolfgarage.app.designsystem.components.CvDateField
import com.carvolf.carvolfgarage.app.designsystem.components.CvDivider
import com.carvolf.carvolfgarage.app.designsystem.components.CvEmptyState
import com.carvolf.carvolfgarage.app.designsystem.components.CvFieldGroup
import com.carvolf.carvolfgarage.app.designsystem.components.CvFilterChip
import com.carvolf.carvolfgarage.app.designsystem.components.CvIconButton
import com.carvolf.carvolfgarage.app.designsystem.components.CvInset
import com.carvolf.carvolfgarage.app.designsystem.components.CvKeyValue
import com.carvolf.carvolfgarage.app.designsystem.components.CvListRow
import com.carvolf.carvolfgarage.app.designsystem.components.CvListSkeleton
import com.carvolf.carvolfgarage.app.designsystem.components.CvMenuItem
import com.carvolf.carvolfgarage.app.designsystem.components.CvOption
import com.carvolf.carvolfgarage.app.designsystem.components.CvOverflowMenu
import com.carvolf.carvolfgarage.app.designsystem.components.CvPage
import com.carvolf.carvolfgarage.app.designsystem.components.CvPageColumn
import com.carvolf.carvolfgarage.app.designsystem.components.CvPasswordField
import com.carvolf.carvolfgarage.app.designsystem.components.CvPlate
import com.carvolf.carvolfgarage.app.designsystem.components.CvProgressBar
import com.carvolf.carvolfgarage.app.designsystem.components.CvRadioGroup
import com.carvolf.carvolfgarage.app.designsystem.components.CvSearchField
import com.carvolf.carvolfgarage.app.designsystem.components.CvSection
import com.carvolf.carvolfgarage.app.designsystem.components.CvSelectField
import com.carvolf.carvolfgarage.app.designsystem.components.CvSkeleton
import com.carvolf.carvolfgarage.app.designsystem.components.CvSpinner
import com.carvolf.carvolfgarage.app.designsystem.components.CvStatCard
import com.carvolf.carvolfgarage.app.designsystem.components.CvStatGrid
import com.carvolf.carvolfgarage.app.designsystem.components.CvStatusBadge
import com.carvolf.carvolfgarage.app.designsystem.components.CvSwitch
import com.carvolf.carvolfgarage.app.designsystem.components.CvTab
import com.carvolf.carvolfgarage.app.designsystem.components.CvTable
import com.carvolf.carvolfgarage.app.designsystem.components.CvTabs
import com.carvolf.carvolfgarage.app.designsystem.components.CvTextField
import com.carvolf.carvolfgarage.app.designsystem.components.DigitsOnly
import com.carvolf.carvolfgarage.app.designsystem.components.UpperCase
import com.carvolf.carvolfgarage.app.designsystem.components.CvTopBar
import com.carvolf.carvolfgarage.app.designsystem.components.FieldKind
import com.carvolf.carvolfgarage.app.designsystem.components.TabStyle
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvElevation
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvIconSize
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvPalette
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvRadius
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvSpacing
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvStroke
import com.carvolf.carvolfgarage.app.designsystem.tokens.CvType
import com.carvolf.carvolfgarage.app.designsystem.tokens.Tone
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate

/**
 * The design system on one screen: tokens and every component in its variants and states, with a
 * light/dark switch. Debug builds only (Account → Developer). Check new components here before using them.
 */
@Composable
fun DesignSystemScreen(onBack: () -> Unit) {
    val system = isSystemInDarkTheme()
    var dark by rememberSaveable { mutableStateOf(system) }
    CarVolfTheme(dark = dark) {
        val toasts = remember { SnackbarHostState() }
        CvPage(
            topBar = {
                CvTopBar("Design System", onBack = onBack, subtitle = "Ghost-UI tokens, CarVolf corners") {
                    CvIconButton(if (dark) CvIcons.Eye else CvIcons.EyeOff, if (dark) "Use light theme" else "Use dark theme", onClick = { dark = !dark })
                }
            },
            toasts = toasts,
        ) {
            CvPageColumn {
                Foundations()
                Buttons()
                Forms()
                Navigation()
                DataDisplay()
                Feedback(toasts)
            }
        }
    }
}

// MARK: Foundations

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Foundations() {
    val c = CvTheme.colors
    CvSection("Brand") { BrandLogo(Modifier.width(176.dp)) }

    CvSection("Colour", description = "From packages/design-tokens/colors.css. Blue marks one thing per screen.") {
        Swatches("Brand", c.primary to "primary", c.primaryHover to "primaryHover", c.primaryActive to "primaryActive", c.primarySubtle to "primarySubtle")
        Swatches("Brand Red", c.brandSecondary to "brandSecondary", c.brandSecondaryHover to "brandSecondaryHover", c.brandSecondaryActive to "brandSecondaryActive", c.brandSecondarySubtle to "brandSecondarySubtle")
        Swatches("Surfaces", c.background to "background", c.muted to "muted", c.surface to "surface", c.surfaceElevated to "surfaceElevated")
        Swatches("Lines", c.border to "border", c.borderStrong to "borderStrong", c.divider to "divider", c.focusRing to "focusRing")
        Swatches("Text", c.textPrimary to "textPrimary", c.textSecondary to "textSecondary", c.textMuted to "textMuted", c.textPlaceholder to "textPlaceholder", c.textLink to "textLink")
        Swatches("Status", c.success to "success", c.warning to "warning", c.error to "error", c.info to "info", c.pending to "pending", c.neutral to "neutral")
        Swatches("Disabled", c.disabledBackground to "disabledBackground", c.disabledText to "disabledText")
        Swatches("Charts", c.chart1 to "chart1", c.chart2 to "chart2", c.chart3 to "chart3", c.chart4 to "chart4", c.chart5 to "chart5", c.chartMuted to "chartMuted")
        Swatches("Blue Scale", *CvPalette.blues.mapIndexed { i, color -> color to "blue" + listOf(50, 100, 200, 300, 400, 500, 600, 700, 800, 900)[i] }.toTypedArray())
        Swatches("Gray Scale", *CvPalette.grays.mapIndexed { i, color -> color to "gray" + listOf(0, 50, 100, 200, 300, 400, 500, 600, 700, 800, 850, 900)[i] }.toTypedArray())
    }

    CvSection("Typography", description = "SJ Pro, as on the web; codes in the platform mono. At most three sizes per screen.") {
        CvCard {
            listOf(
                "display 28" to CvType.display, "h1 24" to CvType.h1, "h2 20" to CvType.h2, "h3 18" to CvType.h3, "h4 16" to CvType.h4,
                "bodyLarge 16" to CvType.bodyLarge, "body 14" to CvType.body, "bodySmall 12" to CvType.bodySmall,
                "label 14" to CvType.label, "labelSmall 12" to CvType.labelSmall, "caption 12" to CvType.caption, "OVERLINE 11" to CvType.overline,
                "code JC-0019" to CvType.code, "numeric 1,23,456" to CvType.numeric,
            ).forEach { (name, style) -> TypeSample(name, style) }
        }
    }

    CvSection("Spacing", description = "8dp grid with 4dp steps. Page margin 16, card padding 20, field gap 20, control gap 8.") {
        CvCard {
            listOf("xs" to CvSpacing.xs, "sm" to CvSpacing.sm, "md" to CvSpacing.md, "lg" to CvSpacing.lg, "xl" to CvSpacing.xl, "xxl" to CvSpacing.xxl, "xxxl" to CvSpacing.xxxl, "huge" to CvSpacing.huge)
                .forEach { (name, size) -> SpaceBar(name, size) }
        }
    }

    CvSection("Radius, Stroke and Elevation", description = "6dp controls, 16dp cards, 20dp surface. Never fully rounded.") {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(CvSpacing.md), verticalArrangement = Arrangement.spacedBy(CvSpacing.md)) {
            listOf("xs 4" to CvRadius.xs, "control 6" to CvRadius.control, "card 16" to CvRadius.card, "surface 20" to CvRadius.surface).forEach { (name, r) ->
                Shape(name, androidx.compose.foundation.shape.RoundedCornerShape(r))
            }
            ElevationSample("overlay", CvElevation.overlay)
            ElevationSample("modal", CvElevation.modal)
        }
    }

    CvSection("Icons", description = "Lucide at 1.5 stroke. 16 inline, 20 toolbars, 24 standalone, 40 empty states.") {
        CvCard {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(CvSpacing.lg), verticalArrangement = Arrangement.spacedBy(CvSpacing.lg)) {
                listOf(
                    CvIcons.ArrowLeft, CvIcons.Calendar, CvIcons.Check, CvIcons.ChevronDown, CvIcons.ChevronRight, CvIcons.CircleAlert,
                    CvIcons.CircleCheck, CvIcons.Eye, CvIcons.EyeOff, CvIcons.Inbox, CvIcons.Info, CvIcons.MoreVertical, CvIcons.Palette,
                    CvIcons.Phone, CvIcons.Plus, CvIcons.Search, CvIcons.TriangleAlert, CvIcons.User, CvIcons.Wrench, CvIcons.X,
                ).forEach { Icon(it, contentDescription = it.name, tint = c.textPrimary, modifier = Modifier.size(CvIconSize.lg)) }
            }
        }
    }
}

@Composable
private fun Swatches(group: String, vararg colors: Pair<Color, String>) {
    Column(verticalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
        Text(group.uppercase(), style = CvType.overline, color = CvTheme.colors.textMuted)
        colors.forEach { (color, name) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CvSpacing.md)) {
                Box(Modifier.size(32.dp).background(color, CvRadius.controlShape).border(CvStroke.hairline, CvTheme.colors.borderStrong, CvRadius.controlShape))
                Text(name, style = CvType.code.copy(fontSize = CvType.bodySmall.fontSize), color = CvTheme.colors.textPrimary, modifier = Modifier.weight(1f))
                Text(color.hex(), style = CvType.code.copy(fontSize = CvType.bodySmall.fontSize), color = CvTheme.colors.textMuted)
            }
        }
    }
}

private fun Color.hex(): String {
    val argb = (alpha * 255).toInt() shl 24 or ((red * 255).toInt() shl 16) or ((green * 255).toInt() shl 8) or (blue * 255).toInt()
    return "#" + (argb.toLong() and 0xFFFFFF).toString(16).uppercase().padStart(6, '0')
}

@Composable
private fun TypeSample(name: String, style: TextStyle) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(name, style = style, color = CvTheme.colors.textPrimary, modifier = Modifier.weight(1f))
        Text("${style.fontSize.value.toInt()}/${style.lineHeight.value.toInt()}", style = CvType.caption, color = CvTheme.colors.textMuted)
    }
}

@Composable
private fun SpaceBar(name: String, size: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CvSpacing.md)) {
        Text(name, style = CvType.code.copy(fontSize = CvType.bodySmall.fontSize), color = CvTheme.colors.textMuted, modifier = Modifier.width(48.dp))
        Box(Modifier.height(12.dp).width(size).background(CvTheme.colors.primary, CvRadius.xsShape))
        Text("${size.value.toInt()}dp", style = CvType.caption, color = CvTheme.colors.textMuted)
    }
}

@Composable
private fun Shape(name: String, shape: androidx.compose.ui.graphics.Shape) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(CvSpacing.xs)) {
        Box(Modifier.size(64.dp).background(CvTheme.colors.surface, shape).border(CvStroke.default, CvTheme.colors.borderStrong, shape))
        Text(name, style = CvType.caption, color = CvTheme.colors.textMuted)
    }
}

@Composable
private fun ElevationSample(name: String, elevation: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(CvSpacing.xs)) {
        Surface(Modifier.size(64.dp), shape = CvRadius.controlShape, color = CvTheme.colors.surfaceElevated, shadowElevation = elevation, border = BorderStroke(CvStroke.hairline, CvTheme.colors.border)) {}
        Text(name, style = CvType.caption, color = CvTheme.colors.textMuted)
    }
}

// MARK: Buttons

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Buttons() {
    CvSection("Buttons", description = "One Primary per screen; Outline for the rest; Destructive behind a confirmation.") {
        CvCard {
            ButtonVariant.entries.forEach { variant ->
                FlowRow(horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm), verticalArrangement = Arrangement.spacedBy(CvSpacing.sm), itemVerticalAlignment = Alignment.CenterVertically) {
                    CvButton(variant.name, onClick = {}, variant = variant)
                    CvButton("Disabled", onClick = {}, variant = variant, enabled = false)
                }
            }
            CvDivider()
            Text("Sizes", style = CvType.label, color = CvTheme.colors.textPrimary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm), verticalArrangement = Arrangement.spacedBy(CvSpacing.sm), itemVerticalAlignment = Alignment.CenterVertically) {
                CvButton("Small", onClick = {}, size = ButtonSize.Small, variant = ButtonVariant.Outline)
                CvButton("Medium", onClick = {}, size = ButtonSize.Medium, variant = ButtonVariant.Outline)
                CvButton("Large", onClick = {}, size = ButtonSize.Large, variant = ButtonVariant.Outline)
            }
            Text("Icons and loading", style = CvType.label, color = CvTheme.colors.textPrimary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm), verticalArrangement = Arrangement.spacedBy(CvSpacing.sm), itemVerticalAlignment = Alignment.CenterVertically) {
                CvButton("Add Part", onClick = {}, leadingIcon = CvIcons.Plus, variant = ButtonVariant.Outline)
                CvButton("Next", onClick = {}, trailingIcon = CvIcons.ChevronRight, variant = ButtonVariant.Outline)
                CvButton("Saving", onClick = {}, loading = true)
                CvIconButton(CvIcons.Search, "Search", onClick = {})
                CvIconButton(CvIcons.Plus, "Add", onClick = {}, variant = ButtonVariant.Outline)
                CvIconButton(CvIcons.Check, "Done", onClick = {}, variant = ButtonVariant.Primary)
            }
            CvButton("Full Width (Large)", onClick = {}, size = ButtonSize.Large, fullWidth = true)
            CvButtonRow(Modifier.fillMaxWidth()) {
                CvButton("Cancel", onClick = {}, variant = ButtonVariant.Ghost)
                CvButton("Save Draft", onClick = {}, variant = ButtonVariant.Outline)
                CvButton("Create Job Card", onClick = {})
            }
        }
    }
}

// MARK: Forms

@Composable
private fun Forms() {
    val name = rememberTextFieldState("Arvind Gupta")
    val phone = rememberTextFieldState()
    val registration = rememberTextFieldState("MH 12 AB 3456")
    val odometer = rememberTextFieldState("45210")
    val notes = rememberTextFieldState()
    val search = rememberTextFieldState()
    val jobId = rememberTextFieldState("JC-0019")
    val company = rememberTextFieldState("Pink City Tours & Travels")
    val gstin = rememberTextFieldState("27AAACM")
    var fuel by rememberSaveable { mutableStateOf<String?>(null) }
    var delivery by remember { mutableStateOf<LocalDate?>(LocalDate(2027, 1, 12)) }
    var washing by rememberSaveable { mutableStateOf(true) }
    var invalid by rememberSaveable { mutableStateOf(false) }
    var priority by rememberSaveable { mutableStateOf("normal") }
    var whatsapp by rememberSaveable { mutableStateOf(true) }
    val password = rememberTextFieldState()

    CvSection("Form Fields", description = "Label above, error under the field, 20dp between fields.") {
        CvCard(title = "New Check-In", description = "Every control uses CvFormField.") {
            CvFieldGroup {
                CvTextField(name, label = "Customer Name", kind = FieldKind.Name, required = true)
                CvTextField(phone, label = "Mobile Number", kind = FieldKind.Phone, prefix = "+91", inputTransformation = DigitsOnly(max = 10),
                    placeholder = "98765 43210", required = true, error = if (phone.text.isNotEmpty() && phone.text.length < 10) "Enter all 10 digits." else null)
                CvTextField(registration, label = "Registration Number", kind = FieldKind.Code, inputTransformation = UpperCase, helper = "As on the number plate.")
                CvTextField(odometer, label = "Odometer In", kind = FieldKind.Number, inputTransformation = DigitsOnly(), suffix = "km")
                CvSelectField(
                    options = listOf(CvOption("petrol", "Petrol"), CvOption("diesel", "Diesel"), CvOption("cng", "CNG"), CvOption("ev", "Electric")),
                    selected = fuel, onSelect = { fuel = it }, label = "Fuel Type", placeholder = "Select fuel", required = true,
                )
                CvDateField(delivery, { delivery = it }, label = "Expected Delivery")
                CvTextField(notes, label = "Customer Complaint", optional = true, lines = 3, placeholder = "Noise from the front left wheel while braking.")
                CvPasswordField(password, label = "Password", helper = "At least 8 characters.")
                CvTextField(jobId, label = "Job ID (read-only)", readOnly = true, kind = FieldKind.Code)
                CvTextField(company, label = "Company (disabled)", enabled = false)
                CvTextField(gstin, label = "GSTIN", error = "GSTIN has 15 characters.", kind = FieldKind.Code, inputTransformation = UpperCase)
                CvSearchField(search, placeholder = "Search by registration or Job ID")
            }
        }
        CvCard(title = "Choices") {
            CvCheckbox(washing, { washing = it }, label = "Free Car Wash", description = "Added to the job card at no charge.")
            CvCheckbox(invalid, { invalid = it }, label = "I have checked the vehicle for existing damage", error = if (!invalid) "Tick this to continue." else null)
            CvCheckbox(false, {}, label = "Disabled", enabled = false)
            CvDivider()
            CvRadioGroup(
                options = listOf(CvOption("normal", "Normal"), CvOption("urgent", "Urgent", "Moves the job to the top of the bay queue."), CvOption("vip", "VIP", enabled = false)),
                selected = priority, onSelect = { priority = it }, label = "Priority",
            )
            CvDivider()
            CvSwitch(whatsapp, { whatsapp = it }, label = "WhatsApp Updates", description = "Send status updates to the customer.")
            CvSwitch(false, {}, label = "Disabled", enabled = false)
        }
    }
}

// MARK: Navigation

@Composable
private fun Navigation() {
    var primary by rememberSaveable { mutableIntStateOf(0) }
    var secondary by rememberSaveable { mutableIntStateOf(0) }
    var chip by rememberSaveable { mutableIntStateOf(0) }
    CvSection("Tabs, Chips and Menus", description = "Underline tabs for sections; segmented tabs for views of one list; chips filter.") {
        CvCard(contentPadding = false) {
            CvTabs(listOf(CvTab("My Jobs"), CvTab("All Open"), CvTab("Completed", 12)), primary, { primary = it })
            Column(Modifier.padding(CvSpacing.card), verticalArrangement = Arrangement.spacedBy(CvSpacing.md)) {
                CvTabs(listOf(CvTab("In Progress"), CvTab("Ready"), CvTab("Delivered")), secondary, { secondary = it }, style = TabStyle.Segmented)
                Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                    listOf("All" to null, "Approved" to 4, "Pending" to 2).forEachIndexed { i, (label, count) ->
                        CvFilterChip(label, selected = chip == i, onClick = { chip = i }, count = count)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Row actions", style = CvType.body, color = CvTheme.colors.textPrimary, modifier = Modifier.weight(1f))
                    CvOverflowMenu("More actions for JC-0019") { close ->
                        CvMenuItem("Print Job Card", onClick = close, leadingIcon = CvIcons.ChevronRight)
                        CvMenuItem("Assign Engineer", onClick = close, leadingIcon = CvIcons.User)
                        CvMenuItem("Cancel Job Card", onClick = close, leadingIcon = CvIcons.X, destructive = true)
                    }
                }
            }
        }
    }
}

// MARK: Data display

private data class PartRow(val number: String, val name: String, val qty: String, val amount: String)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DataDisplay() {
    CvSection("Status, Plates and Avatars") {
        CvCard {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(CvSpacing.sm), verticalArrangement = Arrangement.spacedBy(CvSpacing.sm)) {
                CvStatusBadge("Received", Tone.Neutral)
                CvStatusBadge("In Progress", Tone.Info)
                CvStatusBadge("Awaiting QC", Tone.Pending)
                CvStatusBadge("Awaiting Parts", Tone.Warning)
                CvStatusBadge("Completed", Tone.Success, icon = CvIcons.Check)
                CvStatusBadge("RWR", Tone.Error)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.md), verticalAlignment = Alignment.CenterVertically) {
                CvPlate("RJ 14 TA 9091")
                CvPlate("MH 12 AB 3456", large = true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.md), verticalAlignment = Alignment.CenterVertically) {
                CvAvatar("Deepak Yadav", size = AvatarSize.Small)
                CvAvatar("Deepak Yadav")
                CvAvatar("Deepak Yadav", size = AvatarSize.Large)
                CvAvatarGroup(listOf("Arvind Gupta", "Deepak Yadav", "Test Technician", "Ravi Kumar", "Meena Joshi"))
            }
        }
    }
    CvSection("Stat Cards", description = "Two per row on phones, four from 600dp.") {
        CvStatGrid(content = listOf(
            { m -> CvStatCard("Open Job Cards", "14", m, hint = "3 overdue", hintIsError = true) },
            { m -> CvStatCard("Awaiting QC", "4", m, hint = "Oldest 2h") },
            { m -> CvStatCard("Delivered Today", "9", m) },
            { m -> CvStatCard("Billed Today", "₹2,82,510", m, hint = "11 invoices") },
        ))
    }
    CvSection("Cards and Lists") {
        CvCard(title = "Job", description = "Key–value rows inside a card.", headerAction = { CvButton("Edit", onClick = {}, variant = ButtonVariant.Ghost, size = ButtonSize.Small) },
            footer = { CvButton("Print", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small); CvButton("Start Work", onClick = {}, size = ButtonSize.Small) }) {
            CvKeyValue("Job ID", "JC-0019", mono = true)
            CvKeyValue("Vehicle", "Maruti Suzuki Brezza")
            CvKeyValue("Odometer In", "45,210 km", numeric = true)
            CvInset { Text("Brake pads — front, noise while braking.", style = CvType.body, color = CvTheme.colors.textPrimary) }
            CvProgressBar(0.6f, "3 of 5 tasks done")
            Text("3 of 5 tasks done", style = CvType.bodySmall, color = CvTheme.colors.textMuted)
        }
        CvCard(contentPadding = false) {
            CvListRow("RJ-14-CR-7756", description = "Hyundai Venue · Arvind Gupta", meta = "JC-0022 · Bay 1 · Due 5 Dec 2026, 1:35 pm",
                titleStyle = CvType.code, titleTrailing = { CvStatusBadge("Awaiting QC", Tone.Pending) }, onClick = {})
            CvDivider()
            CvListRow("Deepak Yadav", description = "Technician · Lift 1", leading = { CvAvatar("Deepak Yadav") }, showChevron = true, onClick = {})
            CvDivider()
            CvListRow("RJ-45-CC-1029", description = "Maruti Suzuki Swift · Deepak Yadav", meta = "Overdue · due 5 Dec 2026, 12:35 pm", metaIsError = true,
                titleStyle = CvType.code, titleTrailing = { CvStatusBadge("Awaiting Parts", Tone.Warning) }, onClick = {})
        }
    }
    CvSection("Table", description = "A table from 600dp; stacked rows on phones. Numbers right-aligned.") {
        CvCard(contentPadding = false) {
            CvTable(
                items = listOf(
                    PartRow("BP-1042", "Brake pads — front", "1 set", "₹2,450.00"),
                    PartRow("OF-0210", "Oil filter", "1", "₹380.00"),
                    PartRow("EO-5W30", "Engine oil 5W-30", "3.5 L", "₹2,170.00"),
                ),
                columns = listOf(
                    CvColumn("Part", 1.6f, text = { it.name }),
                    CvColumn("Part Number", 1.2f, text = { it.number }, mono = true),
                    CvColumn("Qty", 0.8f, CellAlign.End, text = { it.qty }, numeric = true),
                    CvColumn("Amount", 1.1f, CellAlign.End, text = { it.amount }, numeric = true),
                ),
                key = { it.number },
            )
        }
    }
    CvSection("Loading") {
        CvCard(contentPadding = false) { CvListSkeleton(rows = 2) }
        Row(horizontalArrangement = Arrangement.spacedBy(CvSpacing.lg), verticalAlignment = Alignment.CenterVertically) {
            CvSpinner()
            CvSkeleton(Modifier.height(16.dp).weight(1f))
        }
    }
}

// MARK: Feedback

@Composable
private fun Feedback(toasts: SnackbarHostState) {
    val scope = rememberCoroutineScope()
    var dialog by rememberSaveable { mutableStateOf(false) }
    var destructive by rememberSaveable { mutableStateOf(false) }
    var sheet by rememberSaveable { mutableStateOf(false) }
    CvSection("Alerts", description = "Inline messages. Form errors stay under their field.") {
        CvAlert("Odometer reading is lower than at the last visit.", tone = Tone.Warning, title = "Check the Odometer")
        CvAlert("Estimate approved by the customer.", tone = Tone.Success)
        CvAlert("Couldn't reach the server. Check the connection and try again.", tone = Tone.Error, action = {
            CvButton("Try Again", onClick = {}, variant = ButtonVariant.Outline, size = ButtonSize.Small)
        })
        CvAlert("Parts arrive tomorrow before 11 am.", tone = Tone.Info)
    }
    CvSection("Empty State") {
        CvCard { Box(Modifier.height(220.dp)) {
            CvEmptyState(
                "No open job cards at this branch.", action = { CvButton("Create Job Card", onClick = {}, leadingIcon = CvIcons.Plus, variant = ButtonVariant.Outline) },
            )
        } }
    }
    CvSection("Overlays") {
        CvCard {
            CvButton("Open Confirmation", onClick = { dialog = true }, variant = ButtonVariant.Outline, fullWidth = true)
            CvButton("Open Destructive Confirmation", onClick = { destructive = true }, variant = ButtonVariant.Outline, fullWidth = true)
            CvButton("Open Bottom Sheet", onClick = { sheet = true }, variant = ButtonVariant.Outline, fullWidth = true)
            CvButton("Show Toast", onClick = { scope.launch { toasts.showSnackbar("Work started on JC-0019.") } }, variant = ButtonVariant.Outline, fullWidth = true)
        }
    }
    if (dialog) CvConfirmDialog(
        "Complete JC-0019?", "Reserved parts are issued from stock and the job card is locked.", "Work Complete",
        onConfirm = { dialog = false }, onDismiss = { dialog = false }, dismissLabel = "Not Yet",
    )
    if (destructive) CvConfirmDialog(
        "Void invoice INV-2027-0142?", "The invoice stays on record as void and its payments must be refunded.", "Void Invoice",
        onConfirm = { destructive = false }, onDismiss = { destructive = false }, destructive = true,
    )
    if (sheet) CvBottomSheet("Assign Engineer", onDismiss = { sheet = false }) {
        var who by remember { mutableStateOf<String?>("deepak") }
        CvRadioGroup(listOf(CvOption("deepak", "Deepak Yadav"), CvOption("ravi", "Ravi Kumar"), CvOption("test", "Test Technician")), who, { who = it }, label = null)
        CvButton("Assign", onClick = { sheet = false }, size = ButtonSize.Large, fullWidth = true)
    }
}
