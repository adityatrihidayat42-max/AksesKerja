package com.akseskerja.app.repository

import com.akseskerja.app.data.ApplicationEvent
import com.akseskerja.app.data.ApplicationStatus
import com.akseskerja.app.data.DummyData
import com.akseskerja.app.data.Job
import com.akseskerja.app.data.JobApplication
import com.akseskerja.app.data.JsonCodec
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.util.Formats

class ApplicationRepository(private val store: LocalStore) {

    fun all(): List<JobApplication> {
        var items = JsonCodec.applicationsFromJson(store.applicationsRaw)
        if (items.isEmpty() && !store.seedDone) {
            items = seed()
            save(items)
            store.seedDone = true
        }
        return items
    }

    fun forJob(jobId: String): JobApplication? = all().firstOrNull { it.jobId == jobId }

    fun isApplied(jobId: String): Boolean = all().any { it.jobId == jobId }

    fun apply(job: Job): JobApplication? {
        val existing = all().toMutableList()
        if (existing.any { it.jobId == job.id }) return null
        val application = JobApplication(
            jobId = job.id,
            jobTitle = job.title,
            company = job.company,
            location = job.location,
            appliedAt = Formats.today(),
            status = ApplicationStatus.TERKIRIM,
            history = listOf(
                ApplicationEvent(
                    status = ApplicationStatus.TERKIRIM,
                    date = Formats.today(),
                    note = "Lamaran berhasil dikirim melalui AksesKerja."
                )
            )
        )
        existing.add(0, application)
        save(existing)
        return application
    }

    fun updateStatus(applicationId: String, newStatus: ApplicationStatus): JobApplication? {
        val items = all().toMutableList()
        val index = items.indexOfFirst { it.id == applicationId }
        if (index < 0) return null
        val current = items[index]
        if (current.status == newStatus) return current
        val updatedHistory = current.history + ApplicationEvent(
            status = newStatus,
            date = Formats.today(),
            note = updateNote(newStatus)
        )
        val updated = current.copy(status = newStatus, history = updatedHistory)
        items[index] = updated
        save(items)
        return updated
    }

    fun counts(): Map<ApplicationStatus, Int> {
        val result = ApplicationStatus.values().associateWith { 0 }.toMutableMap()
        all().forEach { application ->
            result[application.status] = (result[application.status] ?: 0) + 1
        }
        return result
    }

    fun total(): Int = all().size

    private fun updateNote(status: ApplicationStatus): String = when (status) {
        ApplicationStatus.TERKIRIM -> "Lamaran dikirim."
        ApplicationStatus.DITINJAU -> "Perusahaan mulai meninjau lamaranmu."
        ApplicationStatus.SELEKSI -> "Kamu lolos ke tahap seleksi."
        ApplicationStatus.WAWANCARA -> "Jadwal wawancara telah diatur."
        ApplicationStatus.DITERIMA -> "Selamat! Kamu diterima bekerja."
        ApplicationStatus.DITOLAK -> "Lamaran belum berhasil kali ini. Jangan menyerah."
    }

    private fun save(items: List<JobApplication>) {
        store.applicationsRaw = JsonCodec.applicationsToJson(items)
    }

    private fun seed(): List<JobApplication> {
        fun build(
            jobId: String,
            status: ApplicationStatus,
            appliedDaysAgo: Int,
            stepDaysAgo: List<Int>
        ): JobApplication? {
            val job = DummyData.jobById(jobId) ?: return null
            val progression = when (status) {
                ApplicationStatus.TERKIRIM -> listOf(ApplicationStatus.TERKIRIM)
                ApplicationStatus.DITINJAU ->
                    listOf(ApplicationStatus.TERKIRIM, ApplicationStatus.DITINJAU)
                ApplicationStatus.SELEKSI ->
                    listOf(ApplicationStatus.TERKIRIM, ApplicationStatus.DITINJAU, ApplicationStatus.SELEKSI)
                ApplicationStatus.WAWANCARA ->
                    listOf(
                        ApplicationStatus.TERKIRIM,
                        ApplicationStatus.DITINJAU,
                        ApplicationStatus.SELEKSI,
                        ApplicationStatus.WAWANCARA
                    )
                ApplicationStatus.DITERIMA ->
                    listOf(
                        ApplicationStatus.TERKIRIM,
                        ApplicationStatus.DITINJAU,
                        ApplicationStatus.SELEKSI,
                        ApplicationStatus.WAWANCARA,
                        ApplicationStatus.DITERIMA
                    )
                ApplicationStatus.DITOLAK ->
                    listOf(
                        ApplicationStatus.TERKIRIM,
                        ApplicationStatus.DITINJAU,
                        ApplicationStatus.SELEKSI,
                        ApplicationStatus.DITOLAK
                    )
            }
            val history = progression.mapIndexed { index, step ->
                val days = stepDaysAgo.getOrElse(index) { appliedDaysAgo }
                ApplicationEvent(
                    status = step,
                    date = Formats.daysAgo(days),
                    note = updateNote(step)
                )
            }
            return JobApplication(
                jobId = job.id,
                jobTitle = job.title,
                company = job.company,
                location = job.location,
                appliedAt = Formats.daysAgo(appliedDaysAgo),
                status = status,
                history = history
            )
        }

        return listOfNotNull(
            build("j2", ApplicationStatus.WAWANCARA, 12, listOf(12, 9, 6, 2)),
            build("j9", ApplicationStatus.SELEKSI, 10, listOf(10, 7, 3)),
            build("j5", ApplicationStatus.DITINJAU, 6, listOf(6, 3)),
            build("j7", ApplicationStatus.TERKIRIM, 2, listOf(2)),
            build("j3", ApplicationStatus.DITOLAK, 18, listOf(18, 14, 10, 5))
        )
    }
}
