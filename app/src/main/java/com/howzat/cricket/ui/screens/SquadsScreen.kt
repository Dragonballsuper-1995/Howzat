package com.howzat.cricket.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.Player
import com.howzat.cricket.data.model.PlayerRole
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.ui.animations.TeamBadgeOrb
import com.howzat.cricket.ui.glass.GlassCard
import com.howzat.cricket.ui.glass.liquidGlass
import com.howzat.cricket.ui.theme.LocalHowzatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SquadsScreen(
    teams: List<Team>,
    players: List<Player>,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedTeamId by remember { mutableStateOf<String?>(null) }
    var selectedRole by remember { mutableStateOf<PlayerRole?>(null) }
    var activePlayer by remember { mutableStateOf<Player?>(null) }

    val filteredPlayers = remember(players, searchQuery, selectedTeamId, selectedRole) {
        players.filter { p ->
            val matchesTeam = selectedTeamId == null || p.teamId == selectedTeamId
            val matchesRole = selectedRole == null || p.role == selectedRole
            val matchesQuery = searchQuery.isBlank() ||
                p.name.contains(searchQuery, ignoreCase = true) ||
                p.role.fullLabel.contains(searchQuery, ignoreCase = true)
            matchesTeam && matchesRole && matchesQuery
        }
    }

    val activeTeamsWithPlayers = remember(teams, players) {
        teams.filter { team -> players.any { it.teamId == team.id } }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Squads", style = MaterialTheme.typography.headlineLarge, color = extras.inkPrimary)
                Text("Rosters, Playing XI & player form", style = MaterialTheme.typography.bodyMedium, color = extras.inkSecondary)
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search players or roles…", color = extras.inkTertiary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = extras.inkSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = extras.liveAccent,
                    unfocusedBorderColor = extras.subtleDivider,
                    focusedTextColor = extras.inkPrimary,
                    unfocusedTextColor = extras.inkPrimary,
                    focusedContainerColor = extras.glassSurface,
                    unfocusedContainerColor = extras.glassSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Team filter strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterPill(
                        label = "All Teams",
                        selected = selectedTeamId == null,
                        onClick = { selectedTeamId = null }
                    )
                }
                items(activeTeamsWithPlayers, key = { it.id }) { team ->
                    FilterPill(
                        label = team.code,
                        selected = selectedTeamId == team.id,
                        onClick = { selectedTeamId = if (selectedTeamId == team.id) null else team.id }
                    )
                }
            }
        }

        // Role filter strip
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterPill(
                        label = "All Roles",
                        selected = selectedRole == null,
                        onClick = { selectedRole = null }
                    )
                }
                items(PlayerRole.entries) { role ->
                    FilterPill(
                        label = role.fullLabel,
                        selected = selectedRole == role,
                        onClick = { selectedRole = if (selectedRole == role) null else role }
                    )
                }
            }
        }

        items(filteredPlayers, key = { it.id }) { player ->
            val team = teams.firstOrNull { it.id == player.teamId }
            GlassCard(
                onClick = { activePlayer = player },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (team != null) {
                        TeamBadgeOrb(team = team, size = 42.dp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = player.name + if (player.isCaptain) " (C)" else if (player.isKeeper) " (WK)" else "",
                            style = MaterialTheme.typography.titleMedium,
                            color = extras.inkPrimary
                        )
                        Text(
                            text = "${player.role.fullLabel}  •  ${player.battingStyle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.inkTertiary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = if (player.isPlayingXi) "XI" else "BENCH",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                            color = if (player.isPlayingXi) extras.liveAccent else extras.inkTertiary
                        )
                        Text(
                            text = if (player.role == PlayerRole.BOWL) "${player.wickets} wkts" else "${player.runs} runs",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.inkPrimary
                        )
                    }
                }
            }
        }
    }

    activePlayer?.let { player ->
        ModalBottomSheet(
            onDismissRequest = { activePlayer = null },
            containerColor = if (extras.isDark) Color(0xFF0E1726) else Color(0xFFF6FAF8)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = extras.inkPrimary
                )
                Text(
                    text = "${player.role.fullLabel}  •  ${player.battingStyle}  •  ${player.bowlingStyle}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = extras.inkSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatBox("Matches", "${player.matches}", Modifier.weight(1f))
                    StatBox("Runs", "${player.runs}", Modifier.weight(1f))
                    StatBox("Avg", ScoreFormatter.formatAverage(player.average), Modifier.weight(1f))
                    StatBox("SR", ScoreFormatter.formatAverage(player.strikeRate), Modifier.weight(1f))
                }

                if (player.wickets > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatBox("Wickets", "${player.wickets}", Modifier.weight(1f))
                        StatBox("Economy", ScoreFormatter.formatRate(player.economy), Modifier.weight(1f))
                    }
                }

                if (player.recentForm.isNotEmpty()) {
                    Text(
                        text = "Recent Form",
                        style = MaterialTheme.typography.titleSmall,
                        color = extras.inkSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        player.recentForm.forEach { score ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(extras.liveAccent.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = score,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extras.liveAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val extras = LocalHowzatColors.current
    Box(
        modifier = Modifier
            .liquidGlass(
                cornerRadius = 99.dp,
                tintColor = if (selected) extras.liveAccent.copy(alpha = if (extras.isDark) 0.34f else 0.24f) else null,
                accentGlow = if (selected) extras.liveAccent else null
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) {
                if (extras.isDark) Color.White else extras.inkPrimary
            } else {
                extras.inkSecondary
            }
        )
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    val extras = LocalHowzatColors.current
    GlassCard(
        cornerRadius = 18.dp,
        contentPadding = 12.dp,
        modifier = modifier
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = extras.liveAccent)
            Spacer(Modifier.height(2.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
        }
    }
}
