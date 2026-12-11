package com.akseskerja.app.ui

import android.view.View

interface MainPage {
    val view: View
    fun onShow()
}

interface MainNavigator {
    fun selectTab(index: Int)
    fun searchJobs(query: String = "", category: String = "Semua kategori")
    fun openJobDetail(jobId: String)
    fun openTracking()
    fun openAccessibility()
    fun openEditProfile()
    fun previewCv()
    fun logout()
}
