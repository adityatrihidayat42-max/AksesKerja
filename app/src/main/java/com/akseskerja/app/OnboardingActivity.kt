package com.akseskerja.app

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.util.Ui

class OnboardingActivity : BaseActivity() {

    private data class Slide(
        val title: String,
        val description: String,
        val icon: Int,
        val iconDescription: String
    )

    private val slides = listOf(
        Slide(
            "Temukan pekerjaan yang tepat",
            "Jelajahi lowongan kerja sesuai minat, kemampuan, dan tujuan kariermu.",
            R.drawable.ic_search,
            "Ilustrasi pencarian lowongan"
        ),
        Slide(
            "Kesempatan untuk semua",
            "Akses informasi pekerjaan dengan pengalaman yang inklusif dan ramah aksesibilitas.",
            R.drawable.ic_accessibility,
            "Ilustrasi aksesibilitas"
        ),
        Slide(
            "Mulai perjalanan kariermu",
            "Siapkan CV, pantau lamaran, dan dapatkan bantuan karier dalam satu aplikasi.",
            R.drawable.ic_document,
            "Ilustrasi CV dan karier"
        )
    )

    private var page = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        bind()
    }

    private fun bind() {
        val slide = slides[page]
        findViewById<TextView>(R.id.onboardingTitle).text = slide.title
        findViewById<TextView>(R.id.onboardingDescription).text = slide.description
        findViewById<ImageView>(R.id.onboardingIcon).apply {
            setImageResource(slide.icon)
            contentDescription = slide.iconDescription
        }
        updateDots()

        findViewById<TextView>(R.id.skipButton).setOnClickListener { finishOnboarding() }

        findViewById<TextView>(R.id.onboardingBack).apply {
            visibility = if (page == 0) View.INVISIBLE else View.VISIBLE
            setOnClickListener {
                if (page > 0) {
                    page--
                    bind()
                }
            }
        }

        findViewById<Button>(R.id.nextButton).apply {
            text = if (page == slides.lastIndex) "Mulai sekarang" else "Lanjutkan"
            setOnClickListener {
                if (page < slides.lastIndex) {
                    page++
                    bind()
                } else {
                    finishOnboarding()
                }
            }
        }
    }

    private fun updateDots() {
        val active = Ui.attrColor(this, R.attr.akColorPrimary)
        val inactive = Ui.attrColor(this, R.attr.akColorBorder)
        val dots = listOf(R.id.dot1, R.id.dot2, R.id.dot3)
        dots.forEachIndexed { index, id ->
            findViewById<View>(id).background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(if (index == page) active else inactive)
                setSize(Ui.dp(this@OnboardingActivity, 9), Ui.dp(this@OnboardingActivity, 9))
            }
        }
        findViewById<View>(R.id.dotsContainer).contentDescription =
            "Halaman ${page + 1} dari ${slides.size}"
    }

    private fun finishOnboarding() {
        store.onboarded = true
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (page > 0) {
            page--
            bind()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}
