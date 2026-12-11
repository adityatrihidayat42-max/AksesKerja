package com.akseskerja.app.ai

import com.akseskerja.app.data.ApplicationStatus
import com.akseskerja.app.data.Job
import com.akseskerja.app.data.JobApplication
import com.akseskerja.app.data.UserProfile

interface AssistantEngine {
    fun greeting(name: String): String
    fun suggestions(): List<String>
    fun respond(input: String, profile: UserProfile, jobs: List<Job>, applications: List<JobApplication>): String
}

class LocalAiEngine : AssistantEngine {

    override fun greeting(name: String): String {
        val callName = name.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        return "Halo ${if (callName.isBlank()) "Sahabat AksesKerja" else callName}! 👋\n\n" +
            "Saya asisten karier AksesKerja. Saat ini saya berjalan dalam mode simulasi lokal, " +
            "jadi jawaban saya dibuat dari panduan yang tersedia di aplikasi.\n\n" +
            "Saya bisa membantu:\n" +
            "• Mencari lowongan yang sesuai\n" +
            "• Tips menyusun CV\n" +
            "• Persiapan wawancara\n" +
            "• Info lowongan ramah disabilitas\n\n" +
            "Apa yang ingin kamu tanyakan?"
    }

    override fun suggestions(): List<String> = listOf(
        "Rekomendasi lowongan untuk saya",
        "Bantu saya membuat CV",
        "Tips menghadapi wawancara",
        "Lowongan ramah disabilitas",
        "Bagaimana status lamaran saya?"
    )

    override fun respond(
        input: String,
        profile: UserProfile,
        jobs: List<Job>,
        applications: List<JobApplication>
    ): String {
        val text = input.lowercase()
        return when {
            text.contains("halo") || text.contains("hai") || text.contains("hello") ||
                text == "hi" || text.contains("selamat pagi") || text.contains("selamat siang") ->
                greeting(profile.name)

            text.contains("terima kasih") || text.contains("makasih") ->
                "Sama-sama! Senang bisa membantu. Jika kamu ingin, saya bisa bantu " +
                    "mencari lowongan, menyusun CV, atau menyiapkan wawancara. Semangat!"

            text.contains("status") || text.contains("lamaran") || text.contains("aplikasi") ->
                applicationSummary(applications)

            text.contains("wawancara") || text.contains("interview") ->
                interviewTips()

            text.contains("cv") || text.contains("curriculum") || text.contains("resume") ||
                text.contains("riwayat hidup") ->
                cvTips(profile)

            text.contains("surat") || text.contains("cover letter") || text.contains("motivation") ->
                coverLetterTips()

            text.contains("gaji") || text.contains("upah") || text.contains("negosiasi") ->
                salaryTips()

            text.contains("disabilitas") || text.contains("akses") || text.contains("inklusi") ||
                text.contains("kursi roda") || text.contains("tuli") || text.contains("netra") ->
                accessibilityAdvice(jobs)

            text.contains("lowongan") || text.contains("kerja") || text.contains("rekomendasi") ||
                text.contains("cari") || text.contains("posisi") || text.contains("loker") ->
                recommendJobs(text, profile, jobs, applications)

            text.contains("skill") || text.contains("keahlian") || text.contains("kursus") ||
                text.contains("sertifikat") || text.contains("belajar") ->
                skillTips()

            else -> fallback()
        }
    }

    private fun applicationSummary(applications: List<JobApplication>): String {
        if (applications.isEmpty()) {
            return "Belum ada lamaran yang tercatat. Kamu bisa mulai melamar dari tab Lowongan. " +
                "Setelah melamar, status akan muncul di halaman Lamaran Saya pada menu Profil."
        }
        val lines = applications.take(5).joinToString("\n") {
            "• ${it.jobTitle} — ${it.company}\n  Status: ${it.status.label} (dilamar ${it.appliedAt})"
        }
        val waiting = applications.count {
            it.status != ApplicationStatus.DITERIMA && it.status != ApplicationStatus.DITOLAK
        }
        return "Berikut ringkasan lamaranmu:\n\n$lines\n\n" +
            "$waiting lamaran masih dalam proses. Buka Profil → Riwayat Lamaran untuk melihat " +
            "timeline lengkap dan memperbarui status."
    }

