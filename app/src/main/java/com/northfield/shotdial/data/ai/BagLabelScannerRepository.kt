package com.northfield.shotdial.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.northfield.shotdial.domain.model.BagScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.time.LocalDate

class BagLabelScannerRepository(private val context: Context) {

    private val jsonCodec = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun isFirebaseConfigured(): Boolean = runCatching {
        FirebaseApp.getApps(context).isNotEmpty()
    }.getOrDefault(false)

    suspend fun scanBagLabel(imageUri: Uri): Result<BagScanResult> = withContext(Dispatchers.IO) {
        if (!isFirebaseConfigured()) {
            return@withContext Result.success(
                previewSampleScan(
                    note = "Offline CI / Preview mode (Firebase config absent). Sample label parsed deterministically.",
                ),
            )
        }

        val bitmap = decodeDownsampledBitmap(imageUri)
            ?: return@withContext Result.failure(IllegalArgumentException("Unable to decode selected coffee bag image."))

        return@withContext runCatching {
            val schema = Schema.obj(
                properties = mapOf(
                    "roaster" to Schema.string("Coffee roaster brand name"),
                    "beanName" to Schema.string("Coffee name or lot title"),
                    "origin" to Schema.string("Country and region of origin"),
                    "process" to Schema.string("Processing method such as Washed, Natural, Honey"),
                    "roastDateIso" to Schema.string("Roast date formatted YYYY-MM-DD"),
                    "altitudeMeters" to Schema.integer("Growing altitude in meters"),
                    "tastingNotes" to Schema.string("Comma-separated flavor descriptors"),
                    "roastLevel" to Schema.string("One of LIGHT, MEDIUM_LIGHT, MEDIUM, MEDIUM_DARK, DARK"),
                    "recommendedMicrons" to Schema.integer("Starting espresso grind target in microns (220-340)"),
                    "confidenceNote" to Schema.string("Short barista dial-in tip for this bag"),
                ),
            )

            val config = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }

            val model = Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = config,
            )

            val prompt = content {
                image(bitmap)
                text(
                    "Extract specialty coffee bag label metadata as JSON. " +
                        "If roastDateIso is missing, use today's date ${LocalDate.now()}. " +
                        "Recommend espresso starting grind size in microns (220-340).",
                )
            }

            val response = model.generateContent(prompt)
            val rawText = response.text?.trim()
                ?: error("Gemini returned an empty response.")
            jsonCodec.decodeFromString<BagScanResult>(rawText).copy(isOfflineFallback = false)
        }
    }

    fun previewSampleScan(note: String = "Preview sample extracted offline"): BagScanResult {
        val sampleDate = LocalDate.now().minusDays(10).toString()
        return BagScanResult(
            roaster = "Onyx Darkroom Lab",
            beanName = "Colombia El Paraíso Pink Bourbon",
            origin = "Cauca, Colombia",
            process = "Thermal Shock Washed",
            roastDateIso = sampleDate,
            altitudeMeters = 1950,
            tastingNotes = "Blood orange, panela sugar, jasmine",
            roastLevel = "MEDIUM_LIGHT",
            recommendedMicrons = 264,
            confidenceNote = note,
            isOfflineFallback = true,
        )
    }

    private fun decodeDownsampledBitmap(uri: Uri): Bitmap? {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }
        val maxSide = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
        val sampleSize = if (maxSide > 1280) (maxSide / 1280).coerceAtLeast(2) else 1
        val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
    }
}
