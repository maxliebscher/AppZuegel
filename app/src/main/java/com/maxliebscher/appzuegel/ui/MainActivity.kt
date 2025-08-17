
package com.maxliebscher.appzuegel.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.maxliebscher.appzuegel.R
import com.maxliebscher.appzuegel.core.AppScanner
import com.maxliebscher.appzuegel.core.BlockerService
import com.maxliebscher.appzuegel.data.BlockRepository
import com.maxliebscher.appzuegel.data.AppInfo

class MainActivity : AppCompatActivity() {

    private lateinit var repo: BlockRepository
    private lateinit var rv: RecyclerView
    private lateinit var adapter: AppListAdapter
    private lateinit var tvQuote: TextView
    private lateinit var tvServiceStatus: TextView
    private lateinit var btnEnableService: Button
    private lateinit var spinner: Spinner
    private lateinit var btnActivate: Button
    private lateinit var tvVersion: TextView

    private val quotes = listOf(
        "Wer seiner Zeit nicht Herr wird, taugt nicht zum Gestalter großer Werke.",
        "Disziplin formt den Charakter – und den Charakter formt das Schicksal.",
        "Ein Mann, der stets abgelenkt ist, bleibt ewiger Lehrling des Lebens.",
        "Wahre Größe entsteht im Stillen – fernab von lärmenden Zeitfressern.",
        "Wer dem Müßiggang erliegt, verrät die Pflicht zur Selbstveredlung."
    )

    private val presets = listOf(
        "15 Minuten" to 15 * 60_000L,
        "30 Minuten" to 30 * 60_000L,
        "1 Stunde" to 60 * 60_000L,
        "2 Stunden" to 2 * 60 * 60_000L,
        "4 Stunden" to 4 * 60 * 60_000L,
        "8 Stunden" to 8 * 60 * 60_000L,
        "24 Stunden" to 24 * 60 * 60_000L
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repo = BlockRepository(this)

        tvQuote = findViewById(R.id.tvQuote)
        tvServiceStatus = findViewById(R.id.tvServiceStatus)
        btnEnableService = findViewById(R.id.btnEnableService)
        spinner = findViewById(R.id.spinnerDuration)
        btnActivate = findViewById(R.id.btnActivate)
        rv = findViewById(R.id.rvApps)
        tvVersion = findViewById(R.id.tvVersion)

        tvQuote.text = quotes.random()

        rv.layoutManager = LinearLayoutManager(this)
        val apps = AppScanner(this).getLaunchableApps()
        adapter = AppListAdapter(apps, repo)
        rv.adapter = adapter

        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            presets.map { it.first }
        )

        updateServiceStatus()

        btnEnableService.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        btnActivate.setOnClickListener {
            if (!BlockerService.isEnabled(this)) {
                AlertDialog.Builder(this)
                    .setTitle("Dienst nicht aktiv")
                    .setMessage("Bitte den Zugriffsdienst aktivieren, damit der Kaiser blockieren kann.")
                    .setPositiveButton("Einstellungen öffnen") { _, _ ->
                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }.setNegativeButton("Abbrechen", null)
                    .show()
                return@setOnClickListener
            }
            val millis = presets[spinner.selectedItemPosition].second
            val chosen = adapter.getSelectedPackages()
            val now = System.currentTimeMillis()
            val alreadyBlocked = chosen.filter { repo.isBlocked(it, now) }
            val newOnes = chosen - alreadyBlocked.toSet()

            if (newOnes.isEmpty()) {
                Toast.makeText(this, "Keine neuen Apps ausgewählt.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            newOnes.forEach { pkg -> repo.blockUntil(pkg, now + millis) }
            adapter.refreshStatus()
            AlertDialog.Builder(this)
                .setTitle("Der Zeitschalt-Kaiser verfügt")
                .setMessage("Sperren aktiviert. Änderungen erst nach Ablauf möglich.")
                .setPositiveButton("Jawohl!", null)
                .show()
        }

        // Dev-unlock via 7 taps on version label
        var taps = 0
        tvVersion.setOnClickListener {
            taps++
            if (taps >= 7) {
                taps = 0
                AlertDialog.Builder(this)
                    .setTitle("DEV")
                    .setMessage("Alle Sperren aufheben?")
                    .setPositiveButton(getString(R.string.dev_unblock)) { _, _ ->
                        repo.clearAll()
                        adapter.refreshStatus()
                        Toast.makeText(this, "Alle Sperren entfernt (DEV)", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("Abbrechen", null)
                    .show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateServiceStatus()
        adapter.refreshStatus()
    }

    private fun updateServiceStatus() {
        val enabled = BlockerService.isEnabled(this)
        tvServiceStatus.text = if (enabled) getString(R.string.service_status_enabled) else getString(R.string.service_status_disabled)
        tvServiceStatus.setTextColor(
            resources.getColor(if (enabled) android.R.color.holo_green_dark else R.color.md_warn, theme)
        )
    }
}
