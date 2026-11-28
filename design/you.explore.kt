@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import bot.charlies.androiddesign.preview.kit.*

// You (fasting history) explorations, built on the approved Sunrise dial system (DESIGN.md):
// - Fraunces for the screen title and hero numbers; Google Sans Flex/Code elsewhere.
// - Day status colors match Today's week row: met = primary, partial = secondaryContainer,
//   today = primaryContainer, nothing recorded = surfaceContainerHigh. All days are Sunny shapes.
// - Detail rows reuse Today's segmented rows with icons in secondaryContainer circles.
// - Nav: ShortNavigationBar on compact, rail from 600dp; two panes from 840dp.
// Data matches Today: Sun 22 20h, Mon 23 17h, Tue 24 16h30, Wed 25 14h, Thu 26 in progress.

private val soft = TextStyle(fontFamily = bundledFontFamily(BundledFont.Fraunces, weight = 600))
private val numerals = TextStyle(fontFamily = bundledFontFamily(BundledFont.GoogleSansCode, weight = 500), fontFeatureSettings = "tnum")

// ---------- Shared data ----------

private const val TODAY = 26
private const val SELECTED = 24
private val hours: Map<Int, Int> =
  mapOf(1 to 17, 2 to 14, 4 to 16, 5 to 13, 7 to 16, 8 to 16, 10 to 14, 11 to 18, 13 to 13, 14 to 20,
    16 to 16, 17 to 17, 19 to 18, 20 to 16, 22 to 20, 23 to 17, 24 to 16, 25 to 14)

private val monthFasts =
  listOf(
    Triple("Wed, Nov 25", "Tue 10:05 PM → 12:10 PM", 14),
    Triple("Tue, Nov 24", "Mon 8:10 PM → 12:40 PM", 16),
    Triple("Mon, Nov 23", "Sun 7:30 PM → 12:42 PM", 17),


  )

private enum class Status { Met, Partial, Today, None }

private fun status(day: Int) = when {
  day == TODAY -> Status.Today
  (hours[day] ?: 0) >= 16 -> Status.Met
  hours[day] != null -> Status.Partial
  else -> Status.None
}

@Composable
private fun Status.fill(): Color = when (this) {
  Status.Met -> MaterialTheme.colorScheme.primary
  Status.Partial -> MaterialTheme.colorScheme.secondaryContainer
  Status.Today -> MaterialTheme.colorScheme.primaryContainer
  Status.None -> MaterialTheme.colorScheme.surfaceContainerHigh
}

@Composable
private fun Status.on(): Color = when (this) {
  Status.Met -> MaterialTheme.colorScheme.onPrimary
  Status.Partial -> MaterialTheme.colorScheme.onSecondaryContainer
  Status.Today -> MaterialTheme.colorScheme.onPrimaryContainer
  Status.None -> MaterialTheme.colorScheme.onSurfaceVariant
}

// Shape-coded variant: only a met goal earns the Sunny shape; short fasts are circles,
// today is a ringed SoftBurst (a sun still forming), and days without a fast show just the number.
private val LocalShapeCoded = androidx.compose.runtime.staticCompositionLocalOf { false }

@Composable
private fun Status.shape(): androidx.compose.ui.graphics.Shape =
  when {
    !LocalShapeCoded.current || this == Status.Met -> MaterialShapes.Sunny.toShape()
    this == Status.Today -> MaterialShapes.SoftBurst.toShape()
    else -> CircleShape
  }

@Composable
private fun Modifier.statusMark(s: Status): Modifier {
  val coded = LocalShapeCoded.current
  val shape = s.shape()
  return this
    .then(if (coded && s == Status.Today) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, shape) else Modifier)
    .clip(shape)
    .then(if (coded && s == Status.None) Modifier else Modifier.background(s.fill()))
}

// ---------- Shared shell + components ----------

@Composable
private fun YouShell(content: @Composable (maxWidth: androidx.compose.ui.unit.Dp) -> Unit) {
  val tabs = listOf("Today" to "today", "You" to "person", "Settings" to "settings")
  BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
    val w = maxWidth
    if (w >= 600.dp) {
      Row(Modifier.fillMaxSize()) {
        WideNavigationRail(state = rememberWideNavigationRailState()) {
          tabs.forEachIndexed { i, (label, icon) ->
            WideNavigationRailItem(railExpanded = false, selected = i == 1, onClick = {}, icon = { SymbolIcon(icon, filled = i == 1) }, label = { Text(label) })
          }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) { content(w - 96.dp) }
      }
    } else {
      Scaffold(
        bottomBar = {
          ShortNavigationBar {
            tabs.forEachIndexed { i, (label, icon) ->
              ShortNavigationBarItem(selected = i == 1, onClick = {}, icon = { SymbolIcon(icon, filled = i == 1) }, label = { Text(label) })
            }
          }
        },
      ) { padding -> Box(Modifier.padding(padding)) { content(w) } }
    }
  }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
  Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, modifier = modifier.semantics { heading() })
}

