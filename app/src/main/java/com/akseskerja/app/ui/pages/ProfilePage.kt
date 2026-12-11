package com.akseskerja.app.ui.pages

import android.app.Activity
import android.app.AlertDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import com.akseskerja.app.R
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.repository.ApplicationRepository
import com.akseskerja.app.repository.CvRepository
import com.akseskerja.app.ui.MainNavigator
import com.akseskerja.app.ui.MainPage
import com.akseskerja.app.util.Ui

class ProfilePage(
    private val activity: Activity,
    private val store: LocalStore,
    private val navigator: MainNavigator
) : MainPage {

    override val view: View =
        LayoutInflater.from(activity).inflate(R.layout.page_profile, null, false)

    private val applicationRepository = ApplicationRepository(store)
    private val cvRepository = CvRepository(store)

    init {
        view.findViewById<View>(R.id.editProfile).setOnClickListener {
            navigator.openEditProfile()
        }
        view.findViewById<View>(R.id.menuApplications).setOnClickListener {
            navigator.openTracking()
        }
        view.findViewById<View>(R.id.menuCv).setOnClickListener {
            navigator.selectTab(3)
        }
        view.findViewById<View>(R.id.menuAccessibility).setOnClickListener {
            navigator.openAccessibility()
        }
        view.findViewById<View>(R.id.menuHelp).setOnClickListener { showHelp() }
        view.findViewById<View>(R.id.menuAbout).setOnClickListener { showAbout() }
        view.findViewById<Button>(R.id.logoutButton).setOnClickListener {
            Ui.confirm(
                activity,
                "Keluar dari akun?",
                "Kamu perlu masuk kembali untuk mengakses lamaran dan CV tersimpan.",
                "Keluar"
            ) {
                navigator.logout()
            }
        }
    }

    override fun onShow() {
        bind()
    }

    private fun bind() {
        val profile = store.profile()
        val cv = cvRepository.load()

        view.findViewById<TextView>(R.id.profileName).text = profile.name
        view.findViewById<TextView>(R.id.profileEmail).text = profile.email
        Ui.avatar(
            activity,
            view.findViewById(R.id.profileAvatar),
            profile.name.ifBlank { "AksesKerja" },
            profile.email.ifBlank { "akseskerja" }
        )

        view.findViewById<View>(R.id.profileAccessBadge).visibility =
            if (profile.accessNeeds.isNotBlank()) View.VISIBLE else View.GONE

        view.findViewById<TextView>(R.id.statApplications).text =
            applicationRepository.total().toString()
        view.findViewById<TextView>(R.id.statSaved).text =
            store.bookmarks().size.toString()
        view.findViewById<TextView>(R.id.statCvPercent).text =
            "${cvRepository.completeness(cv)}%"

        val completeness = cvRepository.profileCompleteness(profile, cv)
        view.findViewById<TextView>(R.id.profileCompleteness).text = "$completeness%"
        view.findViewById<ProgressBar>(R.id.profileProgressBar).progress = completeness
        view.findViewById<TextView>(R.id.profileCompletionHint).text = when {
            completeness >= 100 -> "Profil lengkap. Kamu siap melamar!"
            completeness >= 70 -> "Sedikit lagi. Lengkapi CV dan kebutuhan aksesibilitas."
            completeness >= 40 -> "Tambahkan ringkasan diri, pendidikan, dan pengalaman."
            else -> "Lengkapi data dirimu agar rekomendasi lebih tepat."
        }
    }

    private fun showHelp() {
        AlertDialog.Builder(activity)
            .setTitle("Bantuan & masukan")
            .setMessage(
                "Butuh bantuan menggunakan AksesKerja?\n\n" +
                    "Email: halo@akseskerja.id\n" +
                    "Jam layanan: Senin–Jumat, 09.00–17.00 WIB\n\n" +
                    "Aplikasi ini adalah prototipe. Masukanmu membantu kami membuat layanan yang lebih inklusif."
            )
            .setNegativeButton("Tutup", null)
            .setPositiveButton("Kirim email") { _, _ ->
                try {
                    activity.startActivity(
                        Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:halo@akseskerja.id")
                            putExtra(Intent.EXTRA_SUBJECT, "Masukan AksesKerja")
                        }
                    )
                } catch (error: ActivityNotFoundException) {
                    Ui.toast(activity, "Tidak ada aplikasi email. Hubungi halo@akseskerja.id")
                }
            }
            .show()
    }

    private fun showAbout() {
        AlertDialog.Builder(activity)
            .setTitle("Tentang AksesKerja")
            .setMessage(
                "AksesKerja — Kesempatan Kerja untuk Semua\n" +
                    "Versi 1.0.0\n\n" +
                    "Aplikasi pencarian kerja inklusif untuk membantu penyandang disabilitas " +
                    "mendapatkan kesempatan kerja yang setara.\n\n" +
                    "Fitur: pencarian lowongan, asisten karier simulasi lokal, CV builder, " +
                    "pelacakan lamaran, dan pengaturan aksesibilitas.\n\n" +
                    "Backend belum terhubung. Data lowongan dan lamaran merupakan data contoh."
            )
            .setPositiveButton("Mengerti", null)
            .show()
    }
}
