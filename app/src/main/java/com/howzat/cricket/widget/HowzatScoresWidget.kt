package com.howzat.cricket.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.howzat.cricket.MainActivity
import com.howzat.cricket.data.model.CricketMatch
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.ScoreFormatter
import com.howzat.cricket.data.model.WidgetFilter
import com.howzat.cricket.data.repository.CricketRepository

private val COMPACT_SIZE = DpSize(240.dp, 120.dp)
private val EXPANDED_SIZE = DpSize(260.dp, 260.dp)

private val BgSurface = ColorProvider(
    day = Color(0xF5F5F7FA),
    night = Color(0xF00D1117)
)
private val CardSurface = ColorProvider(
    day = Color(0xFFFFFFFF),
    night = Color(0xFF161D28)
)
private val PrimaryInk = ColorProvider(
    day = Color(0xFF111827),
    night = Color(0xFFF3F5F8)
)
private val SecondaryInk = ColorProvider(
    day = Color(0xFF4B5563),
    night = Color(0xFF9BA5B4)
)
private val EmeraldAccent = ColorProvider(
    day = Color(0xFFDC2626),
    night = Color(0xFFEF4444)
)
private val UpcomingAccent = ColorProvider(
    day = Color(0xFF1D4ED8),
    night = Color(0xFF4F8EF7)
)
private val PillActiveBg = ColorProvider(
    day = Color(0xFFDBEAFE),
    night = Color(0xFF1A2942)
)
private val PillInactiveBg = ColorProvider(
    day = Color(0xFFE5E9F0),
    night = Color(0xFF202938)
)

class HowzatScoresWidget : GlanceAppWidget() {

    override val sizeMode: SizeMode = SizeMode.Responsive(
        setOf(COMPACT_SIZE, EXPANDED_SIZE)
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val repository = CricketRepository.getInstance(context)
        val activeFilter = repository.widgetFilter.value
        val matches = repository.filteredWidgetMatches(activeFilter)
        val liveCount = repository.matches.value.count { it.status == MatchStatus.LIVE }

        provideContent {
            WidgetContent(
                context = context,
                matches = matches,
                activeFilter = activeFilter,
                liveCount = liveCount
            )
        }
    }

    @Composable
    private fun WidgetContent(
        context: Context,
        matches: List<CricketMatch>,
        activeFilter: WidgetFilter,
        liveCount: Int
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(BgSurface)
                .cornerRadius(24.dp)
                .padding(12.dp)
        ) {
            // Header row: Branding + Live count + Refresh action
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "HOWZAT",
                    style = TextStyle(
                        color = PrimaryInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.width(8.dp))
                Text(
                    text = "• $liveCount LIVE",
                    style = TextStyle(
                        color = EmeraldAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.defaultWeight())
                Box(
                    modifier = GlanceModifier
                        .background(PillInactiveBg)
                        .cornerRadius(99.dp)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .clickable(actionRunCallback<RefreshWidgetAction>())
                ) {
                    Text(
                        text = "↻ Refresh",
                        style = TextStyle(
                            color = PrimaryInk,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Spacer(GlanceModifier.height(8.dp))

            // Interactive filter pills: All / Live / Favs
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WidgetFilter.entries.forEach { filter ->
                    val selected = filter == activeFilter
                    Box(
                        modifier = GlanceModifier
                            .background(if (selected) PillActiveBg else PillInactiveBg)
                            .cornerRadius(99.dp)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clickable(
                                actionRunCallback<ToggleWidgetFilterAction>(
                                    parameters = actionParametersOf(
                                        WidgetActionKeys.FILTER_NAME to filter.name
                                    )
                                )
                            )
                    ) {
                        Text(
                            text = filter.label,
                            style = TextStyle(
                                color = if (selected) EmeraldAccent else SecondaryInk,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Spacer(GlanceModifier.width(6.dp))
                }
            }

            Spacer(GlanceModifier.height(10.dp))

            // Scrollable list of ALL matches
            if (matches.isEmpty()) {
                Box(
                    modifier = GlanceModifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (activeFilter == WidgetFilter.ALL) {
                            "Open Howzat to connect your live CricketData.org API key."
                        } else {
                            "No matches for ${activeFilter.label}. Tap All or Refresh."
                        },
                        style = TextStyle(
                            color = SecondaryInk,
                            fontSize = 12.sp
                        )
                    )
                }
            } else {
                LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                    items(matches, itemId = { it.id.hashCode().toLong() }) { match ->
                        Column {
                            MatchWidgetRow(context = context, match = match)
                            Spacer(GlanceModifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun MatchWidgetRow(
        context: Context,
        match: CricketMatch
    ) {
        val homeInn = match.inningsFor(match.homeTeam.id)
        val awayInn = match.inningsFor(match.awayTeam.id)
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(MainActivity.EXTRA_MATCH_ID, match.id)
        }

        Column(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(CardSurface)
                .cornerRadius(16.dp)
                .padding(horizontal = 12.dp, vertical = 9.dp)
                .clickable(actionStartActivity(intent))
        ) {
            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.status.badge,
                    style = TextStyle(
                        color = when (match.status) {
                            MatchStatus.LIVE -> EmeraldAccent
                            MatchStatus.UPCOMING -> UpcomingAccent
                            MatchStatus.COMPLETED -> SecondaryInk
                        },
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(GlanceModifier.width(6.dp))
                Text(
                    text = "${match.format.label} • ${match.venue}",
                    style = TextStyle(color = SecondaryInk, fontSize = 10.sp),
                    maxLines = 1
                )
            }

            Spacer(GlanceModifier.height(4.dp))

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.homeTeam.code,
                    style = TextStyle(color = PrimaryInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    text = if (homeInn != null) {
                        "${ScoreFormatter.formatScore(homeInn)} (${homeInn.oversText})"
                    } else "—",
                    style = TextStyle(color = PrimaryInk, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                )
            }

            Row(
                modifier = GlanceModifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = match.awayTeam.code,
                    style = TextStyle(color = SecondaryInk, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                )
                Spacer(GlanceModifier.defaultWeight())
                Text(
                    text = if (awayInn != null) {
                        "${ScoreFormatter.formatScore(awayInn)} (${awayInn.oversText})"
                    } else "—",
                    style = TextStyle(color = SecondaryInk, fontSize = 12.sp)
                )
            }

            Spacer(GlanceModifier.height(3.dp))
            Text(
                text = if (match.status == MatchStatus.UPCOMING) match.startTimeLabel else match.statusNote,
                style = TextStyle(
                    color = if (match.status == MatchStatus.LIVE) EmeraldAccent else SecondaryInk,
                    fontSize = 10.sp
                ),
                maxLines = 1
            )
        }
    }
}

class HowzatScoresWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HowzatScoresWidget()
}
