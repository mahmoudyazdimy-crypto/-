package com.example.arabictutor

data class ArabicRule(
    val keywords: List<String>,
    val title: String,
    val simpleExplanation: String
)

object LocalArabicKnowledgeBase {

    private val rules = listOf(
        ArabicRule(
            keywords = listOf("سکون", "ساکن", "سكون"),
            title = "سکون (ـْ) چیست؟",
            simpleExplanation = """
                قدم ۱: سکون یعنی «توقف» یا «بی‌حرکت بودن» حرف.
                قدم ۲: حرفی که سکون دارد هیچ صدایی (اَ، اِ، اُ) ندارد و به تنهایی تلفظ نمی‌شود.
                قدم ۳: باید آن را به حرف قبلی بچسبانی.
                مثال ساده: در کلمه «مِنْ»، حرف «نْ» ساکن است؛ پس می‌خوانیم «مِن» و روی نون می‌ایستیم.
            """.trimIndent()
        ),
        ArabicRule(
            keywords = listOf("تشدید", "شده", "شَدَّة", "تشديد"),
            title = "تشدید (ـّ) چیست؟",
            simpleExplanation = """
                قدم ۱: تشدید یعنی یک حرف، دو بار پشت سر هم تکرار شده است.
                قدم ۲: حرف اول همیشه ساکن است (توقف دارد) و حرف دوم حرکت دارد.
                مثال ساده: کلمه «شَدَّ» در اصل «شَدْ + دَ» است؛ یعنی روی دال کمی مکث می‌کنیم و محکم می‌خوانیم.
            """.trimIndent()
        ),
        ArabicRule(
            keywords = listOf("تنوین", "تنوين", "دو زبر", "دو زیر", "دو پیش"),
            title = "تنوین (ـً ـٍ ـٌ) چیست؟",
            simpleExplanation = """
                قدم ۱: تنوین یعنی یک صدای «ن» در آخر اسم که فقط خوانده می‌شود اما نوشته نمی‌شود.
                قدم ۲: سه شکل دارد: «ـً» (اَن)، «ـٍ» (اِن)، «ـٌ» (اُن).
                مثال ساده: «كِتابٌ» خوانده می‌شود «کِتابُن» و یعنی «یک کتاب» (ناشناس / نکره).
            """.trimIndent()
        ),
        ArabicRule(
            keywords = listOf("معرفه", "نکره", "ال", "ناشناس"),
            title = "فرق معرفه و نکره به زبان خیلی ساده",
            simpleExplanation = """
                نکره (ناشناس): یعنی هر چیزی، مهم نیست دقیقاً کدام! معمولاً آخرش تنوین دارد. مثال: «كِتابٌ» = یک کتاب.
                معرفه (شناخته‌شده): یعنی دقیقاً همان کتابِ مشخص! اولش «الـ» می‌گیرد و تنوین آخرش حذف می‌شود. مثال: «الْكِتابُ» = آن کتابِ مشخص.
            """.trimIndent()
        ),
        ArabicRule(
            keywords = listOf("شمسی", "قمری", "حروف شمسی", "حروف قمری"),
            title = "حروف شمسی و قمری",
            simpleExplanation = """
                وقتی «الـ» اول کلمه می‌آید دو حالت دارد:
                ۱. قمری: صدای «ل» خوانده می‌شود. مثل «الْقَمَر» (اَلْقَمَر).
                ۲. شمسی: صدای «ل» اصلاً خوانده نمی‌شود و به جایش حرف بعدی تشدید می‌گیرد. مثل «الشَّمْس» که خوانده می‌شود «اَشَّمْس».
            """.trimIndent()
        )
    )

    private fun normalize(text: String): String {
        return text.trim()
            .replace("ي", "ی")
            .replace("ك", "ک")
            .replace(Regex("[\\u064B-\\u0652]"), "")
            .lowercase()
    }

    fun findAnswer(question: String): ArabicRule? {
        val cleanQuery = normalize(question)
        return rules.firstOrNull { rule ->
            rule.keywords.any { keyword -> cleanQuery.contains(normalize(keyword)) }
        }
    }
}
