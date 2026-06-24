package com.mindsyncai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindsyncai.ui.components.*
import com.mindsyncai.ui.navigation.Screen
import com.mindsyncai.ui.theme.*
import com.mindsyncai.viewmodel.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    moodViewModel: MoodViewModel,
    journalViewModel: JournalViewModel,
    wellnessViewModel: WellnessViewModel,
    onNavigate: (String) -> Unit,
) {
    val moods       by moodViewModel.last7Days.collectAsState()
    val wellness    by moodViewModel.wellnessScore.collectAsState()
    val streak      by moodViewModel.streakDays.collectAsState()
    val avgIntensity by moodViewModel.avgIntensity7d.collectAsState()
    val journals    by journalViewModel.allJournals.collectAsState()
    val goals       by wellnessViewModel.todayGoals.collectAsState()
    val progress    by wellnessViewModel.todayProgress.collectAsState()
    val affirmation  = wellnessViewModel.todayAffirmation

    val hour = LocalDateTime.now().hour
    val greeting = when (hour) {
        in 5..11  -> "Good morning"
        in 12..17 -> "Good afternoon"
        in 18..21 -> "Good evening"
        else      -> "Good night"
    }
    val dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM"))

    MindSyncBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ── Greeting ──────────────────────────────────────────────────────
            Column {
                Text(text = greeting, fontSize = 14.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                Text(text = "MindSync AI", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(text = dateStr, fontSize = 13.sp, color = TextSecondary)
            }

            // ── Affirmation card ──────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.12f) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberWarm, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(text = affirmation, fontSize = 14.sp, color = TextPrimary, lineHeight = 20.sp)
                }
            }

            // ── Wellness score ────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Wellness Score", fontSize = 13.sp, color = TextSecondary)
                        Text("$wellness / 100", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                        Text("Based on last 7 days", fontSize = 11.sp, color = TextMuted)
                    }
                    CircularProgressIndicator(
                        progress = wellness / 100f,
                        modifier = Modifier.size(64.dp),
                        color = TealPrimary,
                        trackColor = TealGlow,
                        strokeWidth = 6.dp,
                    )
                }
            }

            // ── Stats row ─────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatChip(label = "Day streak",   value = "${streak}d",        color = TealPrimary,   modifier = Modifier.weight(1f))
                StatChip(label = "Avg intensity",value = String.format("%.1f", avgIntensity), color = PurpleAccent, modifier = Modifier.weight(1f))
                StatChip(label = "Entries",      value = "${journals.size}",  color = CoralAccent,   modifier = Modifier.weight(1f))
            }

            // ── Today's goals ─────────────────────────────────────────────────
            if (goals.isNotEmpty()) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Today's Goals", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = TealPrimary,
                        trackColor = TealGlow,
                    )
                    Spacer(Modifier.height(10.dp))
                    goals.take(3).forEach { goal ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (goal.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (goal.isCompleted) TealPrimary else TextMuted,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = goal.text,
                                fontSize = 13.sp,
                                color = if (goal.isCompleted) TextSecondary else TextPrimary,
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }

            // ── Quick actions ─────────────────────────────────────────────────
            Text("Quick Actions", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionCard(
                    icon   = Icons.Default.Favorite,
                    label  = "Log Mood",
                    color  = CoralAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.Mood.route) },
                )
                QuickActionCard(
                    icon   = Icons.Default.Edit,
                    label  = "Journal",
                    color  = PurpleAccent,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.Journal.route) },
                )
                QuickActionCard(
                    icon   = Icons.Default.AcUnit,
                    label  = "Breathe",
                    color  = TealPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.Breathe.route) },
                )
                QuickActionCard(
                    icon   = Icons.Default.Warning,
                    label  = "SOS",
                    color  = AmberWarm,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.SOS.route) },
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    GlassCard(
        modifier = modifier.clickable { onClick() },
        cornerRadius = 16.dp,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        }
    }
}
