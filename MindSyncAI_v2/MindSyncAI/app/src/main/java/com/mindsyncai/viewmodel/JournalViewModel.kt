package com.mindsyncai.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindsyncai.data.SentimentAnalyser
import com.mindsyncai.data.db.JournalEntry
import com.mindsyncai.data.db.MindSyncDatabase
import com.mindsyncai.data.repository.MindSyncRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.temporal.ChronoUnit

class JournalViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = MindSyncRepository(MindSyncDatabase.getInstance(app))

    val allJournals: StateFlow<List<JournalEntry>> = repo.allJournals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val last7Days: StateFlow<List<JournalEntry>> = repo
        .journalsSince(Instant.now().minus(7, ChronoUnit.DAYS).toEpochMilli())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sentimentBreakdown: StateFlow<Map<String, Int>> = allJournals.map { entries ->
        entries.groupBy { it.sentiment }.mapValues { it.value.size }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val totalWordsFlow: StateFlow<Int> = allJournals.map { entries ->
        entries.sumOf { it.wordCount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val avgSentimentScore: StateFlow<Float> = last7Days.map { entries ->
        if (entries.isEmpty()) 0f
        else entries.map { it.sentimentScore }.average().toFloat()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0f)

    fun addEntry(title: String, body: String, prompt: String = "") {
        viewModelScope.launch {
            val result     = SentimentAnalyser.analyse(body)
            val wordCount  = body.trim().split(Regex("\\s+")).count { it.isNotBlank() }
            repo.addJournal(
                JournalEntry(
                    title          = title.ifBlank { "Journal Entry" },
                    body           = body,
                    sentiment      = result.label,
                    sentimentScore = result.score,
                    wordCount      = wordCount,
                    prompt         = prompt,
                )
            )
        }
    }

    fun deleteEntry(entry: JournalEntry) {
        viewModelScope.launch { repo.deleteJournal(entry) }
    }

    // Random prompts to spark reflection
    val journalPrompts = listOf(
        "What made you smile today, even briefly?",
        "Describe a challenge you're navigating right now.",
        "What are you grateful for in this moment?",
        "Write about something that's been on your mind.",
        "How did your body feel today — tension, energy, heaviness?",
        "What would your wisest self tell you right now?",
        "What's one thing you'd like to let go of?",
        "Describe a small win from this week.",
        "What emotion is most present for you today?",
        "Write a letter to your future self about where you are right now.",
        "What boundaries do you need to honour this week?",
        "Describe your ideal day — what would it feel like?",
    )

    fun randomPrompt() = journalPrompts.random()
}
