package com.akseskerja.app

import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.util.Ui
import kotlin.math.roundToInt

class AccessibilitySettingsActivity : BaseActivity() {

    private lateinit var fontSeek: SeekBar
    private lateinit var fontValue: TextView
    private lateinit var textPreview: TextView
    private lateinit var contrastSwitch: Switch
    private lateinit var reduceMotionSwitch: Switch
    private var baselineScale = 1f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_accessibility)
        baselineScale = store.fontScale

        fontSeek = findViewById(R.id.fontSeek)
        fontValue = findViewById(R.id.fontValue)
        textPreview = findViewById(R.id.textPreview)
        contrastSwitch = findViewById(R.id.contrastSwitch)
        reduceMotionSwitch = findViewById(R.id.reduceMotionSwitch)

        findViewById<ImageButton>(R.id.accessibilityBack).setOnClickListener { finish() }
        findViewById<Button>(R.id.talkbackButton).setOnClickListener {
            Ui.openAccessibilitySettings(this)
        }

        fontSeek.progress = scaleToProgress(store.fontScale)
        contrastSwitch.isChecked = store.highContrast
        reduceMotionSwitch.isChecked = store.reduceMotion
        updateTextPreview(fontSeek.progress)

        fontSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateTextPreview(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit

            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })

        findViewById<Button>(R.id.saveAccessibility).setOnClickListener { save() }
        findViewById<TextView>(R.id.resetAccessibility).setOnClickListener { reset() }
    }

    private fun scaleToProgress(scale: Float): Int =
        ((scale - LocalStore.MIN_SCALE) * 100f).roundToInt().coerceIn(0, 75)

    private fun progressToScale(progress: Int): Float =
        (LocalStore.MIN_SCALE + progress / 100f)
            .coerceIn(LocalStore.MIN_SCALE, LocalStore.MAX_SCALE)

    private fun updateTextPreview(progress: Int) {
        val scale = progressToScale(progress)
        fontValue.text = "${(scale * 100f).roundToInt()}%"
        val relative = if (baselineScale > 0f) scale / baselineScale else 1f
        textPreview.textSize = 16f * relative
    }

    private fun save() {
        store.fontScale = progressToScale(fontSeek.progress)
        store.highContrast = contrastSwitch.isChecked
        store.reduceMotion = reduceMotionSwitch.isChecked
        Ui.toast(this, "Pengaturan aksesibilitas disimpan.")
        recreate()
    }

    private fun reset() {
        store.fontScale = 1f
        store.highContrast = false
        store.reduceMotion = false
        Ui.toast(this, "Pengaturan aksesibilitas dikembalikan ke awal.")
        recreate()
    }
}
