package com.example.pixfuse.screen

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.example.pixfuse.R

class WinActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ASTEROID = "extra_asteroid"
        const val EXTRA_COIN = "extra_coin"
    }

    private lateinit var backgroundView: FrameLayout
    private lateinit var winImage: ImageView
    private lateinit var titleText: TextView
    private lateinit var tryAgainButton: Button
    private lateinit var menuButton: Button
    private lateinit var statsButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()

        // Nhận dữ liệu
        val asteroidCount = intent.getIntExtra(EXTRA_ASTEROID, 0)
        val coinCount = intent.getIntExtra(EXTRA_COIN, 0)

        setupViews(asteroidCount, coinCount)
        setupClickListeners(asteroidCount, coinCount)

        // Disable back button
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {}
        })
    }

    private fun setupViews(asteroidCount: Int, coinCount: Int) {
        backgroundView = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#80000000"))
        }
        setContentView(backgroundView)

        // Win image
        winImage = ImageView(this).apply {
            setImageResource(R.drawable.congratulations)
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        // Title
        titleText = TextView(this).apply {
            text = "YOU WIN!"
            textSize = 42f
            setTextColor(Color.parseColor("#EDC22E"))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

/*        // Stats text
        statsText = TextView(this).apply {
            text = "Asteroids destroyed: $asteroidCount\nCoins earned: $coinCount"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }*/

        // Buttons
        tryAgainButton = createStyledButton("TRY AGAIN", Color.parseColor("#4CAF50"))
        menuButton = createStyledButton("MAIN MENU", Color.parseColor("#FF9800"))
        statsButton = createStyledButton("SHOW STATS", Color.parseColor("#2196F3"))

        // Add views
        backgroundView.apply {
            addView(winImage)
            addView(titleText)
            addView(tryAgainButton)
            addView(menuButton)
            addView(statsButton)
        }

        layoutViews()
    }

    private fun createStyledButton(text: String, color: Int): Button {
        return Button(this).apply {
            this.text = text
            textSize = 24f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = createButtonDrawable(color)
            elevation = 10f
            setPadding(40, 0, 40, 0)
            isAllCaps = false
        }
    }

    private fun createButtonDrawable(color: Int): Drawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 12f
            setColor(color)
        }
    }

    private fun layoutViews() {
        backgroundView.post {
            val width = backgroundView.width
            val height = backgroundView.height

            // Win image
            winImage.layoutParams = FrameLayout.LayoutParams(
                width / 2,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
                topMargin = height / 8
            }

            // Title
            titleText.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = height / 3
            }

/*            // Stats text
            statsText.layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = height / 2 - 100
            }*/

            // Buttons
            val buttonWidth = width * 2 / 3
            val buttonHeight = 120

            tryAgainButton.layoutParams = FrameLayout.LayoutParams(buttonWidth, buttonHeight).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = height / 2 + 50
            }

            menuButton.layoutParams = FrameLayout.LayoutParams(buttonWidth, buttonHeight).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = height / 2 + 220
            }

            statsButton.layoutParams = FrameLayout.LayoutParams(buttonWidth, buttonHeight).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = height / 2 + 390
            }
        }
    }

    private fun setupClickListeners(asteroidCount: Int, coinCount: Int) {
        tryAgainButton.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        menuButton.setOnClickListener {
            val intent = Intent(this, MenuActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        statsButton.setOnClickListener {
            val intent = Intent(this, StatsActivity::class.java).apply {
                putExtra(EXTRA_ASTEROID, asteroidCount)
                putExtra(EXTRA_COIN, coinCount)
            }
            startActivity(intent)
            overridePendingTransition(0, 0) // 👈 tắt animation
        }
    }
}
