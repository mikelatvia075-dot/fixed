package com.matchvoiceai

import android.app.Activity
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import java.util.Locale

data class Commentator(
    val name: String,
    val language: String,
    val locale: Locale,
    val style: String
)

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private lateinit var status: TextView
    private lateinit var selectedLabel: TextView
    private lateinit var listContainer: LinearLayout
    private lateinit var languageSpinner: Spinner
    private var selectedCommentator: Commentator? = null

    // These are commentator-style demo profiles, not recordings or voice clones.
    private val commentators = listOf(
        Commentator("English Match Caller", "English", Locale.UK, "Energetic, dramatic play-by-play"),
        Commentator("Spanish Match Caller", "Español", Locale("es", "ES"), "Apasionado y expresivo"),
        Commentator("Latin American Spanish Caller", "Español (LatAm)", Locale("es", "MX"), "Emoción y ritmo"),
        Commentator("French Match Caller", "Français", Locale.FRANCE, "Vif et analytique"),
        Commentator("German Match Caller", "Deutsch", Locale.GERMANY, "Direkt und taktisch"),
        Commentator("Italian Match Caller", "Italiano", Locale.ITALY, "Drammatico e appassionato"),
        Commentator("Portuguese Match Caller", "Português", Locale("pt", "BR"), "Vibrante e expressivo"),
        Commentator("Arabic Match Caller", "العربية", Locale("ar"), "حماسي وتحليلي"),
        Commentator("Swahili Match Caller", "Kiswahili", Locale("sw", "KE"), "Furaha na uchambuzi"),
        Commentator("Japanese Match Caller", "日本語", Locale.JAPAN, "実況スタイル"),
        Commentator("Chinese Match Caller", "中文", Locale.SIMPLIFIED_CHINESE, "激情解说"),
        Commentator("Dutch Match Caller", "Nederlands", Locale("nl", "NL"), "Enthousiast en helder")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)
        buildScreen()
    }

    private fun buildScreen() {
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(0xFF101820.toInt())
        }

        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(content)

        content.addView(TextView(this).apply {
            text = "⚽ MATCHVOICE AI"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        })
        content.addView(TextView(this).apply {
            text = "Live-style commentary companion for eFootball"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C7D1.toInt())
            setPadding(0, dp(6), 0, dp(18))
        })

        status = TextView(this).apply {
            text = "Preparing speech engine…"
            textSize = 13f
            setTextColor(0xFF80CBC4.toInt())
            setPadding(0, 0, 0, dp(12))
        }
        content.addView(status)

        content.addView(label("Choose commentary language"))
        val languages = listOf("All languages") + commentators.map { it.language }.distinct()
        languageSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                languages
            )
        }
        content.addView(languageSpinner)

        content.addView(label("Commentator library"))
        listContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        content.addView(listContainer)

        selectedLabel = TextView(this).apply {
            text = "Selected commentator: none"
            textSize = 15f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, dp(18), 0, dp(8))
        }
        content.addView(selectedLabel)

        val preview = Button(this).apply {
            text = "▶ Preview selected voice"
            setOnClickListener { previewSelected() }
        }
        content.addView(preview)

        val stop = Button(this).apply {
            text = "■ Stop voice"
            setOnClickListener { tts?.stop() }
        }
        content.addView(stop)

        content.addView(TextView(this).apply {
            text = "Build status: starter version"
            textSize = 12f
            setTextColor(0xFFB8C7D1.toInt())
            setPadding(0, dp(18), 0, dp(4))
        })
        content.addView(TextView(this).apply {
            text = "This first build demonstrates language selection and speech previews using voices installed on your Android phone. Real commentator recordings, live match-event recognition and screen capture will be added in later stages."
            textSize = 13f
            setTextColor(0xFFB8C7D1.toInt())
        })

        languageSpinner.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                renderCommentators(languages[position])
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }

        page.addView(scroll)
        setContentView(page)
    }

    private fun renderCommentators(language: String) {
        listContainer.removeAllViews()
        val filtered = if (language == "All languages") commentators
        else commentators.filter { it.language == language }

        filtered.forEach { person ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(12), dp(10), dp(12), dp(10))
                setBackgroundColor(0xFF1C2B36.toInt())
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.setMargins(0, dp(5), 0, dp(5))
                layoutParams = params
            }
            row.addView(TextView(this).apply {
                text = "${person.name}  •  ${person.language}"
                textSize = 16f
                setTextColor(0xFFFFFFFF.toInt())
            })
            row.addView(TextView(this).apply {
                text = person.style
                textSize = 12f
                setTextColor(0xFFB8C7D1.toInt())
                setPadding(0, dp(3), 0, dp(7))
            })
            row.addView(Button(this).apply {
                text = if (selectedCommentator == person) "Selected" else "Choose commentator"
                setOnClickListener {
                    selectedCommentator = person
                    selectedLabel.text = "Selected commentator: ${person.name} (${person.language})"
                    renderCommentators(language)
                }
            })
            listContainer.addView(row)
        }
    }

    private fun previewSelected() {
        val person = selectedCommentator
        if (person == null) {
            Toast.makeText(this, "Choose a commentator first.", Toast.LENGTH_SHORT).show()
            return
        }
        val engine = tts
        if (!ttsReady || engine == null) {
            Toast.makeText(this, "Speech engine is still loading.", Toast.LENGTH_SHORT).show()
            return
        }

        val result = engine.setLanguage(person.locale)
        if (result == TextToSpeech.LANG_MISSING_DATA ||
            result == TextToSpeech.LANG_NOT_SUPPORTED) {
            Toast.makeText(
                this,
                "This language voice is not installed. Install a compatible TTS voice in Android settings.",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val line = when (person.language) {
            "Kiswahili" -> "Mpira unaendelea! Anapiga pasi nzuri, anasonga mbele!"
            "Español", "Español (LatAm)" -> "¡Qué buena jugada! Avanza con el balón y busca el disparo."
            "Français" -> "Quelle belle action ! Il avance avec le ballon et cherche le tir."
            "Deutsch" -> "Was für eine schöne Aktion! Er geht nach vorne und sucht den Abschluss."
            "Italiano" -> "Che bella azione! Avanza con il pallone e cerca il tiro."
            "Português" -> "Que grande jogada! Avança com a bola e procura o remate."
            "العربية" -> "يا لها من هجمة رائعة! يتقدم بالكرة ويبحث عن التسديد."
            "日本語" -> "素晴らしい攻撃です。ボールを前に運び、シュートを狙います。"
            "中文" -> "漂亮的进攻！带球向前，寻找射门机会！"
            "Nederlands" -> "Wat een mooie aanval! Hij gaat naar voren en zoekt het schot."
            else -> "What a move! He drives forward with the ball, looks up, and takes the shot!"
        }
        engine.setSpeechRate(0.92f)
        engine.speak(line, TextToSpeech.QUEUE_FLUSH, null, "matchvoice_preview")
    }

    override fun onInit(statusCode: Int) {
        ttsReady = statusCode == TextToSpeech.SUCCESS
        status.text = if (ttsReady) {
            "Speech engine ready. Available voices depend on your phone's installed language packs."
        } else {
            "Speech engine unavailable on this device."
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 15f
        setTextColor(0xFFFFFFFF.toInt())
        setPadding(0, dp(12), 0, dp(6))
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
