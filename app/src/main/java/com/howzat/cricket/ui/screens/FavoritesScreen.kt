package com.howzat.cricket.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.ui.glass.ExpressiveContentCard
import com.howzat.cricket.ui.theme.LocalHowzatColors
import com.howzat.cricket.ui.theme.ThemeMode
import com.howzat.cricket.widget.HowzatScoresWidgetReceiver

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesScreen(
    teams: List<Team>,
    favoriteTeamIds: Set<String>,
    themeMode: ThemeMode,
    apiKey: String,
    baseUrl: String,
    onToggleTeam: (String) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onSaveApiConfig: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val extras = LocalHowzatColors.current
    val colorScheme = MaterialTheme.colorScheme
    var apiKeyDraft by remember(apiKey) { mutableStateOf(apiKey) }
    var baseUrlDraft by remember(baseUrl) { mutableStateOf(baseUrl) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 76.dp, // Clear floating glass header
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Widget Quick-Add
        item {
            ExpressiveContentCard(
                accentBorder = colorScheme.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Scrollable Home Screen Widget", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    }
                    Text(
                        text = "Add the resizable Howzat widget to scroll through every live match with All / Live / Favs filters and one-tap refresh.",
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
                            }
                        },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Widget to Home Screen", fontWeight = FontWeight.ExtraBold, color = colorScheme.onPrimary)
                    }
                }
            }
        }

        // Theme selector
        item {
            ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("MaterialGlass Atmosphere", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            ThemeMode.SYSTEM to "System",
                            ThemeMode.DARK to "Night",
                            ThemeMode.LIGHT to "Daylight"
                        ).forEach { (mode, label) ->
                            val selected = mode == themeMode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(if (selected) colorScheme.primary else colorScheme.primaryContainer)
                                    .clickable { onThemeModeChange(mode) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colorScheme.onPrimary else colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live API Config (zero mock data)
        item {
            ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Live Cricket API Connection", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    Text(
                        text = "Howzat uses only real live data from CricketData.org (or any CricAPI-compatible endpoint). No mock data or simulation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.inkTertiary
                    )
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        label = { Text("API Key") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = extras.subtleDivider,
                            focusedTextColor = extras.inkPrimary,
                            unfocusedTextColor = extras.inkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = baseUrlDraft,
                        onValueChange = { baseUrlDraft = it },
                        label = { Text("Base URL") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colorScheme.primary,
                            unfocusedBorderColor = extras.subtleDivider,
                            focusedTextColor = extras.inkPrimary,
                            unfocusedTextColor = extras.inkPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            onSaveApiConfig(apiKeyDraft, baseUrlDraft)
                            Toast.makeText(context, "Live feed updated", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(99.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save & Refresh", color = colorScheme.onPrimary)
                    }
                }
            }
        }

        // Favorite Teams from real live feed
        if (teams.isNotEmpty()) {
            item {
                ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Follow Teams", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            teams.forEach { team ->
                                val selected = team.id in favoriteTeamIds
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(if (selected) Color(team.primaryColorHex) else colorScheme.surfaceContainerHighest)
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
        }
    }
}
