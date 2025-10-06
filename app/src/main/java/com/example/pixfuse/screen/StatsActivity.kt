package com.example.pixfuse.screen

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class StatsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ASTEROID = "extra_asteroid"
        const val EXTRA_COIN = "extra_coin"
        const val PREFS_NAME = "game_stats"
        const val KEY_SCORES = "top_scores" // Store scores as comma-separated string
        const val MAX_TOP = 6 // Maximum number of top scores to store
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        // Retrieve data from intent
        val asteroidCount = intent.getIntExtra(EXTRA_ASTEROID, 0)
        val coinCount = intent.getIntExtra(EXTRA_COIN, 0)

        // Save the new score
        saveScore(asteroidCount)

        // Get the top 6 scores
        val topScores = getTopScores()

        // Set up the layout
        val background = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#CCFFFFFF")) // Semi-transparent white background
        }
        setContentView(background)

        // Stats text
        val statsText = TextView(this).apply {
            text = buildTopScoresText(topScores, asteroidCount, coinCount)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        // Close button
        val closeButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_close_clear_cancel)
            setBackgroundColor(Color.TRANSPARENT)
            setOnClickListener { finish() }
        }

        // Add views to layout
        background.addView(statsText)
        background.addView(closeButton)

        // Layout views after the background is measured
        background.post {
            val width = (background.width * 0.8).toInt() // 80% of screen width
            val height = (background.height * 0.6).toInt() // 60% of screen height
            window.setLayout(width, height)

            // Center the stats text
            statsText.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
            }

            // Position the close button at the top-right corner
            closeButton.layoutParams = FrameLayout.LayoutParams(120, 120).apply {
                gravity = Gravity.TOP or Gravity.END
                topMargin = 20
                rightMargin = 20
            }
        }
    }

    // Save a new score to SharedPreferences
    private fun saveScore(score: Int) {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        // Retrieve existing scores
        val scores = prefs.getString(KEY_SCORES, "")?.split(",")?.mapNotNull { it.toIntOrNull() }?.toMutableList() ?: mutableListOf()
        // Add the new score
        scores.add(score)
        // Sort in descending order and take top 6
        val sortedScores = scores.sortedDescending().take(MAX_TOP)
        // Save back to SharedPreferences
        prefs.edit().putString(KEY_SCORES, sortedScores.joinToString(",")).apply()
    }

    // Retrieve the top scores from SharedPreferences
    private fun getTopScores(): List<Int> {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_SCORES, "")?.split(",")?.mapNotNull { it.toIntOrNull() }?.sortedDescending()?.take(MAX_TOP) ?: emptyList()
    }

    // Build the text to display top scores and current game stats
    private fun buildTopScoresText(scores: List<Int>, asteroidCount: Int, coinCount: Int): String {
        val sb = StringBuilder()
        // Add current game stats
        sb.append("Current Game:\n")
        sb.append("Asteroids destroyed: $asteroidCount\n")
        sb.append("Coins earned: $coinCount\n\n")
        // Add top scores
        sb.append("Top $MAX_TOP Scores:\n")
        if (scores.isEmpty()) {
            sb.append("No scores recorded yet.\n")
        } else {
            scores.forEachIndexed { index, score ->
                sb.append("${index + 1}. Asteroids destroyed: $score\n")
            }
        }
        return sb.toString()
    }
}