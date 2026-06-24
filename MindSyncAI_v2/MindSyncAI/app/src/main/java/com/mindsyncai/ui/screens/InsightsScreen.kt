package com.mindsyncai.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindsyncai.ui.components.*
import com.mindsyncai.ui.theme.*
import com.mindsyncai.viewmodel.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun InsightsScreen(
    moodViewModel: MoodViewModel,
    journalViewModel: JournalViewModel,
    breathingViewModel: BreathingViewModel,
) {
    val moods7d        by moodViewModel.last7Days.collectAsState()
    val moods30d       by moodViewModel.last30Days.collectAsState()
    val wellness       by moodViewModel.wellnessScore.collectAsState()
    val streak         by moodViewModel.streakDays.collectAsState()
    val moodDist       by moodViewModel.moodDistribution.collectAsState()
    val sentimentBreak by journalViewModel.sentimentBreakdown.collectAsState()
    val totalWords     by journalViewModel.totalWordsFlow.collectAsState()
    val avgSentiment   by journalViewModel.avgSentimentScore.collectAsState()
    val breathSessions by breathingViewModel.sessions.collectAsState()

    val totalBreathSecs = breathSessions.sumOf { it.durationSeconds }
    val totalCycles     = breathSessions.sumOf { it.cyclesCompleted }

    MindSyncBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(title = "Insights", subtitle = "Your wellness at a glance")

            // ── Wellness score ────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Wellness Score", fontSize = 13.sp, color = TextSecondary)
                        Text("$wellness / 100", fontSize = 38.sp, fontWeight = FontWeight.ExtraBold, color = TealPrimary)
                        Text("Last 7 days", fontSize = 11.sp, color = TextMuted)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("🔥 ${streak}d streak", fontSize = 14.sp, color = AmberWarm, fontWeight = FontWeight.SemiBold)
                        Text("${moods30d.size} logs / 30d", fontSize = 11.sp, color = TextSecondary)
                    }
                }
            }

            // ── 7-day mood bar chart ──────────────────────────────────────────
            if (moods7d.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("7-Day Mood Trend", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))
                    val grouped = moods7d.groupBy {
                        SimpleDateFormat("EEE", Locale.getDefault()).format(Date(it.timestamp))
                    }
                    val maxAvg = grouped.values.maxOfOrNull { entries ->
                        entries.map { it.intensity }.average().toFloat()
                    } ?: 1f

                    Row(
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        grouped.entries.take(7).forEach { (day, entries) ->
                            val avg = entries.map { it.intensity }.average().toFloat()
                            val heightFraction = (avg / 10f).coerceIn(0.05f, 1f)
                            val color = moodOptions.firstOrNull { it.label == entries.last().mood }?.color ?: TealPrimary
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f).height(80.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .fillMaxHeight(heightFraction)
                                        .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        .background(color.copy(alpha = 0.85f)),
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(day, fontSize = 9.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // ── Mood distribution ─────────────────────────────────────────────
            if (moodDist.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Mood Distribution (30d)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))
                    val total = moodDist.values.sum().toFloat()
                    moodDist.entries.sortedByDescending { it.value }.forEach { (mood, count) ->
                        val opt   = moodOptions.firstOrNull { it.label == mood }
                        val pct   = count / total
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(opt?.emoji ?: "🙂", fontSize = 16.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(mood, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.width(70.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(GlassWhite),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(pct)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(opt?.color ?: TealPrimary),
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("$count", fontSize = 12.sp, color = TextSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }

            // ── Journal sentiment ─────────────────────────────────────────────
            if (sentimentBreak.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Journal Sentiment", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        SentimentPill("😊", "Positive", sentimentBreak["Positive"] ?: 0, SentimentPos)
                        SentimentPill("😐", "Neutral",  sentimentBreak["Neutral"]  ?: 0, SentimentNeu)
                        SentimentPill("😔", "Negative", sentimentBreak["Negative"] ?: 0, SentimentNeg)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("$totalWords total words written", fontSize = 12.sp, color = TextSecondary)
                }
            }

            // ── Breathing stats ───────────────────────────────────────────────
            if (breathSessions.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Breathing Practice", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        StatChip("Sessions",     "${breathSessions.size}",          TealPrimary,  Modifier.weight(1f))
                        StatChip("Minutes",      "${totalBreathSecs / 60}m",         PurpleAccent, Modifier.weight(1f))
                        StatChip("Total cycles", "$totalCycles",                    CoralAccent,  Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SentimentPill(emoji: String, label: String, count: Int, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(emoji, fontSize = 22.sp)
        Text("$count", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(label, fontSize = 11.sp, color = TextSecondary)
    }
}
