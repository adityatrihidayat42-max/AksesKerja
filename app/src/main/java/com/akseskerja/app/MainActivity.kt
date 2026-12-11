package com.akseskerja.app

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.ui.MainNavigator
import com.akseskerja.app.ui.MainPage
import com.akseskerja.app.ui.pages.AiPage
import com.akseskerja.app.ui.pages.CvPage
import com.akseskerja.app.ui.pages.DashboardPage
import com.akseskerja.app.ui.pages.JobsPage
import com.akseskerja.app.ui.pages.ProfilePage
import com.akseskerja.app.util.Ui

class MainActivity : BaseActivity(), MainNavigator {

    private data class NavView(
        val container: View,
        val icon: ImageView,
        val label: TextView,
        val title: String
    )

    private val pages = mutableListOf<MainPage>()
    private lateinit var navViews: List<NavView>
    private lateinit var jobsPage: JobsPage
    private var selectedIndex = 0
    private var firstResume = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!store.loggedIn) {
            goToLogin()
            return
        }
        setContentView(R.layout.activity_main)
        buildPages()
        buildNavigation()
        selectTab(0)
    }

    private fun buildPages() {
        val container = findViewById<FrameLayout>(R.id.pageContainer)
        jobsPage = JobsPage(this, store, this)
        pages.add(DashboardPage(this, store, this))
        pages.add(jobsPage)
        pages.add(AiPage(this, store))
        pages.add(CvPage(this, store, this))
        pages.add(ProfilePage(this, store, this))
        pages.forEach { page ->
            container.addView(
                page.view,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
            page.view.visibility = View.GONE
        }
    }

    private fun buildNavigation() {
        navViews = listOf(
            NavView(
                findViewById(R.id.navHome),
                findViewById(R.id.navHomeIcon),
                findViewById(R.id.navHomeLabel),
                "Home"
            ),
            NavView(
                findViewById(R.id.navJobs),
                findViewById(R.id.navJobsIcon),
                findViewById(R.id.navJobsLabel),
                "Lowongan"
            ),
            NavView(
                findViewById(R.id.navAi),
                findViewById(R.id.navAiIcon),
                findViewById(R.id.navAiLabel),
                "AI Assistant"
            ),
            NavView(
                findViewById(R.id.navCv),
                findViewById(R.id.navCvIcon),
                findViewById(R.id.navCvLabel),
                "CV Builder"
            ),
            NavView(
                findViewById(R.id.navProfile),
                findViewById(R.id.navProfileIcon),
                findViewById(R.id.navProfileLabel),
                "Profil"
            )
        )
        navViews.forEachIndexed { index, nav ->
            nav.container.setOnClickListener { selectTab(index) }
        }
    }

    override fun selectTab(index: Int) {
        if (index !in pages.indices) return
        pages.forEachIndexed { pageIndex, page ->
            page.view.visibility = if (pageIndex == index) View.VISIBLE else View.GONE
        }
        selectedIndex = index
        updateNavigation()
        pages[index].onShow()
    }

    private fun updateNavigation() {
        val active = Ui.attrColor(this, R.attr.akColorPrimary)
        val inactive = Ui.attrColor(this, R.attr.akColorTextSecondary)
        navViews.forEachIndexed { index, nav ->
            val selected = index == selectedIndex
            val color = if (selected) active else inactive
            nav.icon.imageTintList = ColorStateList.valueOf(color)
            nav.label.setTextColor(color)
            nav.label.typeface = if (selected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            nav.container.isSelected = selected
            nav.container.contentDescription =
                "${nav.title}, tab ${index + 1} dari ${navViews.size}"
            Ui.setStateDescription(
                nav.container,
                if (selected) "Dipilih" else "Tidak dipilih"
            )        }
    }

    override fun onResume() {
        super.onResume()
        if (!store.loggedIn) {
            goToLogin()
            return
        }
        if (!firstResume && selectedIndex in pages.indices) {
            pages[selectedIndex].onShow()
        }
        firstResume = false
    }

    override fun searchJobs(query: String, category: String) {
        jobsPage.prepare(query, category)
        selectTab(1)
    }

    override fun openJobDetail(jobId: String) {
        startActivity(
            Intent(this, JobDetailActivity::class.java)
                .putExtra(JobDetailActivity.EXTRA_JOB_ID, jobId)
        )
    }

    override fun openTracking() {
        startActivity(Intent(this, ApplicationTrackingActivity::class.java))
    }

    override fun openAccessibility() {
        startActivity(Intent(this, AccessibilitySettingsActivity::class.java))
    }

    override fun openEditProfile() {
        startActivity(Intent(this, EditProfileActivity::class.java))
    }

    override fun previewCv() {
        startActivity(Intent(this, CvPreviewActivity::class.java))
    }

    override fun logout() {
        store.logout()
        goToLogin()
    }

    private fun goToLogin() {
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (selectedIndex != 0) {
            selectTab(0)
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }
}
