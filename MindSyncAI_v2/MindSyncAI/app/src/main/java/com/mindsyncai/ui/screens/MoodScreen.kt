package com.mindsyncai.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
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
import com.mindsyncai.viewmodel.MoodViewModel
import java.text.SimpleDateFormat
import java.util.*

data class MoodOption(val label: String, val emoji: String, val color: Color)

val moodOptions = listOf(
    MoodOption("Joyful",  "😄", MoodJoyful),
    MoodOption("Calm",    "😌", MoodCalm),
    MoodOption("Neutral", "😐", MoodNeutral),
    MoodOption("Anxious", "😰", MoodAnxious),
    MoodOption("Sad",     "😢", MoodSad),
    MoodOption("Angry",   "😡", MoodAngry),
)

val moodTags = listOf("Work", "Family", "Health", "Sleep", "Exercise", "Social", "Food", "Weather", "Finance")

@Composable
fun MoodScreen(viewModel: MoodViewModel) {
    val moods by viewModel.allMoods.collectAsState()
    var selectedMood  by remember { mutableStateOf<MoodOption?>(null) }
    var intensity     by remember { mutableFloatStateOf(5f) }
    var notes         by remember { mutableStateOf("") }
    var selectedTags  by remember { mutableStateOf(setOf<String>()) }
    var saved         by remember { mutableStateOf(false) }

    MindSyncBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(title = "How are you feeling?", subtitle = "Tap your current mood")

            // ── Mood grid ────────────────────────────────────────────────────
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                moodOptions.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        row.forEach { mood ->
                            val isSelected = selectedMood?.label == mood.label
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedMood = mood; saved = false }
                                    .then(
                                        if (isSelected) Modifier.border(2.dp, mood.color, RoundedCornerShape(20.dp))
                                        else Modifier
                                    ),
                                alpha = if (isSelected) 0.18f else 0.08f,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text(mood.emoji, fontSize = 28.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(mood.label, fontSize = 12.sp, color = if (isSelected) mood.color else TextSecondary)
                                }
                            }
                        }
                    }
                }
            }

            // ── Intensity ────────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Intensity: ${intensity.toInt()} / 10", fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Slider(
                    value = intensity,
                    onValueChange = { intensity = it },
                    valueRange = 1f..10f,
                    steps = 8,
                    colors = SliderDefaults.colors(thumbColor = TealPrimary, activeTrackColor = TealPrimary, inactiveTrackColor = TealGlow),
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Mild", fontSize = 11.sp, color = TextMuted)
                    Text("Intense", fontSize = 11.sp, color = TextMuted)
                }
            }

            // ── Tags ─────────────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("What's influencing you?", fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                moodTags.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { tag ->
                            val sel = tag in selectedTags
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        selectedTags = if (sel) selectedTags - tag else selectedTags + tag
                                    }
                                    .border(1.dp, if (sel) TealPrimary else GlassBorder, RoundedCornerShape(20.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(tag, fontSize = 12.sp, color = if (sel) TealPrimary else TextSecondary)
                            }
                        }
                        Spacer(Modifier.width(0.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            // ── Notes ────────────────────────────────────────────────────────
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Add a note (optional)…", color = TextMuted) },
                minLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor     = TextPrimary,
                    unfocusedTextColor   = TextPrimary,
                    cursorColor          = TealPrimary,
                ),
                shape = RoundedCornerShape(16.dp),
            )

            // ── Save ─────────────────────────────────────────────────────────
            if (saved) {
                GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.14f) {
                    Text("✅  Mood saved!", fontSize = 15.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                }
            }
            Button(
                onClick = {
                    selectedMood?.let {
                        viewModel.logMood(it.label, intensity.toInt(), notes, selectedTags.joinToString(","))
                        notes = ""; selectedTags = emptySet(); intensity = 5f; selectedMood = null; saved = true
                    }
                },
                enabled = selectedMood != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, disabledContainerColor = TealGlow),
            ) {
                Text("Save Mood", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextOnTeal)
            }

            // ── History ──────────────────────────────────────────────────────
            if (moods.isNotEmpty()) {
                SectionHeader(title = "Recent Moods")
                moods.take(10).forEach { entry ->
                    val opt = moodOptions.firstOrNull { it.label == entry.mood }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(opt?.emoji ?: "🙂", fontSize = 22.sp)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("${entry.mood} · ${entry.intensity}/10", fontSize = 14.sp, color = opt?.color ?: TextPrimary, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(entry.timestamp)),
                                        fontSize = 11.sp, color = TextMuted,
                                    )
                                    if (entry.notes.isNotBlank()) Text(entry.notes, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
                                }
                            }
                            IconButton(onClick = { viewModel.deleteMood(entry) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
