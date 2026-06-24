package com.mindsyncai.data

/**
 * Lightweight on-device sentiment analysis using a lexicon approach.
 * No network calls. Returns a score in [-1.0, 1.0] and a label.
 *
 * Can be replaced with ML Kit's Language ID + a TFLite model in future.
 */
object SentimentAnalyser {

    data class Result(
        val label: String,     // "Positive" | "Neutral" | "Negative"
        val score: Float,      // -1.0 (very negative) → 1.0 (very positive)
        val keywords: List<String>,
    )

    private val positiveWords = setOf(
        "happy","joy","joyful","great","wonderful","amazing","fantastic","love","loved",
        "grateful","thankful","calm","peaceful","hopeful","optimistic","excited","blessed",
        "content","fulfilled","motivated","proud","strong","energised","energized",
        "confident","relaxed","bright","cheerful","delighted","excellent","good","better",
        "best","perfect","beautiful","inspired","enthusiastic","positive","radiant","alive",
        "free","laugh","smile","win","success","accomplished","achieved","progress",
        "growth","breakthrough","clear","refreshed","productive","focused","mindful",
        "connected","supported","loved","safe","secure","flourishing","thriving","abundance",
    )

    private val negativeWords = setOf(
        "sad","unhappy","depressed","depression","anxious","anxiety","panic","fear","scared",
        "worried","stress","stressed","overwhelmed","exhausted","tired","hopeless","helpless",
        "lonely","isolated","alone","empty","numb","lost","confused","broken","hurt","pain",
        "angry","frustrated","irritated","annoyed","rage","hate","terrible","awful","horrible",
        "miserable","suffering","crying","tears","cry","bad","worse","worst","failed","failure",
        "mistake","regret","guilty","shame","worthless","useless","stuck","trapped","dark",
        "heavy","burden","dread","nightmare","struggle","hard","difficult","impossible",
        "hopeless","defeated","collapse","breakdown","crisis","dangerous","harm","hurt",
    )

    private val negators = setOf("not","no","never","don't","doesn't","didn't","won't","can't","cannot","hardly","barely","nothing")
    private val intensifiers = setOf("very","really","so","extremely","incredibly","absolutely","totally","deeply","truly","quite")

    fun analyse(text: String): Result {
        val tokens = text.lowercase()
            .replace(Regex("[^a-z0-9\\s'-]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        var score = 0f
        val foundKeywords = mutableListOf<String>()
        var i = 0

        while (i < tokens.size) {
            val word = tokens[i]
            val prev  = if (i > 0) tokens[i - 1] else ""
            val prev2 = if (i > 1) tokens[i - 2] else ""
            val multiplier = when {
                prev in negators || prev2 in negators  -> -1f
                prev in intensifiers                   ->  1.5f
                else                                   ->  1f
            }

            when (word) {
                in positiveWords -> { score += 1f * multiplier; foundKeywords += word }
                in negativeWords -> { score -= 1f * multiplier; foundKeywords += word }
            }
            i++
        }

        val normalised = (score / (tokens.size.coerceAtLeast(1).toFloat() * 0.3f))
            .coerceIn(-1f, 1f)

        val label = when {
            normalised >= 0.15f  -> "Positive"
            normalised <= -0.15f -> "Negative"
            else                 -> "Neutral"
        }

        return Result(label, normalised, foundKeywords.distinct().take(5))
    }

    fun quickLabel(text: String) = analyse(text).label
}
