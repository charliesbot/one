@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import bot.charlies.androiddesign.preview.kit.*

// Settings explorations on the approved Sunrise system (DESIGN.md):
// - Fraunces for the screen title and the one hero number; Google Sans Flex elsewhere.
// - Rows are Today/You segmented rows with icons in secondaryContainer circles.
// - Section titles: titleMedium onSurface, as on You.
// - Nav: ShortNavigationBar on compact, rail from 600dp; two panes from 840dp.
// Same settings the app ships: smart reminders (+ calculation mode), notifications,
// export / sync to watch, version / rate.

private val soft = TextStyle(fontFamily = bundledFontFamily(BundledFont.Fraunces, weight = 600))

// ---------- Shared shell + components ----------

@Composable
private fun SettingsShell(content: @Composable (maxWidth: Dp) -> Unit) {
  val tabs = listOf("Today" to "today", "You" to "person", "Settings" to "settings")
  BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
    val w = maxWidth
    if (w >= 600.dp) {
      Row(Modifier.fillMaxSize()) {
        WideNavigationRail(state = rememberWideNavigationRailState()) {
          tabs.forEachIndexed { i, (label, icon) ->
            WideNavigationRailItem(railExpanded = false, selected = i == 2, onClick = {}, icon = { SymbolIcon(icon, filled = i == 2) }, label = { Text(label) })
          }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) { content(w - 96.dp) }
      }
    } else {
      Scaffold(
        bottomBar = {
          ShortNavigationBar {
            tabs.forEachIndexed { i, (label, icon) ->
              ShortNavigationBarItem(selected = i == 2, onClick = {}, icon = { SymbolIcon(icon, filled = i == 2) }, label = { Text(label) })
            }
          }
        },
      ) { padding -> Box(Modifier.padding(padding)) { content(w) } }
    }
  }
}

@Composable
private fun SectionTitle(text: String) {
  Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 16.dp, bottom = 8.dp).semantics { heading() })
}

@Composable
private fun TonalIcon(name: String) {
  Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
    SymbolIcon(name, tint = MaterialTheme.colorScheme.onSecondaryContainer)
  }
}

private sealed interface Trailing
private data class Toggle(val on: Boolean) : Trailing
private data class Value(val text: String) : Trailing
private data object Chevron : Trailing

private data class SettingRow(val icon: String, val label: String, val desc: String?, val trailing: Trailing)

@Composable
private fun Group(title: String?, rows: List<SettingRow>) {
  Column {
    if (title != null) SectionTitle(title)
    Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
      rows.forEachIndexed { i, r ->
        val toggle = r.trailing as? Toggle
        SegmentedListItem(
          onClick = {},
          shapes = ListItemDefaults.segmentedShapes(index = i, count = rows.size),
          colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
          modifier = if (toggle != null) Modifier.semantics { role = Role.Switch; toggleableState = ToggleableState(toggle.on) } else Modifier,
          leadingContent = { TonalIcon(r.icon) },
          supportingContent = r.desc?.let { { Text(it) } },
          trailingContent = {
            when (val t = r.trailing) {
              is Toggle -> Switch(checked = t.on, onCheckedChange = null)
              is Value -> Text(t.text, style = MaterialTheme.typography.titleMedium)
              Chevron -> SymbolIcon("chevron_right", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          },
        ) { Text(r.label) }
      }
    }
  }
}

// Calculation mode: connected toggle buttons (replaces the shipped segmented row).
@Composable
private fun ModePicker(modifier: Modifier = Modifier) {
  val modes = listOf("Auto", "Bedtime", "History", "Fixed")
  Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text("How we pick the time", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 16.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)) {
      modes.forEachIndexed { i, m ->
        val shapes = when (i) {
          0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
          modes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
          else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        }
        ToggleButton(checked = i == 0, onCheckedChange = {}, shapes = shapes, contentPadding = PaddingValues(horizontal = 4.dp), modifier = Modifier.weight(1f).semantics { role = Role.RadioButton }) {
          Text(m, maxLines = 1)
        }
      }
    }
  }
}

private val reminderRows = listOf(SettingRow("bedtime", "Target bedtime", "Auto blends this with your history", Value("10:00 PM")))
private val notificationRows = listOf(SettingRow("notifications", "Notifications", "Progress while you fast", Toggle(true)))
private val dataRows =
  listOf(
    SettingRow("download", "Export history", "Save every fast as a CSV file", Chevron),
    SettingRow("watch", "Sync to watch", "Send the current fast to your watch now", Chevron),
  )
private val aboutRows =
  listOf(
    SettingRow("star", "Rate ONE", "Version 1.42 · on the Play Store", Chevron),
  )

@Composable
private fun OtherGroups() {
  Group("Notifications", notificationRows)
  Group("Your data", dataRows)
  Group("About", aboutRows)
}

