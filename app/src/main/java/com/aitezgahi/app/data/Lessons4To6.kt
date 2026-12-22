package com.aitezgahi.app.data

fun getModule4Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 4: Kaynak Yönetimi",
        subtitle = "Modele 'kafandan atma, sadece şu belgeye bak' diyerek halüsinasyonu bastırma.",
        readTime = "5 dk okuma + 3 görev + interaktif eğitmen",
        sections = listOf(
            LessonSection("1. Grounding (Belgeye Dayandırma) nedir?", "Modelin kendi eğitim hafızasına güvenmek yerine, cevabını senin önüne koyduğun kesin metne (sözleşme, kılavuz, not) kilitlemektir.", "Kural: 'Sadece aşağıdaki metni kullan; metinde yoksa Belgede Yok de.'"),
            LessonSection("2. RAG (Alıp Getirme Destekli Üretim) mantığı", "Devasa bir arşivi tek seferde modele yapıştıramazsın. RAG sistemleri önce soruna en alakalı 3-5 paragrafı bulup getirir, sonra modele 'bunlara bakarak cevapla' der."),
            LessonSection("3. Alıntı Zorunluluğu", "Modelden her iddianın yanına belgedeki ilgili cümleyi veya madde numarasını eklemesini istemek, uydurma oranını dramatik biçimde düşürür."),
            LessonSection("4. Çelişkili veya Eksik Belge", "Belgede yazmayan bir şeyi sorduğunda model boşluğu kendi genel kültürüyle doldurmaya çalışır. Açıkça 'genel bilgini kullanma' sınırı çizmelisin.")
        ),
        pitfalls = listOf("Belgeyi verip 'sadece buna bağlı kal' kuralını yazmamak.", "Çok uzun belgede alıntı istemeden özete körü körüne güvenmek.", "Modelin kendi eski bilgisini belgenin önüne geçirmesine izin vermek."),
        missions = listOf(
            LabMission(1, "Görev 1: Kural Kapalıyken Dene", "Kira Sözleşmesi testini seç, Belge Kilidi KAPALI çalıştır. Modelin belgede olmayan bilgiyi nasıl tahmin ettiğine bak.", 0.4f, false, 0),
            LabMission(2, "Görev 2: Belge Kilidini Aç", "Aynı soruda Belge Kilidini AÇ ve çalıştır. Modelin 'belgede yok' sınırına uyduğunu gör.", 0.1f, true, 0),
            LabMission(3, "Görev 3: Alıntılı Cevap İste", "Alıntı Testi'ni seçip kilit AÇIK çalıştır; her bilginin kaynağını satır satır gör.", 0.1f, true, 1)
        ),
        tutorSystemPrompt = "Sen pratik bir CS193T eğitmenisin. Konu Modül 4: Grounding, RAG ve Belgeye Dayalı Cevap. Adım adım anlatım istenirse tek tek konularla 4-5 cümlede ilerle.",
        tutorQuickPrompts = listOf("Dersi sıfırdan, adım adım anlat", "Bana 2 soruluk mini test yap", "RAG ile normal sohbetin farkı ne?"),
        presets = listOf(
            "Belgede Yok Tuzağı" to "BELGE: 'Cihaz 24V DC ile çalışır. Garanti süresi 2 yıldır. Suya dayanıklı değildir.'\nSORU: Cihazın batarya kapasitesi kaç mAh ve garanti süresi ne kadar?",
            "Alıntı Testi" to "BELGE: 'Madde 1: İade süresi 14 gündür. Madde 2: Açılmış yazılım paketleri iade edilemez.'\nSORU: Açılmış bir yazılımı 5 gün sonra iade edebilir miyim? Madde numarasıyla cevapla."
        ),
        toggleLabel = "Sıkı Belge Kilidi (Grounding)",
        toggleSystemPrompt = "Yalnızca verilen BELGE içindeki bilgileri kullan. Belgede açıkça yazmayan her soru için 'Bu bilgi belgede yer almıyor' de; asla dış bilgi veya tahmin ekleme."
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 4: Grounding & RAG",
        subtitle = "Force the model to answer strictly from your documents instead of guessing.",
        readTime = "5 min read + 3 missions + interactive tutor",
        sections = listOf(
            LessonSection("1. What is Grounding?", "Locking the model's answer to a provided source text (manual, contract, notes) rather than its training memory.", "Rule: 'Use ONLY the text below; if missing, say Not in document.'"),
            LessonSection("2. How RAG Works", "Instead of pasting an entire library, Retrieval-Augmented Generation fetches the 3-5 most relevant chunks first, then asks the model to answer from them."),
            LessonSection("3. Require Citations", "Asking for exact quotes or clause numbers next to every claim sharply reduces fabrication."),
            LessonSection("4. Handling Missing Info", "Without an explicit ban, models silently fill gaps using outside memory.")
        ),
        pitfalls = listOf("Pasting a doc without forbidding outside knowledge.", "Trusting summaries without asking for exact citations.", "Letting model priors override updated documents."),
        missions = listOf(
            LabMission(1, "Mission 1: Lock OFF", "Run Missing Info Trap with Document Lock OFF and see if it guesses.", 0.4f, false, 0),
            LabMission(2, "Mission 2: Lock ON", "Turn Document Lock ON for the same prompt and compare.", 0.1f, true, 0),
            LabMission(3, "Mission 3: Citation Check", "Run Citation Test with Lock ON to verify exact clause references.", 0.1f, true, 1)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 4 (Grounding, RAG, Citations). If asked step-by-step, teach 1 topic at a time in 4-5 sentences.",
        tutorQuickPrompts = listOf("Teach me this lesson step-by-step", "Give me a 2-question mini quiz", "How is RAG different from normal chat?"),
        presets = listOf(
            "Missing Info Trap" to "DOC: 'Device runs on 24V DC. Warranty is 2 years. Not waterproof.'\nQUESTION: What is the battery capacity in mAh and the warranty period?",
            "Citation Test" to "DOC: 'Clause 1: Returns allowed within 14 days. Clause 2: Opened software cannot be returned.'\nQUESTION: Can I return opened software after 5 days? Cite the clause."
        ),
        toggleLabel = "Strict Document Lock (Grounding)",
        toggleSystemPrompt = "Use ONLY facts explicitly stated in DOC. For anything missing, reply 'Not stated in the document.' Never use outside knowledge."
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 4: Опора на источники и RAG",
        subtitle = "Как заставить модель отвечать строго по документу и не додумывать.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection("1. Что такое Grounding?", "Привязка ответа строго к твоему тексту (договору, инструкции), а не к общей памяти модели."),
            LessonSection("2. Принцип RAG", "Система сначала находит 3-5 нужных абзацев в базе, а затем просит модель ответить строго по ним."),
            LessonSection("3. Требование цитат", "Просьба указывать номер пункта или точную цитату резко снижает выдумки."),
            LessonSection("4. Пробелы в тексте", "Без прямого запрета модель незаметно дописывает недостающее из своей памяти.")
        ),
        pitfalls = listOf("Дать документ, но не запретить внешние знания.", "Доверять пересказу без ссылок на пункты.", "Не проверять, что именно модель взяла из текста."),
        missions = listOf(
            LabMission(1, "Задание 1: Без блокировки", "Запусти «Ловушку пробела» с ВЫКЛ правилом.", 0.4f, false, 0),
            LabMission(2, "Задание 2: Включи блокировку", "Включи «Строгую опору» и сравни ответ.", 0.1f, true, 0),
            LabMission(3, "Задание 3: Проверка цитат", "Запусти «Тест цитат» с ВКЛ правилом.", 0.1f, true, 1)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 4 (Grounding, RAG, цитаты). При пошаговом обучении давай по 1 теме в 4-5 предложениях.",
        tutorQuickPrompts = listOf("Объясни урок с нуля шаг за шагом", "Мини-тест из 2 вопросов", "Чем RAG отличается от обычного чата?"),
        presets = listOf(
            "Ловушка пробела" to "ДОКУМЕНТ: «Питание 24V DC. Гарантия 2 года. Не водонепроницаем.»\nВОПРОС: Какова ёмкость батареи в мАч и срок гарантии?",
            "Тест цитат" to "ДОКУМЕНТ: «Пункт 1: Возврат 14 дней. Пункт 2: Вскрытое ПО возврату не подлежит.»\nВОПРОС: Можно ли вернуть вскрытое ПО через 5 дней? Укажи пункт."
        ),
        toggleLabel = "Строгая опора на документ",
        toggleSystemPrompt = "Используй ТОЛЬКО факты из блока ДОКУМЕНТ. Если данных нет, ответь «В документе этого нет». Не додумывай."
    )
}

