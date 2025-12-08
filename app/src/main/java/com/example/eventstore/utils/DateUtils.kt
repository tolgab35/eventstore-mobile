
package com.example.eventstore.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    fun formatDate(dateString: String): String {
        return try {
            // Try parsing ISO 8601 format first (from Supabase/PostgreSQL timestamp)
            // Example: 2025-04-05T16:00:00+00:00
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            isoFormat.timeZone = TimeZone.getTimeZone("UTC") // Assuming input is UTC if it has 'Z' or offset, but simple pattern matching first
            
            // Note: SimpleDateFormat with "XXX" for timezone is needed for +00:00, but "yyyy-MM-dd'T'HH:mm:ss" might catch the start
            // Let's make it more robust.
            
            var parsedDate: Date? = null
            
            // List of possible formats
            val parsingFormats = listOf(
                "yyyy-MM-dd'T'HH:mm:ssXXX", // ISO 8601 with timezone offset
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", // ISO 8601 with millis and timezone
                "yyyy-MM-dd'T'HH:mm:ss", // ISO 8601 without timezone
                "yyyy-MM-dd" // Simple date (what we save now)
            )

            for (format in parsingFormats) {
                try {
                    val parser = SimpleDateFormat(format, Locale.getDefault())
                    // If parsing strict ISO, we might want lenient false, but defaults are usually fine for this
                    parsedDate = parser.parse(dateString)
                    if (parsedDate != null) break
                } catch (e: Exception) {
                    continue
                }
            }

            if (parsedDate != null) {
                // Desired format: "3 May 2025" or "12.12.2002"
                // Using "d MMMM yyyy" for "3 May 2025" style
                // Locale("tr") ensures Turkish month names
                val outputFormat = SimpleDateFormat("d MMMM yyyy", Locale("tr", "TR"))
                outputFormat.format(parsedDate)
            } else {
                dateString // Return original if parsing fails
            }
        } catch (e: Exception) {
            dateString // Fallback
        }
    }
}