@Composable
private fun MonthHeader(modifier: Modifier = Modifier) {
  Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text("November 2026", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).semantics { heading() })
    FilledTonalIconButton(onClick = {}, shapes = IconButtonDefaults.shapes()) { SymbolIcon("chevron_left", contentDescription = "Previous month") }
    FilledTonalIconButton(onClick = {}, shapes = IconButtonDefaults.shapes()) { SymbolIcon("chevron_right", contentDescription = "Next month") }
  }
}

@Composable
private fun DayCell(day: Int, selected: Boolean, modifier: Modifier = Modifier) {
  val s = status(day)
  Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Box(
      Modifier.size(40.dp)
        .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, s.shape()) else Modifier)
        .statusMark(s),
      contentAlignment = Alignment.Center,
    ) {
      Text("$day", style = MaterialTheme.typography.labelLarge, color = s.on())
    }
    Text(
      when {
        day == TODAY -> "now"
        hours[day] != null -> "${hours[day]}h"
        else -> " "
      },
      style = numerals.merge(MaterialTheme.typography.labelSmall),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

// November 2026 starts on Sunday; Sunday-first weeks like the shipped calendar.
@Composable
private fun MonthGrid(selected: Int? = null, modifier: Modifier = Modifier) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Row(Modifier.fillMaxWidth()) {
      listOf("S", "M", "T", "W", "T", "F", "S").forEach {
        Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f))
      }
    }
    repeat(5) { week ->
      Row(Modifier.fillMaxWidth()) {
        repeat(7) { dow ->
          val day = week * 7 + dow + 1
          if (day <= 30) DayCell(day, selected = day == selected, modifier = Modifier.weight(1f)) else Spacer(Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun Legend(modifier: Modifier = Modifier) {
  FlexBox(modifier = modifier, config = { wrap(FlexWrap.Wrap); gap(12.dp) }) {
    listOf(Status.Met to "Goal met", Status.Partial to "Short of goal", Status.Today to "In progress").forEach { (s, label) ->
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(14.dp).statusMark(s))
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
  }
}

// Day detail: the same sun + segmented rows vocabulary as Today.
@Composable
private fun DayDetail(modifier: Modifier = Modifier) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(24.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
      Box(Modifier.size(88.dp).clip(MaterialShapes.Sunny.toShape()).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
        SymbolIcon("check", size = 32.dp, tint = MaterialTheme.colorScheme.onPrimary, contentDescription = "Goal met")
      }
      Column {
        Text("Tue, Nov 24", style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = Modifier.semantics { heading() })
        Text("16h 30m · 16:8 goal met", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }
    val rows = listOf(Triple("play_circle", "Started", "Mon, 8:10 PM"), Triple("stop_circle", "Ended", "Tue, 12:40 PM"), Triple("flag", "Goal", "16:8"))
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
      rows.forEachIndexed { i, (icon, label, value) ->
        SegmentedListItem(
          onClick = {},
          shapes = ListItemDefaults.segmentedShapes(index = i, count = rows.size),
          leadingContent = {
            Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
              SymbolIcon(icon, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
          },
          trailingContent = { Text(value, style = MaterialTheme.typography.titleMedium) },
        ) { Text(label) }
      }
    }
    OutlinedButton(
      onClick = {},
      shapes = ButtonDefaults.shapesFor(40.dp),
      colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
    ) {
      SymbolIcon("delete", size = 18.dp)
      Spacer(Modifier.size(8.dp))
      Text("Delete fast")
    }
  }
}

@Composable
private fun DaySheet() {
  Box(Modifier.fillMaxSize()) {
    Scrim(contentDescription = "Dismiss", onClick = {}, alpha = { 0.32f })
    BottomSheet(state = rememberBottomSheetState(initialValue = SheetValue.Expanded), onDismissRequest = {}) {
      DayDetail(Modifier.align(Alignment.CenterHorizontally).widthIn(max = 420.dp).padding(start = 24.dp, end = 24.dp, bottom = 32.dp))
    }
  }
}

// ---------- Direction A: Month band ----------
// Same band as Today: primaryContainer, 48dp bottom corners, Fraunces title, month totals as
// the hero numbers. Calendar sits on the surface below.

@Composable
private fun Metric(value: String, label: String, modifier: Modifier = Modifier) {
  Column(modifier) {
    Text(value, style = soft.merge(MaterialTheme.typography.displaySmall))
    Text(label, style = MaterialTheme.typography.labelLarge)
  }
}

@Composable
private fun MonthBand(modifier: Modifier = Modifier, shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp), showTitle: Boolean = true) {
  Surface(color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer, shape = shape, modifier = modifier) {
    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
      Column {
        if (showTitle) Text("You", style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = Modifier.semantics { heading() })
        Text("November so far", style = MaterialTheme.typography.titleMedium)
      }
      Row(Modifier.fillMaxWidth()) {
        Metric("18", "fasts", Modifier.weight(1f))
        Metric("13", "goals met", Modifier.weight(1f))
        Metric("16h", "average", Modifier.weight(1f))
      }
    }
  }
}

@Composable
private fun BandCalendar(modifier: Modifier = Modifier, selected: Int? = null) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
    MonthHeader()
    MonthGrid(selected)
    Legend()
  }
}

