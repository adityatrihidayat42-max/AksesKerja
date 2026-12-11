package com.akseskerja.app.repository

import com.akseskerja.app.data.DummyData
import com.akseskerja.app.data.Job
import com.akseskerja.app.data.JobFilters
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.data.UserProfile

class JobRepository(private val store: LocalStore) {

    val all: List<Job> = DummyData.jobs

    fun byId(id: String?): Job? = DummyData.jobById(id)

    fun isSaved(jobId: String): Boolean = store.bookmarks().contains(jobId)

    fun toggleSaved(jobId: String): Boolean {
        val ids = store.bookmarks()
        val nowSaved = if (!ids.add(jobId)) {
            ids.remove(jobId)
            false
        } else {
            true
        }
        store.saveBookmarks(ids)
        return nowSaved
    }

    fun savedJobs(): List<Job> = all.filter { store.bookmarks().contains(it.id) }

    fun filter(filters: JobFilters, savedOnly: Boolean = false): List<Job> {
        var results = all.asSequence()
        if (savedOnly) {
            val saved = store.bookmarks()
            results = results.filter { saved.contains(it.id) }
        }
        val query = filters.query.trim().lowercase()
        if (query.isNotEmpty()) {
            results = results.filter { job ->
                job.title.lowercase().contains(query) ||
                    job.company.lowercase().contains(query) ||
                    job.location.lowercase().contains(query) ||
                    job.category.lowercase().contains(query) ||
                    job.tags.any { it.lowercase().contains(query) }
            }
        }
        if (filters.location != "Semua lokasi") {
            results = results.filter { job ->
                job.location == filters.location ||
                    (filters.location == "Remote" && job.remote)
            }
        }
        if (filters.category != "Semua kategori") {
            results = results.filter { it.category == filters.category }
        }
        if (filters.type != "Semua jenis") {
            results = results.filter { job ->
                job.type == filters.type || (filters.type == "Remote" && job.remote)
            }
        }
        if (filters.salary != "Semua gaji") {
            results = results.filter { job ->
                when (filters.salary) {
                    "< Rp 4 juta" -> job.salaryMin < 4
                    "Rp 4 – 7 juta" -> job.salaryMin in 4 until 7
                    "Rp 7 – 10 juta" -> job.salaryMin in 7 until 10
                    "> Rp 10 juta" -> job.salaryMin >= 10
                    else -> true
                }
            }
        }
        return results.toList()
    }

    fun recommended(profile: UserProfile): List<Job> {
        val about = (profile.summary + " " + profile.accessNeeds).lowercase()
        val preferred = when {
            about.contains("admin") || about.contains("data") -> "Administrasi"
            about.contains("desain") || about.contains("kreatif") -> "Kreatif & Desain"
            about.contains("mengajar") || about.contains("guru") -> "Pendidikan"
            about.contains("layanan") || about.contains("pelanggan") -> "Layanan Pelanggan"
            else -> null
        }
        val sorted = all.sortedWith(
            compareByDescending<Job> { preferred != null && it.category == preferred }
                .thenByDescending { it.accessibility.size }
                .thenByDescending { it.salaryMin }
        )
        return sorted.take(4)
    }

    fun latest(): List<Job> = all.take(5)

    fun categoriesWithJobs(): List<String> = all.map { it.category }.distinct()
}
