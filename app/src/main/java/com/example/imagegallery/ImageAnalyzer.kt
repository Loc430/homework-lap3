package com.example.imagegallery

import android.content.Context
import androidx.core.graphics.drawable.toBitmap
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

class ImageAnalyzer(private val context: Context) {

    private val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)

    suspend fun analyzeImage(url: String): List<String> {
        return try {
            val request = ImageRequest.Builder(context)
                .data(url)
                .allowHardware(false)
                .build()
            val result = context.imageLoader.execute(request)
            val bitmap = (result as? SuccessResult)?.drawable?.toBitmap()
                ?: return emptyList()

            val inputImage = InputImage.fromBitmap(bitmap, 0)

            withTimeoutOrNull(10_000L) {
                suspendCancellableCoroutine { continuation ->
                    labeler.process(inputImage)
                        .addOnSuccessListener { labels ->
                            val tags = labels
                                .filter { it.confidence > 0.7f }
                                .take(3)
                                .map { it.text }
                            continuation.resume(tags)
                        }
                        .addOnFailureListener { e ->
                            android.util.Log.w("ImageAnalyzer", "ML Kit labeling failed", e)
                            continuation.resume(emptyList())
                        }
                }
            } ?: run {
                android.util.Log.w("ImageAnalyzer", "ML Kit timed out for $url")
                emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("ImageAnalyzer", "analyzeImage exception", e)
            emptyList()
        }
    }
}
