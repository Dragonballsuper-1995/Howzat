package com.howzat.cricket.ui.screens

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.FollowScope
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.ui.animations.TeamBadgeOrb
import com.howzat.cricket.ui.glass.ExpressiveContentCard
import com.howzat.cricket.ui.theme.LocalHowzatColors

/**
 * Dedicated Following tab: follow any live-feed team individually across
 * All Formats, Tests, ODIs, T20Is, or Domestic / Franchise Leagues.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FollowingScreen(
    teams: List<Team>,
    followedTeams: Map<String, Set<FollowScope>>,
    onToggleTeamScope: (String, FollowScope) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val colorScheme = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }

    val sortedTeams = remember(teams, followedTeams, query) {
        teams.filter {
            query.isBlank() ||
                it.name.contains(query, ignoreCase = true) ||
                it.code.contains(query, ignoreCase = true)
        }.sortedByDescending { followedTeams.containsKey(it.id) }
    }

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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search teams to follow…", color = extras.inkTertiary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = extras.inkSecondary) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = extras.subtleDivider,
                    focusedTextColor = extras.inkPrimary,
                    unfocusedTextColor = extras.inkPrimary,
                    focusedContainerColor = colorScheme.surfaceContainerHigh,
                    unfocusedContainerColor = colorScheme.surfaceContainer
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = "Tap formats under any team to follow individually (All, Test, ODI, T20I, Leagues).",
                style = MaterialTheme.typography.bodySmall,
                color = extras.inkSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        if (sortedTeams.isEmpty()) {
            item {
                ExpressiveContentCard(cornerRadius = 18.dp, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (teams.isEmpty()) {
                            "Connect your CricketData.org API key in Settings to browse & follow real international and domestic teams."
                        } else {
                            "No teams match \"$query\"."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = extras.inkSecondary
                    )
                }
            }
        } else {
            items(sortedTeams, key = { it.id }) { team ->
                val activeScopes = followedTeams[team.id].orEmpty()
                val isFollowingAny = activeScopes.isNotEmpty()

                ExpressiveContentCard(
                    cornerRadius = 18.dp,
                    contentPadding = 14.dp,
                    accentBorder = if (isFollowingAny) colorScheme.primary else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TeamBadgeOrb(team = team, size = 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(team.name, style = MaterialTheme.typography.titleSmall, color = extras.inkPrimary)
                                Text(team.code, style = MaterialTheme.typography.labelSmall, color = extras.inkTertiary)
                            }
                            if (isFollowingAny) {
                                Text(
                                    text = if (FollowScope.ALL in activeScopes) "Following All" else "${activeScopes.size} format${if (activeScopes.size > 1) "s" else ""}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colorScheme.primary
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FollowScope.entries.forEach { scope ->
                                val selected = FollowScope.ALL in activeScopes || scope in activeScopes
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) colorScheme.primary
                                            else colorScheme.surfaceContainerHighest
                                        )
                                        .clickable { onToggleTeamScope(team.id, scope) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = scope.shortLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (selected) colorScheme.onPrimary else extras.inkSecondary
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
