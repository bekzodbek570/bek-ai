package uz.bekai.assistant

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private lateinit var status: TextView
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 70, 40, 40)
        }

        layout.addView(TextView(this).apply {
            text = "BEK AI"
            textSize = 32f
        })

        status = TextView(this).apply {
            text = "Salom! Men BEK AI yordamchingman."
            textSize = 18f
            setPadding(0, 30, 0, 30)
        }
        layout.addView(status)

        layout.addView(Button(this).apply {
            text = "Mikrofon xizmatini yoqish"
            setOnClickListener { requestMicAndStart() }
        })

        layout.addView(Button(this).apply {
            text = "Tinglashni to‘xtatish"
            setOnClickListener {
                stopService(Intent(this@MainActivity, WakeWordService::class.java))
                status.text = "Xizmat to‘xtatildi."
            }
        })

        layout.addView(Button(this).apply {
            text = "Ovozli javobni sinash"
            setOnClickListener {
                tts?.speak("Salom! Men BEK AI yordamchingman.", TextToSpeech.QUEUE_FLUSH, null, "bekai")
            }
        })

        setContentView(layout)
    }

    private fun requestMicAndStart() {
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
            return
        }
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            startForegroundService(Intent(this, WakeWordService::class.java))
        } else {
            startService(Intent(this, WakeWordService::class.java))
        }
        status.text = "Mikrofon xizmati yoqildi."
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        results: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, results)
        if (requestCode == 10 && results.isNotEmpty() &&
            results[0] == PackageManager.PERMISSION_GRANTED
        ) {
            requestMicAndStart()
        } else {
            Toast.makeText(this, "Mikrofon ruxsati kerak.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts?.language = Locale("uz", "UZ")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