// The one sun on this screen: the suggested start time.
@Composable
private fun ReminderSun(size: Dp) {
  Box(Modifier.size(size).clip(MaterialShapes.Sunny.toShape()).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
    SymbolIcon("alarm", tint = MaterialTheme.colorScheme.onPrimary, size = size * 0.42f)
  }
}

@Composable
private fun ReminderControls(modifier: Modifier = Modifier) {
  Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
    SectionTitle("Reminder timing")
    ModePicker()
    Group(null, reminderRows)
  }
}

// ---------- Direction A: Reminder band ----------
// The band from Today/You returns, holding the one thing Settings computes for you:
// tonight's suggested start time. Everything else is quiet segmented rows below.

@Composable
private fun ReminderBand(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp), showTitle: Boolean = true) {
  Surface(color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer, shape = shape, modifier = modifier) {
    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
      if (showTitle) Text("Settings", style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = Modifier.semantics { heading() })
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        ReminderSun(72.dp)
        Column {
          Text("Start tonight's fast at", style = MaterialTheme.typography.labelLarge)
          Text("8:00 PM", style = soft.merge(MaterialTheme.typography.displaySmall))
          Text("Based on your 7-day average", style = MaterialTheme.typography.bodyMedium)
        }
      }
      Row(
        Modifier.fillMaxWidth().semantics(mergeDescendants = true) { role = Role.Switch; toggleableState = ToggleableState.On },
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Smart reminders", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Switch(checked = true, onCheckedChange = null)
      }
    }
  }
}

@Composable
private fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
  Text(text, style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = modifier.semantics { heading() })
}

// card = true: Today keeps the only full-bleed band; here the hero is an inset 32dp card
// under a plain Fraunces title on the surface.
@Composable
private fun BandSettings(card: Boolean = false) {
  SettingsShell { w ->
    if (w >= 744.dp) {
      Row(Modifier.fillMaxSize().padding(24.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopEnd) {
          if (card) {
            Column(Modifier.widthIn(max = 420.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
              ScreenTitle("Settings", Modifier.padding(start = 8.dp))
              ReminderBand(Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp), showTitle = false)
            }
          } else {
            ReminderBand(Modifier.widthIn(max = 420.dp).fillMaxWidth(), shape = RoundedCornerShape(48.dp))
          }
        }
        Box(Modifier.weight(1f).fillMaxHeight()) {
          Column(Modifier.widthIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            ReminderControls()
            OtherGroups()
          }
        }
      }
    } else {
      Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        if (card) {
          Column(Modifier.widthIn(max = 420.dp).padding(horizontal = 16.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ScreenTitle("Settings", Modifier.padding(start = 8.dp))
            ReminderBand(Modifier.fillMaxWidth(), shape = RoundedCornerShape(32.dp), showTitle = false)
          }
        } else {
          ReminderBand(Modifier.fillMaxWidth())
        }
        Column(Modifier.widthIn(max = 420.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
          ReminderControls(Modifier.padding(top = 8.dp))
          OtherGroups()
        }
      }
    }
  }
}

// ---------- Direction B: Quiet list ----------
// Settings as a utility: no band. Fraunces title on the surface; the reminder becomes a
// surfaceContainerLow card with a small sun, then the same segmented groups.

@Composable
private fun ReminderCard() {
  Column {
    SectionTitle("Smart reminders")
    Surface(shape = RoundedCornerShape(28.dp), color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth()) {
      Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
          ReminderSun(56.dp)
          Column(Modifier.weight(1f)) {
            Text("Start at 8:00 PM", style = MaterialTheme.typography.titleLarge)
            Text("Based on your 7-day average", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Switch(checked = true, onCheckedChange = {})
        }
        ModePicker()
      }
    }
  }
}

@Composable
private fun QuietSettings() {
  SettingsShell { w ->
    val wide = w >= 744.dp
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
      Column(Modifier.widthIn(max = 420.dp).verticalScroll(rememberScrollState()).padding(if (wide) 24.dp else 16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
        Text("Settings", style = soft.merge(MaterialTheme.typography.headlineMedium), modifier = Modifier.padding(top = 8.dp).semantics { heading() })
        ReminderCard()
        Group(null, reminderRows)
        OtherGroups()
      }
    }
  }
}

val preview =
  designBoard(name = "ONE — Settings", seed = 0xFFB4653AL, variant = PaletteVariant.TonalSpot, brandFont = BundledFont.GoogleSansFlex) {
    direction("Reminder band") { screen("settings") { BandSettings() } }
    direction("Reminder card") { screen("settings") { BandSettings(card = true) } }
    direction("Quiet list") { screen("settings") { QuietSettings() } }
  }
