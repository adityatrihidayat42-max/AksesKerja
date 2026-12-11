package com.akseskerja.app.ui.pages

import android.app.Activity
import android.app.AlertDialog
import android.content.DialogInterface
import android.graphics.Typeface
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import com.akseskerja.app.R
import com.akseskerja.app.data.Cv
import com.akseskerja.app.data.Education
import com.akseskerja.app.data.Experience
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.repository.CvRepository
import com.akseskerja.app.ui.MainNavigator
import com.akseskerja.app.ui.MainPage
import com.akseskerja.app.util.Ui

class CvPage(
    private val activity: Activity,
    private val store: LocalStore,
    private val navigator: MainNavigator
) : MainPage {

    override val view: View =
        LayoutInflater.from(activity).inflate(R.layout.page_cv, null, false)

    private val cvRepository = CvRepository(store)
    private val education = mutableListOf<Education>()
    private val experience = mutableListOf<Experience>()
    private val inflater = LayoutInflater.from(activity)

    private val fields = mutableListOf<EditText>()

    init {
        val cv = cvRepository.load()
        education.addAll(cv.education)
        experience.addAll(cv.experience)

        bindText(R.id.cvName, cv.fullName)
        bindText(R.id.cvHeadline, cv.headline)
        bindText(R.id.cvEmail, cv.email)
        bindText(R.id.cvPhone, cv.phone)
        bindText(R.id.cvAddress, cv.address)
        bindText(R.id.cvSummary, cv.summary)
        bindText(R.id.cvSkills, cv.skills.joinToString(", "))
        bindText(R.id.cvCerts, cv.certifications.joinToString(", "))

        renderEducation()
        renderExperience()
        setupListeners()
        updateCompletion()
    }

    override fun onShow() {
        updateCompletion()
    }

    private fun bindText(id: Int, value: String) {
        val field = view.findViewById<EditText>(id)
        field.setText(value)
        fields.add(field)
    }

    private fun setupListeners() {
        fields.forEach { field ->
            field.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) = updateCompletion()
            })
        }

        view.findViewById<View>(R.id.addEducation).setOnClickListener {
            showEntryDialog(
                "Tambah pendidikan",
                listOf(
                    "Nama sekolah / kampus" to "Contoh: SMK Negeri 1 Jakarta",
                    "Jurusan / program" to "Contoh: Administrasi Perkantoran",
                    "Tahun" to "Contoh: 2018 – 2021"
                )
            ) { values ->
                education.add(
                    Education(
                        school = values.getOrElse(0) { "" },
                        major = values.getOrElse(1) { "" },
                        year = values.getOrElse(2) { "" }
                    )
                )
                renderEducation()
                updateCompletion()
            }
        }

        view.findViewById<View>(R.id.addExperience).setOnClickListener {
            showEntryDialog(
                "Tambah pengalaman",
                listOf(
                    "Nama perusahaan" to "Contoh: Toko Sehatra",
                    "Posisi" to "Contoh: Staf Layanan Pelanggan",
                    "Periode" to "Contoh: 2022 – 2024",
                    "Deskripsi singkat" to "Contoh: Melayani pelanggan melalui chat"
                )
            ) { values ->
                experience.add(
                    Experience(
                        company = values.getOrElse(0) { "" },
                        role = values.getOrElse(1) { "" },
                        period = values.getOrElse(2) { "" },
                        description = values.getOrElse(3) { "" }
                    )
                )
                renderExperience()
                updateCompletion()
            }
        }

        view.findViewById<Button>(R.id.saveCv).setOnClickListener {
            if (save(showToast = true)) {
                Ui.toast(activity, "CV berhasil disimpan di perangkat ini.")
            }
        }

        view.findViewById<Button>(R.id.previewCv).setOnClickListener {
            if (save(showToast = false)) {
                navigator.previewCv()
            }
        }
    }

    private fun renderEducation() {
        val container = view.findViewById<LinearLayout>(R.id.educationContainer)
        container.removeAllViews()
        education.forEach { item ->
            val row = inflater.inflate(R.layout.item_cv_entry, container, false)
            row.findViewById<TextView>(R.id.entryTitle).text =
                item.school.ifBlank { "Pendidikan" }
            row.findViewById<TextView>(R.id.entrySubtitle).text = item.major
            row.findViewById<TextView>(R.id.entryPeriod).text = item.year
            row.findViewById<ImageButton>(R.id.entryDelete).setOnClickListener {
                education.removeAll { it.id == item.id }
                renderEducation()
                updateCompletion()
            }
            container.addView(row)
        }
        view.findViewById<View>(R.id.educationEmpty).visibility =
            if (education.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun renderExperience() {
        val container = view.findViewById<LinearLayout>(R.id.experienceContainer)
        container.removeAllViews()
        experience.forEach { item ->
            val row = inflater.inflate(R.layout.item_cv_entry, container, false)
            row.findViewById<TextView>(R.id.entryTitle).text =
                item.role.ifBlank { "Pengalaman kerja" }
            row.findViewById<TextView>(R.id.entrySubtitle).text =
                listOf(item.company, item.description)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
            row.findViewById<TextView>(R.id.entryPeriod).text = item.period
            row.findViewById<ImageButton>(R.id.entryDelete).setOnClickListener {
                experience.removeAll { it.id == item.id }
                renderExperience()
                updateCompletion()
            }
            container.addView(row)
        }
        view.findViewById<View>(R.id.experienceEmpty).visibility =
            if (experience.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showEntryDialog(
        title: String,
        fieldLabels: List<Pair<String, String>>,
        onSave: (List<String>) -> Unit
    ) {
        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Ui.dp(activity, 20), Ui.dp(activity, 4), Ui.dp(activity, 20), 0)
        }
        val inputs = mutableListOf<EditText>()
        fieldLabels.forEach { (label, hint) ->
            val labelView = TextView(activity).apply {
                text = label
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(Ui.attrColor(activity, R.attr.akColorTextPrimary))
                setPadding(0, Ui.dp(activity, 10), 0, Ui.dp(activity, 4))
            }
            val input = EditText(activity).apply {
                this.hint = hint
                textSize = 14f
                setTextColor(Ui.attrColor(activity, R.attr.akColorTextPrimary))
                setHintTextColor(Ui.attrColor(activity, R.attr.akColorTextSecondary))
                background = Ui.attrDrawable(activity, R.attr.akInputBackground)
                minHeight = Ui.dp(activity, 48)
                setPadding(Ui.dp(activity, 12), Ui.dp(activity, 10), Ui.dp(activity, 12), Ui.dp(activity, 10))
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            }
            inputs.add(input)
            container.addView(labelView)
            container.addView(input)
        }
        val scroll = ScrollView(activity).apply {
            addView(container)
            setPadding(Ui.dp(activity, 4), 0, Ui.dp(activity, 4), 0)
        }
        val dialog = AlertDialog.Builder(activity)
            .setTitle(title)
            .setView(scroll)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Tambah", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE)?.setOnClickListener {
                val values = inputs.map { it.text.toString().trim() }
                if (values.firstOrNull().isNullOrBlank()) {
                    inputs.firstOrNull()?.error = "Wajib diisi"
                    return@setOnClickListener
                }
                onSave(values)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun collect(): Cv = Cv(
        fullName = textOf(R.id.cvName),
        headline = textOf(R.id.cvHeadline),
        email = textOf(R.id.cvEmail),
        phone = textOf(R.id.cvPhone),
        address = textOf(R.id.cvAddress),
        summary = textOf(R.id.cvSummary),
        education = education.toList(),
        experience = experience.toList(),
        skills = splitList(textOf(R.id.cvSkills)),
        certifications = splitList(textOf(R.id.cvCerts))
    )

    private fun textOf(id: Int): String = view.findViewById<EditText>(id).text.toString().trim()

    private fun splitList(value: String): List<String> =
        value.split(",").map { it.trim() }.filter { it.isNotEmpty() }.distinct()

    private fun save(showToast: Boolean): Boolean {
        val cv = collect()
        if (cv.fullName.isBlank()) {
            view.findViewById<EditText>(R.id.cvName).error = "Nama lengkap wajib diisi"
            view.findViewById<EditText>(R.id.cvName).requestFocus()
            Ui.toast(activity, "Isi nama lengkap terlebih dahulu.")
            return false
        }
        if (cv.email.isBlank() || !cv.email.matches(Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
            view.findViewById<EditText>(R.id.cvEmail).error = "Email belum valid"
            view.findViewById<EditText>(R.id.cvEmail).requestFocus()
            Ui.toast(activity, "Isi email yang valid terlebih dahulu.")
            return false
        }
        cvRepository.save(cv)
        updateCompletion()
        if (showToast) {
            Ui.toast(activity, "CV tersimpan. Buka pratinjau untuk ekspor PDF.")
        }
        return true
    }

    private fun updateCompletion() {
        val cv = collect()
        val percent = cvRepository.completeness(cv)
        view.findViewById<TextView>(R.id.cvPercent).text = "$percent%"
        view.findViewById<ProgressBar>(R.id.cvProgress).progress = percent
        view.findViewById<TextView>(R.id.cvCompletionHint).text = when {
            percent >= 100 -> "CV lengkap dan siap dikirim. Pratinjau lalu ekspor ke PDF."
            percent >= 70 -> "Hampir lengkap. Tambahkan sertifikasi atau pengalaman agar lebih kuat."
            percent >= 40 -> "Tambahkan pendidikan dan pengalaman kerja."
            else -> "Lengkapi data pribadi, ringkasan, dan keahlianmu."
        }
    }
}
