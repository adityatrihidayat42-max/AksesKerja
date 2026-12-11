package com.akseskerja.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object Formats {

    private val idLocale = Locale("id", "ID")

    fun today(): String = SimpleDateFormat("dd MMM yyyy", idLocale).format(Date())

    fun daysAgo(days: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -days)
        return SimpleDateFormat("dd MMM yyyy", idLocale).format(calendar.time)
    }

    fun time(millis: Long): String =
        SimpleDateFormat("HH:mm", idLocale).format(Date(millis))

    fun initials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "AK"
            parts.size == 1 -> parts[0].take(1).uppercase(idLocale)
            else -> (parts[0].take(1) + parts[1].take(1)).uppercase(idLocale)
        }
    }

    fun currencyShort(value: Int): String = "Rp $value jt"
}
