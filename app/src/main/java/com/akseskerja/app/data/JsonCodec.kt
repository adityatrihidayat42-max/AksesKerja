package com.akseskerja.app.data

import org.json.JSONArray
import org.json.JSONObject

object JsonCodec {

    fun cvToJson(cv: Cv): String {
        val root = JSONObject()
        root.put("fullName", cv.fullName)
        root.put("headline", cv.headline)
        root.put("email", cv.email)
        root.put("phone", cv.phone)
        root.put("address", cv.address)
        root.put("summary", cv.summary)
        root.put("education", JSONArray().apply {
            cv.education.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("school", item.school)
                    put("major", item.major)
                    put("year", item.year)
                })
            }
        })
        root.put("experience", JSONArray().apply {
            cv.experience.forEach { item ->
                put(JSONObject().apply {
                    put("id", item.id)
                    put("company", item.company)
                    put("role", item.role)
                    put("period", item.period)
                    put("description", item.description)
                })
            }
        })
        root.put("skills", JSONArray(cv.skills))
        root.put("certifications", JSONArray(cv.certifications))
        return root.toString()
    }

    fun cvFromJson(raw: String?): Cv? {
        if (raw.isNullOrBlank()) return null
        return try {
            val root = JSONObject(raw)
            Cv(
                fullName = root.optString("fullName"),
                headline = root.optString("headline"),
                email = root.optString("email"),
                phone = root.optString("phone"),
                address = root.optString("address"),
                summary = root.optString("summary"),
                education = root.optJSONArray("education").mapObjects { item ->
                    Education(
                        id = item.optString("id"),
                        school = item.optString("school"),
                        major = item.optString("major"),
                        year = item.optString("year")
                    )
                },
                experience = root.optJSONArray("experience").mapObjects { item ->
                    Experience(
                        id = item.optString("id"),
                        company = item.optString("company"),
                        role = item.optString("role"),
                        period = item.optString("period"),
                        description = item.optString("description")
                    )
                },
                skills = root.optJSONArray("skills").stringList(),
                certifications = root.optJSONArray("certifications").stringList()
            )
        } catch (error: Exception) {
            null
        }
    }

    fun applicationsToJson(items: List<JobApplication>): String {
        val array = JSONArray()
        items.forEach { app ->
            array.put(JSONObject().apply {
                put("id", app.id)
                put("jobId", app.jobId)
                put("jobTitle", app.jobTitle)
                put("company", app.company)
                put("location", app.location)
                put("appliedAt", app.appliedAt)
                put("status", app.status.name)
                put("history", JSONArray().apply {
                    app.history.forEach { event ->
                        put(JSONObject().apply {
                            put("status", event.status.name)
                            put("date", event.date)
                            put("note", event.note)
                        })
                    }
                })
            })
        }
        return array.toString()
    }

    fun applicationsFromJson(raw: String?): List<JobApplication> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            JSONArray(raw).mapObjects { item ->
                JobApplication(
                    id = item.optString("id"),
                    jobId = item.optString("jobId"),
                    jobTitle = item.optString("jobTitle"),
                    company = item.optString("company"),
                    location = item.optString("location"),
                    appliedAt = item.optString("appliedAt"),
                    status = ApplicationStatus.from(item.optString("status")),
                    history = item.optJSONArray("history").mapObjects { event ->
                        ApplicationEvent(
                            status = ApplicationStatus.from(event.optString("status")),
                            date = event.optString("date"),
                            note = event.optString("note")
                        )
                    }
                )
            }
        } catch (error: Exception) {
            emptyList()
        }
    }

    fun chatToJson(items: List<ChatMessage>): String {
        val array = JSONArray()
        items.forEach { message ->
            array.put(JSONObject().apply {
                put("fromUser", message.fromUser)
                put("text", message.text)
                put("time", message.time)
            })
        }
        return array.toString()
    }

    fun chatFromJson(raw: String?): List<ChatMessage> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            JSONArray(raw).mapObjects { item ->
                ChatMessage(
                    fromUser = item.optBoolean("fromUser"),
                    text = item.optString("text"),
                    time = item.optLong("time", System.currentTimeMillis())
                )
            }
        } catch (error: Exception) {
            emptyList()
        }
    }

    private fun JSONArray?.stringList(): List<String> {
        if (this == null) return emptyList()
        val result = mutableListOf<String>()
        for (index in 0 until length()) {
            val value = optString(index).trim()
            if (value.isNotEmpty()) result.add(value)
        }
        return result
    }

    private inline fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        val result = mutableListOf<T>()
        for (index in 0 until length()) {
            val item = optJSONObject(index) ?: continue
            result.add(transform(item))
        }
        return result
    }
}
