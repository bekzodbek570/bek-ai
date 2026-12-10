package uz.bekai.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var status: TextView
    private var tts: TextToSpeech? = null

    private val bg = Color.rgb(7, 14, 32)
    private val card = Color.rgb(17, 29, 55)
    private val blue = Color.rgb(45, 130, 255)
    private val white = Color.WHITE
    private val muted = Color.rgb(166, 185, 215)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0

        tts = TextToSpeech(this, this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(28), dp(22), dp(20))
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val top = TextView(this).apply {
            text = "✦  BEK AI"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(8))
        }
        content.addView(top)

        val subtitle = TextView(this).apply {
            text = "Sizning aqlli ovozli yordamchingiz"
            textSize = 15f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(28))
        }
        content.addView(subtitle)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(28), dp(18), dp(28))
            background = rounded(card, 24)
        }

        val icon = TextView(this).apply {
            text = "◉"
            textSize = 66f
            gravity = Gravity.CENTER
            setTextColor(blue)
        }
        hero.addView(icon)

        val title = TextView(this).apply {
            text = "Salom! Men BEK AI"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(8))
        }
        hero.addView(title)

        status = TextView(this).apply {
            text = "Yordam berishga tayyorman."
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

        addSection(content, "OVOZLI BOSHQARUV")

        addButton(
            content,
            "🎙  MIKROFONNI YOQISH",
            blue
        ) {
            requestMicAndStart()
        }

        addButton(
            content,
            "■  TINGLASHNI TO‘XTATISH",
            Color.rgb(45, 57, 82)
        ) {
            stopService(Intent(this, WakeWordService::class.java))
            status.text = "Mikrofon xizmati to‘xtatildi."
        }

        addSection(content, "YORDAMCHI")

        addButton(
            content,
            "🔊  OVOZLI JAVOBNI SINASH",
            Color.rgb(28, 91, 165)
        ) {
            val engine = tts
            if (engine != null) {
                engine.speak(
                    "Salom! Men BEK AI yordamchingman. Sizga qanday yordam beray?",
                    TextToSpeech.QUEUE_FLUSH,
                    null,
                    "bekai"
                )
            } else {
                status.text = "Ovoz tizimi tayyorlanmoqda."
            }
        }

        val footer = TextView(this).apply {
            text = "BEK AI  •  Aqlli yordamchi"
            textSize = 12f
            setTextColor(muted)
            gravity = Gravity.CENTER
            setPadding(0, dp(35), 0, dp(15))
        }
        content.addView(footer)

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

    private fun addSection(parent: LinearLayout, text: String) {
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
    ) {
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
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun requestMicAndStart() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(
                arrayOf(Manifest.permission.RECORD_AUDIO),
                10
            )
            return
        }

        try {
            val intent = Intent(this, WakeWordService::class.java)
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(intent)
            } else {
                startService(intent)
            }
            status.text = "Mikrofon xizmati ishga tushirildi."
        } catch (e: Exception) {
            status.text = "Xizmatni ishga tushirib bo‘lmadi."
            Toast.makeText(
                this,
                e.message ?: "Noma'lum xato",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        results: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, results)

        if (requestCode == 10 &&
            results.isNotEmpty() &&
            results[0] == PackageManager.PERMISSION_GRANTED
        ) {
            requestMicAndStart()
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
            if (result == TextToSpeech.LANG_MISSING_DATA ||
                result == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                runOnUiThread {
                    status.text = "O‘zbekcha ovoz tizimda mavjud emas."
                }
            }
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
