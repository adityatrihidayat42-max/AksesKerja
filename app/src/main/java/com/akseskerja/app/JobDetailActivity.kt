package com.akseskerja.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.data.Job
import com.akseskerja.app.repository.ApplicationRepository
import com.akseskerja.app.repository.JobRepository
import com.akseskerja.app.ui.JobViews
import com.akseskerja.app.util.Ui

class JobDetailActivity : BaseActivity() {

    companion object {
        const val EXTRA_JOB_ID = "extra_job_id"
    }

    private var job: Job? = null
    private val jobRepository by lazy { JobRepository(store) }
    private val applicationRepository by lazy { ApplicationRepository(store) }
    private lateinit var bookmarkButton: ImageButton
    private lateinit var applyButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val found = jobRepository.byId(intent.getStringExtra(EXTRA_JOB_ID))
        if (found == null) {
            Ui.toast(this, "Lowongan tidak ditemukan.")
            finish()
            return
        }
        job = found
        setContentView(R.layout.activity_job_detail)
        bind(found)
    }

    override fun onResume() {
        super.onResume()
        job?.let { refreshState(it) }
    }

    private fun bind(job: Job) {
        findViewById<ImageButton>(R.id.detailBack).setOnClickListener { finish() }
        bookmarkButton = findViewById(R.id.detailBookmark)
        applyButton = findViewById(R.id.applyButton)

        Ui.avatar(this, findViewById(R.id.detailAvatar), job.company, job.company)
        findViewById<TextView>(R.id.detailCompany).text = job.company
        findViewById<TextView>(R.id.detailLocation).text = "${job.location} • ${job.type}"
        findViewById<TextView>(R.id.detailPosted).text = "Diposting ${job.posted}"
        findViewById<TextView>(R.id.detailTitle).text = job.title
        findViewById<TextView>(R.id.detailSalary).text = job.salary
        findViewById<TextView>(R.id.bottomSalary).text = job.salary
        findViewById<TextView>(R.id.detailDescription).text = job.description
        findViewById<TextView>(R.id.detailAbout).text = job.companyAbout

        val tagRow = findViewById<LinearLayout>(R.id.detailTagRow)
        tagRow.removeAllViews()
        val tagValues = buildList {
            add(job.type)
            add(job.category)
            if (job.remote) add("Remote")
        }
        tagValues.forEachIndexed { index, value ->
            val tag = JobViews.tagView(this, value)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            if (index > 0) params.marginStart = Ui.dp(this, 6)
            tagRow.addView(tag, params)
        }

        val accessCard = findViewById<View>(R.id.detailAccessCard)
        if (job.accessibility.isEmpty()) {
            accessCard.visibility = View.GONE
        } else {
            accessCard.visibility = View.VISIBLE
            Ui.bulletList(findViewById(R.id.detailAccessibility), job.accessibility)
        }
        Ui.bulletList(findViewById(R.id.detailRequirements), job.requirements)
        Ui.bulletList(findViewById(R.id.detailBenefits), job.benefits)

        bookmarkButton.setOnClickListener {
            val saved = jobRepository.toggleSaved(job.id)
            JobViews.applyBookmarkIcon(bookmarkButton, saved)
            Ui.toast(
                this,
                if (saved) "Lowongan disimpan." else "Lowongan dihapus dari tersimpan."
            )
        }
        findViewById<ImageButton>(R.id.detailShare).setOnClickListener { share(job) }
        applyButton.setOnClickListener { askApply(job) }
        refreshState(job)
    }

    private fun refreshState(job: Job) {
        if (!::bookmarkButton.isInitialized) return
        JobViews.applyBookmarkIcon(bookmarkButton, jobRepository.isSaved(job.id))
        val application = applicationRepository.forJob(job.id)
        if (application != null) {
            applyButton.text = "Sudah dilamar • ${application.status.label}"
            applyButton.isEnabled = false
            applyButton.alpha = 0.65f
            applyButton.contentDescription =
                "Lamaran sudah dikirim. Status saat ini ${application.status.label}"
        } else {
            applyButton.text = "Lamar sekarang"
            applyButton.isEnabled = true
            applyButton.alpha = 1f
            applyButton.contentDescription = "Lamar lowongan ${job.title}"
        }
    }

    private fun askApply(job: Job) {
        if (applicationRepository.isApplied(job.id)) {
            Ui.toast(this, "Kamu sudah melamar lowongan ini.")
            return
        }
        Ui.confirm(
            this,
            "Kirim lamaran?",
            "Lamaran untuk ${job.title} di ${job.company} akan dikirim menggunakan profil dan CV tersimpanmu.",
            "Lamar"
        ) {
            val application = applicationRepository.apply(job)
            if (application != null) {
                Ui.toast(
                    this,
                    "Lamaran terkirim! Pantau statusnya di Profil → Riwayat lamaran."
                )
                refreshState(job)
            } else {
                Ui.toast(this, "Lamaran sudah pernah dikirim.")
                refreshState(job)
            }
        }
    }

    private fun share(job: Job) {
        val text = buildString {
            appendLine("${job.title} — ${job.company}")
            appendLine("${job.location} • ${job.type}")
            appendLine(job.salary)
            appendLine()
            appendLine("Dibagikan dari AksesKerja — Kesempatan kerja untuk semua.")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${job.title} di ${job.company}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startActivity(Intent.createChooser(intent, "Bagikan lowongan"))
    }
}
