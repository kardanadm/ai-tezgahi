package com.aitezgahi.app.data

fun getModule7Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 7: Kodlama ve Kontrol Sende",
        subtitle = "Yapay zekâya kod yazdırırken sınır koyma, test ettirme ve direksiyonu bırakmama.",
        readTime = "5 dk okuma + 3 görev + interaktif eğitmen",
        sections = listOf(
            LessonSection("1. Önce Plan, Sonra Kod", "Doğrudan 'şunu kodla' dersen model bütün dosyayı baştan yazar ve çalışan yerleri bozar. Önce 'hangi dosyanın neresi değişecek, 3 maddede planla' de.", "Kural: Onaylamadığın plana tek satır kod yazdırma."),
            LessonSection("2. Küçük ve Doğrulanabilir Adımlar", "500 satırlık tek blok yerine, her adımda çalıştırıp test edebileceğin küçük parçalar iste. Hata çıkarsa nerede çıktığı anında belli olur."),
            LessonSection("3. Hata Mesajını Aynen Yapıştır", "'Çalışmadı' demek yerine derleyici veya terminaldeki kırmızı hata satırını eksiksiz ver; modelin tahmin yürütmesini engelle."),
            LessonSection("4. Mevcut Kodu Koruma Kuralı", "'Sadece X fonksiyonunu düzelt, diğer kısımlara dokunma' sınırını açıkça koymazsan model gereksiz temizlik yapıp çalışan özellikleri silebilir.")
        ),
        pitfalls = listOf("Tek seferde tüm uygulamayı baştan yazdırmaya çalışmak.", "Hata logunu vermeden 'bozuldu, düzelt' demek.", "Üretilen kodu test etmeden üstüne 3 yeni özellik eklemek."),
        missions = listOf(
            LabMission(1, "Görev 1: Plansız Kod İsteği", "Ham İstek'i seç, Mühendislik Kuralı KAPALI çalıştır.", 0.3f, false, 0),
            LabMission(2, "Görev 2: Önce Plan ve Sınır", "Aynı istekte Kuralı AÇ ve önce plan + test adımı üretmesini gör.", 0.1f, true, 0),
            LabMission(3, "Görev 3: Hata Ayıklama", "Hata Logu örneğini kural AÇIK çalıştırıp kök neden analizini incele.", 0.1f, true, 1)
        ),
        tutorSystemPrompt = "Sen pratik bir CS193T eğitmenisin. Konu Modül 7: Coding Agents (Önce plan, küçük adım, hata logu, kapsam kilidi). Adım adım anlatımda tek tek ilerle.",
        tutorQuickPrompts = listOf("Dersi sıfırdan, adım adım anlat", "Bana 2 soruluk mini test yap", "Model çalışan kodumu bozunca ne yapmalıyım?"),
        presets = listOf(
            "Ham İstek" to "Android uygulamama karanlık/aydınlık tema geçişi ekle.",
            "Hata Logu" to "HATA: NullPointerException at MainActivity.kt:42 (engineConfig.apiKey). Mevcut yapıyı bozmadan en güvenli düzeltme planını yaz."
        ),
        toggleLabel = "Önce Plan + Kapsam Kilidi + Test",
        toggleSystemPrompt = "Doğrudan uzun kod dökme. Önce: 1) Değişecek dosyalar ve kısa plan, 2) Riskli noktalar, 3) Nasıl test edileceği. Sadece istenen yere dokun."
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 7: Coding Agents & Control",
        subtitle = "Set boundaries, enforce tests, and keep the steering wheel while coding with AI.",
        readTime = "5 min read + 3 missions + interactive tutor",
        sections = listOf(
            LessonSection("1. Plan First, Code Second", "Ask for a 3-bullet change plan before writing code so the model doesn't break working features."),
            LessonSection("2. Small Verifiable Steps", "Request small testable increments instead of 500-line rewrites."),
            LessonSection("3. Paste Exact Error Logs", "Never say 'it broke'—paste the exact compiler/runtime error line."),
            LessonSection("4. Scope Lock", "Explicitly state which function to touch and forbid unrelated refactors.")
        ),
        pitfalls = listOf("Asking for a full rewrite in one shot.", "Saying 'fix it' without error logs.", "Stacking new features on untested code."),
        missions = listOf(
            LabMission(1, "Mission 1: Unplanned Request", "Run Raw Request with Engineering Rule OFF.", 0.3f, false, 0),
            LabMission(2, "Mission 2: Plan + Scope Lock", "Turn Rule ON for the same request and compare.", 0.1f, true, 0),
            LabMission(3, "Mission 3: Error Triage", "Run Error Log with Rule ON.", 0.1f, true, 1)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 7 (Coding Agents: plan first, small steps, error logs, scope lock). Teach step-by-step if asked.",
        tutorQuickPrompts = listOf("Teach me this lesson step-by-step", "Give me a 2-question mini quiz", "How do I stop AI from breaking working code?"),
        presets = listOf(
            "Raw Request" to "Add dark/light theme toggle to my Android app.",
            "Error Log" to "ERROR: NullPointerException at MainActivity.kt:42 (engineConfig.apiKey). Give the safest fix plan without touching other files."
        ),
        toggleLabel = "Plan First + Scope Lock + Test",
        toggleSystemPrompt = "Do not dump long code first. Output: 1) Short file-by-file plan, 2) Edge cases, 3) Verification step."
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 7: Кодинг под контролем",
        subtitle = "Границы, тесты и управление ИИ при написании кода.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection("1. Сначала план, потом код", "Проси краткий план изменений до написания кода, чтобы модель не сломала рабочие части."),
            LessonSection("2. Маленькие шаги", "Делай изменения небольшими проверяемыми порциями."),
            LessonSection("3. Точный лог ошибки", "Всегда вставляй точную строку ошибки вместо фразы «не работает»."),
            LessonSection("4. Блокировка области", "Явно запрещай трогать соседние функции и файлы.")
        ),
        pitfalls = listOf("Переписывать всё приложение за один запрос.", "Не прикладывать текст ошибки.", "Добавлять новые функции поверх непроверенного кода."),
        missions = listOf(
            LabMission(1, "Задание 1: Без плана", "Запусти «Сырой запрос» с ВЫКЛ правилом.", 0.3f, false, 0),
            LabMission(2, "Задание 2: План и рамки", "Включи правило и сравни подход.", 0.1f, true, 0),
            LabMission(3, "Задание 3: Разбор ошибки", "Запусти «Лог ошибки» с ВКЛ правилом.", 0.1f, true, 1)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 7 (Кодинг с ИИ: план, малые шаги, логи, границы). При пошаговом обучении давай по 1 теме в 4-5 предложениях.",
        tutorQuickPrompts = listOf("Объясни урок с нуля шаг за шагом", "Мини-тест из 2 вопросов", "Как не дать ИИ сломать рабочий код?"),
        presets = listOf(
            "Сырой запрос" to "Добавь переключение тёмной и светлой темы в Android-приложение.",
            "Лог ошибки" to "ERROR: NullPointerException at MainActivity.kt:42. Дай безопасный план исправления без лишних правок."
        ),
        toggleLabel = "Сначала план + границы + тест",
        toggleSystemPrompt = "Не вываливай сразу весь код. Дай: 1) План правок по файлам, 2) Риски, 3) Как проверить результат."
    )
}

