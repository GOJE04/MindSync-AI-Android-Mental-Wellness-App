package com.mindsyncai.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindsyncai.ui.components.*
import com.mindsyncai.ui.theme.*
import com.mindsyncai.viewmodel.WellnessViewModel

@Composable
fun WellnessScreen(viewModel: WellnessViewModel) {
    val gratitude by viewModel.gratitudeEntries.collectAsState()
    val goals     by viewModel.todayGoals.collectAsState()
    val progress  by viewModel.todayProgress.collectAsState()

    var g1 by remember { mutableStateOf("") }
    var g2 by remember { mutableStateOf("") }
    var g3 by remember { mutableStateOf("") }
    var gratitudeSaved by remember { mutableStateOf(false) }

    var newGoal  by remember { mutableStateOf("") }

    MindSyncBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(title = "Wellness", subtitle = "Gratitude & daily intentions")

            // ── Today's goals ─────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Today's Intentions", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text("${(progress * 100).toInt()}%", fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                }
                if (goals.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = TealPrimary, trackColor = TealGlow,
                    )
                    Spacer(Modifier.height(10.dp))
                }
                goals.forEach { goal ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { viewModel.toggleGoal(goal) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = goal.isCompleted,
                            onCheckedChange = { viewModel.toggleGoal(goal) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = TealPrimary, uncheckedColor = TextMuted,
                            ),
                        )
                        Text(
                            text = goal.text,
                            fontSize = 14.sp,
                            color = if (goal.isCompleted) TextSecondary else TextPrimary,
                            textDecoration = if (goal.isCompleted) TextDecoration.LineThrough else null,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { viewModel.deleteGoal(goal) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newGoal,
                        onValueChange = { newGoal = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Add an intention…", color = TextMuted, fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = TealPrimary, unfocusedBorderColor = GlassBorder,
                            focusedTextColor     = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = TealPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                    IconButton(
                        onClick = { viewModel.addGoal(newGoal); newGoal = "" },
                        enabled = newGoal.isNotBlank(),
                    ) {
                        Icon(Icons.Default.AddCircle, "Add", tint = if (newGoal.isNotBlank()) TealPrimary else TextMuted)
                    }
                }
            }

            // ── Gratitude ─────────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("Daily Gratitude", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Text("Three things you appreciate right now", fontSize = 12.sp, color = TextSecondary)
                Spacer(Modifier.height(10.dp))

                listOf(
                    "I am grateful for…" to g1,
                    "Something that made me smile…" to g2,
                    "A person I appreciate…" to g3,
                ).forEachIndexed { idx, (hint, value) ->
                    OutlinedTextField(
                        value = value,
                        onValueChange = { v -> when(idx) { 0 -> g1 = v; 1 -> g2 = v; else -> g3 = v }; gratitudeSaved = false },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(hint, color = TextMuted, fontSize = 13.sp) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = TealPrimary, unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary, cursorColor = TealPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )
                    if (idx < 2) Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(10.dp))
                if (gratitudeSaved) {
                    Text("🙏  Saved! Gratitude builds resilience.", fontSize = 13.sp, color = TealPrimary)
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = {
                        viewModel.addGratitude(g1, g2, g3)
                        g1 = ""; g2 = ""; g3 = ""; gratitudeSaved = true
                    },
                    enabled = g1.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberWarm, disabledContainerColor = AmberGlow),
                ) {
                    Text("Save Gratitude", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextOnTeal)
                }
            }

            // ── Gratitude history ─────────────────────────────────────────────
            if (gratitude.isNotEmpty()) {
                SectionHeader(title = "Gratitude Log")
                gratitude.take(7).forEach { entry ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("🌟 ${entry.entry1}", fontSize = 13.sp, color = TextPrimary)
                        if (entry.entry2.isNotBlank()) Text("🌟 ${entry.entry2}", fontSize = 13.sp, color = TextPrimary)
                        if (entry.entry3.isNotBlank()) Text("🌟 ${entry.entry3}", fontSize = 13.sp, color = TextPrimary)
                    }
                }
            }
        }
    }
}
