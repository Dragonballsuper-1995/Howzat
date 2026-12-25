package com.howzat.cricket.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.Player
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.ui.animations.TeamBadgeOrb
import com.howzat.cricket.ui.glass.ExpressiveContentCard
import com.howzat.cricket.ui.theme.LocalHowzatColors

@Composable
fun SquadsScreen(
    teams: List<Team>,
    cachedPlayers: List<Player>,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    var query by remember { mutableStateOf("") }

    val filteredPlayers = remember(cachedPlayers, query) {
        if (query.isBlank()) cachedPlayers
        else cachedPlayers.filter {
            it.name.contains(query, ignoreCase = true) ||
                it.role.fullLabel.contains(query, ignoreCase = true) ||
                it.teamId.contains(query, ignoreCase = true)
        }
    }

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
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search live squads…", color = extras.inkTertiary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = extras.inkSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = extras.subtleDivider,
                    focusedTextColor = extras.inkPrimary,
                    unfocusedTextColor = extras.inkPrimary,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filteredPlayers.isEmpty()) {
            item {
                ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (cachedPlayers.isEmpty()) "No live squads loaded yet" else "No matching players",
                            style = MaterialTheme.typography.titleMedium,
                            color = extras.inkPrimary
                        )
                        Text(
                            text = if (cachedPlayers.isEmpty()) {
                                "Connect your CricketData.org API key and open any live match's Squads tab to load real player rosters here."
                            } else {
                                "Try a different name, team code, or role."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = extras.inkSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredPlayers, key = { it.id }) { player ->
                val team = teams.firstOrNull { it.id == player.teamId }
                ExpressiveContentCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (team != null) {
                            TeamBadgeOrb(team = team, size = 40.dp)
                            Spacer(Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(player.name, style = MaterialTheme.typography.titleMedium, color = extras.inkPrimary)
                            Text(
                                text = "${player.role.fullLabel}  •  ${player.battingStyle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.inkTertiary
                            )
                        }
                        Text(
                            text = player.teamId.uppercase(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
