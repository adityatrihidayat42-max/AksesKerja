package com.akseskerja.app

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.data.ApplicationStatus
import com.akseskerja.app.data.JobApplication
import com.akseskerja.app.repository.ApplicationRepository
import com.akseskerja.app.util.Ui

class ApplicationTrackingActivity : BaseActivity() {

    private val repository by lazy { ApplicationRepository(store) }
    private lateinit var applications: List<JobApplication>
    private lateinit var list: ListView
    private lateinit var emptyView: TextView
    private lateinit var adapter: ApplicationAdapter
    private lateinit var summaryContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_application_tracking)
        list = findViewById(R.id.applicationsList)
        emptyView = findViewById(R.id.applicationsEmpty)
        summaryContainer = findViewById(R.id.trackingSummaryContainer)
        adapter = ApplicationAdapter()
        list.adapter = adapter

        findViewById<ImageButton>(R.id.trackingBack).setOnClickListener { finish() }
        reload()
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) reload()
    }

    private fun reload() {
        applications = repository.all()
        adapter.notifyDataSetChanged()
        emptyView.visibility = if (applications.isEmpty()) View.VISIBLE else View.GONE
        list.visibility = if (applications.isEmpty()) View.GONE else View.VISIBLE
        buildSummary()
    }

    private fun buildSummary() {
        summaryContainer.removeAllViews()
        val counts = repository.counts()
        if (applications.isEmpty()) {
            val hint = TextView(this).apply {
                text = "Belum ada ringkasan."
                setTextColor(Ui.attrColor(this@ApplicationTrackingActivity, R.attr.akColorTextSecondary))
                textSize = 12f
            }
            summaryContainer.addView(hint)
            return
        }
        ApplicationStatus.values().forEach { status ->
            val count = counts[status] ?: 0
            if (count > 0) {
                val pill = Ui.statusPill(this, status)
                pill.text = "${status.label} ($count)"
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.marginEnd = Ui.dp(this, 6)
                summaryContainer.addView(pill, params)
            }
        }
    }

    private fun showTimeline(application: JobApplication) {
        val context = this
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(context, 20), Ui.dp(context, 4), Ui.dp(context, 20), Ui.dp(context, 8))
        }

        container.addView(TextView(this).apply {
            text = application.jobTitle
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Ui.attrColor(context, R.attr.akColorTextPrimary))
        })
        container.addView(TextView(this).apply {
            text = "${application.company} • ${application.location}"
            textSize = 12f
            setTextColor(Ui.attrColor(context, R.attr.akColorTextSecondary))
            setPadding(0, Ui.dp(context, 2), 0, Ui.dp(context, 10))
        })

        val currentPill = Ui.statusPill(this, application.status)
        container.addView(currentPill, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = Ui.dp(context, 12) })

        val steps = if (application.status == ApplicationStatus.DITOLAK) {
            listOf(
                ApplicationStatus.TERKIRIM,
                ApplicationStatus.DITINJAU,
                ApplicationStatus.SELEKSI,
                ApplicationStatus.DITOLAK
            )
        } else {
            listOf(
                ApplicationStatus.TERKIRIM,
                ApplicationStatus.DITINJAU,
                ApplicationStatus.SELEKSI,
                ApplicationStatus.WAWANCARA,
                ApplicationStatus.DITERIMA
            )
        }

        steps.forEach { step ->
            val event = application.history.firstOrNull { it.status == step }
            val reached = event != null
            val isCurrent = step == application.status
            val strongAttr = Ui.statusColors(step).first
            val strong = Ui.attrColor(context, strongAttr)

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, Ui.dp(context, 6), 0, Ui.dp(context, 6))
            }
            val dot = View(this)
            val dotSize = Ui.dp(context, 14)
            dot.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                if (reached) {
                    setColor(strong)
                } else {
                    setColor(Color.TRANSPARENT)
                    setStroke(Ui.dp(context, 2), Ui.attrColor(context, R.attr.akColorBorder))
                }
            }
            val dotParams = LinearLayout.LayoutParams(dotSize, dotSize).apply {
                topMargin = Ui.dp(context, 3)
                marginEnd = Ui.dp(context, 12)
            }
            row.addView(dot, dotParams)

            val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            column.addView(TextView(this).apply {
                text = step.label
                textSize = 14f
                typeface = if (isCurrent) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                setTextColor(
                    Ui.attrColor(
                        context,
                        if (reached) R.attr.akColorTextPrimary else R.attr.akColorTextSecondary
                    )
                )
            })
            column.addView(TextView(this).apply {
                text = event?.date ?: "Belum tercapai"
                textSize = 11f
                setTextColor(Ui.attrColor(context, R.attr.akColorTextSecondary))
                setPadding(0, Ui.dp(context, 1), 0, 0)
            })
            if (event != null && event.note.isNotBlank()) {
                column.addView(TextView(this).apply {
                    text = event.note
                    textSize = 12f
                    setLineSpacing(Ui.dp(context, 2).toFloat(), 1f)
                    setTextColor(Ui.attrColor(context, R.attr.akColorTextSecondary))
                    setPadding(0, Ui.dp(context, 3), 0, 0)
                })
            }
            row.addView(
                column,
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            )
            container.addView(row)
        }

        val scroll = ScrollView(this).apply { addView(container) }
        AlertDialog.Builder(this)
            .setTitle("Timeline lamaran")
            .setView(scroll)
            .setNegativeButton("Tutup", null)
            .setPositiveButton("Perbarui status") { _, _ -> showStatusPicker(application) }
            .show()
    }

    private fun showStatusPicker(application: JobApplication) {
        val statuses = ApplicationStatus.values()
        val labels = statuses.map { it.label }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Perbarui status (simulasi)")
            .setItems(labels) { _, which ->
                val updated = repository.updateStatus(application.id, statuses[which])
                if (updated != null) {
                    reload()
                    Ui.toast(
                        this,
                        "Status diperbarui menjadi ${statuses[which].label}. Ini simulasi lokal."
                    )
                } else {
                    Ui.toast(this, "Gagal memperbarui status lamaran.")
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private inner class ApplicationAdapter : BaseAdapter() {

        override fun getCount(): Int = applications.size

        override fun getItem(position: Int): JobApplication = applications[position]

        override fun getItemId(position: Int): Long = applications[position].id.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            val row = convertView
                ?: LayoutInflater.from(this@ApplicationTrackingActivity)
                    .inflate(R.layout.item_application, parent, false)
            val application = applications[position]

            Ui.avatar(
                this@ApplicationTrackingActivity,
                row.findViewById(R.id.appAvatar),
                application.company,
                application.company
            )
            row.findViewById<TextView>(R.id.appTitle).text = application.jobTitle
            row.findViewById<TextView>(R.id.appCompany).text =
                "${application.company} • ${application.location}"
            row.findViewById<TextView>(R.id.appApplied).text =
                "Dilamar ${application.appliedAt}"
            Ui.applyStatusPill(
                this@ApplicationTrackingActivity,
                row.findViewById(R.id.appStatus),
                application.status
            )
            row.findViewById<View>(R.id.applicationCard).setOnClickListener {
                showTimeline(application)
            }
            return row
        }
    }
}
