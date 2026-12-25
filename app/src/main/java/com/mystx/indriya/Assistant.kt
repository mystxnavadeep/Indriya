package com.mystx.indriya

import java.net.URL
import javax.net.ssl.HttpsURLConnection
import org.json.JSONObject

fun ask(host: String, token: String, language: String, text: String): String {
    require(host.matches(Regex("[a-zA-Z0-9.-]+\\.workers\\.dev")) && token.isNotBlank()) {
        "Enter your workers.dev host and demo token."
    }
    require(text.length <= 4000) { "Shorten the draft to 4,000 characters." }
    val connection = URL("https://$host/ask").openConnection() as HttpsURLConnection
    try {
        connection.instanceFollowRedirects = false
        connection.requestMethod = "POST"
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        connection.setRequestProperty("Authorization", "Bearer $token")
        val body = JSONObject().put("text", text).put("language", language)
        connection.outputStream.use { it.write(body.toString().toByteArray()) }
        check(connection.responseCode == 200) { "Assistant unavailable (HTTP ${connection.responseCode})." }
        return JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getString("answer")
    } finally { connection.disconnect() }
}
