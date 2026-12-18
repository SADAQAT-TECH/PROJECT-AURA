package com.projectaura.assistant

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private lateinit var transcript: EditText
    private lateinit var apiKey: EditText
    private lateinit var model: EditText
    private lateinit var status: TextView
    private val requestAudio = 101
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(0xFF071321.toInt())
        }
        fun heading(text: String, size: Float, color: Int) = TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color); gravity = Gravity.CENTER
        }
        page.addView(heading("PROJECT AURA", 28f, 0xFF53DFFF.toInt()))
        page.addView(heading("Your Voice. Your Phone. Your AI.", 14f, 0xFFD7E8F7.toInt()))
        status = heading("Ready. Tap the microphone to speak.", 14f, 0xFFFFFFFF.toInt())
        status.setPadding(0, 20, 0, 12)
        page.addView(status)

        transcript = EditText(this).apply {
            hint = "Speak or type a command..."
            minLines = 3
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF9AAFC2.toInt())
            setBackgroundColor(0xFF14263A.toInt())
            setPadding(14, 12, 14, 12)
        }
        page.addView(transcript, LinearLayout.LayoutParams(-1, 0, 1f))

        apiKey = EditText(this).apply {
            hint = "OpenRouter API key (kept in memory only)"
            setSingleLine(true)
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF9AAFC2.toInt())
        }
        model = EditText(this).apply {
            setText("openai/gpt-4o-mini")
            hint = "OpenRouter model ID"
            setSingleLine(true)
            setTextColor(0xFFFFFFFF.toInt())
            setHintTextColor(0xFF9AAFC2.toInt())
        }
        page.addView(apiKey, fieldParams())
        page.addView(model, fieldParams())
        page.addView(makeButton("🎙  LISTEN", 0xFF087EA4.toInt()) { checkPermissionAndListen() })
        page.addView(makeButton("RUN COMMAND", 0xFF145C8A.toInt()) { handleCommand(transcript.text.toString()) })
        page.addView(makeButton("ASK AURA AI", 0xFF234B78.toInt()) { askAI(transcript.text.toString()) })
        page.addView(makeButton("STOP VOICE", 0xFF5B3540.toInt()) { stopListening() })
        page.addView(makeButton("SPEAK RESPONSE", 0xFF315B4A.toInt()) {
            val value = transcript.text.toString().trim()
            if (value.isNotEmpty()) speak(value)
        })
        val scroll = ScrollView(this)
        scroll.addView(page)
        setContentView(scroll)
    }

    private fun fieldParams() = LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
        topMargin = 5
    }

    private fun makeButton(label: String, color: Int, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            setBackgroundColor(color)
            setTextColor(0xFFFFFFFF.toInt())
            setOnClickListener { action() }
        }

    private fun checkPermissionAndListen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), requestAudio)
        } else startListening()
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Speech recognition service unavailable. Check phone speech services."
            return
        }
        stopListening()
        recognizer = SpeechRecognizer.createSpeechRecognizer(this)
        recognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { status.text = "Listening..." }
            override fun onBeginningOfSpeech() { status.text = "Hearing you..." }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { status.text = "Processing..." }
            override fun onError(error: Int) { status.text = "Speech error $error. Please try again." }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                transcript.setText(words)
                status.text = "Recognized. Tap RUN COMMAND or ASK AURA AI."
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val words = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!words.isNullOrBlank()) transcript.setText(words)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val request = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
        }
        recognizer?.startListening(request)
    }

    private fun stopListening() {
        recognizer?.cancel()
        recognizer?.destroy()
        recognizer = null
        if (::status.isInitialized) status.text = "Ready."
    }

    private fun handleCommand(raw: String) {
        val command = raw.trim().lowercase(Locale.ROOT)
        when {
            command.contains("whatsapp") -> openPackage("com.whatsapp", "WhatsApp")
            command.contains("youtube") -> openPackage("com.google.android.youtube", "YouTube")
            command.contains("instagram") -> openPackage("com.instagram.android", "Instagram")
            command.contains("home") || command.contains("go home") -> {
                startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME))
                respond("Going to Home.")
            }
            command.contains("back") || command.contains("go back") -> {
                onBackPressed()
                respond("Going back.")
            }
            else -> respond("I understood your words. For general questions, use ASK AURA AI.")
        }
    }

    private fun openPackage(packageName: String, displayName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            startActivity(launch)
            respond("Opening $displayName.")
        } else {
            Toast.makeText(this, "$displayName is not installed.", Toast.LENGTH_LONG).show()
            respond("$displayName is not installed on this phone.")
        }
    }

    private fun askAI(question: String) {
        val key = apiKey.text.toString().trim()
        val modelId = model.text.toString().trim()
        if (key.isBlank()) {
            status.text = "Enter your OpenRouter API key first. It is not saved by this app."
            return
        }
        if (question.isBlank()) {
            status.text = "Speak or type a question first."
            return
        }
        status.text = "AURA AI is thinking..."
        executor.execute {
            try {
                val connection = (URL("https://openrouter.ai/api/v1/chat/completions").openConnection() as HttpURLConnection)
                connection.requestMethod = "POST"
                connection.connectTimeout = 20000
                connection.readTimeout = 30000
                connection.doOutput = true
                connection.setRequestProperty("Authorization", "Bearer $key")
                connection.setRequestProperty("Content-Type", "application/json")
                val body = JSONObject()
                    .put("model", modelId)
                    .put("messages", JSONArray().put(
                        JSONObject().put("role", "system").put(
                            "content",
                            "You are AURA, a concise friendly multilingual Android assistant. Understand Urdu, Hindi, English and Hinglish. Reply in the user's language. Do not claim to perform phone actions."
                        )
                    ).put(JSONObject().put("role", "user").put("content", question)))
                connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val response = stream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val json = JSONObject(response)
                val answer = if (code in 200..299) {
                    json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
                } else "API error $code: ${json.optString("error", response)}"
                runOnUiThread {
                    transcript.setText(answer)
                    status.text = "AURA response ready."
                    if (code in 200..299) speak(answer)
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Connection failed: ${e.message ?: "unknown error"}" }
            }
        }
    }

    private fun respond(message: String) {
        status.text = message
        speak(message)
    }

    private fun speak(message: String) {
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "aura_reply")
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == requestAudio && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) startListening()
        else status.text = "Microphone permission was not granted."
    }

    override fun onInit(code: Int) {
        if (code == TextToSpeech.SUCCESS) {
            tts?.language = Locale.getDefault()
            tts?.setPitch(0.86f)
            tts?.setSpeechRate(0.94f)
        }
    }

    override fun onDestroy() {
        stopListening()
        tts?.stop()
        tts?.shutdown()
        executor.shutdownNow()
        super.onDestroy()
    }
}
