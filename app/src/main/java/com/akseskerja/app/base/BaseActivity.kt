package com.akseskerja.app.base

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.ViewGroup
import com.akseskerja.app.R
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.util.Ui

abstract class BaseActivity : Activity() {

    protected lateinit var store: LocalStore

    private var appliedFontScale = 1f
    private var appliedContrast = false

    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences(LocalStore.PREFS, Context.MODE_PRIVATE)
        val appScale = prefs.getFloat(LocalStore.KEY_FONT_SCALE, 1f)
            .coerceIn(LocalStore.MIN_SCALE, LocalStore.MAX_SCALE)
        val configuration = Configuration(newBase.resources.configuration)
        val systemScale = configuration.fontScale.takeIf { it > 0f } ?: 1f
        configuration.fontScale = (systemScale * appScale).coerceIn(0.85f, 2.0f)
        super.attachBaseContext(newBase.createConfigurationContext(configuration))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        store = LocalStore(this)
        appliedFontScale = store.fontScale
        appliedContrast = store.highContrast
        setTheme(if (appliedContrast) R.style.AppTheme_HighContrast else R.style.AppTheme)
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = Color.TRANSPARENT
            window.isNavigationBarContrastEnforced = false
        }
    }

    override fun onContentChanged() {
        super.onContentChanged()
        val content = findViewById<ViewGroup>(android.R.id.content)
        if (content != null && content.childCount > 0) {
            Ui.applySystemInsets(this, content.getChildAt(0))
        }
    }

    override fun onResume() {
        super.onResume()
        if (store.fontScale != appliedFontScale || store.highContrast != appliedContrast) {
            recreate()
        }
    }
}
