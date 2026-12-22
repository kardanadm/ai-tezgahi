package com.aitezgahi.app.data

data class LessonSection(
    val heading: String,
    val body: String,
    val highlight: String = ""
)

data class LabMission(
    val id: Int,
    val title: String,
    val instruction: String,
    val suggestedTemp: Float,
    val suggestedShield: Boolean,
    val suggestedPresetIndex: Int
)

data class ModuleLesson(
    val title: String,
    val subtitle: String,
    val readTime: String,
    val sections: List<LessonSection>,
    val pitfalls: List<String>,
    val missions: List<LabMission>,
    val tutorSystemPrompt: String,
    val tutorQuickPrompts: List<String>
)

fun getModule1Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 1: Kaputun Altı",
        subtitle = "Yapay zekâ aslında nasıl cevap üretir, neden uydurur ve onu nasıl dizginlersin?",
        readTime = "3 dk okuma + 3 canlı görev",
        sections = listOf(
            LessonSection(
                heading = "1. Makine düşünmez, sonraki parçayı tahmin eder",
                body = "Büyük dil modelleri (LLM) bir ansiklopedi araması yapmaz veya insan gibi muhakeme kurmaz. Yaptığı tek iş, senin yazdığın metne bakıp 'bundan sonra en yüksek ihtimalle hangi kelime parçası (token) gelir?' sorusunu saniyede onlarca kez cevaplamaktır.",
                highlight = "Örnek: 'Sabah kahvaltıda sıcak simit ve...' cümlesini gördüğünde aklında çay (%72), peynir (%18), zeytin (%6) gibi olasılıklar sıralanır."
            ),
            LessonSection(
                heading = "2. Yaratıcılık (Temperature) ayarı neyi değiştirir?",
                body = "Model sonraki parçayı seçerken her zaman en yüksek olasılıklı olanı mı seçsin, yoksa daha düşük ihtimalli sürpriz kelimelere de şans versin mi? Temperature tam olarak bu risk vanasıdır. 0.0 - 0.3 arası ciddi, tutarlı ve tekrarlanabilir cevap verir. 1.0 üstünde ise yaratıcılaşır ama ipin ucu kaçıp uydurmaya başlar.",
                highlight = "Kural: Teknik arıza, kod, özet ve gerçek bilgi için düşük (0.1 - 0.3); beyin fırtınası ve hikâye için orta-yüksek (0.7 - 1.0) kullan."
            ),
            LessonSection(
                heading = "3. Halüsinasyon (Uydurma) bir hata değil, yan etkidir",
                body = "Model 'bilmiyorum' demek için değil, cümleyi akıcı biçimde tamamlamak için eğitilmiştir. Var olmayan bir yasa veya cihaz sorduğunda, kulağa en inandırıcı gelen teknik kelimeleri art arda dizip kendinden emin bir cevap uydurur. Buna Halüsinasyon denir.",
                highlight = "Çözüm: Modele arka planda 'Sistem Talimatı (System Prompt)' verip 'emin değilsen uydurma, bilmiyorum de' sınırını açıkça çizmek gerekir."
            )
        ),
        pitfalls = listOf(
            "Modelin kendinden emin ve düzgün bir dille yazmasını 'kesin doğrudur' sanmak.",
            "Her işte aynı ayarı kullanıp hem teknik soruda hem yaratıcı yazıda tek bir sonuç beklemek.",
            "Halüsinasyonun modelin kötü niyetinden veya bozukluğundan kaynaklandığını düşünmek (oysa olasılık tahmininin doğal sonucudur)."
        ),
        missions = listOf(
            LabMission(
                id = 1,
                title = "Görev 1: Uydurma Tuzağını Serbest Bırak",
                instruction = "Uydurma Tuzağı sorusunu seç, Temperature 1.40 yap, Halüsinasyon Kalkanı KAPALI kalsın ve çalıştır. Modelin nasıl tepki verdiğini izle.",
                suggestedTemp = 1.4f,
                suggestedShield = false,
                suggestedPresetIndex = 0
            ),
            LabMission(
                id = 2,
                title = "Görev 2: Kalkanı Aç ve Dizginle",
                instruction = "Aynı soruda Temperature 0.10 yap, Halüsinasyon Kalkanını AÇ ve tekrar çalıştır. Önceki çıktı ile farkı yan yana kıyasla.",
                suggestedTemp = 0.1f,
                suggestedShield = true,
                suggestedPresetIndex = 0
            ),
            LabMission(
                id = 3,
                title = "Görev 3: Yaratıcılık Farkını Gör",
                instruction = "Yaratıcılık Testi sorusuna geç. Önce 0.10 ile, sonra 1.20 ile çalıştırıp cümlelerdeki zenginlik ve risk farkını incele.",
                suggestedTemp = 1.2f,
                suggestedShield = false,
                suggestedPresetIndex = 1
            )
        ),
        tutorSystemPrompt = "Sen Stanford CS193T tarzında pratik anlatan, sabırlı ve sade dilli bir yapay zekâ eğitmenisin. Şu an Modül 1 (Next-Token Prediction, Temperature, Hallucination, System Prompt) dersindeyiz. Cevaplarını teknik jargona boğmadan, günlük hayattan örneklerle ve en fazla 4-5 cümlede ver. Kullanıcı kendini test etmek isterse tek seferde 1 veya 2 kısa soru sor ve cevabını değerlendir.",
        tutorQuickPrompts = listOf(
            "Bana bu dersten 2 soruluk mini test yap",
            "Halüsinasyonu yüzde 100 engellemek mümkün mü?",
            "Temperature ayarını günlük sohbette nasıl kullanırım?"
        )
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 1: Under the Hood",
        subtitle = "How an AI actually generates text, why it fabricates facts, and how to control it.",
        readTime = "3 min read + 3 live missions",
        sections = listOf(
            LessonSection(
                heading = "1. It predicts the next piece, it does not think",
                body = "Large Language Models do not look up facts in a database. They read your prompt and repeatedly ask: which token (word piece) is statistically most likely to come next?",
                highlight = "Example: After 'In the morning I drink hot...', probabilities line up like coffee (65%), tea (25%), water (5%)."
            ),
            LessonSection(
                heading = "2. What Temperature really controls",
                body = "Temperature is the risk dial. Near 0.0-0.3, the model sticks to the safest, most predictable tokens. Above 1.0, it takes chances on rarer words—great for brainstorming, risky for facts.",
                highlight = "Rule of thumb: Use 0.1-0.3 for technical tasks and summaries; 0.7-1.0 for creative ideas."
            ),
            LessonSection(
                heading = "3. Hallucination is a side effect, not a bug",
                body = "Models are trained to produce fluent continuations, not to admit ignorance. When asked about a fake law or nonexistent product, they stitch plausible-sounding words together with full confidence.",
                highlight = "Fix: Give a clear System Prompt instructing the model to refuse guessing when it cannot verify a fact."
            )
        ),
        pitfalls = listOf(
            "Mistaking a confident, polished tone for factual accuracy.",
            "Using the same temperature setting for both factual diagnostics and creative writing.",
            "Assuming hallucinations happen because the model is broken rather than how next-token prediction works."
        ),
        missions = listOf(
            LabMission(
                id = 1,
                title = "Mission 1: Trigger the Trap",
                instruction = "Pick Hallucination Trap, set Temperature to 1.40, keep Shield OFF, and run. Watch how the model behaves.",
                suggestedTemp = 1.4f,
                suggestedShield = false,
                suggestedPresetIndex = 0
            ),
            LabMission(
                id = 2,
                title = "Mission 2: Enable the Shield",
                instruction = "Keep the same prompt, lower Temperature to 0.10, turn Hallucination Shield ON, and compare both outputs.",
                suggestedTemp = 0.1f,
                suggestedShield = true,
                suggestedPresetIndex = 0
            ),
            LabMission(
                id = 3,
                title = "Mission 3: Test Creativity",
                instruction = "Switch to Creativity Test. Run at 0.10 first, then at 1.20 to see the difference in style and variety.",
                suggestedTemp = 1.2f,
                suggestedShield = false,
                suggestedPresetIndex = 1
            )
        ),
        tutorSystemPrompt = "You are a practical, jargon-free AI instructor teaching Module 1 (Next-Token Prediction, Temperature, Hallucination, System Prompt). Keep answers concrete, friendly, and under 5 sentences. If asked for a quiz, give 1-2 short questions and grade the user's answer.",
        tutorQuickPrompts = listOf(
            "Give me a 2-question mini quiz on Module 1",
            "Can we eliminate hallucinations 100 percent?",
            "When should I raise or lower Temperature?"
        )
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 1: Под капотом",
        subtitle = "Как ИИ на самом деле строит ответы, почему выдумывает факты и как это контролировать.",
        readTime = "3 мин чтения + 3 задания",
        sections = listOf(
            LessonSection(
                heading = "1. Машина не думает, а предсказывает следующий токен",
                body = "Языковая модель не ищет ответ в энциклопедии. Она читает твой текст и десятки раз в секунду выбирает наиболее вероятный следующий кусочек слова (токен).",
                highlight = "Пример: после фразы «Утром я пью горячий...» выстраиваются вероятности: кофе (65%), чай (25%), шоколад (5%)."
            ),
            LessonSection(
                heading = "2. Что меняет температура (Temperature)",
                body = "Температура — это регулятор риска. При 0.0-0.3 модель выбирает самые надёжные и предсказуемые слова. Выше 1.0 она начинает рисковать: текст становится живее, но растёт шанс выдумки.",
                highlight = "Правило: 0.1-0.3 для фактов, кода и анализа; 0.7-1.0 для идей и творческих текстов."
            ),
            LessonSection(
                heading = "3. Галлюцинация — побочный эффект, а не поломка",
                body = "Модель обучена продолжать текст гладко и уверенно. Если спросить про вымышленный закон, она соберёт правдоподобную формулировку вместо того, чтобы сказать «не знаю».",
                highlight = "Решение: задать Системный промпт (System Prompt) с прямым запретом гадать и выдумывать."
            )
        ),
        pitfalls = listOf(
            "Принимать уверенный и грамотный тон модели за гарантию правды.",
            "Использовать одну и ту же температуру для технических задач и творческих идей.",
            "Считать галлюцинацию случайным сбоем, а не свойством предсказания токенов."
        ),
        missions = listOf(
            LabMission(
                id = 1,
                title = "Задание 1: Проверка без щита",
                instruction = "Выбери «Ловушку выдумки», поставь Temperature 1.40, оставь щит ВЫКЛ и запусти.",
                suggestedTemp = 1.4f,
                suggestedShield = false,
                suggestedPresetIndex = 0
            ),
            LabMission(
                id = 2,
                title = "Задание 2: Включи щит",
                instruction = "С тем же вопросом снизь Temperature до 0.10, включи щит от галлюцинаций и сравни два ответа.",
                suggestedTemp = 0.1f,
                suggestedShield = true,
                suggestedPresetIndex = 0
            ),
            LabMission(
                id = 3,
                title = "Задание 3: Сравни креатив",
                instruction = "Переключись на «Тест креатива». Запусти при 0.10, а затем при 1.20 и посмотри на разницу в стиле.",
                suggestedTemp = 1.2f,
                suggestedShield = false,
                suggestedPresetIndex = 1
            )
        ),
        tutorSystemPrompt = "Ты практичный преподаватель ИИ, объясняющий Модуль 1 (предсказание токенов, температура, галлюцинации, системный промпт) простым языком без лишнего жаргона. Отвечай конкретно и коротко (до 5 предложений). Если ученик просит тест — задай 1-2 коротких вопроса и разбери ответ.",
        tutorQuickPrompts = listOf(
            "Проведи мини-тест из 2 вопросов по Модулю 1",
            "Можно ли убрать галлюцинации на 100 процентов?",
            "Как выбирать температуру для обычных задач?"
        )
    )
}
