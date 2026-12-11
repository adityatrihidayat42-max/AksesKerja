package com.akseskerja.app.ui

import android.graphics.PorterDuff
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import com.akseskerja.app.R
import com.akseskerja.app.data.Job
import com.akseskerja.app.util.Ui

object JobViews {

    fun bind(
        view: View,
        job: Job,
        saved: Boolean,
        onOpen: () -> Unit,
        onBookmark: (ImageButton, Boolean) -> Unit
    ) {
        val context = view.context
        val avatar = view.findViewById<TextView>(R.id.jobAvatar)
        Ui.avatar(context, avatar, job.company, job.company)
        view.findViewById<TextView>(R.id.jobCompany).text = job.company
        view.findViewById<TextView>(R.id.jobLocation).text = job.location
        view.findViewById<TextView>(R.id.jobTitle).text = job.title
        view.findViewById<TextView>(R.id.jobType).text = job.type
        view.findViewById<TextView>(R.id.jobCategory).text = job.category
        view.findViewById<TextView>(R.id.jobSalary).text = job.salary
        view.findViewById<TextView>(R.id.jobPosted).text = job.posted
        view.findViewById<TextView>(R.id.jobRemote).apply {
            visibility = if (job.remote) View.VISIBLE else View.GONE
        }
        val accessRow = view.findViewById<View>(R.id.jobAccessibilityRow)
        val accessText = view.findViewById<TextView>(R.id.jobAccessibility)
        if (job.accessibility.isEmpty()) {
            accessRow.visibility = View.GONE
        } else {
            accessRow.visibility = View.VISIBLE
            accessText.text = "Ramah aksesibilitas • ${job.accessibility.size} fasilitas pendukung"
        }

        val bookmark = view.findViewById<ImageButton>(R.id.jobBookmark)
        applyBookmarkIcon(bookmark, saved)
        bookmark.setOnClickListener { onBookmark(bookmark, saved) }

        val card = view.findViewById<View>(R.id.jobCard)
        card.contentDescription =
            "${job.title} di ${job.company}, ${job.location}, ${job.salary}, ${job.type}"
        card.setOnClickListener { onOpen() }
    }

    fun applyBookmarkIcon(button: ImageButton, saved: Boolean) {
        val context = button.context
        button.setImageResource(
            if (saved) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark
        )
        val color = Ui.attrColor(
            context,
            if (saved) R.attr.akColorPrimary else R.attr.akColorTextSecondary
        )
        button.setColorFilter(color, PorterDuff.Mode.SRC_IN)
        button.contentDescription = if (saved) {
            "Hapus lowongan dari tersimpan"
        } else {
            "Simpan lowongan"
        }
        button.imageTintList = android.content.res.ColorStateList.valueOf(color)
    }

    fun tagView(context: android.content.Context, text: String): TextView {
        val view = TextView(context)
        view.text = text
        view.textSize = 11f
        view.setTextColor(Ui.attrColor(context, R.attr.akColorTextSecondary))
        view.background = Ui.attrDrawable(context, R.attr.akChipBackground)
        val horizontal = Ui.dp(context, 8)
        val vertical = Ui.dp(context, 3)
        view.setPadding(horizontal, vertical, horizontal, vertical)
        view.setTextColor(Ui.attrColor(context, R.attr.akColorTextSecondary))
        view.backgroundTintList = null
        return view
    }
}
