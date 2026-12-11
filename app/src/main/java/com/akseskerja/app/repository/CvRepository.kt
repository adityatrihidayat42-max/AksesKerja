package com.akseskerja.app.repository

import com.akseskerja.app.data.Cv
import com.akseskerja.app.data.JsonCodec
import com.akseskerja.app.data.LocalStore
import com.akseskerja.app.data.UserProfile

class CvRepository(private val store: LocalStore) {

    fun load(): Cv {
        val stored = JsonCodec.cvFromJson(store.cvRaw)
        if (stored != null) return stored
        val profile = store.profile()
        return Cv(
            fullName = profile.name,
            headline = "",
            email = profile.email,
            phone = profile.phone,
            address = profile.address,
            summary = profile.summary,
            education = emptyList(),
            experience = emptyList(),
            skills = emptyList(),
            certifications = emptyList()
        )
    }

    fun save(cv: Cv) {
        store.cvRaw = JsonCodec.cvToJson(cv)
    }

    fun completeness(cv: Cv): Int {
        val checks = listOf(
            cv.fullName.isNotBlank(),
            cv.email.isNotBlank(),
            cv.phone.isNotBlank(),
            cv.address.isNotBlank(),
            cv.summary.isNotBlank(),
            cv.education.isNotEmpty(),
            cv.experience.isNotEmpty(),
            cv.skills.isNotEmpty(),
            cv.certifications.isNotEmpty()
        )
        val filled = checks.count { it }
        return (filled * 100) / checks.size
    }

    fun completeness(): Int = completeness(load())

    fun profileCompleteness(profile: UserProfile, cv: Cv): Int {
        val checks = listOf(
            profile.name.isNotBlank(),
            profile.email.isNotBlank(),
            profile.phone.isNotBlank(),
            profile.address.isNotBlank(),
            profile.summary.isNotBlank(),
            profile.accessNeeds.isNotBlank(),
            cv.education.isNotEmpty(),
            cv.experience.isNotEmpty(),
            cv.skills.isNotEmpty(),
            cv.certifications.isNotEmpty()
        )
        val filled = checks.count { it }
        return (filled * 100) / checks.size
    }
}
