package com.akseskerja.app

import android.content.Context
import android.graphics.Typeface
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintManager
import android.text.Html
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.akseskerja.app.base.BaseActivity
import com.akseskerja.app.data.Cv
import com.akseskerja.app.repository.CvRepository
import com.akseskerja.app.util.Ui
import java.util.Locale

class CvPreviewActivity : BaseActivity() {

    private val repository by lazy { CvRepository(store) }
    private lateinit var cv: Cv
    private var printWebView: WebView? = null
    private var printTriggered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cv_preview)
        cv = repository.load().let { stored ->
            if (stored.hasContent) {
                stored
            } else {
                stored.copy(
                    fullName = store.profile().name,
                    email = store.profile().email,
                    phone = store.profile().phone,
                    address = store.profile().address,
                    summary = store.profile().summary
                )
            }
        }
        findViewById<ImageButton>(R.id.previewBack).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.printCv).setOnClickListener { exportPdf() }
        render()
    }

    override fun onDestroy() {
        printWebView?.destroy()
        printWebView = null
        super.onDestroy()
    }

    private fun render() {
        val container = findViewById<LinearLayout>(R.id.cvPaperContent)
        container.removeAllViews()

        if (!cv.hasContent) {
            container.addView(body("CV masih kosong. Lengkapi formulir CV terlebih dahulu.").apply {
                setTextColor(GRAY)
                gravity = android.view.Gravity.CENTER
                setPadding(Ui.dp(this@CvPreviewActivity, 24), Ui.dp(this@CvPreviewActivity, 60), Ui.dp(this@CvPreviewActivity, 24), Ui.dp(this@CvPreviewActivity, 60))
            })
            return
        }

        container.addView(name(cv.fullName.ifBlank { "Nama Lengkap" }))
        if (cv.headline.isNotBlank()) {
            container.addView(headline(cv.headline))
        }
        val contact = listOf(cv.email, cv.phone, cv.address)
            .filter { it.isNotBlank() }
            .joinToString("  •  ")
        if (contact.isNotBlank()) {
            container.addView(contactText(contact))
        }
        container.addView(divider())

        if (cv.summary.isNotBlank()) {
            addSection(container, "Ringkasan Profil", listOf(cv.summary))
        }
        if (cv.education.isNotEmpty()) {
            addSectionTitle(container, "Pendidikan")
            cv.education.forEach { item ->
                container.addView(entryTitle(item.school.ifBlank { "Pendidikan" }))
                container.addView(entryMeta(
                    listOf(item.major, item.year).filter { it.isNotBlank() }.joinToString(" • ")
                ))
            }
            addSpacer(container)
        }
        if (cv.experience.isNotEmpty()) {
            addSectionTitle(container, "Pengalaman Kerja")
            cv.experience.forEach { item ->
                container.addView(entryTitle(item.role.ifBlank { "Pengalaman" }))
                container.addView(entryMeta(
                    listOf(item.company, item.period).filter { it.isNotBlank() }.joinToString(" • ")
                ))
                if (item.description.isNotBlank()) {
                    container.addView(body(item.description).apply {
                        setPadding(0, Ui.dp(this@CvPreviewActivity, 3), 0, Ui.dp(this@CvPreviewActivity, 8))
                    })
                }
            }
            addSpacer(container)
        }
        if (cv.skills.isNotEmpty()) {
            addSection(container, "Keahlian", listOf(cv.skills.joinToString(" • ")))
        }
        if (cv.certifications.isNotEmpty()) {
            addSectionTitle(container, "Sertifikasi")
            cv.certifications.forEach { certification ->
                container.addView(body("•  $certification"))
            }
        }
    }

    private fun addSection(container: LinearLayout, title: String, paragraphs: List<String>) {
        addSectionTitle(container, title)
        paragraphs.forEach { paragraph ->
            container.addView(body(paragraph))
        }
        addSpacer(container)
    }

    private fun addSectionTitle(container: LinearLayout, title: String) {
        val view = TextView(this)
        view.text = title.uppercase(Locale("id", "ID"))
        view.textSize = 11f
        view.typeface = Typeface.DEFAULT_BOLD
        view.letterSpacing = 0.08f
        view.setTextColor(BLUE)
        view.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 5))
        container.addView(view)
    }

    private fun addSpacer(container: LinearLayout) {
        val spacer = View(this)
        spacer.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            Ui.dp(this, 6)
        )
        container.addView(spacer)
    }

    private fun name(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 23f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(DARK)
    }

    private fun headline(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 13f
        setTextColor(BLUE)
        setPadding(0, Ui.dp(this@CvPreviewActivity, 2), 0, 0)
    }

    private fun contactText(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 11f
        setTextColor(GRAY)
        setPadding(0, Ui.dp(this@CvPreviewActivity, 5), 0, 0)
    }

    private fun entryTitle(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 13f
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(DARK)
        setPadding(0, Ui.dp(this@CvPreviewActivity, 3), 0, 0)
    }

    private fun entryMeta(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 11.5f
        setTextColor(GRAY)
        setPadding(0, Ui.dp(this@CvPreviewActivity, 1), 0, Ui.dp(this@CvPreviewActivity, 3))
    }

    private fun body(value: String): TextView = TextView(this).apply {
        text = value
        textSize = 12.5f
        setTextColor(DARK)
        setLineSpacing(Ui.dp(this@CvPreviewActivity, 3).toFloat(), 1f)
    }

    private fun divider(): View = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            Ui.dp(this@CvPreviewActivity, 1)
        ).apply {
            topMargin = Ui.dp(this@CvPreviewActivity, 10)
            bottomMargin = Ui.dp(this@CvPreviewActivity, 2)
        }
        setBackgroundColor(BORDER)
    }

    private fun exportPdf() {
        if (!cv.hasContent) {
            Ui.toast(this, "Lengkapi CV terlebih dahulu sebelum diekspor.")
            return
        }
        val manager = getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (manager == null) {
            Ui.toast(this, "Fitur cetak tidak tersedia di perangkat ini.")
            return
        }
        printTriggered = false
        val webView = printWebView ?: buildPrintWebView(manager).also { printWebView = it }
        webView.loadDataWithBaseURL(null, buildHtml(), "text/html", "UTF-8", null)
        Ui.toast(this, "Menyiapkan dokumen. Pilih \"Simpan sebagai PDF\" pada dialog cetak.")
    }

    private fun buildPrintWebView(manager: PrintManager): WebView {
        val webView = WebView(this)
        webView.settings.javaScriptEnabled = false
        webView.settings.allowFileAccess = false
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (printTriggered || view == null) return
                printTriggered = true
                try {
                    val jobName = "CV-${cv.fullName.ifBlank { "AksesKerja" }.replace(" ", "-")}"
                    manager.print(
                        jobName,
                        view.createPrintDocumentAdapter(jobName),
                        PrintAttributes.Builder()
                            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                            .build()
                    )
                } catch (error: Exception) {
                    Ui.toast(this@CvPreviewActivity, "Gagal membuka dialog cetak.")
                }
            }
        }
        val host = FrameLayout(this)
        host.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        (findViewById<ViewGroup>(android.R.id.content))?.addView(
            host,
            ViewGroup.LayoutParams(1, 1)
        )
        return webView
    }

    private fun buildHtml(): String {
        fun escape(value: String): String = Html.escapeHtml(value)
        val section = StringBuilder()
        if (cv.summary.isNotBlank()) {
            section.append("<h2>Ringkasan Profil</h2><p>${escape(cv.summary)}</p>")
        }
        if (cv.education.isNotEmpty()) {
            section.append("<h2>Pendidikan</h2>")
            cv.education.forEach { item ->
                section.append("<p><span class=\"strong\">${escape(item.school)}</span><br>")
                section.append("<span class=\"meta\">")
                section.append(escape(listOf(item.major, item.year).filter { it.isNotBlank() }.joinToString(" • ")))
                section.append("</span></p>")
            }
        }
        if (cv.experience.isNotEmpty()) {
            section.append("<h2>Pengalaman Kerja</h2>")
            cv.experience.forEach { item ->
                section.append("<p><span class=\"strong\">${escape(item.role)}</span><br>")
                section.append("<span class=\"meta\">")
                section.append(escape(listOf(item.company, item.period).filter { it.isNotBlank() }.joinToString(" • ")))
                section.append("</span>")
                if (item.description.isNotBlank()) {
                    section.append("<br>${escape(item.description)}")
                }
                section.append("</p>")
            }
        }
        if (cv.skills.isNotEmpty()) {
            section.append("<h2>Keahlian</h2><p>${escape(cv.skills.joinToString(" • "))}</p>")
        }
        if (cv.certifications.isNotEmpty()) {
            section.append("<h2>Sertifikasi</h2><ul>")
            cv.certifications.forEach { certification ->
                section.append("<li>${escape(certification)}</li>")
            }
            section.append("</ul>")
        }
        val contact = listOf(cv.email, cv.phone, cv.address)
            .filter { it.isNotBlank() }
            .joinToString("  •  ")
        return """
            <!DOCTYPE html>
            <html lang="id"><head><meta charset="utf-8">
            <style>
                @page { size: A4; margin: 18mm; }
                body { font-family: Arial, Helvetica, sans-serif; color: #172B4D; font-size: 11pt; line-height: 1.45; margin: 0; }
                h1 { font-size: 22pt; margin: 0 0 2pt 0; }
                .headline { color: #1769AA; font-size: 12.5pt; margin: 0 0 4pt 0; }
                .contact { color: #5E6C84; font-size: 9.5pt; margin: 0 0 10pt 0; }
                h2 { font-size: 10.5pt; text-transform: uppercase; letter-spacing: 0.8pt; color: #1769AA; border-bottom: 1px solid #E3E9F2; padding-bottom: 3pt; margin: 14pt 0 6pt 0; }
                p { margin: 0 0 6pt 0; }
                .strong { font-weight: bold; }
                .meta { color: #5E6C84; font-size: 9.5pt; }
                ul { margin: 0 0 6pt 14pt; padding: 0; }
                li { margin: 0 0 3pt 0; }
            </style></head>
            <body>
                <h1>${escape(cv.fullName)}</h1>
                ${if (cv.headline.isNotBlank()) "<p class=\"headline\">${escape(cv.headline)}</p>" else ""}
                ${if (contact.isNotBlank()) "<p class=\"contact\">${escape(contact)}</p>" else ""}
                $section
            </body></html>
        """.trimIndent()
    }

    companion object {
        private const val DARK = 0xFF172B4D.toInt()
        private const val GRAY = 0xFF5E6C84.toInt()
        private const val BLUE = 0xFF1769AA.toInt()
        private const val BORDER = 0xFFE3E9F2.toInt()
    }
}