fun getModule9Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 9: Zihni Keskin Tutmak",
        subtitle = "Hazırcılığa düşmeden öğrenme koçu kurma ve kendi özel yapay zekâ sistemini tasarlama.",
        readTime = "5 dk okuma + 3 görev + interaktif eğitmen",
        sections = listOf(
            LessonSection("1. Bilişsel Tembellik Tuzağı", "Her cevabı kopyala-yapıştır yapmak hız kazandırır ama zamanla kendi karar ve muhakeme kasını köreltir. Yapay zekâyı 'yerine düşünen' değil, 'seni sınayan' ortak yap."),
            LessonSection("2. Sokratik Koç Modu", "Modele 'bana cevabı hemen verme; önce benim fikrimi sor, eksik yerlerimi ipucuyla buldur' kuralı koymak öğrenmeyi kalıcı kılar."),
            LessonSection("3. Kendi Kişisel İş Akışın", "Tekrar tekrar yaptığın işler için kendi sabit istem şablonlarını (Sistem Talimatı + Format + Kontrol Listesi) biriktir; her seferinde sıfırdan yazma."),
            LessonSection("4. Üretime ve Değere Dönüştürme", "Gerçek ustalık araç bilmek değil; günlük bir derdi küçük, çalışan ve başkalarının da anlayabileceği temiz bir ürüne dönüştürmektir.")
        ),
        pitfalls = listOf("Cevapları okumadan ve sorgulamadan kopyalamak.", "İyi çalışan istemleri kaydetmeyip her gün sıfırdan uğraşmak.", "Sürekli yeni araç kovalayıp eldeki projeyi bitirmemek."),
        missions = listOf(
            LabMission(1, "Görev 1: Hazır Cevap Modu", "Koç Testi'ni seç, Sokratik Mod KAPALI çalıştır.", 0.4f, false, 0),
            LabMission(2, "Görev 2: Sokratik Koç Modu", "Aynı soruda Sokratik Modu AÇ ve modelin seni nasıl düşündürdüğünü gör.", 0.3f, true, 0),
            LabMission(3, "Görev 3: Kişisel Şablon Üret", "Kişisel Sistem örneğini çalıştırıp kendi tekrar kullanılabilir istem şablonunu çıkar.", 0.3f, true, 1)
        ),
        tutorSystemPrompt = "Sen pratik bir CS193T eğitmenisin. Konu Modül 9: Staying Sharp & Custom Systems (Bilişsel tembellikten kaçınma, Sokratik koçluk, kişisel şablonlar). Adım adım anlatımda tek tek ilerle.",
        tutorQuickPrompts = listOf("Dersi sıfırdan, adım adım anlat", "Bana 2 soruluk mini test yap", "Kendi kişisel istem kütüphanemi nasıl kurarım?"),
        presets = listOf(
            "Koç Testi" to "Bir ürün fikrinin gerçekten satıp satmayacağını nasıl anlarım?",
            "Kişisel Sistem" to "Günlük hayatımda yeni bir uygulama fikri aklıma geldiğinde 5 dakikada elekten geçirmem için 4 soruluk kişisel değerlendirme şablonu tasarla."
        ),
        toggleLabel = "Sokratik Koç Modu (Hazır Cevap Verme)",
        toggleSystemPrompt = "Doğrudan hazır cevap listesi verme. Önce öğrenciye düşündürücü 2 kısa soru sor, cevabına göre adım adım yol göster."
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 9: Staying Sharp & Custom Systems",
        subtitle = "Avoid cognitive offloading, build a Socratic coach, and design your personal AI workflow.",
        readTime = "5 min read + 3 missions + interactive tutor",
        sections = listOf(
            LessonSection("1. The Cognitive Offloading Trap", "Blind copy-pasting saves minutes today but dulls your judgment over time. Use AI to challenge your thinking, not replace it."),
            LessonSection("2. Socratic Coach Mode", "Instruct the model to ask guiding questions before giving answers so real skill sticks."),
            LessonSection("3. Personal Prompt Library", "Save your best System Prompts and checklists for recurring work instead of starting from scratch."),
            LessonSection("4. Shipping Real Value", "Mastery is turning a real daily pain into a small, finished tool others can use.")
        ),
        pitfalls = listOf("Copy-pasting answers without understanding them.", "Rewriting the same prompts from scratch every day.", "Chasing shiny tools instead of finishing one project."),
        missions = listOf(
            LabMission(1, "Mission 1: Direct Answer", "Run Coach Test with Socratic Mode OFF.", 0.4f, false, 0),
            LabMission(2, "Mission 2: Socratic Coach", "Turn Socratic Mode ON and see how it guides you.", 0.3f, true, 0),
            LabMission(3, "Mission 3: Personal Template", "Run Personal System to build a reusable 5-minute filter.", 0.3f, true, 1)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 9 (Staying Sharp, Socratic coaching, personal AI systems). Teach step-by-step if asked.",
        tutorQuickPrompts = listOf("Teach me this lesson step-by-step", "Give me a 2-question mini quiz", "How do I build a personal prompt library?"),
        presets = listOf(
            "Coach Test" to "How do I know if a small product idea will actually sell?",
            "Personal System" to "Design a 4-question personal template to filter my new app ideas in 5 minutes."
        ),
        toggleLabel = "Socratic Coach Mode (No Direct Answers)",
        toggleSystemPrompt = "Do not give a ready-made answer. Ask 2 sharp guiding questions first and coach the user step-by-step."
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 9: Острый ум и своя система",
        subtitle = "Как не облениться с ИИ, настроить тренера и собрать личный рабочий процесс.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection("1. Ловушка готовых ответов", "Слепое копирование экономит минуты, но ослабляет собственное мышление. Используй ИИ как спарринг-партнёра."),
            LessonSection("2. Режим Сократа", "Попроси модель не давать готовый ответ, а наводить тебя вопросами."),
            LessonSection("3. Личная библиотека промптов", "Сохраняй удачные системные шаблоны для повторяющихся задач."),
            LessonSection("4. От идеи к продукту", "Настоящий навык — довести решение бытовой боли до небольшого готового инструмента.")
        ),
        pitfalls = listOf("Копировать ответы не вникая.", "Каждый день писать одни и те же промпты с нуля.", "Гнаться за новыми инструментами вместо завершения проекта."),
        missions = listOf(
            LabMission(1, "Задание 1: Готовый ответ", "Запусти «Тест тренера» с ВЫКЛ режимом Сократа.", 0.4f, false, 0),
            LabMission(2, "Задание 2: Режим Сократа", "Включи режим Сократа и сравни.", 0.3f, true, 0),
            LabMission(3, "Задание 3: Личный шаблон", "Запусти «Личная система».", 0.3f, true, 1)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 9 (Острый ум, метод Сократа, личная система ИИ). При пошаговом обучении давай по 1 теме в 4-5 предложениях.",
        tutorQuickPrompts = listOf("Объясни урок с нуля шаг за шагом", "Мини-тест из 2 вопросов", "Как собрать свою библиотеку промптов?"),
        presets = listOf(
            "Тест тренера" to "Как понять, будет ли продаваться идея небольшого приложения?",
            "Личная система" to "Составь шаблон из 4 вопросов, чтобы за 5 минут отсеивать новые идеи приложений."
        ),
        toggleLabel = "Режим Сократа (без готовых ответов)",
        toggleSystemPrompt = "Не давай готовый ответ сразу. Задай 2 наводящих вопроса и веди пользователя шаг за шагом."
    )
}
