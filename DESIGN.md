---
name: ONE
colors:
  primary: "#B4653A"
typography:
  display-medium: { fontFamily: Fraunces }
  display-small: { fontFamily: Fraunces }
  headline-medium: { fontFamily: Fraunces }
material:
  scheme: { seed: "{colors.primary}", variant: tonal-spot, contrast: 0 }
---

# ONE design system

**Color source: dynamic.** The app generates its scheme from the wallpaper
(`dynamicLightColorScheme` / `dynamicDarkColorScheme`; minSdk 31 always has
it). The seed above only renders previews and design boards, so screens must
never depend on a particular hue: color strictly through role pairs
(`primary`/`onPrimary`, `primaryContainer`/`onPrimaryContainer`, …), no hex
literals and no theme-specific branching.

**Palette style:** tonal-spot.

**Brand font:** Fraunces for the Today hero (dial countdown, screen title on the
band). Everything else stays on Google Sans Flex.

**Approved direction:** Sunrise dial for Today
(`design/today.explore.kt`, direction "Sunrise dial"). Token map for the hero:

- Band: `primaryContainer` / `onPrimaryContainer`, 48dp bottom corners on
  compact and medium, fully rounded panel at 840dp+. The full-bleed band is
  Today's alone: it is the app's one emphasized screen. Other tabs use a plain
  title plus a hero card (below). The band is a custom container, not a top
  app bar: status-bar icon color must match it under edge-to-edge, the title
  needs heading semantics, and screen actions would need a real app bar.
- Sun (`MaterialShapes.Sunny`): `primary` with `onPrimary` text.
- Progress wave: `onPrimaryContainer`; track: `surfaceBright`.
- Week: follows the day-status rule below; days with no fast (including
  future days) show only their label.

**Day-status rule (shared by Today's week and You's calendar):** shape and color
both encode the state, so it survives any wallpaper palette.

- Goal met: `MaterialShapes.Sunny`, `primary` / `onPrimary`. Only a met goal
  earns the sun.
- In progress (today): `MaterialShapes.SoftBurst`, `primaryContainer` with a
  2dp `primary` ring.
- Short of goal: circle, `secondaryContainer` / `onSecondaryContainer`.
- No fast: the number alone, no shape.

**Hero card (You, Settings):** a plain Fraunces `headlineMedium` screen title
on the surface, then an inset `primaryContainer` / `onPrimaryContainer` card
with 32dp corners holding the screen's one hero. 16dp side margins on
compact; on 840dp+ the title sits above the card in the left pane.

**Approved direction for You:** "Month card"
(`design/you.explore.kt`). Hero card with the month totals as Fraunces numbers
("November so far"), then the month calendar with the
day-status rule, hours under each day, and a legend. Day detail is a bottom
sheet on compact and a side panel from 840dp: a Sunny badge, segmented rows
(Started / Ended / Goal) with `secondaryContainer` icon circles, and delete in
`error`.

**Approved direction for Settings:** "Reminder card"
(`design/settings.explore.kt`). The hero card holds tonight's suggested start time:
a Sunny `primary` badge with an alarm icon, the time in Fraunces, the
reasoning, and the smart-reminders switch. Below it, titled groups (Reminder
timing, Notifications, Your data, About). Calculation mode uses connected toggle
buttons.

**Rows:** settings and detail rows are `SegmentedListItem` on a
`surfaceContainer` container, matching the shipped grouped tiles. Leading icons
sit in 40dp `secondaryContainer` circles. Section titles use `titleMedium` on
`onSurface`. Today's details and recent fasts use it too.

**Approved overlays** (`design/overlays.explore.kt`, direction "Goal tiles"):

- Goal sheet: 3-column grid of goal tiles in each goal's `container` color,
  hours in Fraunces, a "New goal" tile in `surfaceContainerHighest`, and a 56dp
  Save button.
- Custom goal form: a Sunny in the chosen color showing the duration, a name
  field, Days/Hours stepper rows, 12 hue-slot swatches (chosen one is a
  Sunny), Save, and Delete in `error`.
- Start time: Yesterday/Today connected toggles, `TimeInput` (no clock dial),
  a summary row with the resulting elapsed time and goal time, and Save.
- Rows and containers inside sheets use `surfaceContainerHigh`, one step above
  the sheet.
- Known issue: the full check flags something inside the stock `TimeInput` in
  dark mode at 2.12:1 (needs 3:1); verify on device during the port.

**Goal colors (fixed hue slots):** every goal, predefined or custom, owns
one of 12 hue slots spaced 30° apart. The hue is fixed and never follows the
wallpaper, so a goal is always recognizable (16:8 green, Circadian blue, and
so on). Only the tones adapt: each slot seeds its own TonalSpot palette for the
current light/dark mode (`color`/`onColor`, `container`/`onContainer`), so
contrast is always correct. No harmonizing toward the wallpaper (with 12
categories it would merge neighboring slots). Goal colors appear only on goal
surfaces: goal tiles, hour badges, custom-goal swatches. Never on app chrome.
Selection: the tile keeps its `container` fill and gains a 3dp ring in the
goal's own strong `color` on the tile edge (drawn inside, no gap), plus a
Sunny check (`color` badge, `onColor` check). Never a black/`onSurface` ring. Storage and sync
stay as they are: goals keep their `colorHex` seed (the 12 slots are the
predefined seeds and the offered swatches; older custom colors still work as
seeds), so no migration and no phone/watch version skew. Roles come from
Material Components' `MaterialColors.getColorRoles(seed, isLightTheme)`
(`accent`/`onAccent`, `accentContainer`/`onAccentContainer`), already a `:core`
dependency. The preview kit can't paint
arbitrary hues, so boards stand in with the theme's hue families.

**Adaptation:** single column under the band with a navigation rail from 600dp,
two panes (band beside details and recent fasts) from 840dp.
