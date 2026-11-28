@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import bot.charlies.androiddesign.preview.kit.*

// Today's overlays on the approved Sunrise system (DESIGN.md): goal picker and start-time editor.
// - Sunny = goal. The selected goal is the only Sunny shape in the sheet.
// - Rows: SegmentedListItem on surfaceContainerHigh (one step above the sheet); icons in secondaryContainer circles.
// - Fraunces only for the one hero number per sheet.
// - Goal colors are "extra colors": each goal's stored color (the app's existing palette) seeds
//   its own TonalSpot roles (color/onColor, container/onContainer), unharmonized so goals stay
//   distinct, regenerated for light/dark. Screens never paint the raw seed.

private val soft = TextStyle(fontFamily = bundledFontFamily(BundledFont.Fraunces, weight = 600))

// Each goal keeps its stored color (FastingGoalsConstants). In the app it seeds its own
// TonalSpot roles (materialkolor rememberDynamicColorScheme, unharmonized). The preview kit
// can't paint arbitrary hues, so the board stands in with the theme's three hue families.
private data class Goal(val id: String, val name: String, val hours: Int, val slot: Int, val custom: Boolean = false)

private val goals =
  listOf(
    Goal("circadian", "Circadian", 13, 0),
    Goal("16:8", "16:8", 16, 1),
    Goal("18:6", "18:6", 18, 2),
    Goal("20:4", "20:4", 20, 0),
    Goal("36hour", "36 hour", 36, 1),
    Goal("weekend", "Long weekend", 48, 2, custom = true),
  )

private data class GoalColor(val color: androidx.compose.ui.graphics.Color, val onColor: androidx.compose.ui.graphics.Color, val container: androidx.compose.ui.graphics.Color, val onContainer: androidx.compose.ui.graphics.Color)

@Composable
private fun goalColor(slot: Int): GoalColor {
  val c = MaterialTheme.colorScheme
  return when (slot % 3) {
    0 -> GoalColor(c.tertiary, c.onTertiary, c.tertiaryContainer, c.onTertiaryContainer)
    1 -> GoalColor(c.primary, c.onPrimary, c.primaryContainer, c.onPrimaryContainer)
    else -> GoalColor(c.secondary, c.onSecondary, c.secondaryContainer, c.onSecondaryContainer)
  }
}
private const val SELECTED = "16:8"

// ---------- Host: compact Today under the scrim ----------

@Composable
private fun TodayHost() {
  Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
    Surface(
      color = MaterialTheme.colorScheme.primaryContainer,
      contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
      shape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Today", style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = Modifier.fillMaxWidth())
        Box(Modifier.widthIn(max = 280.dp).fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
          CircularWavyProgressIndicator(progress = { 0.83f }, modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.onPrimaryContainer, trackColor = MaterialTheme.colorScheme.surfaceBright)
          Box(Modifier.fillMaxSize(0.8f).clip(MaterialShapes.Sunny.toShape()).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
            Text("13h 21m", style = soft.merge(MaterialTheme.typography.displaySmall), color = MaterialTheme.colorScheme.onPrimary)
          }
        }
      }
    }
  }
}

@Composable
private fun Sheet(content: @Composable ColumnScope.() -> Unit) {
  Box(Modifier.fillMaxSize()) {
    TodayHost()
    Scrim(contentDescription = "Dismiss", onClick = {}, alpha = { 0.32f })
    BottomSheet(state = rememberBottomSheetState(initialValue = SheetValue.Expanded), onDismissRequest = {}) {
      Column(
        Modifier.align(Alignment.CenterHorizontally).widthIn(max = 420.dp).padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        content = content,
      )
    }
  }
}

