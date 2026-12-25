package com.howzat.cricket.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import com.howzat.cricket.data.model.ApiQuotaInfo
import com.howzat.cricket.ui.glass.ExpressiveContentCard
import com.howzat.cricket.ui.theme.AccentPalette
import com.howzat.cricket.ui.theme.LocalHowzatColors
import com.howzat.cricket.ui.theme.ThemeMode
import com.howzat.cricket.widget.HowzatScoresWidgetReceiver

/**
 * Dedicated Settings tab with Theme Mode, 4 selectable Accent Palettes,
 * live CricketData.org API key & quota meter, and Widget quick-add.
 */
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    accentPalette: AccentPalette,
    apiKey: String,
    baseUrl: String,
    quotaInfo: ApiQuotaInfo,
    onThemeModeChange: (ThemeMode) -> Unit,
    onAccentPaletteChange: (AccentPalette) -> Unit,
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
            top = 74.dp,
            bottom = 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Appearance: Theme Mode
        item {
            ExpressiveContentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            ThemeMode.SYSTEM to "System",
                            ThemeMode.DARK to "Midnight",
                            ThemeMode.LIGHT to "Porcelain"
                        ).forEach { (mode, label) ->
                            val selected = mode == themeMode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) colorScheme.primary else colorScheme.surfaceContainerHighest)
                                    .clickable { onThemeModeChange(mode) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colorScheme.onPrimary else extras.inkSecondary
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    Text("Accent Color", style = MaterialTheme.typography.titleSmall, color = extras.inkSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AccentPalette.entries.forEach { palette ->
                            val selected = palette == accentPalette
                            val swatchColor = if (extras.isDark) palette.darkPrimary else palette.lightPrimary
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onAccentPaletteChange(palette) }
                                    .padding(vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.dp,
                                            color = if (selected) extras.inkPrimary else Color.Transparent,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = palette.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) extras.inkPrimary else extras.inkTertiary
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live CricketData API & Quota Card
        item {
            ExpressiveContentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Live Data API", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    Text(
                        text = "Uses /v1/cricScore for live matches, ±7-day upcoming fixtures, results, and team logos in 1 hit.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.inkTertiary
                    )

                    if (quotaInfo.hitsLimit > 0 && apiKey.isNotBlank()) {
                        val ratio = (quotaInfo.hitsToday.toFloat() / quotaInfo.hitsLimit.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Daily API Quota", style = MaterialTheme.typography.labelSmall, color = extras.inkSecondary)
                                Text(
                                    text = "${quotaInfo.hitsToday} / ${quotaInfo.hitsLimit} hits",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.primary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = colorScheme.primary,
                                trackColor = colorScheme.surfaceContainerHighest,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(99.dp))
                            )
                        }
                    }

                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = { apiKeyDraft = it },
                        label = { Text("CricketData.org API Key") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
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
                        label = { Text("API Base URL") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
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
                            Toast.makeText(context, "Saved & refreshing live feed", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save & Sync", color = colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Home Screen Widget Quick-Add
        item {
            ExpressiveContentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Widgets, contentDescription = null, tint = colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Scrollable Home Widget", style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                    }
                    Text(
                        text = "Add the resizable Howzat widget to scroll all live, upcoming & followed matches straight from your home screen.",
                        style = MaterialTheme.typography.bodySmall,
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
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add Widget to Home Screen", fontWeight = FontWeight.Bold, color = colorScheme.onPrimary)
                    }
                }
            }
        }
    }
}
