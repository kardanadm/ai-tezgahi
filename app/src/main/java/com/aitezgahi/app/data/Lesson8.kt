package com.aitezgahi.app.data

fun getModule8Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 8: Hakem, Ölçüm ve Maliyet",
        subtitle = "Tahmine dayalı kontrol yerine sabit test kümesi, hakem puanlaması ve token maliyeti yönetimi.",
        readTime = "5 dk okuma + 3 görev + hakem tezgâhı + eğitmen",
        sections = listOf(
            LessonSection(
                "1. Göz Kararı Değil, Ölçüm (Evals)",
                "Bir istemin 2 örnekte iyi çalışması sağlam olduğu anlamına gelmez. Gerçek kalite, sabit bir test kümesinde tekrarlı ölçümle kanıtlanır.",
                "Kural: İstemde değişiklik yaptığında aynı test sorularını yeniden çalıştırıp skoru kıyasla."
            ),
            LessonSection(
                "2. Hakem Model (LLM-as-a-Judge)",
                "Üretilen çıktıları başka bir modele net bir puanlama cetveliyle (rubric) denetleterek tutarlılığı hızla ölçebilirsin.",
                "İpucu: Hakemden önce kısa gerekçe yazmasını, en son 1-5 arası puan vermesini iste."
            ),
            LessonSection(
                "3. Token Ekonomisi ve Model Yönlendirme",
                "Çıktı tokenları girdi tokenlarından genelde 3-5 kat pahalıdır. Basit işlerde ucuz/hızlı (Flash-Lite), zor işlerde güçlü (Pro) model kullan."
            ),
            LessonSection(
                "4. Kalite, Hız ve Maliyet Dengesi",
                "En pahalı model her zaman en iyi ürün deneyimini vermez; mobilde ilk kelimenin ekrana düşme hızı (TTFT) ve akış (streaming) kritik fark yaratır."
            )
        ),
        pitfalls = listOf(
            "Tek bir güzel cevaba bakıp istemin her senaryoda çalışacağını sanmak.",
            "Hakeme 'iyi mi?' gibi muğlak soru sorup somut kriter vermemek.",
            "Basit sınıflandırma veya kısa özet işlerinde en pahalı modeli çalıştırmak."
        ),
        missions = listOf(
            LabMission(1, "Görev 1: Cevap Üret ve Maliyeti Gör", "Örnek Aday Cevap istemini Hakem Modu KAPALI çalıştır; çıktı uzunluğunu ve token maliyetini incele.", 0.3f, false, 0),
            LabMission(2, "Görev 2: Hakem Cetveliyle Puanla", "Hakem Denetimi istemini seç, Hakem Kuralını AÇ ve cevabın hangi kriterden puan kaybettiğini gör.", 0.1f, true, 1),
            LabMission(3, "Görev 3: Maliyet Optimizasyonu", "Maliyet Kıyas istemini çalıştırıp aynı işin daha az tokenla nasıl kurulacağını incele.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Sen pratik bir Stanford CS193T eğitmenisin. Konu Modül 8: Evals, LLM-as-a-Judge, Token Maliyeti ve Hız/Kalite Dengesi. Adım adım anlatım istenirse her seferinde yalnızca 1 konuyu 4-5 cümlede anlatıp devam onayı iste.",
        tutorQuickPrompts = listOf(
            "Dersi sıfırdan, adım adım anlat",
            "Bana 2 soruluk mini test yap",
            "İyi bir hakem puanlama cetveli (rubric) nasıl yazılır?"
        ),
        presets = listOf(
            "Aday Cevap Üret" to "Müşteri sorusu: 'Siparişim 3 gündür gelmedi, paramı iade edin.' Nazik ama en fazla 30 kelimelik bir destek cevabı yaz.",
            "Hakem Denetimi" to "KRİTERLER: (1) Özür dilemeli, (2) En fazla 30 kelime olmalı, (3) Sipariş numarası istemeli.\nADAY CEVAP: 'Merhaba, gecikme için üzgünüz. Hemen kontrol edebilmemiz için sipariş numaranızı paylaşabilir misiniz?'\nBu cevabı kriterlere göre puanla.",
            "Maliyet Optimizasyonu" to "Günde 10.000 kısa müşteri yorumunu 'Olumlu / Olumsuz / Nötr' olarak sınıflandıracağız. Maliyeti %70 düşürmek için 3 somut mühendislik önlemi yaz."
        ),
        toggleLabel = "Sıkı Hakem Cetveli (Rubric Modu)",
        toggleSystemPrompt = "Tarafsız bir değerlendirme hakemisin. Her kriteri GEÇTİ/KALDI olarak denetle, 1 cümle gerekçe yaz ve en sonda 10 üzerinden net puan ver.",
        glossaryIds = listOf("token", "temperature")
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 8: Evals, Judge & Cost",
        subtitle = "Replace guesswork with repeatable test sets, LLM-as-a-Judge rubrics, and token cost control.",
        readTime = "5 min read + 3 missions + eval bench + tutor",
        sections = listOf(
            LessonSection(
                "1. Measure, Don't Guess (Evals)",
                "Two good replies are not proof of reliability. Real quality comes from running a fixed test suite after every change.",
                "Rule: Re-run the same benchmark cases before and after every prompt edit."
            ),
            LessonSection(
                "2. LLM-as-a-Judge",
                "Use a structured grading rubric to score outputs automatically and catch regressions early.",
                "Tip: Require a short rationale before the final numeric score."
            ),
            LessonSection(
                "3. Token Economics & Routing",
                "Output tokens usually cost 3-5x more than input tokens. Route simple tasks to fast/lite models and reserve heavyweight models for hard reasoning."
            ),
            LessonSection(
                "4. Balancing Quality, Latency & Cost",
                "The priciest model isn't always the best UX—Time-To-First-Token (TTFT) and streaming matter hugely on mobile."
            )
        ),
        pitfalls = listOf(
            "Shipping after testing only 1-2 easy prompts.",
            "Asking a judge 'is this good?' without concrete pass/fail criteria.",
            "Using an expensive flagship model for simple classification."
        ),
        missions = listOf(
            LabMission(1, "Mission 1: Generate & Check Tokens", "Run Candidate Reply with Rubric OFF and inspect token count and cost.", 0.3f, false, 0),
            LabMission(2, "Mission 2: Score with Rubric Judge", "Pick Judge Audit, turn Rubric ON, and verify pass/fail scoring.", 0.1f, true, 1),
            LabMission(3, "Mission 3: Cut Token Spend", "Run Cost Optimization to design a leaner workflow.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 8 (Evals, LLM-as-a-Judge, Token Cost & Latency). If asked step-by-step, teach 1 topic at a time in 4-5 sentences.",
        tutorQuickPrompts = listOf(
            "Teach me this lesson step-by-step",
            "Give me a 2-question mini quiz",
            "How do I design a solid grading rubric?"
        ),
        presets = listOf(
            "Candidate Reply" to "Customer: 'My order is 3 days late, refund me.' Write a polite reply under 30 words.",
            "Judge Audit" to "CRITERIA: (1) Apologizes, (2) Under 30 words, (3) Asks for order ID.\nCANDIDATE: 'Hi, sorry for the delay. Could you share your order number so we can look into it right away?'\nGrade this reply.",
            "Cost Optimization" to "We classify 10,000 short reviews per day into Positive/Negative/Neutral. Give 3 concrete engineering changes to cut API cost by 70%."
        ),
        toggleLabel = "Strict Grading Rubric (Judge Mode)",
        toggleSystemPrompt = "Act as a strict evaluator. Mark each criterion PASS/FAIL with a 1-sentence reason, then output a final score out of 10.",
        glossaryIds = listOf("token", "temperature")
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 8: Оценка, судья и стоимость",
        subtitle = "Системные тесты вместо проверки «на глаз», модель-судья и контроль расходов на токены.",
        readTime = "5 мин чтения + 3 задания + стенд судьи + тренер",
        sections = listOf(
            LessonSection(
                "1. Измеряй, а не гадай (Evals)",
                "Два удачных ответа не гарантируют стабильность. Качество доказывается прогоном фиксированного набора тестов.",
                "Правило: после каждой правки промпта прогоняй те же контрольные примеры."
            ),
            LessonSection(
                "2. Модель-судья (LLM-as-a-Judge)",
                "Проверяй ответы другой моделью по чёткому чек-листу критериев, чтобы быстро ловить регрессии.",
                "Совет: сначала краткое обоснование, затем итоговая оценка."
            ),
            LessonSection(
                "3. Экономика токенов и маршрутизация",
                "Выходные токены обычно в 3-5 раз дороже входных. Простые задачи отдавай лёгким моделям (Flash-Lite), сложные — сильным."
            ),
            LessonSection(
                "4. Баланс качества, скорости и цены",
                "Самая дорогая модель не всегда лучшая для UX: на мобильном критична скорость первого токена (TTFT) и стриминг."
            )
        ),
        pitfalls = listOf(
            "Выпускать промпт после проверки 1-2 простых примеров.",
            "Спрашивать у судьи «хороший ли ответ?» без конкретных правил.",
            "Тратить дорогую флагманскую модель на простую классификацию."
        ),
        missions = listOf(
            LabMission(1, "Задание 1: Генерация и токены", "Запусти «Ответ кандидата» с ВЫКЛ судьёй и оцени расход токенов.", 0.3f, false, 0),
            LabMission(2, "Задание 2: Проверка судьёй", "Выбери «Аудит судьи», включи режим судьи и посмотри разбор по пунктам.", 0.1f, true, 1),
            LabMission(3, "Задание 3: Снижение цены", "Запусти «Оптимизация цены».", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 8 (Evals, LLM-as-a-Judge, стоимость токенов и скорость). При пошаговом обучении давай по 1 теме в 4-5 предложениях.",
        tutorQuickPrompts = listOf(
            "Объясни урок с нуля шаг за шагом",
            "Мини-тест из 2 вопросов",
            "Как составить хороший чек-лист для судьи?"
        ),
        presets = listOf(
            "Ответ кандидата" to "Клиент: «Заказ опаздывает на 3 дня, верните деньги». Напиши вежливый ответ до 30 слов.",
            "Аудит судьи" to "КРИТЕРИИ: (1) Есть извинение, (2) До 30 слов, (3) Запрошен номер заказа.\nОТВЕТ: «Здравствуйте, извините за задержку. Подскажите номер заказа, чтобы мы сразу проверили статус.»\nОцени ответ.",
            "Оптимизация цены" to "Мы классифицируем 10 000 отзывов в день (Позитив/Негатив/Нейтрально). Дай 3 инженерных шага, чтобы снизить расходы API на 70%."
        ),
        toggleLabel = "Строгий чек-лист судьи (Rubric)",
        toggleSystemPrompt = "Ты беспристрастный судья. Оцени каждый критерий как ПРОЙДЕНО/ПРОВАЛ с пояснением в 1 предложение и поставь итоговый балл из 10.",
        glossaryIds = listOf("token", "temperature")
    )
}
