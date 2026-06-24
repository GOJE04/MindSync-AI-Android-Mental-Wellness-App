package com.mindsyncai.ui.screens

import androidx.compose.foundation.border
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindsyncai.data.SentimentAnalyser
import com.mindsyncai.ui.components.*
import com.mindsyncai.ui.theme.*
import com.mindsyncai.viewmodel.JournalViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun JournalScreen(viewModel: JournalViewModel) {
    val entries    by viewModel.allJournals.collectAsState()
    val totalWords by viewModel.totalWordsFlow.collectAsState()

    var title       by remember { mutableStateOf("") }
    var body        by remember { mutableStateOf("") }
    var activePrompt by remember { mutableStateOf("") }
    var saved       by remember { mutableStateOf(false) }

    // Live sentiment preview
    val liveResult = remember(body) {
        if (body.length > 15) SentimentAnalyser.analyse(body) else null
    }

    MindSyncBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 56.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            SectionHeader(title = "AI Journal", subtitle = "Your private space to reflect")

            // ── Stats ────────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                StatChip("Entries",    "${entries.size}",  PurpleAccent, Modifier.weight(1f))
                StatChip("Words written", "$totalWords",   TealPrimary,  Modifier.weight(1f))
            }

            // ── Prompt suggestion ─────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Need a prompt?", fontSize = 13.sp, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                activePrompt = viewModel.randomPrompt()
                                body = activePrompt
                            }
                            .border(1.dp, TealPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = TealPrimary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Inspire me", fontSize = 12.sp, color = TealPrimary, fontWeight = FontWeight.Medium)
                    }
                }
                if (activePrompt.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text("📝  $activePrompt", fontSize = 13.sp, color = TextPrimary, lineHeight = 19.sp)
                }
            }

            // ── Title ─────────────────────────────────────────────────────────
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Title (optional)…", color = TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor     = TextPrimary,
                    unfocusedTextColor   = TextPrimary,
                    cursorColor          = TealPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
            )

            // ── Body ──────────────────────────────────────────────────────────
            OutlinedTextField(
                value = body,
                onValueChange = { body = it; saved = false },
                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                placeholder = { Text("Write freely…", color = TextMuted) },
                minLines = 6,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor   = TealPrimary,
                    unfocusedBorderColor = GlassBorder,
                    focusedTextColor     = TextPrimary,
                    unfocusedTextColor   = TextPrimary,
                    cursorColor          = TealPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
            )

            // ── Live sentiment ─────────────────────────────────────────────────
            liveResult?.let { result ->
                val (color, emoji) = when (result.label) {
                    "Positive" -> SentimentPos to "😊"
                    "Negative" -> SentimentNeg to "😔"
                    else       -> SentimentNeu to "😐"
                }
                GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.10f) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(emoji, fontSize = 20.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("Sentiment: ${result.label}", fontSize = 13.sp, color = color, fontWeight = FontWeight.SemiBold)
                            if (result.keywords.isNotEmpty()) {
                                Text("Key words: ${result.keywords.joinToString(", ")}", fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }

            if (saved) {
                GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.14f) {
                    Text("✅  Entry saved!", fontSize = 15.sp, color = TealPrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            Button(
                onClick = {
                    if (body.isNotBlank()) {
                        viewModel.addEntry(title, body, activePrompt)
                        title = ""; body = ""; activePrompt = ""; saved = true
                    }
                },
                enabled = body.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurpleAccent, disabledContainerColor = PurpleGlow),
            ) {
                Text("Save Entry", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }

            // ── History ──────────────────────────────────────────────────────
            if (entries.isNotEmpty()) {
                SectionHeader(title = "Recent Entries")
                entries.take(10).forEach { entry ->
                    val (sColor, sEmoji) = when (entry.sentiment) {
                        "Positive" -> SentimentPos to "😊"
                        "Negative" -> SentimentNeg to "😔"
                        else       -> SentimentNeu to "😐"
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(sEmoji, fontSize = 16.sp)
                                    Spacer(Modifier.width(6.dp))
                                    Text(entry.title.ifBlank { "Journal Entry" }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                                }
                                Text(
                                    SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(entry.timestamp)),
                                    fontSize = 11.sp, color = TextMuted,
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    entry.body.take(120) + if (entry.body.length > 120) "…" else "",
                                    fontSize = 13.sp, color = TextSecondary, lineHeight = 18.sp,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(entry.sentiment, fontSize = 11.sp, color = sColor, fontWeight = FontWeight.Medium)
                                Text("${entry.wordCount}w", fontSize = 10.sp, color = TextMuted)
                                IconButton(onClick = { viewModel.deleteEntry(entry) }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Delete, null, tint = TextMuted, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
