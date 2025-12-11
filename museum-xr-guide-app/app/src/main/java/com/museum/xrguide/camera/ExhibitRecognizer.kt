package com.museum.xrguide.camera

import android.util.Log
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.common.ImageLabelerOptions
import com.museum.xrguide.data.RecognitionLabel

class ExhibitRecognizer {

    private val labeler = ImageLabeling.getClient(
        ImageLabelerOptions.Builder()
            .setConfidenceThreshold(DEFAULT_CONFIDENCE_THRESHOLD)
            .build()
    )

    fun analyze(imageProxy: ImageProxy, onRecognition: (RecognitionLabel) -> Unit) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        labeler.process(image)
            .addOnSuccessListener { labels ->
                val strongest = labels.maxByOrNull { it.confidence }
                if (strongest != null) {
                    onRecognition(
                        RecognitionLabel(
                            value = strongest.text,
                            confidence = strongest.confidence
                        )
                    )
                }
            }
            .addOnFailureListener { throwable ->
                Log.e(TAG, "Recognition failed", throwable)
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    fun close() {
        try {
            labeler.close()
        } catch (ignored: Exception) {
            Log.w(TAG, "Unable to close labeler", ignored)
        }
    }

    private companion object {
        private const val TAG = "ExhibitRecognizer"
        private const val DEFAULT_CONFIDENCE_THRESHOLD = 0.5f
    }
}