@Composable
private fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
  Text(text, style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = modifier.semantics { heading() })
}

// card = true: Today keeps the only full-bleed band; here the hero is an inset 32dp card
// under a plain Fraunces title on the surface.
@Composable
private fun BandYou(card: Boolean = false) {
  YouShell { w ->
    if (w >= 744.dp) {
      // Expanded: band + calendar beside the selected day's detail.
      Row(Modifier.fillMaxSize().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopEnd) {
          Column(Modifier.widthIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            if (card) {
              ScreenTitle("You", Modifier.padding(start = 8.dp))
              MonthBand(Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp), showTitle = false)
            } else {
              MonthBand(Modifier.fillMaxWidth(), shape = RoundedCornerShape(48.dp))
            }
            BandCalendar(Modifier.padding(horizontal = 8.dp), selected = SELECTED)
          }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) {
          Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.widthIn(max = 420.dp)) {
            DayDetail(Modifier.padding(24.dp))
          }
        }
      }
    } else {
      Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
        if (card) {
          Column(Modifier.widthIn(max = 520.dp).padding(horizontal = 16.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ScreenTitle("You", Modifier.padding(start = 8.dp))
            MonthBand(Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp), showTitle = false)
          }
        } else {
          MonthBand(Modifier.fillMaxWidth())
        }
        BandCalendar(Modifier.widthIn(max = 520.dp).padding(horizontal = 16.dp).padding(bottom = 16.dp))
      }
    }
  }
}

// ---------- Direction B: Ledger ----------
// Calmer secondary screen: no band. Fraunces title on the surface, the calendar in a quiet
// container, and the month's fasts as segmented rows led by a small sun showing hours.

@Composable
private fun FastRows(modifier: Modifier = Modifier) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
    SectionTitle("Latest fasts", Modifier.padding(start = 16.dp, bottom = 8.dp))
    monthFasts.forEachIndexed { i, (day, window, h) ->
      val s = if (h >= 16) Status.Met else Status.Partial
      SegmentedListItem(
        onClick = {},
        shapes = ListItemDefaults.segmentedShapes(index = i, count = monthFasts.size),
        leadingContent = {
          Box(Modifier.size(40.dp).clip(MaterialShapes.Sunny.toShape()).background(s.fill()), contentAlignment = Alignment.Center) {
            Text("${h}h", style = numerals.merge(MaterialTheme.typography.labelMedium), color = s.on())
          }
        },
        supportingContent = { Text(window) },
      ) { Text(day) }
    }
  }
}

@Composable
private fun LedgerHeader(modifier: Modifier = Modifier) {
  Column(modifier) {
    Text("You", style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = Modifier.semantics { heading() })
    Text("18 fasts · 13 goals met in November", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun LedgerCalendar(selected: Int? = null) {
  Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
      MonthHeader()
      MonthGrid(selected)
    }
  }
}

@Composable
private fun LedgerYou() {
  YouShell { w ->
    if (w >= 744.dp) {
      Row(Modifier.fillMaxSize().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopEnd) {
          Column(Modifier.widthIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            LedgerHeader()
            LedgerCalendar(selected = SELECTED)
          }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) {
          Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.widthIn(max = 420.dp)) {
            DayDetail(Modifier.padding(24.dp))
          }
        }
      }
    } else {
      Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 420.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
          LedgerHeader(Modifier.padding(top = 8.dp))
          LedgerCalendar()
          FastRows()
        }
      }
    }
  }
}

val preview =
  designBoard(name = "ONE — You", seed = 0xFFB4653AL, variant = PaletteVariant.TonalSpot, brandFont = BundledFont.GoogleSansFlex) {
    direction("Month band") {
      screen("month") { BandYou() }
      overlay("day", screen = "month") { DaySheet() }
    }
    direction("Month card") {
      screen("month") { androidx.compose.runtime.CompositionLocalProvider(LocalShapeCoded provides true) { BandYou(card = true) } }
    }
    direction("Month band · shape = status") {
      screen("month") { androidx.compose.runtime.CompositionLocalProvider(LocalShapeCoded provides true) { BandYou() } }
      overlay("day", screen = "month") { androidx.compose.runtime.CompositionLocalProvider(LocalShapeCoded provides true) { DaySheet() } }
    }
    direction("Ledger") {
      screen("month") { LedgerYou() }
      overlay("day", screen = "month") { DaySheet() }
    }
  }
