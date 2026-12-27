
package com.maxliebscher.appzuegel.ui

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.maxliebscher.appzuegel.R
import com.maxliebscher.appzuegel.data.BlockRepository
import java.util.concurrent.TimeUnit

class BlockerActivity : AppCompatActivity() {

    private lateinit var tvQuote: TextView
    private lateinit var tvCountdown: TextView
    private lateinit var btnBack: Button
    private lateinit var repo: BlockRepository
    private var timer: CountDownTimer? = null

    private val quotes = listOf(
        "Wer seiner Zeit nicht Herr wird, taugt nicht zum Gestalter großer Werke.",
        "Disziplin formt den Charakter – und den Charakter formt das Schicksal.",
        "Ein Mann, der stets abgelenkt ist, bleibt ewiger Lehrling des Lebens.",
        "Wahre Größe entsteht im Stillen – fernab von lärmenden Zeitfressern.",
        "Wer dem Müßiggang erliegt, verrät die Pflicht zur Selbstveredlung."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_blocker)

        repo = BlockRepository(this)
        tvQuote = findViewById(R.id.tvBlockQuote)
        tvCountdown = findViewById(R.id.tvCountdown)
        btnBack = findViewById(R.id.btnBack)

        bindForIntent(intent)

        btnBack.setOnClickListener { goHome() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                goHome()
            }
        })
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        bindForIntent(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    private fun bindForIntent(intent: Intent?) {
        tvQuote.text = quotes.random()
        val pkg = intent?.getStringExtra("pkg")
        val until = if (pkg != null) repo.blockedUntil(pkg) ?: 0L else 0L
        startCountdown(until)
    }

    private fun goHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finish()
    }

    private fun startCountdown(until: Long) {
        val now = System.currentTimeMillis()
        val millis = (until - now).coerceAtLeast(0L)
        timer?.cancel()
        timer = object : CountDownTimer(millis, 1000) {
            override fun onTick(ms: Long) {
                tvCountdown.text = "Noch ${format(ms)}"
            }
            override fun onFinish() {
                tvCountdown.text = "Frei"
            }
        }.start()
    }

    private fun format(ms: Long): String {
        val h = TimeUnit.MILLISECONDS.toHours(ms)
        val m = TimeUnit.MILLISECONDS.toMinutes(ms) % 60
        val s = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
        return String.format("%02d:%02d:%02d", h, m, s)
    }
}
