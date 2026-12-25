package com.howzat.cricket.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.ui.glass.GlassButtonGroup
import com.howzat.cricket.ui.glass.GlassCard
import com.howzat.cricket.ui.glass.liquidGlass
import com.howzat.cricket.ui.theme.LocalHowzatColors
import com.howzat.cricket.ui.theme.ThemeMode
import com.howzat.cricket.widget.HowzatScoresWidgetReceiver

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesScreen(
    teams: List<Team>,
    favoriteTeamIds: Set<String>,
    themeMode: ThemeMode,
    simulatorEnabled: Boolean,
    apiKey: String,
    onToggleTeam: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onSimulatorToggle: (Boolean) -> Unit,
    onApiKeySave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extras = LocalHowzatColors.current
    var apiKeyDraft by remember(apiKey) { mutableStateOf(apiKey) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("Favorites & Studio", style = MaterialTheme.typography.headlineLarge, color = extras.inkPrimary)
                Text("Personalize feeds, liquid glass theme & widgets", style = MaterialTheme.typography.bodyMedium, color = extras.inkSecondary)
            }
        }

        // Pin Widget Quick-Add Card
        item {
            GlassCard(
                elevated = true,
                accentGlow = extras.liveAccent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = extras.liveAccent)
                        Spacer(Modifier.width(10.dp))
                        Text("Scrollable Home Screen Widget", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    }
                    Text(
                        text = "Add the resizable Howzat Live Scores widget to your home screen to scroll through every match with All / Live / Favs filters and one-tap refresh.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = extras.inkSecondary
                    )
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                val mgr = AppWidgetManager.getInstance(context)
                                val provider = ComponentName(context, HowzatScoresWidgetReceiver::class.java)
                                if (mgr.isRequestPinAppWidgetSupported) {
                                    mgr.requestPinAppWidget(provider, null, null)
                                } else {
                                    Toast.makeText(context, "Long-press your home screen to add Howzat widget.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                Toast.makeText(context, "Long-press your home screen to add Howzat widget.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = extras.liveAccent),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Add Widget to Home Screen",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = if (extras.isDark) Color(0xFF060A11) else Color.White
                        )
                    }
                }
            }
        }

        // Favorite Teams Picker
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Follow Teams", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    Text(
                        text = "Pinned teams automatically float to the top of Matches & the widget Favs tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.inkTertiary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        teams.forEach { team ->
                            val selected = team.id in favoriteTeamIds
                            Box(
                                modifier = Modifier
                                    .liquidGlass(
                                        cornerRadius = 99.dp,
                                        tintColor = if (selected) Color(team.primaryColorHex).copy(alpha = 0.40f) else null,
                                        accentGlow = if (selected) Color(team.primaryColorHex) else null
                                    )
                                    .clickable { onToggleTeam(team.id) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = if (selected) "★ ${team.code}" else team.code,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else extras.inkSecondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Theme Mode
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Liquid Glass Atmosphere", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    GlassButtonGroup(
                        options = listOf("System", "Night", "Daylight"),
                        selectedIndex = ThemeMode.entries.indexOf(themeMode),
                        onSelected = { onThemeModeChange(ThemeMode.entries[it]) }
                    )
                }
            }
        }

        // Live Simulator & Hybrid API
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Built-in Live Simulator", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                            Text("Ticks ball-by-ball updates every 4s", style = MaterialTheme.typography.bodySmall, color = extras.inkTertiary)
                        }
                        Switch(
                            checked = simulatorEnabled,
                            onCheckedChange = onSimulatorToggle,
                            colors = SwitchDefaults.colors(checkedTrackColor = extras.liveAccent)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text("Optional Live Cricket API Key", style = MaterialTheme.typography.titleSmall, color = extras.inkSecondary)
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        placeholder = { Text("Paste CricAPI / CricketData key (optional)", color = extras.inkTertiary) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = extras.liveAccent,
                            unfocusedBorderColor = extras.subtleDivider,
                            focusedTextColor = extras.inkPrimary,
                            unfocusedTextColor = extras.inkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onApiKeySave(apiKeyDraft)
                            Toast.makeText(context, "API key preference saved", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(99.dp),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save Key")
                    }
                }
            }
        }
    }
}
