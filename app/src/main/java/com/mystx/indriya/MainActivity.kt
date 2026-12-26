package com.mystx.indriya

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager.LayoutParams.FLAG_SECURE
import android.speech.RecognizerIntent
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.result.contract.ActivityResultContracts.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.*
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.*
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.text.DateFormat

private val ink = Color(0xFF080611)
internal val iris = Color(0xFFC5ABFF)
internal val panel = Color(0xFF1A1627)

class MainActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary=iris, surface=ink, background=ink)) {
                Surface(Modifier.fillMaxSize()) { Home(window) }
            }
        }
    }
}

@Composable
private fun Home(window: android.view.Window) {
    val context = LocalContext.current
    val vault = remember { Vault(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var elder by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    var memories by remember { mutableStateOf(listOf<Memory>()) }
    var note by remember { mutableStateOf("") }
    var scan by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var lang by remember { mutableStateOf("Telugu") }
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var recall by remember { mutableStateOf(false) }
    var remove by remember { mutableStateOf<Memory?>(null) }
    var assistant by remember { mutableStateOf(false) }
    var audio by remember { mutableStateOf<android.media.MediaPlayer?>(null) }
    var clip by remember { mutableStateOf<android.net.Uri?>(null) }
    val picker = rememberLauncherForActivityResult(GetContent()) { clip = it }
    DisposableEffect(Unit) { onDispose { audio?.release() } }
    var token by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    val languages = mapOf("Telugu" to "te-IN", "Hindi" to "hi-IN", "English" to "en-IN")
    val draft = listOf(note, scan).filter { it.isNotBlank() }.joinToString("\n")
    fun work(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        status = ""
        scope.launch {
            try { action() }
            catch (e: CancellationException) { throw e }
            catch (e: DemoError) { status = e.message.orEmpty() }
            catch (e: Exception) { status = "Could not complete this action. Check your input and try again." }
            finally { busy = false }
        }
    }
    LaunchedEffect(Unit) { work { memories = withContext(Dispatchers.IO) { vault.read() } } }
    var guide by remember { mutableStateOf(Choopu.Off) }
    var consent by remember { mutableStateOf(false) }
    fun updateScan(text: String) {
        scan = text
        answer = ""
        guide = guide.scanChanged(text.isNotBlank())
    }
    val photo = rememberLauncherForActivityResult(GetContent()) { uri ->
        if (uri != null) work {
            val result = withContext(Dispatchers.IO) {
                val image = InputImage.fromFilePath(context, uri)
                val reader = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                suspendCancellableCoroutine<String> { continuation ->
                    reader.process(image).addOnCompleteListener { result ->
                        reader.close()
                        if (result.isSuccessful) continuation.resume(result.result.text)
                        else continuation.resumeWithException(result.exception ?: IllegalStateException())
                    }
                }
            }
            if (result.isBlank()) status = "No Latin text found. Try a clearer image."
            else updateScan(listOf(scan, result).filter { it.isNotBlank() }.joinToString("\n"))
        }
    }
    val speech = rememberLauncherForActivityResult(StartActivityForResult()) { result ->
        val words = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!words.isNullOrBlank()) { note = (note + " " + words).trim(); answer = "" }
        else status = "No speech received. Try again or type a note."
    }
    if (elder) {
        ElderHome(lang, languages, { lang = it; answer = "" }) { hint ->
            status = hint
            elder = false
        }
        return
    }
    fun returnToElder() {
        guide = Choopu.Off
        recall = false
        assistant = false
        audio?.release()
        audio = null
        elder = true
    }
    BackHandler(enabled = !busy, onBack = ::returnToElder)
    BackHandler(enabled = recall) { recall = false }
    val guiding = guide != Choopu.Off
    BackHandler(enabled = guiding) { guide = Choopu.Off }
    if (consent) {
        AlertDialog(
            onDismissRequest = { consent = false },
            title = { Text("Start Choopu guidance?") },
            text = { Text("Choopu guides you through Vision and Save on this screen. Choose only non-sensitive images. Text recognition runs on this device. Stopping ends guidance and keeps your draft.") },
            confirmButton = {
                TextButton({
                    consent = false
                    guide = Choopu.start(scan.isNotBlank())
                }) { Text("Start guide") }
            },
            dismissButton = { TextButton({ consent = false }) { Text("Cancel") } }
        )
    }
    GuidedScreen(window, guide, stop = { guide = Choopu.Off }) {
        TextButton(::returnToElder, enabled = !busy) { Text("Elder Mode") }
        Image(painterResource(R.drawable.indriya), "Indriya", Modifier.size(154.dp).align(Alignment.CenterHorizontally))
        Text("See. Hear. Remember.", Modifier.align(Alignment.CenterHorizontally), color=iris, letterSpacing=1.sp)
        Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
            listOf("Capture", "Recall  ·  ${memories.size}").forEachIndexed { i, title ->
                val selected = recall == (i == 1)
                Button({ recall = i == 1; if (recall) guide = Choopu.Off; status = "" },Modifier.weight(1f), enabled=!busy,
                    colors=ButtonDefaults.buttonColors(containerColor=if(selected) iris else panel,
                        contentColor=if(selected) ink else Color.White)) { Text(title) }
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (status.isNotEmpty()) Text(status,color=iris)
        if (!recall) {
            if (!guiding && !assistant) {
                OutlinedButton({ consent = true }, Modifier.fillMaxWidth(), enabled = !busy) {
                    Text("Guide me with Choopu")
                }
            }
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                languages.keys.forEach { l -> FilterChip(lang==l,{lang=l; answer=""},{Text(l)},enabled=!busy) }
            }
            Row(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Action("Vision","Scan image",!busy,Modifier.weight(1f).highlight(guide == Choopu.Pick)) { photo.launch("image/*") }
                Action("Listen","Dictate note",!busy,Modifier.weight(1f)) {
                    status = ""
                    try {
                        speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languages[lang])
                        })
                    } catch (_: Exception) { status = "No speech app available. Type below." }
                }
            }
            Text("Vision reads Latin text. Listen uses your phone’s speech service, which may process audio online.",color=Color.LightGray,fontSize=13.sp)
            OutlinedTextField(note,{note=it; answer=""},Modifier.fillMaxWidth(),enabled=!busy,
                label={Text("Voice or typed note")}, minLines=3, maxLines=7)
            if(scan.isNotEmpty()) OutlinedTextField(scan,::updateScan,Modifier.fillMaxWidth().highlight(guide == Choopu.Review),
                enabled=!busy,label={Text("Text from image")},maxLines=8)
            if (guide == Choopu.Review) {
                OutlinedButton({ guide = guide.reviewed() }, enabled = !busy) { Text("Text checked") }
            }
            Button({
                val item = Memory(System.currentTimeMillis(),note.trim(),scan.trim())
                work {
                    withContext(Dispatchers.IO) { vault.save(item) }
                    memories = listOf(item) + memories
                    guide = Choopu.Off
                    note=""; scan=""; answer=""; query=""; recall=true
                    status="Saved on this device."
                }
            },Modifier.fillMaxWidth().heightIn(min=52.dp).highlight(guide == Choopu.Save),enabled=draft.isNotBlank() && !busy) { Text("Save to Recall") }
            OutlinedButton({ guide = Choopu.Off; assistant = !assistant },Modifier.fillMaxWidth()) { Text("Sarvam AI  ·  $lang") }
            if (assistant) {
                Text("Send only non-sensitive drafts or clips you have permission to share. Requests go to $HOST and Sarvam. Never enter a Sarvam key.",fontSize=13.sp)
                OutlinedTextField(token,{token=it.trim()},Modifier.fillMaxWidth(),label={Text("Private demo token")},
                    enabled=!busy,visualTransformation=PasswordVisualTransformation(),singleLine=true)
                val ready = !busy && token.isNotBlank()
                val canSend = ready && draft.isNotBlank()
                fun send(route: String) {
                    val l=lang; val t=token
                    work {
                        answer=""
                        answer=withContext(Dispatchers.IO) { sarvam(route,t,l,draft) }
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    Button({send("ask")},Modifier.weight(1f),enabled=canSend) { Text("Ask Sarvam") }
                    Button({send("translate")},Modifier.weight(1f),enabled=canSend) { Text("Translate") }
                }
                if(answer.isNotEmpty()) {
                    Text(answer,color=iris)
                    TextButton({
                        note = listOf(note,answer).filter { it.isNotBlank() }.joinToString("\n")
                        answer=""
                    },enabled=!busy) { Text("Add reply to note") }
                }
                if (audio != null) {
                    Button({ audio?.release(); audio=null }) { Text("Stop playback") }
                } else {
                    OutlinedButton({
                        val l=lang; val t=token; val spoken=answer.ifBlank { draft }
                        work {
                            val file=withContext(Dispatchers.IO) {
                                val encoded=sarvam("speak",t,l,spoken)
                                val bytes=android.util.Base64.decode(encoded,android.util.Base64.DEFAULT)
                                java.io.File.createTempFile("voice",".mp3",context.cacheDir).apply { writeBytes(bytes) }
                            }
                            val player=android.media.MediaPlayer()
                            try {
                                file.inputStream().use { player.setDataSource(it.fd) }
                                player.setOnCompletionListener { it.release(); audio=null }
                                player.setOnErrorListener { p,_,_ -> p.release(); audio=null; status="Playback failed."; true }
                                player.setOnPreparedListener { it.start() }
                                audio=player
                                player.prepareAsync()
                            } catch(e: Exception) { player.release(); audio=null; throw e }
                            finally { file.delete() }
                        }
                    },enabled=canSend) { Text(if(answer.isBlank()) "Read draft aloud" else "Read reply aloud") }
                }
                Text("Saaras transcription • 30 seconds max, up to 4 MB",fontSize=13.sp)
                TextButton({picker.launch("audio/*")},enabled=ready) { Text("Choose audio clip") }
                clip?.let { uri ->
                    AlertDialog(onDismissRequest={clip=null},title={Text("Send this clip to Sarvam?")},
                        text={Text("The selected audio will be uploaded for transcription in $lang. Only the text is added to your draft.")},
                        confirmButton={TextButton({
                            clip=null
                            val l=lang; val t=token
                            work {
                                val result=withContext(Dispatchers.IO) { sarvam("transcribe",t,l,context=context,clip=uri) }
                                note=listOf(note,result).filter { it.isNotBlank() }.joinToString("\n")
                                answer=""
                            }
                        }) { Text("Send clip") }},
                        dismissButton={TextButton({clip=null}) { Text("Cancel") }})
                }
                if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                if(status.isNotEmpty()) Text(status,color=iris)
            }
        } else {
            OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),label={Text("Search notes and scans")})
            val matches=memories.filter { it.matches(query) }
            if(matches.isEmpty()) Text(if(memories.isEmpty()) "Save your first note in Capture." else "No matches. Try fewer words.")
            matches.forEach { item ->
                Surface(shape=RoundedCornerShape(18.dp),color=panel,modifier=Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
                        Text(DateFormat.getDateTimeInstance().format(java.util.Date(item.time)),color=iris,fontSize=12.sp)
                        if(item.note.isNotBlank()) Text(item.note)
                        if(item.scan.isNotBlank()) { Text("VISION",color=iris,fontSize=12.sp); Text(item.scan) }
                        TextButton({remove=item},enabled=!busy) { Text("Delete") }
                    }
                }
            }
        }
        Text("M Y S T X",Modifier.align(Alignment.CenterHorizontally).padding(12.dp),color=iris,fontSize=11.sp)
    }
    remove?.let { item ->
        AlertDialog(onDismissRequest={remove=null}, title={Text("Delete this memory?")},
            text={Text("This removes the saved text permanently.")},
            confirmButton={ TextButton({
                remove=null
                work {
                    withContext(Dispatchers.IO) { vault.remove(item) }
                    memories=memories-item
                }
            }) { Text("Delete") } },dismissButton={ TextButton({remove=null}) { Text("Cancel") } })
    }
}

