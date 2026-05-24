package com.kevin.shelflife.ml

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class ExpiryDateScanner(private val context: Context) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    data class ScanResult(
        val detectedDate: Long? = null,
        val detectedText: String = "",
        val confidence: Float = 0f
    )

    suspend fun scanBitmap(bitmap: Bitmap): ScanResult = suspendCoroutine { continuation ->
        val image = InputImage.fromBitmap(bitmap, 0)
        recognizer.process(image)
            .addOnSuccessListener { visionText ->
                val fullText = visionText.textBlocks.joinToString(" ") { it.text }
                val date = extractDate(fullText)
                continuation.resume(
                    ScanResult(
                        detectedDate = date,
                        detectedText = fullText.take(200),
                        confidence = if (date != null) 0.9f else 0.3f
                    )
                )
            }
            .addOnFailureListener { e ->
                Log.e("ExpiryDateScanner", "OCR failed", e)
                continuation.resume(ScanResult(detectedText = "Scan failed"))
            }
    }

    private fun extractDate(text: String): Long? {
        val patterns = listOf(
            Regex("""\b(\d{2})[/.-](\d{2})[/.-](\d{4})\b"""),  // DD/MM/YYYY
            Regex("""\b(\d{2})[/.-](\d{2})[/.-](\d{2})\b"""),    // DD/MM/YY
            Regex("""\b(\d{4})[/.-](\d{2})[/.-](\d{2})\b"""),    // YYYY/MM/DD
            Regex("""(?i)best before[.: ]+(\d{2})[/.-](\d{2})[/.-](\d{2,4})"""),
            Regex("""(?i)exp(?:iry)?[.: ]+(\d{2})[/.-](\d{2})[/.-](\d{2,4})"""),
            Regex("""(?i)use by[.: ]+(\d{2})[/.-](\d{2})[/.-](\d{2,4})""")
        )

        for (pattern in patterns) {
            pattern.find(text)?.let { match ->
                val groups = match.groupValues.drop(1)
                val date = parseDate(groups)
                if (date != null && date > System.currentTimeMillis()) {
                    return date
                }
            }
        }
        return null
    }

    private fun parseDate(parts: List<String>): Long? {
        return try {
            val calendar = Calendar.getInstance()
            when {
                parts.size >= 3 && parts[0].length == 4 -> {
                    // YYYY/MM/DD
                    calendar.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
                }
                parts.size >= 3 -> {
                    // DD/MM/YYYY or DD/MM/YY
                    val day = parts[0].toInt()
                    val month = parts[1].toInt() - 1
                    val year = if (parts[2].length == 2) 2000 + parts[2].toInt() else parts[2].toInt()
                    calendar.set(year, month, day)
                }
                else -> return null
            }
            calendar.set(Calendar.HOUR_OF_DAY, 23)
            calendar.set(Calendar.MINUTE, 59)
            calendar.timeInMillis
        } catch (e: Exception) {
            null
        }
    }
}
