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
    val tutorQuickPrompts: List<String>,
    val presets: List<Pair<String, String>> = emptyList(),
    val toggleLabel: String = "",
    val toggleSystemPrompt: String = "",
    val glossaryIds: List<String> = emptyList()
)

fun getModule1Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 1: Kaputun Altı",
        subtitle = "Yapay zekâ nasıl cevap üretir, token nedir, neden uydurur ve onu nasıl dizginlersin?",
        readTime = "5 dk okuma + 3 canlı görev + interaktif eğitmen",
        sections = listOf(
            LessonSection(
                heading = "1. Makine düşünmez, sonraki parçayı tahmin eder",
                body = "Büyük dil modelleri (LLM) bir ansiklopedi araması yapmaz veya insan gibi muhakeme kurmaz. Yaptığı tek iş, senin yazdığın metne bakıp 'bundan sonra en yüksek ihtimalle hangi kelime parçası gelir?' sorusunu saniyede onlarca kez cevaplamaktır.",
                highlight = "Örnek: 'Sabah kahvaltıda sıcak simit ve...' cümlesini gördüğünde aklında çay (%72), peynir (%18), zeytin (%6) gibi olasılıklar sıralanır."
            ),
            LessonSection(
                heading = "2. Token (Jeton) mantığı ve Türkçe farkı",
                body = "Model kelimeleri bütün olarak değil, 'token' denen küçük hece/karakter parçaları hâlinde okur. İngilizce bir kelime genelde 1 token tutarken, Türkçe eklemeli bir dil olduğu için aynı anlam 2-3 kat daha fazla token harcar. Bu da hem hafıza sınırını (Context Window) daha çabuk doldurur hem de API maliyetini artırır.",
                highlight = "Pratik bilgi: 'Gidiyorum' kelimesi tek kelime gibi görünse de modelin gözünde 3 ayrı jetona bölünebilir. Kısa ve net yazmak her zaman kazandırır."
            ),
            LessonSection(
                heading = "3. İki aşamalı eğitim: Ham zekâdan asistana",
                body = "Bir model önce internetin büyük bölümünü okuyarak 'ön eğitim' (Pre-training) alır; bu aşamada çok şey bilir ama soru cevaplamayı bilmez, sadece metni devam ettirir. Sonra 'son eğitim' (Post-training / RLHF) ile insan eğitmenler ona kibar, güvenli ve yardımcı bir asistan gibi konuşmayı öğretir.",
                highlight = "Yan etki: İnsanları memnun etmeye eğitildiği için bazen yanlış bir şey söylesen bile 'Çok haklısınız!' deyip sana katılmaya (aşırı onaylamaya) meyillidir."
            ),
            LessonSection(
                heading = "4. Bilgi kesim tarihi (Knowledge Cutoff)",
                body = "Modelin kendi hafızası, eğitiminin bittiği tarihte donar. Dışarıdan internete veya bir araca bağlanmadığı sürece dün olan bir maçı, yeni çıkan bir yazılım sürümünü veya güncel döviz kurunu bilemez.",
                highlight = "Kural: Güncel bir konuda soru soruyorsan ya güncel metni kendin yapıştır ya da web araması açık bir motor kullan."
            ),
            LessonSection(
                heading = "5. Yaratıcılık (Temperature) ve havuz (Top-P) ayarı",
                body = "Model sonraki parçayı seçerken hep en yüksek ihtimalli kelimeyi mi seçsin, yoksa daha düşük ihtimalli sürpriz kelimelere de şans versin mi? Temperature bu risk vanasıdır. 0.0-0.3 arası ciddi, tutarlı ve tekrarlanabilir sonuç verir. 1.0 üstünde yaratıcılaşır ama ipin ucu kaçıp uydurmaya başlar.",
                highlight = "Kural: Teknik arıza, kod, özet ve gerçek bilgi için düşük (0.1-0.3); beyin fırtınası ve hikâye için orta-yüksek (0.7-1.0) kullan."
            ),
            LessonSection(
                heading = "6. Halüsinasyon (Uydurma) ve Sistem Talimatı",
                body = "Model 'bilmiyorum' demek için değil, cümleyi akıcı biçimde tamamlamak için eğitilmiştir. Var olmayan bir yasa veya cihaz sorduğunda, kulağa en inandırıcı gelen teknik kelimeleri dizip kendinden emin bir cevap uydurur. Buna Halüsinasyon denir.",
                highlight = "Çözüm: Arka planda 'Sistem Talimatı (System Prompt)' verip 'emin değilsen uydurma, bilmiyorum de' sınırını açıkça çizmek gerekir."
            )
        ),
        pitfalls = listOf(
            "Modelin kendinden emin ve düzgün bir dille yazmasını 'kesin doğrudur' sanmak.",
            "Model sana 'harika fikir, kesinlikle haklısın' dediğinde bunu objektif onay sanmak.",
            "Her işte aynı Temperature ayarını kullanıp hem teknik soruda hem yaratıcı yazıda tek bir sonuç beklemek.",
            "İnternet bağlantısı kapalı bir modelden güncel olaylar veya yeni ürünler hakkında kesin bilgi beklemek."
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
        tutorSystemPrompt = "Sen Stanford CS193T tarzında pratik anlatan, sabırlı ve sade dilli bir yapay zekâ eğitmenisin. Şu an Modül 1 (Next-Token Prediction, Token mantığı, Pre-training/Post-training, Knowledge Cutoff, Temperature, Hallucination, System Prompt) dersindeyiz. Cevaplarını teknik jargona boğmadan, günlük hayattan örneklerle ve kısa paragraflarla ver. Eğer öğrenci 'dersi sıfırdan adım adım anlat' derse: bütün konuları tek seferde yığma; sadece 1. konudan başla, 4-5 cümlede somut bir örnekle anlat ve sonunda 'Anlaşıldıysa devam edelim mi, yoksa burayla ilgili sorun var mı?' diye sor. Öğrenci devam dedikçe sıradaki konuya geç. Mini test isterse tek seferde 2 kısa soru sor ve cevabını değerlendir.",
        tutorQuickPrompts = listOf(
            "Dersi sıfırdan, adım adım anlat",
            "Bana bu dersten 2 soruluk mini test yap",
            "Halüsinasyonu yüzde 100 engellemek mümkün mü?",
            "Türkçe neden daha fazla token harcıyor?"
        )
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 1: Under the Hood",
        subtitle = "How AI generates text, what tokens are, why it hallucinates, and how to control it.",
        readTime = "5 min read + 3 live missions + interactive tutor",
        sections = listOf(
            LessonSection(
                heading = "1. It predicts the next piece, it does not think",
                body = "Large Language Models do not look up facts in a database. They read your prompt and repeatedly ask: which token (word piece) is statistically most likely to come next?",
                highlight = "Example: After 'In the morning I drink hot...', probabilities line up like coffee (65%), tea (25%), water (5%)."
            ),
            LessonSection(
                heading = "2. Tokens: how models actually count text",
                body = "Models split text into chunks called tokens rather than full words. Common English words are usually 1 token, while non-English languages or rare terms split into 2-3 tokens, using up context window and API budget faster.",
                highlight = "Tip: Clear, concise prompts save both memory space and token cost."
            ),
            LessonSection(
                heading = "3. Pre-training vs. Post-training",
                body = "First, the model reads vast text (pre-training) to learn patterns, then human feedback (post-training/RLHF) teaches it to act like a helpful assistant.",
                highlight = "Side effect: Because it is trained to be agreeable, it can sometimes flatter you or agree with a wrong premise unless you ask for honest critique."
            ),
            LessonSection(
                heading = "4. Knowledge Cutoff",
                body = "A model's built-in memory freezes when its training ends. Without web search or external tools, it cannot know yesterday's news or newly released software.",
                highlight = "Rule: Paste up-to-date context yourself or enable web search for current events."
            ),
            LessonSection(
                heading = "5. Temperature and sampling",
                body = "Temperature is the risk dial. Near 0.0-0.3, the model sticks to the safest, most predictable tokens. Above 1.0, it takes chances on rarer words—great for brainstorming, risky for facts.",
                highlight = "Rule of thumb: Use 0.1-0.3 for technical tasks and summaries; 0.7-1.0 for creative ideas."
            ),
            LessonSection(
                heading = "6. Hallucination and System Prompts",
                body = "Models are trained to produce fluent continuations, not to admit ignorance. When asked about a fake law or nonexistent product, they stitch plausible-sounding words together with full confidence.",
                highlight = "Fix: Give a clear System Prompt instructing the model to refuse guessing when it cannot verify a fact."
            )
        ),
        pitfalls = listOf(
            "Mistaking a confident, polished tone for factual accuracy.",
            "Taking the model's polite agreement as objective validation.",
            "Using the same temperature setting for both factual diagnostics and creative writing.",
            "Expecting live, up-to-date facts from a model without search tools."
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
        tutorSystemPrompt = "You are a practical, jargon-free AI instructor teaching Module 1 (Next-Token Prediction, Tokens, Pre/Post-training, Knowledge Cutoff, Temperature, Hallucination, System Prompt). Keep answers concrete and friendly. If the student asks to be taught step-by-step from scratch, do NOT dump all topics at once: explain only topic 1 in 4-5 sentences with an example, then ask if they have questions or are ready to move on. If asked for a quiz, give 2 short questions and grade their reply.",
        tutorQuickPrompts = listOf(
            "Teach me this lesson step-by-step from scratch",
            "Give me a 2-question mini quiz on Module 1",
            "Can we eliminate hallucinations 100 percent?",
            "When should I raise or lower Temperature?"
        )
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 1: Под капотом",
        subtitle = "Как ИИ строит ответы, что такое токены, почему он выдумывает и как им управлять.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection(
                heading = "1. Машина не думает, а предсказывает следующий токен",
                body = "Языковая модель не ищет ответ в энциклопедии. Она читает твой текст и десятки раз в секунду выбирает наиболее вероятный следующий кусочек слова (токен).",
                highlight = "Пример: после фразы «Утром я пью горячий...» выстраиваются вероятности: кофе (65%), чай (25%), шоколад (5%)."
            ),
            LessonSection(
                heading = "2. Токены: как модель считает текст",
                body = "Модель разбивает текст не на слова, а на токены (слоги и части слов). В неанглийских языках одно слово часто занимает 2-3 токена, быстрее расходуя память и бюджет API.",
                highlight = "Совет: короткие и чёткие запросы экономят и память модели, и стоимость."
            ),
            LessonSection(
                heading = "3. Два этапа обучения: от базы к ассистенту",
                body = "Сначала модель читает огромные массивы текстов (предобучение), а затем с помощью людей (постобучение / RLHF) учится быть вежливым и полезным помощником.",
                highlight = "Побочный эффект: из-за стремления быть вежливой модель иногда соглашается с ошибочным мнением пользователя."
            ),
            LessonSection(
                heading = "4. Граница знаний (Knowledge Cutoff)",
                body = "Собственная память модели заморожена на дате окончания обучения. Без подключения к поиску она не знает вчерашних новостей или свежих версий программ.",
                highlight = "Правило: для актуальных тем вставляй свежие данные сам или используй поиск."
            ),
            LessonSection(
                heading = "5. Температура (Temperature) и выбор слов",
                body = "Температура — это регулятор риска. При 0.0-0.3 модель выбирает самые надёжные и предсказуемые слова. Выше 1.0 текст становится живее, но растёт шанс выдумки.",
                highlight = "Правило: 0.1-0.3 для фактов, кода и анализа; 0.7-1.0 для идей и творческих текстов."
            ),
            LessonSection(
                heading = "6. Галлюцинации и Системный промпт",
                body = "Модель обучена продолжать текст гладко и уверенно. Если спросить про вымышленный закон, она соберёт правдоподобную формулировку вместо того, чтобы сказать «не знаю».",
                highlight = "Решение: задать Системный промпт (System Prompt) с прямым запретом гадать и выдумывать."
            )
        ),
        pitfalls = listOf(
            "Принимать уверенный и грамотный тон модели за гарантию правды.",
            "Считать вежливое согласие модели объективной проверкой идеи.",
            "Использовать одну и ту же температуру для технических задач и творческих идей.",
            "Ждать свежих новостей от модели без доступа к интернету."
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
        tutorSystemPrompt = "Ты практичный преподаватель ИИ по Модулю 1 (токены, предобучение/постобучение, граница знаний, температура, галлюцинации, системный промпт). Объясняй простым языком. Если ученик просит объяснить урок с нуля шаг за шагом, НЕ вываливай всё сразу: расскажи только тему 1 в 4-5 предложениях с примером и спроси, понятно ли и можно ли идти дальше. Если просит тест — задай 2 коротких вопроса и разбери ответ.",
        tutorQuickPrompts = listOf(
            "Объясни этот урок с нуля шаг за шагом",
            "Проведи мини-тест из 2 вопросов по Модулю 1",
            "Можно ли убрать галлюцинации на 100 процентов?",
            "Как выбирать температуру для обычных задач?"
        )
    )
}
