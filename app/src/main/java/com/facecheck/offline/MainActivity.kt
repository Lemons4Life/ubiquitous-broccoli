package com.facecheck.offline

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.File

class MainActivity : Activity() {
    companion object {
        const val ACTION_DETECT = "com.facecheck.offline.DETECT"
        const val ACTION_RESULT = "com.facecheck.offline.RESULT"
        const val EXTRA_IMAGE_PATH = "image_path"
        const val EXTRA_IMAGE_URI = "image_uri"
        const val EXTRA_FACE_DETECTED = "face_detected"
        const val EXTRA_FACE_COUNT = "face_count"
        const val EXTRA_ERROR = "error"
        const val EXTRA_REQUEST_ID = "request_id"
        private const val TAG = "FaceCheck"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(source: Intent?) {
        if (source == null) {
            sendResult(false, 0, "No intent received", null)
            finish()
            return
        }

        val requestId = source.getStringExtra(EXTRA_REQUEST_ID)
            ?: source.getStringExtra("request_id")

        val uri = resolveImageUri(source)
        if (uri == null) {
            sendResult(false, 0,
                "No image supplied. Pass image_path, image_uri, data URI, or EXTRA_STREAM.",
                requestId)
            finish()
            return
        }

        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            .setMinFaceSize(0.08f)
            .build()

        val detector = FaceDetection.getClient(options)
        try {
            val image = InputImage.fromFilePath(this, uri)
            detector.process(image)
                .addOnSuccessListener { faces ->
                    sendResult(faces.isNotEmpty(), faces.size, null, requestId)
                    detector.close()
                    finish()
                }
                .addOnFailureListener { error ->
                    Log.e(TAG, "Face detection failed", error)
                    sendResult(false, 0, error.message ?: "Image processing failed", requestId)
                    detector.close()
                    finish()
                }
        } catch (error: Exception) {
            Log.e(TAG, "Could not open image", error)
            sendResult(false, 0, error.message ?: "Could not open image", requestId)
            detector.close()
            finish()
        }
    }

    private fun resolveImageUri(source: Intent): Uri? {
        val path = source.getStringExtra(EXTRA_IMAGE_PATH)
            ?: source.getStringExtra("EXTRA_IMAGE_PATH")
            ?: source.getStringExtra("path")
            ?: source.getStringExtra("file_path")

        if (!path.isNullOrBlank()) {
            val parsed = Uri.parse(path)
            return if (parsed.scheme == "content" || parsed.scheme == "file") {
                parsed
            } else {
                val file = File(path)
                if (file.exists()) Uri.fromFile(file) else null
            }
        }

        val uriText = source.getStringExtra(EXTRA_IMAGE_URI)
            ?: source.getStringExtra("uri")
        if (!uriText.isNullOrBlank()) return Uri.parse(uriText)

        @Suppress("DEPRECATION")
        val stream = source.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        return stream ?: source.data
    }

    private fun sendResult(
        detected: Boolean,
        count: Int,
        error: String?,
        requestId: String?
    ) {
        val result = Intent(ACTION_RESULT).apply {
            setPackage("com.arlosoft.macrodroid")
            putExtra(EXTRA_FACE_DETECTED, detected)
            putExtra(EXTRA_FACE_COUNT, count)
            putExtra(EXTRA_ERROR, error ?: "")
            putExtra(EXTRA_REQUEST_ID, requestId ?: "")
            putExtra("result", if (detected) "TRUE" else "FALSE")
        }
        sendBroadcast(result)
    }
}