@Composable
private fun SheetTitle(title: String, subtitle: String) {
  Column {
    Text(title, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() })
    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun SaveButton(label: String) {
  Button(onClick = {}, shapes = ButtonDefaults.shapesFor(56.dp), modifier = Modifier.fillMaxWidth().height(56.dp).testTag("ad:primary")) {
    Text(label, style = MaterialTheme.typography.titleMedium)
  }
}

// ---------- Direction A: Goal tiles ----------
// Keeps the shipped 3-column grid of colored tiles. Each tile wears its goal's container
// color; the selected tile gets a 3dp ring in the goal's strong color and a Sunny check.
// Hours are the hero number (Fraunces).

@Composable
private fun GoalTile(goal: Goal, selected: Boolean, modifier: Modifier = Modifier) {
  val gc = goalColor(goal.slot)
  // The ring is drawn inside the tile, so selection never shifts the grid.
  Surface(
    onClick = {},
    shape = RoundedCornerShape(24.dp),
    color = gc.container,
    contentColor = gc.onContainer,
    border = if (selected) androidx.compose.foundation.BorderStroke(3.dp, gc.color) else null,
    modifier = modifier.semantics { role = Role.RadioButton; this.selected = selected },
  ) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Row(verticalAlignment = Alignment.Top) {
        Text(goal.name, style = MaterialTheme.typography.labelLarge, minLines = 2, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (selected) {
          Box(Modifier.size(24.dp).clip(MaterialShapes.Sunny.toShape()).background(gc.color), contentAlignment = Alignment.Center) {
            SymbolIcon("check", size = 16.dp, tint = gc.onColor)
          }
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text("${goal.hours}h", style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = Modifier.weight(1f))
        if (goal.custom) SymbolIcon("edit", size = 18.dp, contentDescription = "Edit ${goal.name}")
      }
    }
  }
}

@Composable
private fun NewGoalTile(modifier: Modifier = Modifier) {
  Surface(onClick = {}, shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerHighest, modifier = modifier) {
    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text("New goal", style = MaterialTheme.typography.labelLarge, minLines = 2)
      SymbolIcon("add", size = 36.dp, contentDescription = null)
    }
  }
}

@Composable
private fun GoalTilesSheet() {
  Sheet {
    SheetTitle("Fasting goal", "Applies to this fast and the next ones")
    val tiles: List<Goal?> = goals + null
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      tiles.chunked(3).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          row.forEach { g ->
            if (g == null) NewGoalTile(Modifier.weight(1f)) else GoalTile(g, g.id == SELECTED, Modifier.weight(1f))
          }
          repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
        }
      }
    }
    SaveButton("Save goal")
  }
}

// ---------- Direction B: Goal list ----------
// Goals as radio rows. The leading badge carries the goal's color and hours: circles in the
// goal's container color, and the selected goal becomes a Sunny in the goal's strong color.

@Composable
private fun GoalListSheet() {
  Sheet {
    SheetTitle("Fasting goal", "Applies to this fast and the next ones")
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
      goals.forEachIndexed { i, g ->
        val sel = g.id == SELECTED
        val gc = goalColor(g.slot)
        SegmentedListItem(
          onClick = {},
          shapes = ListItemDefaults.segmentedShapes(index = i, count = goals.size),
          colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
          modifier = Modifier.semantics { role = Role.RadioButton; selected = sel },
          leadingContent = {
            Box(
              Modifier.size(44.dp).clip(if (sel) MaterialShapes.Sunny.toShape() else CircleShape).background(if (sel) gc.color else gc.container),
              contentAlignment = Alignment.Center,
            ) {
              Text("${g.hours}h", style = MaterialTheme.typography.labelLarge, color = if (sel) gc.onColor else gc.onContainer)
            }
          },
          supportingContent = { Text(if (g.custom) "Custom · ${g.hours / 24} days" else "${g.hours} hours fasting") },
          trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (g.custom) IconButton(onClick = {}) { SymbolIcon("edit", contentDescription = "Edit ${g.name}") }
              RadioButton(selected = sel, onClick = null)
            }
          },
        ) { Text(g.name) }
      }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedButton(onClick = {}, shapes = ButtonDefaults.shapesFor(56.dp), modifier = Modifier.height(56.dp)) {
        SymbolIcon("add", size = 20.dp)
        Spacer(Modifier.size(8.dp))
        Text("New goal")
      }
      Box(Modifier.weight(1f)) { SaveButton("Save goal") }
    }
  }
}

// ---------- Custom goal form (shared) ----------
// Hero: a Sunny in the chosen color showing the duration. Duration uses stepper rows,
// color is a row of swatches where the chosen one becomes a Sunny (Sunny = your pick).

@Composable
private fun swatch(slot: Int): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> {
  val c = MaterialTheme.colorScheme
  return when (slot) {
    0 -> c.tertiary to c.onTertiary
    1 -> c.primary to c.onPrimary
    2 -> c.secondary to c.onSecondary
    3 -> c.tertiaryFixedDim to c.onTertiaryFixed
    4 -> c.primaryFixedDim to c.onPrimaryFixed
    else -> c.secondaryFixedDim to c.onSecondaryFixed
  }
}

