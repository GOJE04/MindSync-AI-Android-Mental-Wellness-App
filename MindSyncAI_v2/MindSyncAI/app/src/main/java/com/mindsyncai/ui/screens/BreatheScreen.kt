package com.mindsyncai.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindsyncai.ui.components.*
import com.mindsyncai.ui.theme.*
import com.mindsyncai.viewmodel.*

@Composable
fun BreatheScreen(viewModel: BreathingViewModel) {
    val technique  by viewModel.selectedTechnique.collectAsState()
    val phase      by viewModel.phase.collectAsState()
    val countdown  by viewModel.countdown.collectAsState()
    val cycles     by viewModel.cycleCount.collectAsState()
    val isRunning  by viewModel.isRunning.collectAsState()
    val elapsed    by viewModel.sessionElapsed.collectAsState()
    val sessions   by viewModel.sessions.collectAsState()

    // Breathing circle animation
    val scale by animateFloatAsState(
        targetValue = when (phase) {
            BreathPhase.INHALE   -> 1.4f
            BreathPhase.HOLD_IN  -> 1.4f
            BreathPhase.EXHALE   -> 0.8f
            BreathPhase.HOLD_OUT -> 0.8f
            BreathPhase.IDLE     -> 1.0f
        },
        animationSpec = tween(
            durationMillis = when (phase) {
                BreathPhase.INHALE   -> technique.inhale * 1000
                BreathPhase.EXHALE   -> technique.exhale * 1000
                else                 -> 400
            },
            easing = EaseInOut,
        ),
        label = "breathCircle",
    )

    val phaseLabel = when (phase) {
        BreathPhase.INHALE   -> "Breathe In"
        BreathPhase.HOLD_IN  -> "Hold"
        BreathPhase.EXHALE   -> "Breathe Out"
        BreathPhase.HOLD_OUT -> "Hold"
        BreathPhase.IDLE     -> "Ready"
    }

    MindSyncBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SectionHeader(title = "Breathing Exercises", subtitle = "Calm your nervous system in minutes")

            // ── Technique picker ──────────────────────────────────────────────
            if (!isRunning) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    breathingTechniques.forEach { t ->
                        val selected = t.name == technique.name
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.selectTechnique(t) }
                                .then(if (selected) Modifier.border(2.dp, TealPrimary, RoundedCornerShape(20.dp)) else Modifier),
                            alpha = if (selected) 0.16f else 0.08f,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(t.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (selected) TealPrimary else TextPrimary)
                                    Text(t.description, fontSize = 12.sp, color = TextSecondary, lineHeight = 17.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("${t.inhale}-${t.holdIn}-${t.exhale}-${t.holdOut}", fontSize = 12.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                                    Text("ratio", fontSize = 10.sp, color = TextMuted)
                                }
                            }
                        }
                    }
                }
            }

            // ── Breathing circle ──────────────────────────────────────────────
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .scale(scale)
                        .border(
                            3.dp,
                            Brush.radialGradient(listOf(TealPrimary, PurpleAccent)),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isRunning && phase != BreathPhase.IDLE) "$countdown" else "",
                        fontSize = 36.sp, fontWeight = FontWeight.Bold, color = TealPrimary,
                    )
                    Text(
                        text = phaseLabel,
                        fontSize = 16.sp, color = TextPrimary, textAlign = TextAlign.Center,
                    )
                }
            }

            if (isRunning) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    StatChip("Cycles", "$cycles",                          TealPrimary)
                    StatChip("Time",   "${elapsed / 60}:${(elapsed % 60).toString().padStart(2, '0')}", PurpleAccent)
                }
            }

            // ── Start / Stop button ───────────────────────────────────────────
            Button(
                onClick = { if (isRunning) viewModel.stopSession() else viewModel.startSession() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) CoralAccent else TealPrimary,
                ),
            ) {
                Text(
                    text = if (isRunning) "End Session" else "Start  ${technique.name}",
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                    color = if (isRunning) TextPrimary else TextOnTeal,
                )
            }

            // ── Session history ───────────────────────────────────────────────
            if (sessions.isNotEmpty()) {
                SectionHeader(title = "Recent Sessions")
                sessions.take(5).forEach { s ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text(s.technique, fontSize = 14.sp, color = TealPrimary, fontWeight = FontWeight.Medium)
                                Text("${s.cyclesCompleted} cycles · ${s.durationSeconds}s", fontSize = 12.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