@Composable
private fun Action(title:String, hint:String, active:Boolean, modifier:Modifier, click:()->Unit) {
    Surface(onClick=click,enabled=active,modifier=modifier,shape=RoundedCornerShape(20.dp),color=panel) {
        Column(Modifier.padding(18.dp)) {
            Text(title,color=iris,fontWeight=FontWeight.Bold,fontSize=21.sp)
            Text(hint,fontSize=14.sp)
        }
    }
}

private fun Modifier.highlight(active: Boolean) =
    if (active) border(2.dp, iris, RoundedCornerShape(16.dp)).padding(4.dp) else this

@Composable
private fun ChoopuBar(step: Choopu, stop: () -> Unit) {
    val hint = when (step) {
        Choopu.Pick -> "1/3 · Tap Vision and choose an image with Latin text."
        Choopu.Review -> "2/3 · Correct Text from image, then tap Text checked."
        Choopu.Save -> "3/3 · Add a note if you like, then tap Save to Recall."
        Choopu.Off -> return
    }
    Surface(color = panel) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(hint, Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite }, color = iris)
            TextButton(stop) { Text("Stop guide") }
        }
    }
}


@Composable
private fun GuidedScreen(
    window: android.view.Window,
    guide: Choopu,
    stop: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.safeDrawingPadding().imePadding()) {
        if (guide != Choopu.Off) {
            DisposableEffect(window) {
                val alreadySecure = window.attributes.flags and FLAG_SECURE != 0
                window.addFlags(FLAG_SECURE)
                onDispose { if (!alreadySecure) window.clearFlags(FLAG_SECURE) }
            }
            ChoopuBar(guide, stop)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())
            .padding(horizontal=22.dp, vertical=12.dp), verticalArrangement=Arrangement.spacedBy(12.dp),
            content = content)
    }
}
