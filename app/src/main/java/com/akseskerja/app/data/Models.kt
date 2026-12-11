package com.akseskerja.app.data

import java.util.UUID

enum class ApplicationStatus(val label: String, val order: Int) {
    TERKIRIM("Terkirim", 0),
    DITINJAU("Sedang ditinjau", 1),
    SELEKSI("Seleksi", 2),
    WAWANCARA("Wawancara", 3),
    DITERIMA("Diterima", 4),
    DITOLAK("Ditolak", 5);

    val isFinal: Boolean get() = this == DITERIMA || this == DITOLAK

    companion object {
        fun from(value: String?): ApplicationStatus =
            values().firstOrNull { it.name == value } ?: TERKIRIM
    }
}

data class Job(
    val id: String,
    val title: String,
    val company: String,
    val location: String,
    val type: String,
    val category: String,
    val salary: String,
    val salaryMin: Int,
    val posted: String,
    val description: String,
    val requirements: List<String>,
    val benefits: List<String>,
    val accessibility: List<String>,
    val tags: List<String>,
    val remote: Boolean = false,
    val companyAbout: String = ""
)

data class UserProfile(
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val summary: String = "",
    val accessNeeds: String = ""
)

data class Education(
    val id: String = UUID.randomUUID().toString(),
    val school: String = "",
    val major: String = "",
    val year: String = ""
)

data class Experience(
    val id: String = UUID.randomUUID().toString(),
    val company: String = "",
    val role: String = "",
    val period: String = "",
    val description: String = ""
)

data class Cv(
    val fullName: String = "",
    val headline: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val summary: String = "",
    val education: List<Education> = emptyList(),
    val experience: List<Experience> = emptyList(),
    val skills: List<String> = emptyList(),
    val certifications: List<String> = emptyList()
) {
    val hasContent: Boolean
        get() = fullName.isNotBlank() || summary.isNotBlank() || education.isNotEmpty() ||
            experience.isNotEmpty() || skills.isNotEmpty()
}

data class ApplicationEvent(
    val status: ApplicationStatus,
    val date: String,
    val note: String = ""
)

data class JobApplication(
    val id: String = UUID.randomUUID().toString(),
    val jobId: String,
    val jobTitle: String,
    val company: String,
    val location: String,
    val appliedAt: String,
    val status: ApplicationStatus = ApplicationStatus.TERKIRIM,
    val history: List<ApplicationEvent> = emptyList()
)

data class ChatMessage(
    val fromUser: Boolean,
    val text: String,
    val time: Long = System.currentTimeMillis()
)

data class JobFilters(
    val query: String = "",
    val location: String = "Semua lokasi",
    val category: String = "Semua kategori",
    val type: String = "Semua jenis",
    val salary: String = "Semua gaji"
) {
    val activeCount: Int
        get() = listOf(
            location != "Semua lokasi",
            category != "Semua kategori",
            type != "Semua jenis",
            salary != "Semua gaji"
        ).count { it }
}
