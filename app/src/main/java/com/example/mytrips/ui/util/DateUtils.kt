package com.example.mytrips.ui.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())

    fun format(timestamp: Long): String {
        return dateFormat.format(Date(timestamp))
    }

    fun parse(dateString: String): Long? {
        return try {
            dateFormat.parse(dateString)?.time
        } catch (e: Exception) {
            null
        }
    }
}
