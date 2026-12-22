package com.aitezgahi.app.data

fun getModule2Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 2: Doğru İstem ve Karşılaştırma",
        subtitle = "El yordamından çıkıp tek seferde net, ölçülebilir sonuç alma sanatı.",
        readTime = "5 dk okuma + 3 görev + interaktif eğitmen",
        sections = listOf(
            LessonSection(
                "1. Belirsiz soru = ortalama ve yuvarlak cevap",
                "Modele 'bana bir plan yap' dediğinde, internet ortalamasında herkese uyan ama kimsenin işine yaramayan genel bir metin üretir. Kalite, verdiğin çerçevenin netliğiyle doğru orantılıdır.",
                "Kural: Zihnindeki varsayımları modelin tahmin etmesini bekleme; açıkça yaz."
            ),
            LessonSection(
                "2. 4 Parçalı Altın İstem Çerçevesi",
                "Güçlü bir istem 4 net bloktan oluşur: Rol (kim gibi düşünsün), Bağlam (elindeki durum ve kısıtlar), Görev (tam olarak ne üretsin) ve Çıktı Formatı (tablo, madde, JSON, kelime sınırı).",
                "Örnek: 'Sen bir ürün müdürüsün. 1 kişilik bütçem var. 3 maddelik lansman planı yaz, her madde en fazla 15 kelime olsun.'"
            ),
            LessonSection(
                "3. Örnek Gösterme (Few-Shot Prompting)",
                "Tarif etmek yerine 1-2 örnek göstermek, modele istediğin tonu ve formatı 10 paragraf açıklamadan daha hızlı öğretir.",
                "İpucu: 'Şu örneğe bak, aynı yapıda yenisini üret' tekniği tutarlılığı katlar."
            ),
            LessonSection(
                "4. Negatif Sınırlar (Ne Yapmasın?)",
                "Modelin gevezelik etmesini, giriş-çıkış süslemesini veya istemediğin araçları önermesini engellemek için yasak listesi koy.",
                "Örnek: 'Giriş cümlesi yazma, pazarlama jargonu kullanma, sadece çalışan adımları listele.'"
            ),
            LessonSection(
                "5. Adım Adım Düşündürme (Chain of Thought)",
                "Karmaşık kararlarda doğrudan sonuç istemek yerine 'önce seçenekleri kıyasla, riskleri çıkar, en son karar ver' demek hata payını ciddi biçimde düşürür."
            )
        ),
        pitfalls = listOf(
            "Tek cümlelik genel soru sorup modelin zihnini okumasını beklemek.",
            "Çıktı formatını (uzunluk, dil, yapı) belirtmeden uzun duvar metinleriyle boğuşmak.",
            "İlk cevap kötü gelince baştan çerçeve kurmak yerine 'daha iyi yap' diye muğlak itiraz etmek."
        ),
        missions = listOf(
            LabMission(1, "Görev 1: Ham İstemle Çalıştır", "Ham İstem örneğini seç, Kural Kalkanı KAPALI kalsın ve çalıştır. Çıktının ne kadar genel olduğunu gör.", 0.5f, false, 0),
            LabMission(2, "Görev 2: Yapılandırılmış İstemle Kıyasla", "Yapılandırılmış İstem'e geç, Kalkanı AÇ ve tekrar çalıştır. İki çıktı arasındaki netlik farkını incele.", 0.3f, true, 1),
            LabMission(3, "Görev 3: Örnekli (Few-Shot) Format", "Örnekli İstem'i seçip çalıştır; modelin verdiğin şablona nasıl birebir uyduğunu gör.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Sen pratik bir Stanford CS193T eğitmenisin. Konu Modül 2: Prompt Engineering (Rol-Bağlam-Görev-Format, Few-Shot, Negatif Sınırlar, Chain of Thought). Öğrenci 'dersi sıfırdan adım adım anlat' derse sadece 1. konuyu 4-5 cümlede somut örnekle anlatıp devam onayı iste. Ayrıca öğrenci isterse yazdığı bir istemi eleştirip keskinleştir.",
        tutorQuickPrompts = listOf("Dersi sıfırdan, adım adım anlat", "Bana 2 soruluk mini test yap", "Kötü bir istemi birlikte düzeltelim"),
        presets = listOf(
            "Ham İstem" to "Küçük bir mobil uygulama için pazarlama fikirleri ver.",
            "Yapılandırılmış" to "Rol: Bağımsız uygulama geliştiricisi. Bağlam: Reklam bütçem 0 TL, tek başımayım. Görev: İlk 100 kullanıcıyı bulmak için 3 somut kanal öner. Format: Her kanal için 1 cümle aksiyon, giriş-çıkış yazma.",
            "Örnekli (Few-Shot)" to "Aşağıdaki formatta 2 yeni mikro-ürün fikri üret.\nÖrnek: [Dert]: Altyazı senkronu bozuk -> [Çözüm]: Tek tıkla kaydırma aracı -> [İlk Test]: Reddit'te 10 kişiye ücretsiz dağıt."
        ),
        toggleLabel = "Sıkı Format ve Kısalık Kuralı",
        toggleSystemPrompt = "Giriş ve kapanış nezaket cümlelerini tamamen atla. Yalnızca somut, uygulanabilir ve kısa maddeler üret.",
        glossaryIds = listOf("system_prompt", "temperature")
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 2: Prompt Engineering & Comparison",
        subtitle = "Move from trial-and-error chatting to structured, repeatable outputs.",
        readTime = "5 min read + 3 missions + interactive tutor",
        sections = listOf(
            LessonSection(
                "1. Vague prompt = generic answer",
                "Asking 'give me a plan' yields average textbook advice. Output quality scales directly with the clarity of your constraints.",
                "Rule: Never make the model guess your hidden assumptions."
            ),
            LessonSection(
                "2. The 4-Part Golden Frame",
                "Structure prompts into Role, Context, Task, and Output Format (length, table, bullets, JSON).",
                "Example: 'Act as an indie PM. Zero ad budget. Give 3 launch actions, max 15 words each.'"
            ),
            LessonSection(
                "3. Few-Shot Examples",
                "Showing 1-2 concrete input/output examples teaches tone and structure faster than paragraphs of explanation."
            ),
            LessonSection(
                "4. Negative Constraints",
                "Explicitly state what to avoid: no fluff, no intro/outro, no buzzwords."
            ),
            LessonSection(
                "5. Step-by-Step Reasoning",
                "For tricky decisions, ask the model to list trade-offs first before giving a final recommendation."
            )
        ),
        pitfalls = listOf(
            "Expecting the model to read your mind from a one-line prompt.",
            "Forgetting to specify length or format.",
            "Replying 'make it better' instead of fixing the constraint."
        ),
        missions = listOf(
            LabMission(1, "Mission 1: Run the Raw Prompt", "Pick Raw Prompt with Rule OFF and observe the generic output.", 0.5f, false, 0),
            LabMission(2, "Mission 2: Run the Structured Prompt", "Switch to Structured Prompt, turn Rule ON, and compare clarity.", 0.3f, true, 1),
            LabMission(3, "Mission 3: Few-Shot Pattern", "Run Few-Shot Example and see how strictly the model follows the template.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 2 (Prompt Engineering: Role/Context/Task/Format, Few-Shot, Negative Constraints). If asked to teach step-by-step, explain only 1 topic in 4-5 sentences and ask to continue.",
        tutorQuickPrompts = listOf("Teach me this lesson step-by-step", "Give me a 2-question mini quiz", "Let's rewrite a weak prompt together"),
        presets = listOf(
            "Raw Prompt" to "Give me marketing ideas for a small mobile app.",
            "Structured" to "Role: Indie app maker. Context: 0 USD ad budget, solo dev. Task: Suggest 3 concrete channels for the first 100 users. Format: 1 sentence per channel, no intro.",
            "Few-Shot" to "Generate 2 micro-product ideas in this exact format:\nExample: [Pain]: Subtitle out of sync -> [Fix]: One-click shifter -> [First Test]: Share free with 10 Reddit users."
        ),
        toggleLabel = "Strict Format & No-Fluff Rule",
        toggleSystemPrompt = "Skip all greetings and filler. Output only concrete, concise, actionable items.",
        glossaryIds = listOf("system_prompt", "temperature")
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 2: Точный промптинг и сравнение",
        subtitle = "Переход от случайного общения к чёткой системе и стабильному результату.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection(
                "1. Размытый вопрос = шаблонный ответ",
                "Запрос «сделай план» даёт общие фразы. Качество ответа напрямую зависит от чёткости твоих рамок.",
                "Правило: не заставляй модель угадывать твои условия — пиши их явно."
            ),
            LessonSection(
                "2. Каркас из 4 частей",
                "Сильный промпт состоит из Роли, Контекста, Задачи и Формата вывода (список, таблица, лимит слов)."
            ),
            LessonSection(
                "3. Обучение на примерах (Few-Shot)",
                "1-2 готовых примера задают стиль и структуру точнее, чем длинные объяснения."
            ),
            LessonSection(
                "4. Запреты и границы",
                "Явно укажи, чего не делать: без воды, без вступлений, без общих фраз."
            ),
            LessonSection(
                "5. Пошаговое рассуждение",
                "В сложных задачах проси сначала сравнить плюсы и риски, и лишь затем дать вывод."
            )
        ),
        pitfalls = listOf(
            "Ждать телепатии от запроса в одну строку.",
            "Не задавать формат и объём текста.",
            "Писать «сделай лучше» вместо уточнения критериев."
        ),
        missions = listOf(
            LabMission(1, "Задание 1: Сырой запрос", "Выбери «Сырой запрос», правило ВЫКЛ, и посмотри на общий ответ.", 0.5f, false, 0),
            LabMission(2, "Задание 2: Чёткий каркас", "Переключись на «Структурированный», включи правило и сравни результат.", 0.3f, true, 1),
            LabMission(3, "Задание 3: Шаблон Few-Shot", "Запусти «С примером» и оцени точность соблюдения формата.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 2 (Промпт-инжиниринг: Роль-Контекст-Задача-Формат, Few-Shot, ограничения). Если просят шаг за шагом — объясняй по 1 теме за раз в 4-5 предложениях и спрашивай, идти ли дальше.",
        tutorQuickPrompts = listOf("Объясни урок с нуля шаг за шагом", "Мини-тест из 2 вопросов", "Давай вместе улучшим слабый промпт"),
        presets = listOf(
            "Сырой запрос" to "Дай идеи для продвижения небольшого мобильного приложения.",
            "Структурированный" to "Роль: инди-разработчик. Контекст: бюджет 0, работаю один. Задача: 3 конкретных канала для первых 100 пользователей. Формат: по 1 предложению, без вступления.",
            "С примером" to "Придумай 2 идеи микро-продуктов строго по шаблону:\nПример: [Боль]: рассинхрон субтитров -> [Решение]: сдвиг в 1 клик -> [Тест]: раздать 10 людям на Reddit."
        ),
        toggleLabel = "Строгий формат без воды",
        toggleSystemPrompt = "Убери приветствия и вводные фразы. Выдавай только конкретные и короткие пункты.",
        glossaryIds = listOf("system_prompt", "temperature")
    )
}

fun getModule3Lesson(lang: AppLang): ModuleLesson = when (lang) {
    AppLang.TR -> ModuleLesson(
        title = "Modül 3: Hafıza Sınırı ve Bağlam Çürümesi",
        subtitle = "Sohbet uzadıkça model neden önceki kuralları unutur ve bunu nasıl önlersin?",
        readTime = "5 dk okuma + 3 görev + interaktif eğitmen",
        sections = listOf(
            LessonSection(
                "1. Bağlam Penceresi (Context Window) nedir?",
                "Modelin tek seferde görebildiği çalışma masasıdır. Senin yazdıkların, modelin eski cevapları ve yapıştırdığın dosyalar bu masayı doldurur. Masa dolunca en eski bilgiler kenardan düşer."
            ),
            LessonSection(
                "2. Bağlam Çürümesi (Context Rot)",
                "Masa dolmasa bile, 40 mesajlık uzun bir sohbette eski kararlar, iptal edilen denemeler ve çelişkili kodlar birikir. Modelin dikkati bu gürültüde dağılır ve ilk başta koyduğun kuralları ihlal etmeye başlar.",
                "Belirti: 'Bunu az önce yapma demiştim!' dediğin an bağlam çürümeye başlamıştır."
            ),
            LessonSection(
                "3. Ortada Kaybolma (Lost in the Middle)",
                "Araştırmalar, modellerin uzun bir metnin en başını ve en sonunu çok iyi hatırladığını, ama tam ortadaki kritik bir kuralı kolayca atladığını gösterir.",
                "Çözüm: En kritik kuralları ya en başa (System Prompt) ya da en sona yaz."
            ),
            LessonSection(
                "4. Temiz Sayfa ve Özet Devri (Handoff)",
                "Sohbet bozulduğunda aynı sohbette kavga etmek yerine; mevcut durumu 10 satırlık temiz bir 'Devir Özeti'ne döküp yepyeni bir sohbet açmak her zaman daha hızlı ve hatasızdır."
            )
        ),
        pitfalls = listOf(
            "Tek bir sohbette haftalarca farklı projeleri karıştırmak.",
            "Hata yapan modelle aynı sohbette 15 mesaj tartışıp gürültüyü büyütmek.",
            "Kritik bir kısıtı uzun bir metnin tam ortasına gömmek."
        ),
        missions = listOf(
            LabMission(1, "Görev 1: Gürültülü Sohbet Testi", "Gürültülü Metin'i seç, Özetleme Kuralı KAPALI çalıştır. Modelin ortadaki gizli kuralı yakalayıp yakalayamadığına bak.", 0.3f, false, 0),
            LabMission(2, "Görev 2: Temiz Devir Özeti Çıkar", "Devir Özeti istemini seç, Kuralı AÇ ve yeni sohbete taşınacak temiz özeti üret.", 0.2f, true, 1),
            LabMission(3, "Görev 3: Kritik Kuralı Başa Al", "Temiz Bağlam örneğini çalıştırıp netlik farkını kıyasla.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Sen pratik bir CS193T eğitmenisin. Konu Modül 3: Context Window, Context Rot, Lost in the Middle ve Handoff (Temiz Sayfa Özeti). Adım adım anlatım istenirse tek tek konularla ilerle.",
        tutorQuickPrompts = listOf("Dersi sıfırdan, adım adım anlat", "Bana 2 soruluk mini test yap", "Ne zaman yeni sohbet açmalıyım?"),
        presets = listOf(
            "Gürültülü Metin" to "Dün bir kahve uygulaması konuştuk, sonra vazgeçip hava durumu ekledik. Bu arada bütçemiz kesinlikle 500 TL'yi geçmeyecek ve sadece Android olacak. Sonra renkleri mavi yaptık, kırmızı mı olsa dedik, vazgeçtik. Şimdi bana 3 maddelik proje özeti yaz.",
            "Devir Özeti" to "Yukarıdaki dağınık konuşmayı yeni bir sohbete taşımak için 4 maddelik temiz bir 'Devir Özeti' (Hedef, Kesin Kısıtlar, Alınan Kararlar, Sıradaki Adım) çıkar.",
            "Temiz Bağlam" to "KESİN KISIT: Bütçe max 500 TL, sadece Android.\nGÖREV: Bu kısıtlara göre 3 maddelik proje özeti yaz."
        ),
        toggleLabel = "Sadece Kesin Kısıtları Koru",
        toggleSystemPrompt = "Metindeki çelişkili sohbet gürültüsünü ayıkla; yalnızca kesin kısıtları ve son kararları dikkate al."
    )
    AppLang.EN -> ModuleLesson(
        title = "Module 3: Context Window & Context Rot",
        subtitle = "Why long chats degrade over time and how to keep the model sharp.",
        readTime = "5 min read + 3 missions + interactive tutor",
        sections = listOf(
            LessonSection(
                "1. What is the Context Window?",
                "Think of it as the model's desk. Every prompt, reply, and pasted file takes space. Once full, older details fall off."
            ),
            LessonSection(
                "2. Context Rot",
                "Even before hitting the limit, abandoned ideas and old errors pile up as noise, causing the model to ignore your earlier rules."
            ),
            LessonSection(
                "3. Lost in the Middle",
                "Models recall the beginning and end of long text best, while rules buried in the middle are easily missed."
            ),
            LessonSection(
                "4. Clean Handoff",
                "Instead of arguing in a polluted chat, summarize decisions into a 10-line handoff note and start a fresh chat."
            )
        ),
        pitfalls = listOf(
            "Mixing unrelated projects in one endless thread.",
            "Arguing for 15 turns in a broken chat.",
            "Burying critical constraints in the middle of a wall of text."
        ),
        missions = listOf(
            LabMission(1, "Mission 1: Noisy Context", "Run Noisy Chat with Rule OFF and check if the hidden budget rule survives.", 0.3f, false, 0),
            LabMission(2, "Mission 2: Extract a Handoff", "Run Handoff Summary with Rule ON to create a clean starter note.", 0.2f, true, 1),
            LabMission(3, "Mission 3: Clean Context", "Run Clean Context and compare precision.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "You are a practical CS193T instructor teaching Module 3 (Context Window, Context Rot, Lost in the Middle, Handoff). If asked step-by-step, teach one topic at a time in 4-5 sentences.",
        tutorQuickPrompts = listOf("Teach me this lesson step-by-step", "Give me a 2-question mini quiz", "When should I start a fresh chat?"),
        presets = listOf(
            "Noisy Chat" to "We talked about a coffee app, then weather. By the way budget is strictly 50 USD max and Android only. Then we debated blue vs red icons. Write a 3-bullet project summary.",
            "Handoff Summary" to "Turn the messy discussion into a clean 4-bullet Handoff Note: Goal, Hard Constraints, Decisions, Next Step.",
            "Clean Context" to "HARD CONSTRAINTS: Max 50 USD, Android only.\nTASK: Write a 3-bullet project summary."
        ),
        toggleLabel = "Filter Noise & Keep Hard Rules",
        toggleSystemPrompt = "Ignore conversational noise and abandoned ideas; preserve only hard constraints and final decisions."
    )
    AppLang.RU -> ModuleLesson(
        title = "Модуль 3: Окно контекста и деградация",
        subtitle = "Почему в длинных чатах модель забывает правила и как это исправить.",
        readTime = "5 мин чтения + 3 задания + интерактивный тренер",
        sections = listOf(
            LessonSection(
                "1. Окно контекста (Context Window)",
                "Это рабочий стол модели. Все сообщения и файлы занимают место; когда стол полон, старые детали выпадают."
            ),
            LessonSection(
                "2. Засорение контекста (Context Rot)",
                "Даже до лимита старые ошибки и отменённые идеи создают шум, из-за которого модель нарушает ранние правила."
            ),
            LessonSection(
                "3. Потеря в середине (Lost in the Middle)",
                "Модели лучше помнят начало и конец длинного текста, а правила в середине часто пропускают."
            ),
            LessonSection(
                "4. Чистый старт (Handoff)",
                "Вместо спора в испорченном чате сделай краткую сводку решений на 10 строк и открой новый чат."
            )
        ),
        pitfalls = listOf(
            "Смешивать разные проекты в одном бесконечном чате.",
            "Спорить с моделью 15 сообщений подряд в замусоренном диалоге.",
            "Прятать важное правило в середине длинного текста."
        ),
        missions = listOf(
            LabMission(1, "Задание 1: Шумный чат", "Запусти «Шумный текст» без правила и проверь, сохранилось ли ограничение бюджета.", 0.3f, false, 0),
            LabMission(2, "Задание 2: Сводка для переноса", "Запусти «Сводка переноса» с правилом ВКЛ.", 0.2f, true, 1),
            LabMission(3, "Задание 3: Чистый контекст", "Запусти «Чистый контекст» и сравни точность.", 0.2f, true, 2)
        ),
        tutorSystemPrompt = "Ты практичный преподаватель по Модулю 3 (Окно контекста, Context Rot, Lost in the Middle, чистый перенос). При пошаговом обучении давай по 1 теме в 4-5 предложениях.",
        tutorQuickPrompts = listOf("Объясни урок с нуля шаг за шагом", "Мини-тест из 2 вопросов", "Когда лучше открыть новый чат?"),
        presets = listOf(
            "Шумный текст" to "Вчера обсуждали приложение про кофе, потом погоду. Кстати, бюджет строго до 5000 руб и только Android. Потом спорили про синий и красный цвет. Напиши краткий план из 3 пунктов.",
            "Сводка переноса" to "Преврати сумбурное обсуждение в чистую сводку для нового чата: Цель, Жёсткие рамки, Решения, Следующий шаг.",
            "Чистый контекст" to "ЖЁСТКИЕ РАМКИ: бюджет до 5000 руб, только Android.\nЗАДАЧА: напиши план проекта из 3 пунктов."
        ),
        toggleLabel = "Отсеять шум и сохранить правила",
        toggleSystemPrompt = "Игнорируй шум и отменённые идеи; опирайся только на жёсткие ограничения и итоговые решения."
    )
}
