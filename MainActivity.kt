package com.example.jarvis

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

data class ChatMessage(val text: String, val fromJarvis: Boolean)

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var onSpeechResult: ((String) -> Unit)? = null

    private val micPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) startListening() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        setContent {
            JarvisScreen(
                onSpeak = { speak(it) },
                onListen = { callback ->
                    onSpeechResult = callback
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                        == PackageManager.PERMISSION_GRANTED) startListening()
                    else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                }
            )
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) tts?.language = Locale("hi", "IN")
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            onSpeechResult?.invoke("इस डिवाइस पर Speech Recognition उपलब्ध नहीं है।")
            return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "JARVIS से बोलकर पूछें")
        }
        speechRecognizer?.setRecognitionListener(object : android.speech.RecognitionListener {
            override fun onResults(results: Bundle?) {
                val phrase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (phrase != null) onSpeechResult?.invoke(phrase)
            }
            override fun onError(error: Int) { onSpeechResult?.invoke("आवाज़ समझ नहीं आई। फिर से कोशिश करें।") }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        speechRecognizer?.startListening(intent)
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun JarvisScreen(onSpeak: (String) -> Unit, onListen: ((String) -> Unit) -> Unit) {
    val bg = Color(0xFF07111F)
    val cyan = Color(0xFF42D9FF)
    var input by remember { mutableStateOf("") }
    var voiceEnabled by remember { mutableStateOf(true) }
    var messages by remember {
        mutableStateOf(listOf(
            ChatMessage("नमस्ते! मैं JARVIS हूँ। आप मुझसे हिंदी या अंग्रेज़ी में बात कर सकते हैं।", true)
        ))
    }

    fun replyTo(query: String) {
        if (query.isBlank()) return
        messages = messages + ChatMessage(query, false)
        val answer = demoReply(query)
        messages = messages + ChatMessage(answer, true)
        if (voiceEnabled) onSpeak(answer)
        input = ""
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = cyan, background = bg, surface = Color(0xFF102238),
        onSurface = Color(0xFFEAF7FF), onBackground = Color(0xFFEAF7FF)
    )) {
        Column(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF0A1B30), bg))
            ).padding(18.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, null, tint = cyan, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("J.A.R.V.I.S", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text("ADVANCED AI ASSISTANT • PROTOTYPE", color = cyan, fontSize = 9.sp, letterSpacing = 1.2.sp)
                }
                Surface(color = Color(0xFF123A48), shape = CircleShape) {
                    Text("● ONLINE", color = cyan, fontSize = 10.sp, modifier = Modifier.padding(9.dp))
                }
            }

            Spacer(Modifier.height(18.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.size(142.dp).background(
                        Brush.radialGradient(listOf(Color(0xFF17617B), Color(0xFF0C2940), Color.Transparent)),
                        CircleShape
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(94.dp).background(Color(0xFF0E3048), CircleShape), contentAlignment = Alignment.Center) {
                        Text("J", color = cyan, fontSize = 52.sp, fontWeight = FontWeight.ExtraLight)
                    }
                }
            }
            Text("READY TO ASSIST", color = cyan, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickAction("समय", Modifier.weight(1f)) { replyTo("अभी समय क्या है?") }
                QuickAction("तारीख", Modifier.weight(1f)) { replyTo("आज की तारीख बताओ") }
                QuickAction("मदद", Modifier.weight(1f)) { replyTo("मैं क्या कर सकता हूँ?") }
            }
            Spacer(Modifier.height(14.dp))

            LazyColumn(
                Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement =
                        if (msg.fromJarvis) Arrangement.Start else Arrangement.End) {
                        Surface(
                            color = if (msg.fromJarvis) Color(0xFF102A40) else Color(0xFF16465B),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.widthIn(max = 300.dp)
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(if (msg.fromJarvis) "JARVIS" else "YOU",
                                    color = cyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(msg.text, color = Color(0xFFEAF7FF), fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = Color(0xFF102238), shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) {
                    BasicTextField(
                        value = input, onValueChange = { input = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                        decorationBox = { inner ->
                            Box {
                                if (input.isEmpty()) Text("JARVIS से कुछ पूछें...", color = Color.LightGray)
                                inner()
                            }
                        }
                    )
                }
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = { onListen { phrase -> replyTo(phrase) } },
                    modifier = Modifier.background(Color(0xFF16465B), CircleShape)) {
                    Icon(Icons.Default.Mic, "बोलें", tint = cyan)
                }
                IconButton(onClick = { replyTo(input) },
                    modifier = Modifier.background(Color(0xFF16465B), CircleShape)) {
                    Icon(Icons.Default.Send, "भेजें", tint = cyan)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = voiceEnabled, onCheckedChange = { voiceEnabled = it })
                Text("Voice response", color = Color.LightGray, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text("Demo mode • No API connected", color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

@Composable
fun QuickAction(label: String, modifier: Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier, contentPadding = PaddingValues(4.dp)) {
        Text(label, fontSize = 12.sp)
    }
}

fun demoReply(query: String): String {
    val q = query.lowercase(Locale.ROOT)
    return when {
        q.contains("समय") || q.contains("time") ->
            "आपके फोन के अनुसार अभी समय ${java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())} है।"
        q.contains("तारीख") || q.contains("date") ->
            "आज ${java.text.SimpleDateFormat("dd MMMM yyyy", Locale("hi", "IN")).format(java.util.Date())} है।"
        q.contains("मदद") || q.contains("help") || q.contains("कर सकता") ->
            "मैं इस प्रोटोटाइप में चैट, आवाज़ से इनपुट, बोलकर जवाब, समय और तारीख बता सकता हूँ। असली AI जवाबों के लिए सुरक्षित AI API जोड़नी होगी।"
        q.contains("नमस्ते") || q.contains("hello") || q.contains("hi") ->
            "नमस्ते! बताइए, मैं आपकी क्या सहायता करूँ?"
        else ->
            "मैंने आपका सवाल सुना: \"$query\"। अभी मैं Demo Mode में हूँ। वास्तविक ChatGPT-जैसे उत्तर देने के लिए इस ऐप को AI API से जोड़ना बाकी है।"
    }
}
