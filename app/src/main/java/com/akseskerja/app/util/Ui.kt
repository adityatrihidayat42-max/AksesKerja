package com.akseskerja.app.util

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.util.TypedValue
import android.view.View
import android.view.WindowInsets
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.akseskerja.app.R
import com.akseskerja.app.data.ApplicationStatus
import java.util.Locale

object Ui {

    fun dp(context: Context, value: Number): Int =
        (value.toFloat() * context.resources.displayMetrics.density).toInt()

    fun attrColor(context: Context, attr: Int): Int {
        val typed = TypedValue()
        return if (context.theme.resolveAttribute(attr, typed, true)) {
            if (typed.resourceId != 0) {
                if (Build.VERSION.SDK_INT >= 23) {
                    context.resources.getColor(typed.resourceId, context.theme)
                } else {
                    @Suppress("DEPRECATION")
                    context.resources.getColor(typed.resourceId)
                }
            } else {
                typed.data
            }
        } else {
            Color.parseColor("#1769AA")
        }
    }

    fun attrDrawable(context: Context, attr: Int): Drawable? {
        val typed = TypedValue()
        if (!context.theme.resolveAttribute(attr, typed, true)) return null
        return when {
            typed.resourceId != 0 -> context.getDrawable(typed.resourceId)
            else -> null
        }
    }

    fun toast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }

    fun chip(context: Context, text: String, selected: Boolean, onClick: () -> Unit): TextView {
        val view = TextView(context)
        val horizontal = dp(context, 15)
        val vertical = dp(context, 9)
        view.setPadding(horizontal, vertical, horizontal, vertical)
        view.text = text
        view.textSize = 13f
        view.gravity = android.view.Gravity.CENTER
        view.minHeight = dp(context, 38)
        view.isClickable = true
        view.isFocusable = true
        view.contentDescription = text
        applyChipState(context, view, selected)
        view.setOnClickListener { onClick() }
        return view
    }

    fun applyChipState(context: Context, view: TextView, selected: Boolean) {
        view.background = attrDrawable(
            context,
            if (selected) R.attr.akSelectedChipBackground else R.attr.akChipBackground
        )
        view.setTextColor(
            attrColor(
                context,
                if (selected) R.attr.akColorOnPrimary else R.attr.akColorTextPrimary
            )
        )
        view.isSelected = selected
        setStateDescription(view, if (selected) "Dipilih" else "Tidak dipilih")
    }

    fun setStateDescription(view: View, value: String) {
        if (Build.VERSION.SDK_INT >= 30) {
            view.stateDescription = value
        }
    }

    fun bulletList(container: LinearLayout, items: List<String>) {
        val context = container.context
        container.removeAllViews()
        items.forEach { item ->
            val view = TextView(context)
            view.text = "•  $item"
            view.setTextColor(attrColor(context, R.attr.akColorTextSecondary))
            view.textSize = 14f
            view.setLineSpacing(dp(context, 3).toFloat(), 1f)
            view.setPadding(0, 0, 0, dp(context, 7))
            container.addView(view)
        }
    }

    fun statusPill(context: Context, status: ApplicationStatus): TextView {
        val view = TextView(context)
        val horizontal = dp(context, 10)
        val vertical = dp(context, 4)
        view.setPadding(horizontal, vertical, horizontal, vertical)
        view.textSize = 12f
        applyStatusPill(context, view, status)
        return view
    }

    fun applyStatusPill(context: Context, view: TextView, status: ApplicationStatus) {
        val (strongAttr, softAttr) = statusColors(status)
        val strong = attrColor(context, strongAttr)
        val soft = attrColor(context, softAttr)
        val background = GradientDrawable().apply {
            cornerRadius = dp(context, 20).toFloat()
            setColor(soft)
            setStroke(dp(context, 1), strong)
        }
        view.background = background
        view.setTextColor(strong)
        view.text = status.label
        view.contentDescription = "Status lamaran: ${status.label}"
    }

    fun statusColors(status: ApplicationStatus): Pair<Int, Int> = when (status) {
        ApplicationStatus.TERKIRIM -> R.attr.akColorPrimary to R.attr.akColorPrimarySoft
        ApplicationStatus.DITINJAU -> R.attr.akColorPrimaryDark to R.attr.akColorPrimarySoft
        ApplicationStatus.SELEKSI -> R.attr.akColorPurple to R.attr.akColorPurpleSoft
        ApplicationStatus.WAWANCARA -> R.attr.akColorWarning to R.attr.akColorWarningSoft
        ApplicationStatus.DITERIMA -> R.attr.akColorSuccess to R.attr.akColorSuccessSoft
        ApplicationStatus.DITOLAK -> R.attr.akColorDanger to R.attr.akColorDangerSoft
    }

    fun avatar(context: Context, view: TextView, name: String, seed: String) {
        val palette = intArrayOf(
            R.color.ak_blue,
            R.color.ak_blue_dark,
            R.color.ak_purple,
            R.color.ak_success,
            R.color.ak_warning
        )
        val color = context.getColor(palette[Math.abs(seed.hashCode()) % palette.size])
        val background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
        view.background = background
        view.setTextColor(Color.WHITE)
        view.text = Formats.initials(name)
        view.gravity = android.view.Gravity.CENTER
        view.contentDescription = "Inisial $name"
        view.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
    }

    fun confirm(
        context: Context,
        title: String,
        message: String,
        positive: String,
        onConfirm: () -> Unit
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setNegativeButton("Batal", null)
            .setPositiveButton(positive) { dialog, _ ->
                dialog.dismiss()
                onConfirm()
            }
            .show()
    }

    fun openAccessibilitySettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (error: Exception) {
            toast(context, "Pengaturan aksesibilitas tidak dapat dibuka di perangkat ini.")
        }
    }

    fun setMargins(view: View, left: Int, top: Int, right: Int, bottom: Int) {
        val params = view.layoutParams as? android.view.ViewGroup.MarginLayoutParams ?: return
        params.setMargins(left, top, right, bottom)
        view.layoutParams = params
    }

    fun applySystemInsets(activity: Activity, view: View) {
        if (Build.VERSION.SDK_INT < 30) return
        val baseLeft = view.paddingLeft
        val baseTop = view.paddingTop
        val baseRight = view.paddingRight
        val baseBottom = view.paddingBottom
        view.setOnApplyWindowInsetsListener { target, insets ->
            val bars = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
            )
            val ime = insets.getInsets(WindowInsets.Type.ime())
            target.setPadding(
                baseLeft + bars.left,
                baseTop + bars.top,
                baseRight + bars.right,
                baseBottom + maxOf(bars.bottom, ime.bottom)
            )
            insets
        }
        view.requestApplyInsets()
    }

    fun formatNumber(value: Int): String = String.format(Locale("id", "ID"), "%,d", value)
}
