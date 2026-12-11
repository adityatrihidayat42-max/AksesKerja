package com.akseskerja.app.data

object DummyData {

    val locations = listOf(
        "Semua lokasi", "Jakarta", "Bandung", "Surabaya", "Yogyakarta",
        "Semarang", "Medan", "Makassar", "Remote"
    )

    val categories = listOf(
        "Semua kategori", "Teknologi & IT", "Administrasi", "Layanan Pelanggan",
        "Kreatif & Desain", "Pendidikan", "Keuangan", "Penjualan"
    )

    val types = listOf(
        "Semua jenis", "Penuh waktu", "Paruh waktu", "Kontrak", "Magang", "Remote"
    )

    val salaryRanges = listOf(
        "Semua gaji", "< Rp 4 juta", "Rp 4 – 7 juta", "Rp 7 – 10 juta", "> Rp 10 juta"
    )

    val quickCategories = listOf(
        "Teknologi & IT", "Administrasi", "Layanan Pelanggan",
        "Kreatif & Desain", "Pendidikan", "Keuangan"
    )

    val jobs: List<Job> = listOf(
        Job(
            id = "j1",
            title = "Android Developer",
            company = "PT Nusantara Digital",
            location = "Jakarta",
            type = "Penuh waktu",
            category = "Teknologi & IT",
            salary = "Rp 8 – 12 juta / bulan",
            salaryMin = 8,
            posted = "2 hari lalu",
            description = "Kami mencari Android Developer untuk mengembangkan aplikasi layanan publik yang inklusif. Kamu akan bekerja bersama tim produk dan desain untuk menghadirkan aplikasi yang mudah digunakan oleh semua kalangan, termasuk pengguna pembaca layar.",
            requirements = listOf(
                "Minimal 2 tahun pengalaman pengembangan Android (Kotlin)",
                "Memahami Android SDK, Jetpack, dan arsitektur MVVM",
                "Terbiasa dengan Git dan code review",
                "Peduli pada aksesibilitas dan kualitas kode"
            ),
            benefits = listOf(
                "BPJS Kesehatan dan Ketenagakerjaan",
                "Tunjangan kerja jarak jauh",
                "Anggaran belajar tahunan",
                "Jam kerja fleksibel"
            ),
            accessibility = listOf(
                "Gedung dengan ramp dan lift aksesibel",
                "Toilet aksesibel di setiap lantai",
                "Lingkungan kerja inklusif dan ramah disabilitas",
                "Opsi kerja hibrida"
            ),
            tags = listOf("Kotlin", "Android", "Hybrid"),
            companyAbout = "PT Nusantara Digital membangun solusi digital untuk layanan publik dan pendidikan. Kami percaya teknologi harus dapat diakses oleh semua orang."
        ),
        Job(
            id = "j2",
            title = "Customer Service Inklusif",
            company = "Toko Sehatra",
            location = "Bandung",
            type = "Penuh waktu",
            category = "Layanan Pelanggan",
            salary = "Rp 4,5 – 5,5 juta / bulan",
            salaryMin = 4,
            posted = "1 hari lalu",
            description = "Melayani pelanggan melalui chat dan telepon dengan ramah. Posisi ini terbuka untuk penyandang disabilitas dengan dukungan pelatihan dan peralatan kerja yang disesuaikan.",
            requirements = listOf(
                "SMA/SMK sederajat",
                "Komunikasi tertulis dan lisan yang baik",
                "Mampu bekerja dalam shift",
                "Ramah, sabar, dan teliti"
            ),
            benefits = listOf(
                "Gaji pokok plus insentif",
                "Pelatihan komunikasi",
                "Asuransi kesehatan",
                "Fasilitas kerja yang disesuaikan"
            ),
            accessibility = listOf(
                "Meja kerja dapat disesuaikan",
                "Aplikasi chat dengan dukungan pembaca layar",
                "Rekan kerja dilatih tentang kesetaraan disabilitas",
                "Pintu masuk tanpa tangga"
            ),
            tags = listOf("Customer Service", "Chat", "Inklusif"),
            companyAbout = "Toko Sehatra adalah ritel produk kesehatan lokal yang menjunjung keberagaman dan inklusi di tempat kerja."
        ),
        Job(
            id = "j3",
            title = "Staf Administrasi",
            company = "PT Cahaya Logistik",
            location = "Surabaya",
            type = "Penuh waktu",
            category = "Administrasi",
            salary = "Rp 4 – 5 juta / bulan",
            salaryMin = 4,
            posted = "3 hari lalu",
            description = "Mengelola dokumen pengiriman, input data, dan korespondensi kantor. Kami menyediakan lingkungan kerja yang tenang dan ramah bagi karyawan dengan kebutuhan aksesibilitas.",
            requirements = listOf(
                "D3/S1 semua jurusan",
                "Menguasai Microsoft Office",
                "Teliti dan terorganisir",
                "Mampu bekerja dengan tenggat waktu"
            ),
            benefits = listOf(
                "BPJS Kesehatan dan Ketenagakerjaan",
                "Tunjangan transportasi",
                "Cuti tahunan",
                "Pelatihan administrasi"
            ),
            accessibility = listOf(
                "Lift dan ramp di gedung kantor",
                "Meja kerja aksesibel kursi roda",
                "Pencahayaan dan tata letak ramah disleksia",
                "Jam kerja fleksibel saat diperlukan"
            ),
            tags = listOf("Administrasi", "Input Data", "Office"),
            companyAbout = "PT Cahaya Logistik melayani distribusi barang antar kota dengan fokus pada pelayanan yang andal."
        ),
        Job(
            id = "j4",
            title = "UI/UX Designer",
            company = "Kreasi Nusantara",
            location = "Yogyakarta",
            type = "Kontrak",
            category = "Kreatif & Desain",
            salary = "Rp 6 – 8 juta / bulan",
            salaryMin = 6,
            posted = "4 hari lalu",
            description = "Merancang antarmuka aplikasi yang aksesibel dan menyenangkan. Kamu akan berkolaborasi dengan peneliti pengguna dan pengembang untuk memastikan produk dapat digunakan semua orang.",
            requirements = listOf(
                "Portofolio desain UI/UX",
                "Menguasai Figma atau alat desain serupa",
                "Memahami prinsip aksesibilitas WCAG",
                "Mampu bekerja secara remote"
            ),
            benefits = listOf(
                "Kontrak 12 bulan dengan perpanjangan",
                "Tunjangan internet",
                "Peralatan kerja disediakan",
                "Fleksibilitas jam kerja"
            ),
            accessibility = listOf(
                "Sepenuhnya dapat dikerjakan dari rumah",
                "Komunikasi tim berbasis teks",
                "Peralatan ergonomis disediakan",
                "Lingkungan kerja inklusif"
            ),
            tags = listOf("Figma", "UI/UX", "Remote"),
            remote = true,
            companyAbout = "Kreasi Nusantara adalah studio desain yang mengerjakan produk digital untuk sektor pendidikan dan kesehatan."
        ),
        Job(
            id = "j5",
            title = "Data Entry Officer (Remote)",
            company = "DataCare Indonesia",
            location = "Remote",
            type = "Remote",
            category = "Administrasi",
            salary = "Rp 3,5 – 4,5 juta / bulan",
            salaryMin = 3,
            posted = "5 hari lalu",
            description = "Memasukkan dan memverifikasi data pelanggan dari rumah. Pekerjaan ini cocok untuk kandidat yang membutuhkan fleksibilitas dan lingkungan kerja yang tenang.",
            requirements = listOf(
                "SMA/SMK sederajat",
                "Kecepatan mengetik minimal 40 kata/menit",
                "Teliti dan konsisten",
                "Memiliki laptop dan internet stabil"
            ),
            benefits = listOf(
                "Kerja dari rumah 100%",
                "Jadwal fleksibel",
                "Bonus kinerja bulanan",
                "Pelatihan daring"
            ),
            accessibility = listOf(
                "Dapat dikerjakan dengan pembaca layar",
                "Aplikasi kerja ramah keyboard",
                "Tidak diperlukan perjalanan ke kantor",
                "Dukungan rekan kerja melalui chat"
            ),
            tags = listOf("Remote", "Data Entry", "Fleksibel"),
            remote = true,
            companyAbout = "DataCare Indonesia membantu perusahaan mengelola data pelanggan secara aman dan akurat."
        ),
        Job(
            id = "j6",
            title = "Guru Bahasa Inggris",
            company = "Sanggar Cerdas",
            location = "Semarang",
            type = "Paruh waktu",
            category = "Pendidikan",
            salary = "Rp 3 – 4 juta / bulan",
            salaryMin = 3,
            posted = "6 hari lalu",
            description = "Mengajar bahasa Inggris untuk anak dan remaja dengan pendekatan yang menyenangkan. Kelas dirancang inklusif dan menghargai keberagaman peserta didik.",
            requirements = listOf(
                "Mahasiswa tingkat akhir atau lulusan pendidikan bahasa Inggris",
                "Kemampuan bahasa Inggris aktif",
                "Sabar dan komunikatif",
                "Bersedia mengajar sore hari"
            ),
            benefits = listOf(
                "Honor per sesi",
                "Pelatihan metode pengajaran",
                "Lingkungan kerja suportif",
                "Sertifikat pengalaman mengajar"
            ),
            accessibility = listOf(
                "Ruang kelas di lantai dasar",
                "Papan tulis dengan kontras tinggi",
                "Materi belajar dapat diakses digital",
                "Kursi dan meja dapat disesuaikan"
            ),
            tags = listOf("Mengajar", "Bahasa Inggris", "Paruh waktu"),
            companyAbout = "Sanggar Cerdas adalah bimbingan belajar komunitas yang terbuka untuk semua anak."
        ),
        Job(
            id = "j7",
            title = "Content Writer",
            company = "Pena Digital",
            location = "Jakarta",
            type = "Magang",
            category = "Kreatif & Desain",
            salary = "Rp 2,5 – 3,5 juta / bulan",
            salaryMin = 2,
            posted = "1 minggu lalu",
            description = "Menulis artikel, caption media sosial, dan materi promosi. Posisi magang ini terbuka untuk kandidat disabilitas dengan bimbingan mentor dan opsi kerja remote.",
            requirements = listOf(
                "Mahasiswa atau lulusan baru",
                "Suka menulis dan riset",
                "Menguasai ejaan bahasa Indonesia",
                "Kreatif dan disiplin"
            ),
            benefits = listOf(
                "Uang saku magang",
                "Mentoring mingguan",
                "Sertifikat magang",
                "Opsi kerja remote"
            ),
            accessibility = listOf(
                "Opsi magang remote",
                "Komunikasi berbasis teks",
                "Perangkat lunak ramah pembaca layar",
                "Jam kerja fleksibel"
            ),
            tags = listOf("Menulis", "Konten", "Magang"),
            companyAbout = "Pena Digital adalah agensi konten yang menulis untuk merek-merek lokal."
        ),
        Job(
            id = "j8",
            title = "Barista Ramah Disabilitas",
            company = "Kopi Baik",
            location = "Bandung",
            type = "Paruh waktu",
            category = "Layanan Pelanggan",
            salary = "Rp 3 – 4 juta / bulan",
            salaryMin = 3,
            posted = "3 hari lalu",
            description = "Menyiapkan minuman dan melayani pelanggan di kedai kopi inklusif. Kami menyediakan pelatihan barista dan menyesuaikan stasiun kerja dengan kebutuhan karyawan.",
            requirements = listOf(
                "Minat pada dunia kopi",
                "Ramah dan teliti",
                "Bersedia bekerja shift",
                "Tidak memerlukan pengalaman sebelumnya"
            ),
            benefits = listOf(
                "Pelatihan barista gratis",
                "Makan dan minum selama shift",
                "Lingkungan kerja inklusif",
                "Bonus penjualan"
            ),
            accessibility = listOf(
                "Stasiun kerja dapat disesuaikan",
                "Akses masuk tanpa tangga",
                "Pelanggan dan staf dilatih inklusi",
                "Peralatan dengan tombol besar"
            ),
            tags = listOf("Barista", "Inklusif", "Shift"),
            companyAbout = "Kopi Baik adalah kedai kopi yang mempekerjakan dan melatih barista dari komunitas disabilitas."
        ),
        Job(
            id = "j9",
            title = "Administrasi Keuangan",
            company = "Bank Mitra Rakyat",
            location = "Jakarta",
            type = "Penuh waktu",
            category = "Keuangan",
            salary = "Rp 6 – 8 juta / bulan",
            salaryMin = 6,
            posted = "2 hari lalu",
            description = "Mengelola pencatatan transaksi dan rekonsiliasi keuangan. Kami menyediakan pelatihan sistem dan lingkungan kerja yang aksesibel.",
            requirements = listOf(
                "D3/S1 Akuntansi atau Keuangan",
                "Teliti dalam pengolahan angka",
                "Menguasai Excel",
                "Memahami dasar akuntansi"
            ),
            benefits = listOf(
                "Gaji dan tunjangan kompetitif",
                "Asuransi kesehatan keluarga",
                "Pelatihan perbankan",
                "Jenjang karier jelas"
            ),
            accessibility = listOf(
                "Gedung aksesibel dengan lift",
                "Perangkat kerja dapat disesuaikan",
                "Kebijakan cuti inklusif",
                "Program pendampingan karyawan"
            ),
            tags = listOf("Keuangan", "Excel", "Akuntansi"),
            companyAbout = "Bank Mitra Rakyat berfokus pada layanan keuangan inklusif untuk masyarakat."
        ),
        Job(
            id = "j10",
            title = "Teknisi Jaringan",
            company = "Telkom Akses",
            location = "Medan",
            type = "Kontrak",
            category = "Teknologi & IT",
            salary = "Rp 5 – 7 juta / bulan",
            salaryMin = 5,
            posted = "4 hari lalu",
            description = "Melakukan instalasi dan pemeliharaan jaringan pelanggan. Posisi ini menyediakan pendampingan dan peralatan kerja yang aman.",
            requirements = listOf(
                "SMK/D3 Teknik Telekomunikasi",
                "Memahami dasar jaringan",
                "Bersedia bekerja di lapangan",
                "Memiliki SIM C"
            ),
            benefits = listOf(
                "Tunjangan transportasi",
                "Peralatan kerja disediakan",
                "Pelatihan sertifikasi",
                "Asuransi kecelakaan kerja"
            ),
            accessibility = listOf(
                "Pendampingan selama pelatihan",
                "Peralatan kerja yang aman",
                "Jadwal kerja yang dapat disesuaikan",
                "Lingkungan kerja inklusif"
            ),
            tags = listOf("Jaringan", "Teknis", "Kontrak"),
            companyAbout = "Telkom Akses menyediakan layanan instalasi jaringan telekomunikasi di berbagai wilayah."
        ),
        Job(
            id = "j11",
            title = "Social Media Specialist",
            company = "Gerak Cepat Agency",
            location = "Surabaya",
            type = "Penuh waktu",
            category = "Kreatif & Desain",
            salary = "Rp 5 – 7 juta / bulan",
            salaryMin = 5,
            posted = "1 hari lalu",
            description = "Mengelola akun media sosial klien, membuat kalender konten, dan menganalisis performa. Tersedia opsi kerja hibrida.",
            requirements = listOf(
                "Pengalaman mengelola media sosial",
                "Kreatif dan mengikuti tren",
                "Mampu membuat konten visual sederhana",
                "Analitis dan disiplin"
            ),
            benefits = listOf(
                "Kerja hibrida",
                "Tunjangan internet",
                "Pelatihan digital marketing",
                "Bonus performa"
            ),
            accessibility = listOf(
                "Opsi kerja hibrida",
                "Kantor dengan akses ramp",
                "Tim komunikatif berbasis teks",
                "Jam kerja fleksibel"
            ),
            tags = listOf("Sosial Media", "Konten", "Hibrida"),
            remote = true,
            companyAbout = "Gerak Cepat Agency membantu UMKM tumbuh melalui pemasaran digital yang kreatif."
        ),
        Job(
            id = "j12",
            title = "Resepsionis Hotel",
            company = "Grand Inklusi Hotel",
            location = "Makassar",
            type = "Penuh waktu",
            category = "Layanan Pelanggan",
            salary = "Rp 3,8 – 4,8 juta / bulan",
            salaryMin = 3,
            posted = "5 hari lalu",
            description = "Menyambut tamu dan mengelola reservasi. Hotel kami berkomitmen menyediakan lingkungan kerja inklusif dan aksesibel.",
            requirements = listOf(
                "D1/SMA sederajat",
                "Penampilan rapi dan komunikatif",
                "Menguasai bahasa Inggris dasar",
                "Bersedia bekerja shift"
            ),
            benefits = listOf(
                "Uang makan dan transportasi",
                "Asuransi kesehatan",
                "Pelatihan perhotelan",
                "Lingkungan kerja inklusif"
            ),
            accessibility = listOf(
                "Area kerja di lantai dasar",
                "Toilet aksesibel",
                "Pintu otomatis",
                "Staf dilatih mengenai keramahan inklusif"
            ),
            tags = listOf("Hotel", "Front Office", "Shift"),
            companyAbout = "Grand Inklusi Hotel adalah hotel bintang tiga yang menjunjung pelayanan ramah untuk semua tamu."
        ),
        Job(
            id = "j13",
            title = "Quality Assurance Tester",
            company = "Solusi Kita",
            location = "Jakarta",
            type = "Penuh waktu",
            category = "Teknologi & IT",
            salary = "Rp 7 – 9 juta / bulan",
            salaryMin = 7,
            posted = "2 hari lalu",
            description = "Menguji aplikasi web dan mobile untuk memastikan kualitas serta aksesibilitas. Kamu akan bekerja dengan tim pengembang dan desainer.",
            requirements = listOf(
                "Pengalaman sebagai QA tester",
                "Memahami pengujian manual dan otomatis",
                "Teliti dan suka mendokumentasikan temuan",
                "Memahami dasar aksesibilitas"
            ),
            benefits = listOf(
                "Kerja hibrida",
                "Asuransi kesehatan",
                "Anggaran belajar",
                "Cuti fleksibel"
            ),
            accessibility = listOf(
                "Opsi kerja remote penuh",
                "Peralatan kerja disediakan",
                "Komunikasi tim inklusif",
                "Jam kerja fleksibel"
            ),
            tags = listOf("QA", "Testing", "Remote"),
            remote = true,
            companyAbout = "Solusi Kita membangun produk perangkat lunak untuk sektor logistik dan ritel."
        ),
        Job(
            id = "j14",
            title = "Staf Perpustakaan",
            company = "Universitas Terbuka",
            location = "Yogyakarta",
            type = "Paruh waktu",
            category = "Pendidikan",
            salary = "Rp 3 – 4 juta / bulan",
            salaryMin = 3,
            posted = "1 minggu lalu",
            description = "Mengelola koleksi buku, membantu pengunjung, dan merapikan katalog digital. Lingkungan kerja tenang dan aksesibel.",
            requirements = listOf(
                "D3/S1 Ilmu Perpustakaan atau terkait",
                "Teliti dan ramah",
                "Menguasai komputer dasar",
                "Bersedia bekerja paruh waktu"
            ),
            benefits = listOf(
                "Honor bulanan",
                "Akses pelatihan literasi",
                "Lingkungan kerja tenang",
                "Fasilitas perpustakaan"
            ),
            accessibility = listOf(
                "Gedung dengan lift dan ramp",
                "Koleksi digital dengan pembaca layar",
                "Meja layanan rendah",
                "Area baca yang tenang"
            ),
            tags = listOf("Perpustakaan", "Pendidikan", "Paruh waktu"),
            companyAbout = "Universitas Terbuka menyediakan pendidikan jarak jauh yang terbuka untuk semua."
        ),
        Job(
            id = "j15",
            title = "Digital Marketing",
            company = "UMKM Maju",
            location = "Remote",
            type = "Penuh waktu",
            category = "Penjualan",
            salary = "Rp 5 – 7 juta / bulan",
            salaryMin = 5,
            posted = "3 hari lalu",
            description = "Merancang kampanye digital dan meningkatkan penjualan daring UMKM binaan. Pekerjaan dapat dilakukan dari rumah dengan jam kerja fleksibel.",
            requirements = listOf(
                "Pengalaman digital marketing",
                "Menguasai iklan media sosial",
                "Mampu menganalisis data kampanye",
                "Komunikatif"
            ),
            benefits = listOf(
                "Kerja remote",
                "Bonus berdasarkan performa",
                "Tunjangan internet",
                "Pelatihan pemasaran digital"
            ),
            accessibility = listOf(
                "100% kerja remote",
                "Komunikasi berbasis teks",
                "Jadwal fleksibel",
                "Peralatan kerja dapat disesuaikan"
            ),
            tags = listOf("Marketing", "Remote", "UMKM"),
            remote = true,
            companyAbout = "UMKM Maju mendampingi usaha kecil untuk naik kelas melalui pemasaran digital."
        )
    )

    fun jobById(id: String?): Job? = jobs.firstOrNull { it.id == id }
}
