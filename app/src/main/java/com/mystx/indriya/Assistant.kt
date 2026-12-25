package com.mystx.indriya

import java.net.URL
import javax.net.ssl.HttpsURLConnection
import org.json.JSONObject
import android.content.Context
import android.net.Uri
import android.media.MediaMetadataRetriever

const val HOST = "indriya-demo.peedavan630.workers.dev"
class DemoError(message: String) : Exception(message)

fun sarvam(route: String, token: String, language: String, text: String = "",
           context: Context? = null, clip: Uri? = null): String {
    val upload = route == "transcribe"
    val limit = when (route) { "ask" -> 4000; "translate" -> 1000; else -> 2000 }
    if (!upload && text.length > limit) throw DemoError("Shorten the text to $limit characters.")
    val connection = URL("https://$HOST/$route?language=$language").openConnection() as HttpsURLConnection
    try {
        connection.instanceFollowRedirects = false
        connection.requestMethod = "POST"
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        connection.doOutput = true
        connection.setRequestProperty("Authorization", "Bearer $token")
        if (upload && context != null && clip != null) {
            val reader = MediaMetadataRetriever()
            try {
                reader.setDataSource(context, clip)
                val duration = reader.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
                if (duration == null || duration !in 1L..30000L) throw DemoError("Choose an audio clip up to 30 seconds.")
            } finally { reader.release() }
            val resolver = context.contentResolver
            connection.setRequestProperty("Content-Type", resolver.getType(clip) ?: "application/octet-stream")
            val bytes = java.io.ByteArrayOutputStream()
            resolver.openInputStream(clip)?.use { stream ->
                val buffer = ByteArray(8192)
                while (true) {
                    val n = stream.read(buffer)
                    if (n < 0) break
                    if (bytes.size()+n > 4194304) throw DemoError("Choose a clip under 4 MB.")
                    bytes.write(buffer,0,n)
                }
            }
            if (bytes.size()==0) throw DemoError("Could not read this clip.")
            connection.outputStream.use { bytes.writeTo(it) }
        } else {
            connection.setRequestProperty("Content-Type", "application/json")
            val body = JSONObject().put("text", text).put("language", language)
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
        }
        when (connection.responseCode) {
            200 -> return JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getString("answer")
            401 -> throw DemoError("Check your private demo token.")
            503 -> throw DemoError("The Worker needs both secrets before Sarvam can respond.")
            415 -> throw DemoError("Try a WAV, MP3 or M4A audio file.")
            429 -> throw DemoError("Request limit reached. Try later.")
            else -> throw DemoError("Sarvam request failed (HTTP ${connection.responseCode}).")
        }
    } finally { connection.disconnect() }
}