    private fun interviewTips(): String = """
        Berikut persiapan wawancara yang bisa kamu lakukan:

        1. Pelajari perusahaan dan posisi yang dilamar.
        2. Siapkan cerita pengalaman dengan metode STAR (Situasi, Tugas, Aksi, Hasil).
        3. Latih jawaban untuk pertanyaan umum: "Ceritakan tentang diri Anda", "Kelebihan dan kekurangan", "Mengapa ingin bekerja di sini?"
        4. Siapkan pertanyaan untuk pewawancara, misalnya tentang budaya kerja dan dukungan aksesibilitas.
        5. Sampaikan kebutuhan aksesibilitas lebih awal jika diperlukan, misalnya juru bahasa isyarat atau akses gedung.
        6. Istirahat cukup dan bergabung 10 menit lebih awal untuk wawancara daring.

        Ingin berlatih? Tulis pertanyaan wawancara dan saya bantu susun kerangka jawabannya. (Simulasi lokal)
    """.trimIndent()

    private fun cvTips(profile: UserProfile): String {
        val name = profile.name.ifBlank { "Namamu" }
        return """
            Panduan singkat menyusun CV yang kuat:

            • Gunakan data terbaru: nama, email, telepon, dan domisili.
            • Tulis ringkasan 2–3 kalimat tentang keahlian dan tujuan karier.
            • Urutkan pengalaman dari yang terbaru, lengkap dengan hasil yang terukur.
            • Cantumkan pendidikan, keahlian, dan sertifikasi yang relevan.
            • Gunakan kata kerja aksi: "mengelola", "meningkatkan", "menyusun".
            • Pastikan format sederhana dan mudah dibaca pembaca layar.
            • Simpan sebagai PDF agar tata letak tidak berubah.

            Contoh ringkasan untuk $name:
            "Profesional administrasi yang teliti dengan pengalaman 2 tahun di layanan pelanggan. Terbiasa menggunakan aplikasi digital dan bekerja dalam tim."

            Buka tab CV untuk mengisi formulir dan melihat pratinjau CV-mu.
        """.trimIndent()
    }

    private fun coverLetterTips(): String = """
        Kerangka surat lamaran yang efektif:

        1. Pembuka: sebutkan posisi yang dilamar dan sumber informasi lowongan.
        2. Paragraf kedua: jelaskan pengalaman dan keahlian yang relevan dengan posisi.
        3. Paragraf ketiga: tunjukkan motivasi dan nilai yang bisa kamu berikan.
        4. Penutup: sampaikan kesiapan wawancara dan terima kasih.
        5. Jaga panjangnya 1 halaman, gunakan bahasa formal namun hangat.
        6. Jika relevan, sebutkan kebutuhan aksesibilitas agar perusahaan dapat menyiapkan dukungan.

        Aku bisa bantu menyusun kerangka berdasarkan lowongan tertentu—sebutkan posisinya. (Simulasi lokal)
    """.trimIndent()

    private fun salaryTips(): String = """
        Tips negosiasi gaji:

        • Cari tahu kisaran gaji untuk posisi serupa di kotamu.
        • Tentukan angka ideal dan batas minimum yang dapat diterima.
        • Tekankan nilai dan hasil kerjamu, bukan hanya kebutuhan pribadi.
        • Tanyakan juga tunjangan lain: BPJS, transportasi, kerja fleksibel, dan dukungan aksesibilitas.
        • Jangan ragu meminta waktu untuk mempertimbangkan tawaran.
        • Sampaikan negosiasi dengan sopan dan profesional.

        Ingat: gaji pada lowongan di aplikasi ini adalah data dummy untuk keperluan prototipe.
    """.trimIndent()

