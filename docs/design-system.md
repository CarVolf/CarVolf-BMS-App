# Design system: Material 3 with CarVolf's colours

The app is built with **official Material 3**: Jetpack Compose Material 3 (`androidx.compose.material3`), published for
Kotlin Multiplatform by JetBrains as `org.jetbrains.compose.material3`, so the same components run on Android and iOS.
Icons are the official **Material icons** (`org.jetbrains.compose.material:material-icons-extended`, Outlined style),
except in the bottom navigation bar, which uses the navigation bar design's own Iconsax line icons (`NavIcons.kt`).

CarVolf's own: the **colours** (light and dark, from the web's `packages/design-tokens/colors.css` in BMS-CarVolf), the
**typeface** (SJ Pro, the web's), **buttons and text fields at the design system's size** (Figma "Button-CVG" and
"Input-CVG": 8dp corners, buttons 48dp tall with 16dp side padding) and the **bottom navigation bar** (the CarVolf
navigation bar design). Everything else (the type scale, other shapes and component sizes) is Material 3's default.
Don't restyle a Material component beyond this.

Reference: <https://m3.material.io> (guidelines) and the
[Compose Material 3 API](https://developer.android.com/reference/kotlin/androidx/compose/material3/package-summary).

| Path (`composeApp/src/commonMain/.../app/design`) | Holds |
| --- | --- |
| `theme/Theme.kt` | `CarVolfTheme`, `CarVolfBrandTheme` (a garage's brand colour), `MaterialTheme.carVolf`, `Tone.colors` |
| `theme/Colors.kt` | `CarVolfColors` light and dark (mirrors the web's `colors.css`), `CarVolfPalette`, status `Tone`s |
| `theme/Type.kt` | Material 3's type scale in SJ Pro; `TextStyle.mono()`, `TextStyle.tabular()` |
| `theme/Dimens.kt` | `Spacing`, `Widths`, `IconSize` (space between components only) |
| `theme/LogoVector.kt`, `components/BrandLogo.kt` | The wordmark (generated from the web's SVG; never hand-edit) |
| `components/` | App composables for things Material 3 has no component for (list below), built from Material 3 parts |

Domain mappings stay outside: `app/ui/Status.kt` (status → label and tone, mirrors the web's `status.ts`) and
`app/ui/Format.kt` (dates, numbers).

## Rules

1. **Use Material 3 components directly** in screens: `Button`, `OutlinedButton`, `FilledTonalButton`, `TextButton`
   (imported from `design/components/Buttons.kt`: Material's own buttons with the design system's size and corners),
   `IconButton`, `FloatingActionButton` / `ExtendedFloatingActionButton`, `Card` / `OutlinedCard`, `ListItem`,
   `HorizontalDivider`, `OutlinedTextField(state = …)`, `OutlinedSecureTextField`, `FilterChip`, `Checkbox`, `Switch`,
   `RadioButton`, `PrimaryTabRow` / `PrimaryScrollableTabRow` + `Tab`, `SingleChoiceSegmentedButtonRow`,
   `NavigationBar`, `TopAppBar`, `DropdownMenu` + `DropdownMenuItem`, `AlertDialog`, `ModalBottomSheet`,
   `SnackbarHost`, `LinearProgressIndicator`, `CircularProgressIndicator`, `PullToRefreshBox`.
2. **Don't wrap a Material component just to rename it.** An app composable in `design/components` exists only when
   Material 3 has no component for the job (a number plate, a status badge, a chart) or when the same arrangement of
   Material parts repeats on many screens and carries an app rule (`ConfirmDialog`, `SelectField`). It takes data and
   callbacks, never a view model or an API type. A new one goes in `design/components` and in this file, in the same
   change, and only once two screens need it.
3. **Colours from the theme only:** `MaterialTheme.colorScheme.*`, or `MaterialTheme.carVolf.*` for status, plates,
   charts and the side menu. Status colours through `tone.colors`. No hex values in a feature file.
4. **Text styles from `MaterialTheme.typography`:** headlineSmall a figure or sign-in heading, titleLarge a sheet or
   dialog title, titleMedium a card or section title, bodyLarge list titles, bodyMedium body, bodySmall meta and
   captions, labelLarge field labels, labelMedium badges, labelSmall overlines. Codes and registrations add `.mono()`;
   money and counts in columns add `.tabular()`.
5. **Space between components from `Spacing`:** `Spacing.screen` (16dp) margins, `Spacing.section` (16dp) between
   cards, `Spacing.field` (8dp) between form fields, `Spacing.md` (16dp) between blocks inside a card (`SectionCard` does this). Don't change the
   padding inside Material components.
6. **One filled `Button` per screen or section** for the main action; the rest `OutlinedButton`, `FilledTonalButton`
   or `TextButton`. Destructive actions use `Button` with `ButtonDefaults.buttonColors(containerColor =
   colorScheme.error, contentColor = colorScheme.onError)` and open a `ConfirmDialog` first (delete, deactivate,
   archive, cancel, revert, disconnect).
7. **Create actions are a FAB:** `ExtendedFloatingActionButton` (icon + "New Job Card") or `FloatingActionButton` on
   list screens; lists add bottom padding so the last row scrolls clear of it.
8. **No screen titles** are drawn on module screens (`ScreenTopBar` keeps the title for screen readers only).
9. **Status labels and tones come only from `Status.kt`** (`Statuses.<group>`). A group the web doesn't have yet is a
   `localStatusGroup` and should be added to the web.
10. **Colour is never the only signal:** every status badge has a label; every alert has an icon and words.
11. **`EmptyState` is a full-height block:** never inside a scrolling column. **Logo only through `BrandLogo`.**
12. **Icons:** `Icons.Outlined.*` (and `Icons.AutoMirrored.Outlined.*` for arrows, logout, charts that point a way).
    The one exception is the bottom navigation bar, whose icons come from its design (`design/components/NavIcons.kt`).
    Icon-only buttons always have a `contentDescription`.

## Colour

`CarVolfColors` feeds Material 3's colour roles, light and dark:

| Material role | CarVolf colour |
| --- | --- |
| `primary` / `onPrimary` | brand blue `#1C70D4` (dark `#4C93EA`) / white |
| `primaryContainer`, `secondaryContainer` | `primarySubtle` |
| `secondary` | `textSecondary` |
| `tertiary` / `tertiaryContainer` | brand red `#FF1619` / `brandSecondarySubtle` (brand moments, chart series 4; never errors) |
| `background` | page background `#F6F8F9` |
| `surface`, `surfaceContainerLowest … surfaceContainer` | card surface (white / `#1E1F23`) |
| `surfaceContainerHigh` | elevated surface (menus, dialogs, sheets) |
| `surfaceContainerHighest`, `surfaceVariant` | `muted` (tracks, tonal fills) |
| `onSurface` / `onSurfaceVariant` | `textPrimary` / `textMuted` |
| `outline` / `outlineVariant` | `borderStrong` / `border` |
| `error`, `errorContainer`, `onErrorContainer` | `error`, `errorSubtle`, `errorText` |

`MaterialTheme.carVolf` adds what Material has no role for: status tones (`success`, `warning`, `info`, `pending`,
`neutral`, each with `…Subtle` and `…Text`), `plateBackground` / `plateText` / `plateBorder` (Indian plates stay white
in both themes), `chart1…chart5` + `chartMuted`, the matte side menu (`sidebar…`) and `textLink`.

`CarVolfBrandTheme(brandColor)` swaps the primary family for a garage's own colour; status, chart and surface colours
don't change.

## App composables (`design/components`)

| Composable | Built from | Use |
| --- | --- | --- |
| `AppScreen(topBar, bottomBar, floatingActionButton, snackbarHostState, systemBarInsets) { padding -> }` | `Scaffold` | Every screen. Caps content at 840dp, background colour, bottom nav-bar inset only (the app shell owns the status bar) |
| `ScreenColumn(fabClearance) { }` | scrolling `Column` | A screen body: 16dp margins, 16dp between sections; `fabClearance` adds room under a FAB |
| `ScreenTopBar(title, onBack, actions)` | `TopAppBar` | Back and actions; the title is for screen readers only (rule 8); no status-bar inset |
| `AppTabs(tabs, selectedIndex, onSelect, segmented)` + `TabItem(label, count)` | `PrimaryScrollableTabRow` / `SingleChoiceSegmentedButtonRow` | Tabs with counts |
| `SectionCard(title, description, onClick, headerAction, footer, contentPadding) { }` | `OutlinedCard` | A titled card; plain content can use `Card`/`OutlinedCard` directly |
| `KeyValueRow(label, value, mono, numeric, trailing)` | `Row` of `Text` | Label left, value right |
| `StatCard(label, value, hint, hintTone, icon, onClick)`, `StatGrid(columns) { listOf(…) }` | `OutlinedCard` | KPI tiles, 2 per row on phones, 4 from 600dp |
| `PageSection(title, description) { }` | `Column` | A titled group outside a card |
| `IconText(icon, text)` | `Row` | An icon beside meta text |
| `StatusBadge(label, tone, icon)` | `Surface` (small shape) | Status, always with a label |
| `NumberPlate(registration, large)` | `Surface` | Indian number plate |
| `Avatar(name, size)` + `AvatarSize` | `Surface` (circle) | Initials |
| `IconTile(icon, tone)` | `Surface` | Icon on a tinted square |
| `Timeline(entries)` + `TimelineEntry` | `Column` | Job history |
| `Meter(label, value, progress, tone)` | `LinearProgressIndicator` | Labelled progress |
| `BarChart`, `LineChart`, `DonutChart` + `ChartSegment`, `ProgressRing`, `ChartLegend` | `Canvas` | Charts in `chart1…5` |
| `InlineAlert(message, tone, title, action)` | `Surface` + icon | Info, success, warning, error banners in a page |
| `EmptyState(message, title, icon, action)`, `ErrorState(message, onRetry)`, `LoadingState()`, `ListSkeleton(rows)` | Material parts | Full-height list states |
| `ConfirmDialog(title, description, confirmLabel, onConfirm, onDismiss, destructive)` | `AlertDialog` | Rule 6 |
| `SelectField(options, selected, onSelect, label, placeholder, supportingText, error, required, enabled)` + `Option(value, label, description, enabled)` | `ExposedDropdownMenuBox` + `OutlinedTextField` | Single choice from a list |
| `DateField(value, onValueChange, label, …)` | `OutlinedTextField` + `DatePickerDialog` | A date |
| `CheckboxRow`, `SwitchRow`, `RadioGroup` | `Checkbox`, `Switch`, `RadioButton` in a toggleable row | The whole row is the touch target |
| `OverflowMenu(contentDescription) { close -> }` | `IconButton` + `DropdownMenu` | The ⋮ menu |
| `DataTable(items, columns, key, onRowClick, compactRow)` + `TableColumn`, `CellAlign` | `Row`s | Real table from 600dp, stacked rows on phones |
| `VehicleCard`, `CustomerCard`, `ServiceCard` | `OutlinedCard` | Record cards in lists |
| `BrandLogo` | vector | The wordmark |
| `Button`, `OutlinedButton`, `FilledTonalButton`, `TextButton` | Material's buttons | Same names and parameters as Material; defaults set to 48dp, 8dp corners, 16dp side padding (`ButtonWithIconPadding` with a leading icon) |
| `AppNavigationBar(destinations, selectedIndex, onSelect)` + `NavBarItem(label, icon, selectedIcon)` | `Canvas`, `Icon`, `Text` | The bottom bar, from the CarVolf navigation bar design: a full-width 75dp bar with 12dp top corners sitting flush on the phone's navigation area (filled in the bar's colour), pages scrolling behind its bump, with a soft 6% shadow; the selected tab rises into a 54dp primary bubble with a soft glow in a notch, its filled icon in white, and the notch slides to the tab you choose; only the selected tab shows its label, the others their line icon. Screens drawn behind it keep `LocalBottomBarClearance` clear at their end. Icons are the design's (`NavIcons.kt`) |
| `FieldKind` (`.keyboardOptions`, `.icon`) | – | Keyboard and leading icon per kind of text field (below) |

## Forms

- `OutlinedTextField(state = …)` with `label = { Text("Email") }`; required fields add " *" to the label; optional
  fields add "(optional)". Help and errors go in `supportingText`, with `isError = true` on error. One error per field,
  sentence case. Errors come from the view model (client checks) or the API's `fieldErrors`. Never a snackbar for a
  validation error.
- Text lives in `TextFieldState` in the view model, so it survives rotation and secrets aren't copied into Strings.
  Restrict input with `inputTransformation`.
- `FieldKind` sets the keyboard and the leading icon: `keyboardOptions = FieldKind.Email.keyboardOptions`,
  `leadingIcon = FieldKind.Email.icon?.let { { Icon(it, null) } }`. Name → person, Email → envelope, Phone → phone
  (with `prefix = { Text("+91") }`), Search → magnifier; Text, Number, Decimal and Code have no icon. Passwords use
  `OutlinedSecureTextField` with a lock icon and a show/hide `IconButton`.
- `onKeyboardAction` moves to the next field or submits, so a form can be filled without touching the screen.
- A form's main action is a full-width `Button` at the end. Forms are at most 560dp wide on tablets.

## Responsive behaviour

Designed and checked at 360dp (phone), 600dp (small tablet: the gate and QC) and 840dp+. `AppScreen` caps content at
840dp, forms at 560dp, dialogs at 480dp. `DataTable` is a table from 600dp and stacked rows below. `StatGrid` is two
columns below 600dp, four from 600dp. Navigation is `AppNavigationBar` with up to five destinations (Dashboard, Job Cards,
Payments, Inventory, Profile); Gate Pass and Settings open from Profile with their own Back bar.

## Accessibility

Material 3 components bring roles, states and 48dp touch targets. On top: every icon-only button has a
`contentDescription`; `ScreenTopBar` sets the pane title; card and section titles are headings; checkbox, radio and
switch rows are toggleable as a whole; errors in `InlineAlert` are polite live regions; text colours meet 4.5:1 on their
surfaces.

## Open items

| Item | Note |
| --- | --- |
| Font licence | SJ Pro, Latin subset (about 350 KB). Confirm the licence covers embedding in a distributed app before a store release. |
| Dark mode | Profile → Appearance: Light (default), Dark or System Default. |
| Tablet layout | Content capped and centred; a navigation rail and two-pane detail screens come with the first tablet screen. |
| Material icons | JetBrains publishes the multiplatform icon set only up to 1.7.3; the icons are plain vectors and work with later Compose. If a newer icon is needed, add it as an `ImageVector` from Material Symbols. |
