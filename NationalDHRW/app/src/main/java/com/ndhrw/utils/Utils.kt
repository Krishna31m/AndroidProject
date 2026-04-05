package com.ndhrw.utils

object DateUtils {
    fun formatDate(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun formatDateTime(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun getAge(dob: String): String {
        return try {
            val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            val dobDate = sdf.parse(dob) ?: return ""
            val calendar = java.util.Calendar.getInstance()
            val birthCalendar = java.util.Calendar.getInstance().apply { time = dobDate }
            var age = calendar.get(java.util.Calendar.YEAR) - birthCalendar.get(java.util.Calendar.YEAR)
            if (calendar.get(java.util.Calendar.DAY_OF_YEAR) < birthCalendar.get(java.util.Calendar.DAY_OF_YEAR)) age--
            "$age yrs"
        } catch (e: Exception) { "" }
    }
}

object SecurityUtils {
    fun generateToken(): String = java.util.UUID.randomUUID().toString()

    fun hashString(input: String): String {
        val bytes = java.security.MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun generateHealthId(): String {
        val number = (1000000000000L..9999999999999L).random()
        return "HLTH$number"
    }
}