    private fun accessibilityAdvice(jobs: List<Job>): String {
        val friendly = jobs.filter { it.accessibility.size >= 4 }.take(3)
        val list = friendly.joinToString("\n") {
            "• ${it.title} — ${it.company} (${it.location})"
        }
        return """
            AksesKerja berkomitmen pada kesempatan kerja untuk semua.

            Yang bisa kamu lakukan:
            • Buka detail lowongan dan baca bagian "Aksesibilitas tempat kerja".
            • Gunakan filter lokasi, jenis pekerjaan, dan gaji di tab Lowongan.
            • Aktifkan ukuran teks lebih besar atau kontras tinggi di Profil → Pengaturan Aksesibilitas.
            • Sampaikan kebutuhan akomodasi saat melamar atau sebelum wawancara. Perusahaan yang baik akan menindaklanjuti.

            Contoh lowongan dengan informasi aksesibilitas lengkap:
            $list

            Kamu berhak mendapatkan lingkungan kerja yang aman dan inklusif. (Simulasi lokal)
        """.trimIndent()
    }

    private fun recommendJobs(
        text: String,
        profile: UserProfile,
        jobs: List<Job>,
        applications: List<JobApplication>
    ): String {
        val appliedIds = applications.map { it.jobId }.toSet()
        val category = when {
            text.contains("admin") || text.contains("data") -> "Administrasi"
            text.contains("desain") || text.contains("ui") || text.contains("ux") -> "Kreatif & Desain"
            text.contains("android") || text.contains("program") || text.contains("it") ||
                text.contains("developer") -> "Teknologi & IT"
            text.contains("ajar") || text.contains("guru") || text.contains("pendidikan") -> "Pendidikan"
            text.contains("cs") || text.contains("pelanggan") || text.contains("layanan") -> "Layanan Pelanggan"
            text.contains("keuangan") || text.contains("akuntan") -> "Keuangan"
            text.contains("marketing") || text.contains("jual") -> "Penjualan"
            else -> when {
                profile.summary.contains("admin", ignoreCase = true) -> "Administrasi"
                profile.summary.contains("layanan", ignoreCase = true) -> "Layanan Pelanggan"
                else -> null
            }
        }
        var candidates = jobs.filter { category == null || it.category == category }
        val notApplied = candidates.filter { !appliedIds.contains(it.id) }
        if (notApplied.isNotEmpty()) candidates = notApplied
        val picks = candidates.sortedByDescending { it.accessibility.size }.take(3)
        if (picks.isEmpty()) {
            return "Belum ada lowongan yang cocok dengan kata kunci itu. Coba kata kunci lain " +
                "seperti administrasi, desain, atau teknologi, atau buka tab Lowongan untuk melihat semua."
        }
        val list = picks.mapIndexed { index, job ->
            "${index + 1}. ${job.title} — ${job.company}\n" +
                "   ${job.location} • ${job.type} • ${job.salary}\n" +
                "   Aksesibilitas: ${job.accessibility.firstOrNull() ?: "Lihat detail lowongan"}"
        }.joinToString("\n\n")
        return "Berikut rekomendasi lowongan untukmu:\n\n$list\n\n" +
            "Buka tab Lowongan untuk membaca detail dan melamar. Rekomendasi ini dibuat dari " +
            "data lokal aplikasi, bukan dari layanan AI eksternal."
    }

    private fun skillTips(): String = """
        Meningkatkan keahlian bisa dimulai dari langkah kecil:

        • Tentukan satu keahlian yang paling dibutuhkan di lowongan incaran.
        • Manfaatkan kursus gratis: platform pembelajaran daring, YouTube, atau program pemerintah.
        • Praktikkan dengan proyek kecil dan dokumentasikan hasilnya.
        • Tambahkan keahlian baru ke CV beserta bukti proyek.
        • Sertifikasi bisa membantu, tetapi portofolio sering lebih meyakinkan.

        Keahlian yang banyak dicari: komunikasi, Microsoft Office, desain dasar, pemasaran digital, dan dasar pemrograman. (Simulasi lokal)
    """.trimIndent()

    private fun fallback(): String = """
        Aku belum menemukan jawaban yang tepat untuk pertanyaan itu.

        Aku bisa membantu topik berikut:
        • "Rekomendasi lowongan untuk saya"
        • "Bantu saya membuat CV"
        • "Tips wawancara kerja"
        • "Lowongan ramah disabilitas"
        • "Bagaimana status lamaran saya?"
        • "Tips negosiasi gaji"

        Ketik salah satu topik di atas atau buka tab Lowongan untuk mencari pekerjaan. (Simulasi lokal)
    """.trimIndent()
}
