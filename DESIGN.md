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
  compact and medium, fully rounded panel at 840dp+.
- Sun (`MaterialShapes.Sunny`): `primary` with `onPrimary` text.
- Progress wave: `onPrimaryContainer`; track: `surfaceBright`.
- Week: follows the day-status rule below (being aligned in the consistency
  pass; the current Today board still uses Sunny for every state).

**Day-status rule (shared by Today's week and You's calendar):** shape and color
both encode the state, so it survives any wallpaper palette.

- Goal met: `MaterialShapes.Sunny`, `primary` / `onPrimary`. Only a met goal
  earns the sun.
- In progress (today): `MaterialShapes.SoftBurst`, `primaryContainer` with a
  2dp `primary` ring.
- Short of goal: circle, `secondaryContainer` / `onSecondaryContainer`.
- No fast: the number alone, no shape.

**Approved direction for You:** "Month band · shape = status"
(`design/you.explore.kt`). Same band as Today (`primaryContainer`, Fraunces
title, month totals as Fraunces numbers), then the month calendar with the
day-status rule, hours under each day, and a legend. Day detail is a bottom
sheet on compact and a side panel from 840dp: a Sunny badge, segmented rows
(Started / Ended / Goal) with `secondaryContainer` icon circles, and delete in
`error`.

**Approved direction for Settings:** "Reminder band"
(`design/settings.explore.kt`). The band holds tonight's suggested start time:
a Sunny `primary` badge with an alarm icon, the time in Fraunces, the
reasoning, and the smart-reminders switch. Below it, titled groups (Reminder
timing, Notifications, Your data, About). Calculation mode uses connected toggle
buttons.

**Rows:** settings and detail rows are `SegmentedListItem` on a
`surfaceContainer` container, matching the shipped grouped tiles. Leading icons
sit in 40dp `secondaryContainer` circles. Section titles use `titleMedium` on
`onSurface`. Applying the container everywhere (Today's details included) is
part of the consistency pass.

**Adaptation:** single column under the band with a navigation rail from 600dp,
two panes (band beside details and recent fasts) from 840dp.
