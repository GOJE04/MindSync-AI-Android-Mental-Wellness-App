package com.mindsyncai.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mindsyncai.ui.components.*
import com.mindsyncai.ui.theme.*

data class CrisisResource(val name: String, val number: String, val description: String)

val crisisResources = listOf(
    CrisisResource("South Africa SADAG",   "0800 456 789",  "Free 24/7 mental health helpline"),
    CrisisResource("Lifeline South Africa","0861 322 322",  "24-hour crisis counselling"),
    CrisisResource("SA Depression Anxiety","0800 20 50 26", "Depression & anxiety helpline"),
    CrisisResource("Emergency Services",   "112",           "Police, ambulance, fire"),
    CrisisResource("Childline SA",         "116",           "Free 24/7 child & teen support"),
)

@Composable
fun SOSScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    fun call(number: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
        context.startActivity(intent)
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                SectionHeader(title = "SOS & Safety", subtitle = "You are not alone")
            }

            // ── Crisis message ────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth(), alpha = 0.14f) {
                Text(
                    "If you are in immediate danger, call 112 now.",
                    fontSize = 15.sp, color = CoralAccent, fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "If you are struggling emotionally, reaching out is an act of courage. These lines are confidential and free.",
                    fontSize = 13.sp, color = TextPrimary, lineHeight = 19.sp,
                )
            }

            // ── Emergency call button ─────────────────────────────────────────
            Button(
                onClick = { call("112") },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CoralAccent),
            ) {
                Icon(Icons.Default.Call, contentDescription = null, tint = TextPrimary)
                Spacer(Modifier.width(10.dp))
                Text("Call Emergency: 112", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            // ── Crisis lines ──────────────────────────────────────────────────
            Text("Crisis Helplines", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)

            crisisResources.forEach { resource ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { call(resource.number) },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(resource.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                            Text(resource.description, fontSize = 12.sp, color = TextSecondary)
                            Text(resource.number, fontSize = 13.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Default.Phone, contentDescription = "Call", tint = TealPrimary)
                    }
                }
            }

            // ── Self-care reminders ───────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Text("In this moment, try:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                Spacer(Modifier.height(8.dp))
                listOf(
                    "🫁  Take 3 slow, deep breaths",
                    "🖐  Name 5 things you can see right now",
                    "💧  Drink a glass of water",
                    "📱  Text someone you trust",
                    "🚶  Step outside for fresh air",
                ).forEach {
                    Text(it, fontSize = 13.sp, color = TextSecondary, lineHeight = 22.sp)
                }
            }
        }
    }
}
