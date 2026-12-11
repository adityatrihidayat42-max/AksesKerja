package com.akseskerja.app.ui.pages

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.akseskerja.app.R
import com.akseskerja.app.data.ApplicationStatus
import com.akseskerja.app.data.DummyData
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.repository.ApplicationRepository
import com.akseskerja.app.repository.CvRepository
import com.akseskerja.app.repository.JobRepository
import com.akseskerja.app.ui.JobViews
import com.akseskerja.app.ui.MainNavigator
import com.akseskerja.app.ui.MainPage
import com.akseskerja.app.util.Ui
import java.util.Calendar

class DashboardPage(
    private val activity: Activity,
    private val store: LocalStore,
    private val navigator: MainNavigator
) : MainPage {

    override val view: View =
        LayoutInflater.from(activity).inflate(R.layout.page_dashboard, null, false)

    private val jobRepository = JobRepository(store)
    private val applicationRepository = ApplicationRepository(store)
    private val cvRepository = CvRepository(store)

    init {
        view.findViewById<View>(R.id.dashboardSearch).setOnClickListener {
            navigator.searchJobs()
        }
        view.findViewById<View>(R.id.dashboardAiCard).setOnClickListener {
            navigator.selectTab(2)
        }
        view.findViewById<View>(R.id.completeProfile).setOnClickListener {
            navigator.openEditProfile()
        }
        view.findViewById<View>(R.id.seeAllCategories).setOnClickListener {
            navigator.searchJobs()
        }
        view.findViewById<View>(R.id.seeAllJobs).setOnClickListener {
            navigator.selectTab(1)
        }
        view.findViewById<View>(R.id.seeApplications).setOnClickListener {
            navigator.openTracking()
        }
    }

    override fun onShow() {
        bind()
    }

    private fun bind() {
        val profile = store.profile()
        val firstName = profile.name.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 11 -> "Selamat pagi,"
            hour < 15 -> "Selamat siang,"
            hour < 19 -> "Selamat sore,"
            else -> "Selamat malam,"
        }
        view.findViewById<TextView>(R.id.greetingText).text = greeting
        view.findViewById<TextView>(R.id.dashboardName).text =
            firstName.ifBlank { "Sahabat AksesKerja" }
        view.findViewById<TextView>(R.id.dashboardSubtitle).text = if (profile.name.isBlank()) {
            "Lengkapi profilmu untuk rekomendasi yang lebih tepat."
        } else {
            "Siap menemukan kesempatan hari ini?"
        }
        Ui.avatar(
            activity,
            view.findViewById(R.id.dashboardAvatar),
            profile.name.ifBlank { "AksesKerja" },
            profile.email.ifBlank { "akseskerja" }
        )

        val cv = cvRepository.load()
        val completeness = cvRepository.profileCompleteness(profile, cv)
        view.findViewById<TextView>(R.id.profilePercent).text = "$completeness%"
        view.findViewById<ProgressBar>(R.id.profileProgress).progress = completeness
        view.findViewById<TextView>(R.id.profileHint).text = when {
            completeness >= 100 -> "Profilmu sudah lengkap. Saatnya melamar!"
            completeness >= 70 -> "Sedikit lagi lengkap. Tambahkan sertifikasi atau pengalaman."
            else -> "Lengkapi CV dan data dirimu untuk peluang lebih besar."
        }
        view.findViewById<View>(R.id.dashboardSearch).contentDescription =
            "Cari lowongan pekerjaan"

        bindCategories()
        bindJobSection(R.id.recommendedContainer, jobRepository.recommended(profile).take(3))
        bindJobSection(R.id.latestContainer, jobRepository.latest().take(4))
        bindStatus()
    }

    private fun bindCategories() {
        val container = view.findViewById<LinearLayout>(R.id.categoryContainer)
        container.removeAllViews()
        DummyData.quickCategories.forEach { category ->
            val chip = Ui.chip(activity, category, false) {
                navigator.searchJobs(category = category)
            }
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = Ui.dp(activity, 8)
            container.addView(chip, params)
        }
    }

    private fun bindJobSection(containerId: Int, jobs: List<com.akseskerja.app.data.Job>) {
        val container = view.findViewById<LinearLayout>(containerId)
        container.removeAllViews()
        jobs.forEach { job ->
            val row = LayoutInflater.from(activity)
                .inflate(R.layout.item_job, container, false)
            JobViews.bind(
                row,
                job,
                jobRepository.isSaved(job.id),
                onOpen = { navigator.openJobDetail(job.id) },
                onBookmark = { button, _ -> toggleBookmark(job.id, button) }
            )
            container.addView(row)
        }
        if (jobs.isEmpty()) {
            val empty = TextView(activity)
            empty.text = "Belum ada lowongan untuk ditampilkan."
            empty.setTextColor(Ui.attrColor(activity, R.attr.akColorTextSecondary))
            empty.textSize = 13f
            container.addView(empty)
        }
    }

    private fun toggleBookmark(jobId: String, button: ImageButton) {
        val saved = jobRepository.toggleSaved(jobId)
        JobViews.applyBookmarkIcon(button, saved)
        Ui.toast(
            activity,
            if (saved) "Lowongan disimpan ke daftar tersimpan." else "Lowongan dihapus dari tersimpan."
        )
    }

    private fun bindStatus() {
        val counts = applicationRepository.counts()
        val total = applicationRepository.total()
        val activeCount = ApplicationStatus.values()
            .filter { !it.isFinal }
            .sumOf { counts[it] ?: 0 }
        view.findViewById<TextView>(R.id.statusSummary).text = when {
            total == 0 -> "Belum ada lamaran. Mulai lamar dari tab Lowongan."
            activeCount == 0 -> "$total lamaran tercatat. Belum ada yang diproses."
            else -> "$activeCount lamaran sedang diproses • $total total"
        }

        val container = view.findViewById<LinearLayout>(R.id.statusContainer)
        container.removeAllViews()
        var added = 0
        ApplicationStatus.values().forEach { status ->
            val count = counts[status] ?: 0
            if (count > 0) {
                val pill = Ui.statusPill(activity, status)
                pill.text = "${status.label} $count"
                pill.contentDescription = "${status.label}: $count lamaran"
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.marginEnd = Ui.dp(activity, 6)
                container.addView(pill, params)
                added++
            }
        }
        if (added == 0) {
            val empty = TextView(activity)
            empty.text = "Belum ada lamaran"
            empty.setTextColor(Ui.attrColor(activity, R.attr.akColorTextSecondary))
            empty.textSize = 12f
            container.addView(empty)
        }
        view.findViewById<View>(R.id.statusSummary).contentDescription =
            "Ringkasan status lamaran. ${view.findViewById<TextView>(R.id.statusSummary).text}"
    }
}
