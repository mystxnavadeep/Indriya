package com.mystx.indriya

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

internal enum class ElderTask(val label: String, vararg val commands: String) {
    Call("Make a call", "call my son", "call", "కాల్ చేయి", "కాల్ చేయాలి", "కాల్", "कॉल करो", "कॉल"),
    Read("Read a message", "read message", "read my message", "మెసేజ్ చదువు", "సందేశం చదువు", "मैसेज पढ़ो"),
    Remember("Remember this", "remember", "గుర్తు పెట్టుకో", "గుర్తుపెట్టుకో", "याद रखो");

    companion object {
        // Match only a complete request. Never forward or display a transcript.
        fun fromSpeech(words: String): ElderTask? {
            val request = words.trim().trimEnd('.', '?', '!', '।').lowercase()
                .replace(Regex("\\s+"), " ")
            return entries.singleOrNull { it.label.lowercase() == request || request in it.commands }
        }
    }
}

@Composable
internal fun ElderHome(
    language: String,
    languages: Map<String, String>,
    selectLanguage: (String) -> Unit,
    openCapture: (String) -> Unit
) {
    var prompt by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf("") }
    fun choose(task: ElderTask?) {
        when (task) {
            ElderTask.Call -> feedback = "Call guidance is not ready yet. Please ask family for help."
            ElderTask.Read -> openCapture("Tap Vision to read Latin text from a non-sensitive screenshot.")
            ElderTask.Remember -> openCapture("Tap Listen to dictate a note, then Save to Recall.")
            null -> feedback = "Please try again or tap one of the choices below."
        }
    }
    val speech = rememberLauncherForActivityResult(StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val words = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            choose(words?.let(ElderTask::fromSpeech))
        }
    }
    if (prompt) {
        AlertDialog(
            onDismissRequest = { prompt = false },
            title = { Text("Use the microphone?") },
            text = { Text("Say one of the three choices in $language. Your phone’s speech service may process audio online. Do not say passwords or codes.") },
            confirmButton = {
                TextButton({
                    prompt = false
                    feedback = ""
                    try {
                        speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languages.getValue(language))
                            putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                        })
                    } catch (_: ActivityNotFoundException) {
                        feedback = "Speech is unavailable. Tap a choice below."
                    } catch (_: SecurityException) {
                        feedback = "Microphone unavailable. Tap a choice below."
                    }
                }) { Text("Speak now", fontSize = 20.sp) }
            },
            dismissButton = { TextButton({ prompt = false }) { Text("Cancel", fontSize = 20.sp) } }
        )
    }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Image(painterResource(R.drawable.indriya), "Indriya", Modifier.size(88.dp))
        Text("Hello, Amma", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Text("What do you want to do?", fontSize = 22.sp, color = iris)
        Button(
            { prompt = true }, Modifier.size(132.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(painterResource(R.drawable.ic_microphone), "Speak in $language", tint = Color.White)
        }
        if (feedback.isNotEmpty()) {
            Text(feedback, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = iris, fontSize = 20.sp)
        }
        ElderTask.entries.forEach { task ->
            Button(
                { choose(task) }, Modifier.fillMaxWidth().heightIn(min = 72.dp),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = panel, contentColor = Color.White)
            ) { Text(task.label, fontSize = 24.sp, fontWeight = FontWeight.Bold) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            languages.keys.forEach { name ->
                FilterChip(language == name, { selectLanguage(name) }, { Text(name, fontSize = 16.sp) })
            }
        }
        TextButton({ openCapture("") }) { Text("Capture and Recall", fontSize = 18.sp) }
    }
}
