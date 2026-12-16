package com.example.arabictutor

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val engine = ArabicTutorEngine()
    private val openAiApiKey = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etQuestion = findViewById<EditText>(R.id.etQuestion)
        val btnAsk = findViewById<Button>(R.id.btnAsk)
        val btnFallbackGoogle = findViewById<Button>(R.id.btnFallbackGoogle)
        val tvAnswer = findViewById<TextView>(R.id.tvAnswer)
        val webViewGoogle = findViewById<WebView>(R.id.webViewGoogle)

        webViewGoogle.settings.javaScriptEnabled = true
        webViewGoogle.webViewClient = WebViewClient()

        var lastGoogleBackupUrl: String? = null

        btnAsk.setOnClickListener {
            val question = etQuestion.text.toString().trim()
            if (question.isEmpty()) return@setOnClickListener

            tvAnswer.text = "در حال جستجوی ساده‌ترین جواب..."
            webViewGoogle.visibility = View.GONE
            btnFallbackGoogle.visibility = View.GONE

            lifecycleScope.launch {
                when (val result = engine.askQuestion(question, openAiApiKey)) {
                    is TutorResult.OfflineAnswer -> {
                        tvAnswer.text = "پاسخ آفلاین — ${result.title}\n\n${result.answer}"
                    }

                    is TutorResult.ChatGptApiAnswer -> {
                        tvAnswer.text = "پاسخ ChatGPT:\n\n${result.answer}"
                    }

                    is TutorResult.ChatGptWebWithGmail -> {
                        lastGoogleBackupUrl = result.googleBackupUrl
                        tvAnswer.text =
                            "در حال باز کردن ChatGPT در مرورگر گوشی (با جیمیل خودتان)... اگر باز نشد، دکمه آبی جستجو در گوگل را بزنید."
                        btnFallbackGoogle.visibility = View.VISIBLE

                        try {
                            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(result.chatGptUrl))
                            startActivity(browserIntent)
                        } catch (_: Exception) {
                            showGoogleInsideApp(webViewGoogle, tvAnswer, result.googleBackupUrl)
                        }
                    }

                    is TutorResult.GoogleFallback -> {
                        tvAnswer.text = result.notice
                        showGoogleInsideApp(webViewGoogle, tvAnswer, result.googleUrl)
                    }
                }
            }
        }

        btnFallbackGoogle.setOnClickListener {
            lastGoogleBackupUrl?.let { url ->
                showGoogleInsideApp(webViewGoogle, tvAnswer, url)
            }
        }
    }

    private fun showGoogleInsideApp(webView: WebView, tvStatus: TextView, url: String) {
        tvStatus.text = "نتایج جستجوی گوگل برای سوال عربی شما:"
        webView.visibility = View.VISIBLE
        webView.loadUrl(url)
    }
}