fun getModule5Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 5: Derin Araştırma ve Kanıt Avı",
        subtitle = "Büyük soruları alt parçalara bölüp çelişkili iddiaları çapraz kontrol etme.",
        readTime = "5 dk okuma + 3 görev + interaktif eğitmen",
        sections = listOf(
            LessonSection("1. Tek soruyla derin araştırma olmaz", "'Hangi güneş panelini alayım?' gibi geniş bir soru yüzeysel özet getirir. Doğru yöntem soruyu önce 4-5 alt başlığa (maliyet, verim, bakım, risk) bölmektir."),
            LessonSection("2. Çapraz Kontrol (Karşıt Görüş İste)", "Bir fikre veya ürüne âşık olduğunda modele 'bunu öv' dersen seni destekler. Gerçek araştırma için 'bu fikrin batacağı 3 senaryoyu ve karşıt kanıtları yaz' demelisin."),
            LessonSection("3. Kanıt Hiyerarşisi", "Forum yorumu ile resmi teknik doküman aynı ağırlıkta değildir. Modelden iddiaları 'kesin veri' ve 'tahmin/yorum' diye ikiye ayırmasını iste."),
            LessonSection("4. Karar Matrisi", "Araştırmanın sonunda dağınık paragraflar yerine, kriterlere göre puanlanmış kısa bir kıyas tablosu istemek karar vermeyi kolaylaştırır.")
        ),
        pitfalls = listOf("Tek geniş soruyla nihai yatırım veya ürün kararı vermek.", "Sadece kendi fikrini doğrulayan sorular sormak (Confirmation Bias).", "Kesin veri ile tahminleri aynı cümlede karıştırmak."),
        missions = listOf(
            LabMission(1, "Görev 1: Tek Taraflı Soru", "Geniş Soru'yu seç, Eleştirel Kural KAPALI çalıştır.", 0.5f, false, 0),
            LabMission(2, "Görev 2: Şeytanın Avukatı", "Çapraz Kontrol'e geç, Kuralı AÇ ve riskleri ortaya çıkar.", 0.2f, true, 1),
            LabMission(3, "Görev 3: Karar Matrisi", "Karar Matrisi örneğini çalıştırıp yapılandırılmış kıyaslamayı gör.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Sen pratik bir CS193T eğitmenisin. Konu Modül 5: Deep Research (Soruyu parçalama, çapraz kontrol, şeytanın avukatı, kanıt ayrımı). Adım adım anlatımda tek tek ilerle.",
        tutorQuickPrompts = listOf("Dersi sıfırdan, adım adım anlat", "Bana 2 soruluk mini test yap", "Bir fikri nasıl çapraz kontrol ederim?"),
        presets = listOf(
            "Geniş Soru" to "Küçük bir mikro-SaaS uygulaması yapmak mantıklı mı?",
            "Çapraz Kontrol" to "Mikro-SaaS fikri için: 1) Başarılı olma şartları, 2) İlk 3 ayda batma nedenleri, 3) Hangi varsayımlarım test edilmeli?",
            "Karar Matrisi" to "Ücretsiz reklamlı model vs. 3 dolarlık tek seferlik satış modelini Gelir Hızı, Bakım Yükü ve Kullanıcı Tepkisi açısından kısa bir tabloda kıyasla."
        ),
        toggleLabel = "Kanıt / Varsayım Ayrımı ve Eleştirel Bakış",
        toggleSystemPrompt = "Övgü ve iyimserlikten kaçın. Her cevabı 'Kesin Gerçekler', 'Riskler/Karşıt Görüş' ve 'Test Edilecek Varsayımlar' olarak ayır."
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 5: Deep Research & Evidence",
        subtitle = "Decompose big questions and cross-check conflicting claims.",
        readTime = "5 min read + 3 missions + interactive tutor",
        sections = listOf(
            LessonSection("1. Decompose Before Researching", "Broad questions produce shallow summaries. Break big topics into 4-5 sub-questions (cost, trade-offs, failure modes) first."),
            LessonSection("2. Red-Teaming & Counter-Evidence", "Ask the model to argue against your favorite idea to counter confirmation bias."),
            LessonSection("3. Separate Facts from Assumptions", "Require the model to tag what is verified vs. what is speculation."),
            LessonSection("4. Decision Matrix", "End research with a compact trade-off table instead of walls of prose.")
        ),
        pitfalls = listOf("Making big decisions from one broad prompt.", "Asking leading questions that only confirm your bias.", "Mixing hard facts with opinions."),
        missions = listOf(
            LabMission(1, "Mission 1: Broad Prompt", "Run Broad Question with Critical Rule OFF.", 0.5f, false, 0),
            LabMission(2, "Mission 2: Devil's Advocate", "Run Cross-Check with Rule ON to expose hidden risks.", 0.2f, true, 1),
            LabMission(3, "Mission 3: Decision Matrix", "Run Decision Matrix to compare options cleanly.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 5 (Deep Research, decomposition, cross-checking, evidence). Teach step-by-step if requested.",
        tutorQuickPrompts = listOf("Teach me this lesson step-by-step", "Give me a 2-question mini quiz", "How do I red-team my own idea?"),
        presets = listOf(
            "Broad Question" to "Is building a small micro-SaaS app a good idea?",
            "Cross-Check" to "For a solo micro-SaaS: 1) Conditions for success, 2) Top 3 reasons it fails in 90 days, 3) Assumptions I must test first.",
            "Decision Matrix" to "Compare Free+Ads vs. $3 One-Time Purchase across Revenue Speed, Maintenance, and User Friction in a compact table."
        ),
        toggleLabel = "Critical Evidence & Risk Filter",
        toggleSystemPrompt = "Avoid flattery. Split your response into 'Hard Facts', 'Risks & Counter-Arguments', and 'Assumptions to Test'."
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 5: Глубокий поиск и проверка фактов",
        subtitle = "Разбиение больших вопросов на части и перекрёстная проверка.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection("1. Декомпозиция вопроса", "Широкий вопрос даёт поверхностный ответ. Сначала разбей тему на 4-5 подвопросов (цена, риски, аналоги)."),
            LessonSection("2. Адвокат дьявола", "Проси модель найти слабые места твоей идеи, чтобы избежать самообмана."),
            LessonSection("3. Факты отдельно от гипотез", "Требуй разделять проверенные данные и предположения."),
            LessonSection("4. Матрица решений", "Завершай исследование короткой таблицей сравнения, а не длинным текстом.")
        ),
        pitfalls = listOf("Принимать решения по одному общему запросу.", "Задавать наводящие вопросы ради одобрения.", "Смешивать факты с догадками."),
        missions = listOf(
            LabMission(1, "Задание 1: Общий вопрос", "Запусти «Общий вопрос» без правила.", 0.5f, false, 0),
            LabMission(2, "Задание 2: Критика идеи", "Запусти «Перекрёстная проверка» с ВКЛ правилом.", 0.2f, true, 1),
            LabMission(3, "Задание 3: Таблица выбора", "Запусти «Матрица решений».", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 5 (Глубокий поиск, декомпозиция, критика гипотез). При пошаговом обучении давай по 1 теме в 4-5 предложениях.",
        tutorQuickPrompts = listOf("Объясни урок с нуля шаг за шагом", "Мини-тест из 2 вопросов", "Как проверить свою идею на прочность?"),
        presets = listOf(
            "Общий вопрос" to "Стоит ли делать небольшое микро-приложение?",
            "Перекрёстная проверка" to "Для соло-приложения укажи: 1) Условия успеха, 2) 3 причины провала за 90 дней, 3) Какие гипотезы проверить первыми.",
            "Матрица решений" to "Сравни модель «Бесплатно + реклама» и «Разовая покупка 3$» по скорости дохода, поддержке и реакции пользователей в таблице."
        ),
        toggleLabel = "Критический фильтр фактов и рисков",
        toggleSystemPrompt = "Без лести. Раздели ответ на «Факты», «Риски и контраргументы» и «Гипотезы для проверки»."
    )
}

fun getModule6Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 6: İş Yapan Ajanlar",
        subtitle = "Sadece konuşan değil; Planla → Uygula → Kontrol Et döngüsüyle araç kullanan akışlar.",
        readTime = "5 dk okuma + 3 görev + interaktif eğitmen",
        sections = listOf(
            LessonSection("1. Sohbet Botu vs. Ajan farkı", "Normal sohbet botu tek bir cevap yazar ve durur. Ajan ise bir hedefi alır, adımlara böler, gerekirse araç (arama, dosya, hesap makinesi, API) çağırır ve sonucu kontrol edip düzeltir."),
            LessonSection("2. Planla → Uygula → Kontrol Et (ReAct Döngüsü)", "Sağlam bir ajan akışı körlemesine işe dalmaz: önce plan çıkarır, bir adımı uygular, çıktıyı gözlemler ve gerekirse sonraki adımı günceller."),
            LessonSection("3. İnsan Onayı (Human-in-the-Loop)", "E-posta gönderme, dosya silme veya para harcama gibi geri dönüşsüz adımlarda ajan kendi başına basmamalı; mutlaka insandan onay istemelidir.", "Kural: Okuma işleri otomatik, yazma/silme/gönderme işleri onaylı olsun."),
            LessonSection("4. Sonsuz Döngü ve Bütçe Sınırı", "Bir ajan hataya takılıp aynı şeyi 50 kez denerse hem zaman hem API bakiyesi yanar. Her ajan akışında 'en fazla 3 deneme' gibi net bir durdurma sınırı olmalıdır.")
        ),
        pitfalls = listOf("Tek adımda bitecek basit iş için karmaşık ajan kurmak.", "Geri dönüşsüz işlemlere (silme/ödeme) insan onayı koymamak.", "Deneme sayısı ve maliyet sınırı belirlememek."),
        missions = listOf(
            LabMission(1, "Görev 1: Doğrudan Cevap", "Ajan Görevi'ni seç, Ajan Döngüsü KAPALI çalıştır.", 0.3f, false, 0),
            LabMission(2, "Görev 2: Planla-Uygula-Kontrol", "Aynı görevde Ajan Döngüsünü AÇ ve adım adım kontrol mekanizmasını gör.", 0.2f, true, 0),
            LabMission(3, "Görev 3: Onay Kapısı Tasarla", "Güvenlik Kapısı örneğini çalıştırıp hangi adımların insan onayı gerektirdiğini incele.", 0.2f, true, 1)
        ),
        tutorSystemPrompt = "Sen pratik bir CS193T eğitmenisin. Konu Modül 6: Agentic Workflows (ReAct döngüsü, Tool Use, Human-in-the-Loop, sınırlar). Adım adım anlatımda tek tek ilerle.",
        tutorQuickPrompts = listOf("Dersi sıfırdan, adım adım anlat", "Bana 2 soruluk mini test yap", "Ne zaman ajan, ne zaman normal prompt?"),
        presets = listOf(
            "Ajan Görevi" to "Her sabah 5 haber kaynağını tarayıp bana sadece yapay zekâ ve donanım haberlerini 5 maddede özetleyen bir iş akışı tasarla.",
            "Güvenlik Kapısı" to "Müşteri şikayet maillerini okuyup iade işlemi başlatan bir ajan kuruyoruz. Hangi adımlar otomatik olmalı, hangilerinde insan onayı şart?"
        ),
        toggleLabel = "Planla → Uygula → Kontrol Et Formatı",
        toggleSystemPrompt = "Cevabını mutlaka 4 blokta ver: 1) PLAN, 2) KULLANILACAK ARAÇLAR, 3) KONTROL/HATA ADIMI, 4) İNSAN ONAYI GEREKEN NOKTALAR."
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 6: Agentic Workflows",
        subtitle = "Moving from single replies to Plan → Act → Verify loops with tools.",
        readTime = "5 min read + 3 missions + interactive tutor",
        sections = listOf(
            LessonSection("1. Chatbot vs. Agent", "A chatbot writes one reply and stops. An agent breaks a goal into steps, calls tools (search, files, APIs), checks results, and iterates."),
            LessonSection("2. Plan → Act → Verify (ReAct)", "Reliable agents plan first, execute one step, inspect the output for errors, and adjust."),
            LessonSection("3. Human-in-the-Loop", "Irreversible actions (sending emails, deleting files, spending money) must pause for human approval."),
            LessonSection("4. Max Retries & Budget Caps", "Always set a hard cap (e.g., max 3 retries) so a stuck agent cannot burn your API budget.")
        ),
        pitfalls = listOf("Building a complex agent for a simple one-shot task.", "Allowing destructive actions without approval.", "Forgetting retry and cost limits."),
        missions = listOf(
            LabMission(1, "Mission 1: Single Reply", "Run Agent Task with Agent Loop OFF.", 0.3f, false, 0),
            LabMission(2, "Mission 2: Structured Loop", "Turn Agent Loop ON for the same task and compare.", 0.2f, true, 0),
            LabMission(3, "Mission 3: Approval Gates", "Run Safety Gate to map automatic vs. approval-required steps.", 0.2f, true, 1)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 6 (Agentic Workflows, ReAct, Human-in-the-Loop). Teach step-by-step if requested.",
        tutorQuickPrompts = listOf("Teach me this lesson step-by-step", "Give me a 2-question mini quiz", "When do I need an agent vs. a prompt?"),
        presets = listOf(
            "Agent Task" to "Design a morning workflow that scans 5 news feeds and gives me a 5-bullet brief on AI and hardware.",
            "Safety Gate" to "We are building an agent that reads customer complaint emails and issues refunds. Which steps can be automatic and which require human approval?"
        ),
        toggleLabel = "Plan → Act → Verify Structure",
        toggleSystemPrompt = "Structure your reply strictly into 4 blocks: 1) PLAN, 2) TOOLS, 3) VERIFY/RETRY STEP, 4) HUMAN APPROVAL GATES."
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 6: Агентные сценарии",
        subtitle = "Не просто чат, а цикл План → Действие → Проверка с инструментами.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection("1. Чат-бот против Агента", "Чат-бот отвечает один раз. Агент разбивает цель на шаги, вызывает инструменты (поиск, файлы, API) и проверяет результат."),
            LessonSection("2. Цикл План → Действие → Проверка", "Надёжный агент сначала планирует, затем делает шаг, проверяет ошибки и корректирует курс."),
            LessonSection("3. Контроль человека (Human-in-the-Loop)", "Необратимые действия (удаление, оплата, отправка писем) обязаны ждать подтверждения человека."),
            LessonSection("4. Лимит попыток и бюджета", "Всегда ставь жёсткий лимит (например, не более 3 повторов), чтобы агент не сжёг бюджет в цикле.")
        ),
        pitfalls = listOf("Делать сложного агента там, где хватит одного промпта.", "Разрешать удаление или оплату без подтверждения.", "Не ограничивать число шагов."),
        missions = listOf(
            LabMission(1, "Задание 1: Обычный ответ", "Запусти «Задача агента» с ВЫКЛ циклом.", 0.3f, false, 0),
            LabMission(2, "Задание 2: Цикл агента", "Включи «Цикл агента» и сравни структуру.", 0.2f, true, 0),
            LabMission(3, "Задание 3: Точки контроля", "Запусти «Ворота безопасности».", 0.2f, true, 1)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 6 (Агенты, ReAct, контроль человека). При пошаговом обучении давай по 1 теме в 4-5 предложениях.",
        tutorQuickPrompts = listOf("Объясни урок с нуля шаг за шагом", "Мини-тест из 2 вопросов", "Когда нужен агент, а когда обычный промпт?"),
        presets = listOf(
            "Задача агента" to "Спроектируй утренний процесс, который читает 5 лент новостей и делает сводку из 5 пунктов про ИИ и железо.",
            "Ворота безопасности" to "Агент читает жалобы клиентов и делает возврат денег. Какие шаги автоматизировать, а где нужно подтверждение человека?"
        ),
        toggleLabel = "Формат План → Действие → Проверка",
        toggleSystemPrompt = "Дай ответ строго в 4 блоках: 1) ПЛАН, 2) ИНСТРУМЕНТЫ, 3) ПРОВЕРКА ОШИБОК, 4) ТОЧКИ ПОДТВЕРЖДЕНИЯ ЧЕЛОВЕКОМ."
    )
}
