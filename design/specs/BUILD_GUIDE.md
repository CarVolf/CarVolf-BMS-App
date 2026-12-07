# Building a module's screens from the specs (for contributors and agents)

Source of truth: `design/specs/NN_<id>_<name>_<nodeid>.txt`, decoded from "CarVolf BMS Design System.fig"
(page "CRM Reference", sections "NN — … (Mobile)"). Each line is one layer:
`TYPE "name" x,y WxH fill=#hex stroke=#hex/weight r=radius AL:V|H gap pad=top,right,bottom,left main= cross= grow stretch font=Family/Style/size T="text"`.
INST = component instance (expanded, overrides applied; `of=` names the master). Chips that read "Label" are placeholders in the design: pick a sensible status word.

Rules
- Screens are UI only with mock data that mirrors the design copy (names, numbers, ₹ amounts).
- Use only the shared components in `shared/src/commonMain/kotlin/com/carvolf/carvolfbms/ui/design/`
  (Components.kt, Charts.kt) and colours from `Cv.colors` (ui/Theme.kt). No hardcoded hex colours, no new dependencies.
- Each screen = `CvScreen(title, …) { … }`. Ignore the iOS status bar / home indicator / per-screen bottom nav in the spec: the app shell provides those.
- Layouts fill width; don't copy fixed widths from the 432px frames. Icons: Material `Icons.Outlined.*` / `Icons.Filled.*` (material-icons-extended) closest to the Lucide name in the spec.
- Navigation: `val nav = LocalNav.current; nav.open("NN.M")` from list rows to their detail/create screens, `nav.back()` for Cancel.
- Module file: `ui/screens/<pkg>/<Name>Screens.kt` exporting `val <Name>Module = Module("NN", "Title", icon, listOf(ScreenDef("NN.1", "Title") { XScreen() }, …))`.
