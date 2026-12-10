
package uz.bekai.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private lateinit var listenButton: Button
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var ttsReady = false

    private val bg = Color.rgb(7, 14, 32)
    private val card = Color.rgb(17, 29, 55)
    private val blue = Color.rgb(45, 130, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(166, 185, 215)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg

        tts = TextToSpeech(this, this)

        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            speechRecognizer =
                SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(recognitionListener)
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(20))
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(TextView(this).apply {
            text = "✦  BEK AI"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(8))
        })

        content.addView(TextView(this).apply {
            text = "JARVIS uslubidagi aqlli yordamchi"
            textSize = 15f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(28))
        })

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(28), dp(18), dp(28))
            background = rounded(card, 24)
        }

        hero.addView(TextView(this).apply {
            text = "◉"
            textSize = 66f
            gravity = Gravity.CENTER
            setTextColor(blue)
        })

        hero.addView(TextView(this).apply {
            text = "Salom! Men BEK AI"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        })

        status = TextView(this).apply {
            text = "Buyruq berishingizni kutyapman."
            textSize = 14f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(8))
        }

        hero.addView(status)

        content.addView(
            hero,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(25)
            }
        )

        addSection(content, "JARVIS OVOZLI BOSHQARUV")

        listenButton = addButton(
            content,
            "🎙  GAPIRISH UCHUN BOSING",
            blue
        ) {
            requestMicAndListen()
        }

        addButton(
            content,
            "■  TINGLASHNI TO‘XTATISH",
            Color.rgb(45, 57, 82)
        ) {
            speechRecognizer?.cancel()
            listenButton.text = "🎙  GAPIRISH UCHUN BOSING"
            status.text = "Tinglash to‘xtatildi."
        }

        addSection(content, "YORDAMCHI")

        addButton(
            content,
            "🔊  OVOZNI SINASH",
            Color.rgb(28, 91, 165)
        ) {
            speak("Salom! Men BEK AI. Sizga qanday yordam beray?")
        }

        content.addView(TextView(this).apply {
            text = "BEK AI  •  Aqlli yordamchi"
            textSize = 12f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, dp(30), 0, dp(15))
        })

        scroll.addView(content)

        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
    }

    private val recognitionListener =
        object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
                status.text = "Eshitib turibman... Gapiring."
            }

            override fun onBeginningOfSpeech() {
                status.text = "Ovozingizni tinglayapman..."
            }

            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                status.text = "Buyruqni tushunyapman..."
            }

            override fun onError(error: Int) {
                listenButton.text = "🎙  GAPIRISH UCHUN BOSING"

                status.text = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH ->
                        "Gapni tushunmadim. Qayta urinib ko‘ring."

                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT ->
                        "Ovoz eshitilmadi."

                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Ovoz xizmati uchun internet kerak bo‘lishi mumkin."

                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        "Mikrofon ruxsati berilmagan."

                    else -> "Ovoz tanishda xatolik yuz berdi."
                }
            }

            override fun onResults(results: Bundle?) {
                listenButton.text = "🎙  GAPIRISH UCHUN BOSING"

                val matches = results?.getStringArrayList(
                    SpeechRecognizer.RESULTS_RECOGNITION
                )

                val command = matches?.firstOrNull()

                if (command.isNullOrBlank()) {
                    status.text = "Buyruq aniqlanmadi."
                } else {
                    status.text = "Siz: $command"
                    handleVoiceCommand(command)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }

    private fun requestMicAndListen() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                10
            )
            return
        }

        startListening()
    }

    private fun startListening() {
        val recognizer = speechRecognizer

        if (recognizer == null) {
            status.text = "Telefonda ovoz tanish xizmati topilmadi."
            return
        }

        try {
            val intent = Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH
            ).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "uz-UZ")
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
                    "uz-UZ"
                )
                putExtra(
                    RecognizerIntent.EXTRA_PARTIAL_RESULTS,
                    false
                )
                putExtra(
                    RecognizerIntent.EXTRA_PREFER_OFFLINE,
                    true
                )
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            }

            listenButton.text = "●  TINGLAYAPMAN..."
            recognizer.startListening(intent)

        } catch (e: Exception) {
            listenButton.text = "🎙  GAPIRISH UCHUN BOSING"
            status.text = "Ovoz tanishni boshlash imkoni bo‘lmadi."

            Toast.makeText(
                this,
                e.message ?: "Ovoz xizmati xatosi",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun handleVoiceCommand(rawCommand: String) {
        val command = rawCommand.lowercase(Locale.ROOT)
            .replace("’", "'")
            .replace(
                Regex("[^\\p{L}\\p{N} ]"),
                " "
            )
            .replace(Regex("\\s+"), " ")
            .trim()

        when {
            command.contains("wifi") ||
            command.contains("wi fi") -> {
                openSystemPage(
                    Intent(android.provider.Settings.ACTION_WIFI_SETTINGS),
                    "Wi-Fi sozlamalarini ochyapman."
                )
            }

            command.contains("bluetooth") -> {
                openSystemPage(
                    Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS),
                    "Bluetooth sozlamalarini ochyapman."
                )
            }

            command.contains("kamera") -> {
                openSystemPage(
                    Intent("android.media.action.IMAGE_CAPTURE"),
                    "Kamerani ochyapman."
                )
            }

            command.contains("budilnik") ||
            command.contains("signal") -> {
                openSystemPage(
                    Intent(android.provider.AlarmClock.ACTION_SHOW_ALARMS),
                    "Budilniklarni ochyapman."
                )
            }

            command.contains("telefon") &&
            (command.contains("qo'ng'iroq") ||
             command.contains("qongiroq")) -> {
                openSystemPage(
                    Intent(Intent.ACTION_DIAL),
                    "Telefon ilovasini ochyapman."
                )
            }

            else -> openInstalledApp(command)
        }
    }

    private fun openInstalledApp(command: String) {
        val launcher = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)

        val apps = packageManager.queryIntentActivities(
            launcher,
            0
        )

        val match = apps.firstOrNull { info ->
            val label = info.loadLabel(packageManager)
                .toString()
                .lowercase(Locale.ROOT)

            label.isNotBlank() && command.contains(label)
        }

        if (match != null) {
            val packageName = match.activityInfo.packageName
            val launchIntent =
                packageManager.getLaunchIntentForPackage(packageName)

            if (launchIntent != null) {
                val appName =
                    match.loadLabel(packageManager).toString()

                speak("$appName ilovasini ochyapman.")

                try {
                    startActivity(launchIntent)
                } catch (_: Exception) {
                    status.text = "$appName ilovasini ochib bo‘lmadi."
                }

                return
            }
        }

        status.text = "Bu ilovani topa olmadim: $command"
        speak("Kechirasiz, bu ilovani topa olmadim.")
    }

    private fun openSystemPage(
        intent: Intent,
        response: String
    ) {
        try {
            if (intent.resolveActivity(packageManager) != null) {
                speak(response)
                startActivity(intent)
            } else {
                status.text = "Bu funksiya telefonda mavjud emas."
            }
        } catch (_: Exception) {
            status.text = "Amalni bajarib bo‘lmadi."
        }
    }

    private fun speak(message: String) {
        status.text = message

        if (ttsReady) {
            tts?.speak(
                message,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "bekai_reply"
            )
        }
    }

    private fun addSection(
        parent: LinearLayout,
        text: String
    ) {
        parent.addView(TextView(this).apply {
            this.text = text
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(muted)
            setPadding(dp(4), dp(8), 0, dp(12))
        })
    }

    private fun addButton(
        parent: LinearLayout,
        text: String,
        color: Int,
        action: () -> Unit
    ): Button {
        val button = Button(this).apply {
            this.text = text
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            isAllCaps = false
            background = rounded(color, 16)
            setPadding(dp(10), dp(13), dp(10), dp(13))
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(62)
            ).apply {
                bottomMargin = dp(13)
            }
        )

        return button
    }

    private fun rounded(
        color: Int,
        radius: Int
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        results: IntArray
    ) {
        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            results
        )

        if (requestCode == 10 &&
            results.isNotEmpty() &&
            results[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startListening()
        } else {
            Toast.makeText(
                this,
                "Mikrofon uchun ruxsat kerak.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("uz", "UZ"))

            ttsReady =
                result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED

            if (!ttsReady) {
                runOnUiThread {
                    status.text =
                        "O‘zbekcha ovoz tizimi telefonda mavjud emas."
                }
            }
        }
    }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        speechRecognizer = null
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