@Composable
private fun Stepper(icon: String, label: String, value: String, index: Int, count: Int) {
  SegmentedListItem(
    onClick = {},
    shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
    colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    leadingContent = {
      Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
        SymbolIcon(icon, tint = MaterialTheme.colorScheme.onSecondaryContainer)
      }
    },
    trailingContent = {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        FilledTonalIconButton(onClick = {}, shapes = IconButtonDefaults.shapes()) { SymbolIcon("remove", contentDescription = "Less") }
        Text(value, style = MaterialTheme.typography.titleMedium, modifier = Modifier.widthIn(min = 24.dp))
        FilledTonalIconButton(onClick = {}, shapes = IconButtonDefaults.shapes()) { SymbolIcon("add", contentDescription = "More") }
      }
    },
  ) { Text(label) }
}

@Composable
private fun CustomGoalSheet() {
  Sheet {
    val picked = 0
    val (fill, onFill) = swatch(picked)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
      Box(Modifier.size(88.dp).clip(MaterialShapes.Sunny.toShape()).background(fill), contentAlignment = Alignment.Center) {
        Text("48h", style = soft.merge(MaterialTheme.typography.headlineMedium), color = onFill)
      }
      SheetTitle("Edit goal", "Long weekend · 2 days")
    }
    OutlinedTextField(value = "Long weekend", onValueChange = {}, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
      Stepper("calendar_today", "Days", "2", 0, 2)
      Stepper("schedule", "Hours", "0", 1, 2)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        repeat(6) { i ->
          val (c, on) = swatch(i)
          Box(
            Modifier.size(48.dp).clip(if (i == picked) MaterialShapes.Sunny.toShape() else CircleShape).background(c)
              .semantics { role = Role.RadioButton; selected = i == picked },
            contentAlignment = Alignment.Center,
          ) {
            if (i == picked) SymbolIcon("check", tint = on, contentDescription = "Selected color")
          }
        }
      }
    }
    SaveButton("Save goal")
    TextButton(onClick = {}, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error), modifier = Modifier.align(Alignment.CenterHorizontally)) {
      Text("Delete goal")
    }
  }
}

// ---------- Start time (shared by both directions) ----------
// Fasts often start the evening before, so the day is explicit (connected toggles). Time is
// typed with TimeInput: compact, and it doesn't compete with Today's dial. Hero: the resulting elapsed time.

@Composable
private fun StartTimeSheet() {
  Sheet {
    SheetTitle("Started", "Move the start if you began earlier")
    val days = listOf("Yesterday", "Today")
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
      days.forEachIndexed { i, d ->
        ToggleButton(
          checked = i == 0,
          onCheckedChange = {},
          shapes = if (i == 0) ButtonGroupDefaults.connectedLeadingButtonShapes() else ButtonGroupDefaults.connectedTrailingButtonShapes(),
          modifier = Modifier.weight(1f).semantics { role = Role.RadioButton },
        ) { Text(d) }
      }
    }
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
      TimeInput(state = rememberTimePickerState(initialHour = 20, initialMinute = 10, is24Hour = false))
    }
    Row(
      Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
        SymbolIcon("timer", tint = MaterialTheme.colorScheme.onSecondaryContainer)
      }
      Column(Modifier.weight(1f)) {
        Text("You'll be at", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("13h 21m", style = soft.merge(MaterialTheme.typography.headlineMedium))
      }
      Text("Goal 12:10 PM", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    SaveButton("Save start time")
  }
}

val preview =
  designBoard(name = "ONE — Overlays", seed = 0xFFB4653AL, variant = PaletteVariant.TonalSpot, brandFont = BundledFont.GoogleSansFlex) {
    direction("Goal tiles") {
      screen("today") { TodayHost() }
      overlay("goal", screen = "today") { GoalTilesSheet() }
      overlay("custom", screen = "today") { CustomGoalSheet() }
      overlay("start", screen = "today") { StartTimeSheet() }
    }
    direction("Goal list") {
      screen("today") { TodayHost() }
      overlay("goal", screen = "today") { GoalListSheet() }
      overlay("custom", screen = "today") { CustomGoalSheet() }
      overlay("start", screen = "today") { StartTimeSheet() }
    }
  }
