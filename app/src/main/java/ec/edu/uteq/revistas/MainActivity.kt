package ec.edu.uteq.revistas

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : Activity() {
    private lateinit var api: JournalApi
    private lateinit var adapter: JournalAdapter
    private lateinit var progress: ProgressBar
    private lateinit var message: TextView
    private lateinit var retryButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        api = JournalApi(applicationContext)
        adapter = JournalAdapter(::openJournal)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFFF3F6F4.toInt())
        }
        val heading = TextView(this).apply {
            text = "Revistas científicas UTEQ"
            textSize = 22f
            setTextColor(Color.WHITE)
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(0xFF176B55.toInt())
        }
        root.addView(heading)

        val statePanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(16), dp(24), dp(16))
        }
        progress = ProgressBar(this)
        message = TextView(this).apply {
            gravity = Gravity.CENTER
            textSize = 16f
            setTextColor(0xFF4A5753.toInt())
        }
        retryButton = Button(this).apply {
            text = "Reintentar"
            setOnClickListener { fetchJournals() }
        }
        statePanel.addView(progress)
        statePanel.addView(message, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(8)
        })
        statePanel.addView(retryButton)
        root.addView(statePanel)

        val list = RecyclerView(this).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
            setHasFixedSize(true)
        }
        root.addView(list, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        setContentView(root)
        fetchJournals()
    }

    override fun onDestroy() {
        api.cancelRequests()
        super.onDestroy()
    }

    private fun fetchJournals() {
        progress.visibility = View.VISIBLE
        message.text = "Cargando revistas…"
        retryButton.visibility = View.GONE

        api.loadJournals(
            onSuccess = { journals ->
                adapter.submitJournals(journals)
                progress.visibility = View.GONE
                message.text = if (journals.isEmpty()) "No hay revistas disponibles." else ""
            },
            onError = {
                progress.visibility = View.GONE
                message.text = "No se pudieron cargar las revistas. Verifica tu conexión."
                retryButton.visibility = View.VISIBLE
            }
        )
    }

    private fun openJournal(journal: Journal) {
        if (journal.abbreviation.isBlank()) return
        val url = Uri.parse("https://revistas.uteq.edu.ec")
            .buildUpon()
            .appendPath("index.php")
            .appendPath(journal.abbreviation)
            .build()
        try {
            startActivity(Intent(Intent.ACTION_VIEW, url))
        } catch (_: ActivityNotFoundException) {
            message.text = "No hay un navegador disponible para abrir la revista."
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
