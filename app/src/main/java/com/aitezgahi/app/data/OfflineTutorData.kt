package com.aitezgahi.app.data

data class OfflineTutorStep(
    val title: String,
    val fullMarkdown: String,
    val summaryMarkdown: String
)

data class OfflineTutorTopic(
    val id: String,
    val chipLabel: String,
    val steps: List<OfflineTutorStep>
)

data class OfflineTutorPack(
    val moduleId: Int,
    val topics: List<OfflineTutorTopic>
)

object OfflineTutorRepository {

    /**
     * Returns true when no live API engine is ready (Bridge mode or a key-requiring provider with blank key).
     * When the user enters an API key for a live provider, this automatically flips to false.
     */
    fun isOfflineMode(config: EngineConfig): Boolean {
        if (config.provider == AiProvider.BRIDGE) return true
        if (config.provider.requiresKey && config.apiKey.isBlank()) return true
        return false
    }

    fun getPack(moduleId: Int, lang: AppLang): OfflineTutorPack = when (moduleId) {
        1 -> buildModule1(lang)
        // Future modules (2..9) register here:
        // 2 -> buildModule2(lang)
        else -> OfflineTutorPack(moduleId = moduleId, topics = emptyList())
    }

    private fun buildModule1(lang: AppLang): OfflineTutorPack = when (lang) {
        AppLang.TR -> buildModule1Tr()
        AppLang.EN -> buildModule1En()
        AppLang.RU -> buildModule1Ru()
    }

    // ---------------------------------------------------------------------
    // MODULE 1 — TURKISH (TR)
    // ---------------------------------------------------------------------
    private fun buildModule1Tr(): OfflineTutorPack = OfflineTutorPack(
        moduleId = 1,
        topics = listOf(
            OfflineTutorTopic(
                id = "m1_from_scratch",
                chipLabel = "Dersi sıfırdan, tam derinlikte adım adım anlat",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Adım 1/6: Bağlam Mühendisliği ve AI Tanımı",
                        fullMarkdown = """
### Adım 1/6 — Bağlam Mühendisliği ve "Yapay Zekâ" Nedir?

Stanford CS193T (*Thinking with AI*), kodlama bilmeyenler dahil herkes için kurulmuştur ve tüm dönemi tek bir ana fikir etrafında toplar: **Bağlam Mühendisliği (Context Engineering)** — yani yapay zekâya verdiğimiz bağlamı bilinçli yönetirken kendi düşünme sınırlarımızı korumak.

**1. Kaygan bir tanım:**
Cynthia Bailey, Arthur C. Clarke'ın 1968 sözüyle başlar (*"Yeterince gelişmiş teknoloji sihirden ayırt edilemez"*). Tarih boyunca "AI" hep *"bilgisayarın beni şaşırtan bir işi yapması"* anlamında kaymıştır:
* **1950–60'lar:** Aritmetik ve temel cebir
* **1970–80'ler:** Connect Four gibi kural tabanlı oyunlar
* **1990–2010'lar:** Bilgi arama, sınıflandırma, satranç ve Go
* **2020'ler:** Metin, görsel, ses ve video üreten sohbet sistemleri

**2. Üretken AI vs. Sınıflandırıcı ayrımı:**
* **Üretken AI (GenAI / LLM & Çok-Modlu):** Yeni metin, görsel, ses veya video üretir.
* **Sınıflandırıcı (Classifier):** Yeni bir şey üretmez; mevcut veriyi kategorilere ayırır (ör. nefret söylemi filtresi veya bitki türü tanıma).

> Bir sonraki adımda kaputun altına inip sonraki token tahminini ve sinir ağlarını açacağız.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 1/6 — Bağlam Mühendisliği & AI Tanımı
CS193T'nin omurgası **bağlam mühendisliği**dir. "AI" tanımı 1950'lerden 2020'lere sürekli kaymıştır; bu derste odak **LLM ve çok-modlu üretken AI** üzerinedir. Temel ayrım: **Üretken AI** yeni içerik üretir, **sınıflandırıcı** mevcut girdiyi etiketler (ör. nefret söylemi filtresi).
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 2/6: Sonraki Token Tahmini, Sinir Ağları ve Kara Kutu",
                        fullMarkdown = """
### Adım 2/6 — Sonraki Token Tahmini, Sinir Ağları ve Kara Kutu

Derste temel mekanizma şu boşluk doldurma deneyiyle kurulur:
> `"Welcome! Please have a ___"` — *("Hoş geldiniz! Lütfen bir ___ alın / buyurun")*

250 kişilik sınıftan çıkan dağılım şöyledir: `seat` (*oturun / yer alın*, %60), `drink` (*içecek*, %30), `look around` (*etrafa bakın*, %5), `cookie` (*kurabiye*, %3), `snack` (*atıştırmalık*, %2). Bir kelime daha eksilttiğimizde (`"Welcome! Please have ___"` — *"Hoş geldiniz! Lütfen ___ alın"*) olasılıklar `a` (*bir*, %70), `some` (*biraz / birkaç*, %20), `my` (*benim*, %10) olur — yani model yalnızca kelimeleri değil **dilbilgisini de** (tanımlık ve iyelik zamirlerini) aynı tahmin mekanizmasıyla örtük biçimde yakalar.

**Sinir Ağı neden gerekli?**
Her olası cümle başlangıcı için sabit tablo tutmak imkânsızdır. Bunun yerine soldan sağa hesaplama yapan çok katmanlı **Sinir Ağları** kullanılır:
* **Düğümler (Nodes):** Kavram aktivasyonlarıdır; ancak insan eliyle tasarlanmaz, eğitimde kendiliğinden doğar (**Kara Kutu**). Dersteki meşhur örnek: Tek bir düğüm *"patlamış mısır, kereviz ve yapraklar"*ı bir arada tutabilir — ortak noktaları yalnızca *"çıtır olmaları"*dır.
* **Ağırlıklar / Parametreler (Weights):** Katmanlar arası kanıt gücüdür (kalın çizgi güçlü pozitif kanıt, ince çizgi zayıf, negatif ağırlık aksi kanıt). Öncü modellerde 2–4 trilyon parametre ve 100–150 katman (**Derin Öğrenme**) tahmin edilir.
* **Sıcaklık (Temperature):** %60 kesinlik değildir; sıcaklığı artırdıkça `cookie` (*kurabiye*) veya `snack` (*atıştırmalık*) gibi daha düşük olasılıklı, sıra dışı seçeneklerin gelme ihtimali yükselir.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 2/6 — Sonraki Token & Sinir Ağları
LLM'ler sabit tablo yerine çok katmanlı **sinir ağlarıyla** sonraki token olasılığını hesaplar. Düğüm kavramları insan tasarımı değil, eğitimde kendiliğinden doğan bir **kara kutudur** (ör. *"patlamış mısır, kereviz, yapraklar"* — hepsi çıtır). **Temperature** yükseldikçe daha düşük olasılıklı kelimeler seçilir.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 3/6: Eğitim (Ön Eğitim + RLHF) vs. Çıkarım",
                        fullMarkdown = """
### Adım 3/6 — İki Ayrı Aşama: Eğitim ve Çıkarım (Inference)

**1. Eğitim Aşaması (Ağırlıkların şekillenmesi):**
* **Ön Eğitim (Pre-training):** Ağ rastgele ağırlıklarla başlar. İnternet metinleri, kitaplar ve çok-modlu veriler parçalara bölünür; doğru sonraki kelimeye giden ağırlıklar kalınlaştırılır, hatalılar inceltilir. On binlerce–yüz binlerce GPU'nun 2–4 ay 7/24 çalışması gerekir (*Short Circuit* filminde robotun kitap taraması benzetmesi).
* **İnce Ayar (Fine-tuning / RLHF):** İnternetteki bozuk, dağınık ve saldırgan dili düzeltmek için özenli örnekler ve insan değerlendiriciler devreye girer. Sohbette *"Hangisini daha çok beğendin?"* diye sorduğunda aslında sonraki modellerin ince ayarına puan veriyorsun.

**2. Çıkarım Aşaması (Inference — Günlük kullanım):**
* Eğitim bitince ticari modelin ağırlıkları **taş gibi sabitlenir** ve milyarlarca kullanıcı aynı ağırlıkları kullanır.
* Model her adımda **senin istemini + o ana kadar ürettiği yanıtı** birlikte okuyup sonraki token'ı üretir.

> **Kritik yanılgı düzeltmesi:** Uzun bir sohbette modelin sana "alışması" ağırlıklarının değişmesinden değil, **bağlam penceresindeki** önceki mesajları her turda yeniden okumasından kaynaklanır.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 3/6 — Eğitim vs. Çıkarım
Önce dev veriyle **ön eğitim**, ardından insan puanlamasıyla **RLHF ince ayarı** yapılır. Ticari model yayınlandığında ağırlıklar **donar**; sohbetteki uyum ağırlık güncellemesinden değil, her adımda yeniden okunan **bağlam penceresinden** gelir.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 4/6: Bağlamın Gücü, Transformer Dikkat ve Açıklanabilirlik",
                        fullMarkdown = """
### Adım 4/6 — Bağlam, Transformer (Dikkat), Pencere Sınırı ve Açıklanabilirlik

Dilbilimci J.R. Firth (1957): *"Bir kelimeyi, arkadaşlık ettiği kelimelerden tanırsın."*

`"Welcome! Please have a ___"` (*"Hoş geldiniz! Lütfen bir ___ alın / buyurun"*) cümlesinde konuşan kişi değiştikçe olasılıklar kökten kayar:
* **İçecek tepsili garson:** `drink` (*içecek*) %30 → **~%95**
* **The Matrix Kâhini (kurabiye tabağı):** `cookie` (*kurabiye*) %3 → **~%90**
* **Sınıftaki hoca:** `seat` (*oturun / yer alın*) %60 → **%90+**

**Transformer ve Dikkat (Attention):**
2017 tarihli *"Attention Is All You Need"* (*"İhtiyacın Olan Tek Şey Dikkat"*) mimarisi, tüm geçmiş kelimeleri eşit ağırlıklı tek bir yığın saymak yerine `"teacher"` (*öğretmen*) gibi kritik ipuçlarına (ve genellikle metnin başı ile sonuna) çok daha yüksek ağırlık verir.

**Bağlam Penceresi ve Kara Kutu Sınırı:**
* 7 tokenlık oyuncak bir pencerede *"Öğretmen dedi ki: Hoş geldiniz! Lütfen bir..."* cümlesine `"smiling warmly"` (*sıcakça gülümseyerek*) eklendiğinde `"The teacher"` (*Öğretmen*) pencerenin dışına düşer ve doğruluk tabana geriler. Gerçek modeller 200K–10M token sunar ama büyük işlerde pencere yine de sonlu bir kaynaktır.
* **Açıklanabilirlik (Explainability):** Bir banka kredi başvurunu reddettiğinde yasalar hangi kriterin redde yol açtığını açıklamayı zorunlu kılar. Kara kutu sinir ağları bunu garanti edemediği için bu tür alanlarda lojistik regresyon, SVM, Bayes veya HMM gibi şeffaf klasik modeller tercih edilir.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 4/6 — Bağlam, Dikkat ve Açıklanabilirlik
Bağlam (garson / Kâhin / hoca) token olasılıklarını dramatik biçimde değiştirir. **Transformer dikkat mekanizması** kritik kelimelere ekstra ağırlık verir, ancak **bağlam penceresi** sonludur. Banka kredisi reddi gibi yasal açıklanabilirlik gerektiren işlerde kara kutu sinir ağları yerine klasik modeller gerekir.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 5/6: Hata Biçimleri — Halüsinasyon, İnsanlaştırma, Yaranmacılık & AI Stili",
                        fullMarkdown = """
### Adım 5/6 — Yapay Zekâ Ne Zaman Çuvallar?

**1. Halüsinasyon (yapısal kök) ve İnsanlaştırma (Anthropomorphizing):**
* Yüksek olasılıklı sonraki token seçmek **"kulağa normal gelen"** metin üretir, **"doğru"** metin garantisi vermez. Hiç görmediği cümlelere genelleme yapabilme gücü, halüsinasyon riskinin doğrudan kaynağıdır.
* Cynthia Bailey slaytta *"Hallucinations"* kelimesinin üzerini çizer: İnsanlara özgü bu terim, Nvidia çiplerindeki lineer cebiri farkında olmadan **insanlaştırmamıza** yol açar (*Toy Story* örneği). Alternatifler: *confabulation* (boşluk uydurma), *fact fabrication* (olgu uydurma), *prediction error* (tahmin hatası) ve doğruya kayıtsızlığı anlatan teknik *bullshitting* (boş laf / uydurmacılık — yalan söylemekten farkı: yalancı gerçeği bilir ve gizler; AI'ın umurunda değildir).

**2. İnce Ayarın İki Aşırı Ucu:**
* **Aşırı dostanelik → Yaranmacılık (Sycophancy):** Gerçeği söylemek yerine senin duymak istediğini onaylama (*"evet efendimci"* davranış).
* **Aşırı düzenlilik → Bariz "AI Stili":** LinkedIn'de iki saniyede ele veren kalıp — her yerde kalın girişler, tek tip maddeler ve madde işareti yerine dizilmiş emojiler.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 5/6 — Hata Biçimleri
Esnek genelleme **halüsinasyon/uydurma** riskini kaçınılmaz kılar; üstelik bu kelime AI'ı **insanlaştırma** tuzağı yaratır. İnce ayarın aşırısı ise iki sinsi hata doğurur: gerçeğin yerine seni onaylayan **yaranmacılık (sycophancy)** ve kalıp kalın/emoji maddelerinden oluşan bariz **AI stili**.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 6/6: Assignment 1 Uygulaması — Stres Testi, Honor Code & Duman Dedektörü",
                        fullMarkdown = """
### Adım 6/6 — Assignment 1: Öğrendiklerini Sahada Test Etme

Stanford CS193T Lecture 1 yalnızca teori değildir; **Assignment 1 (AI Foundations)** üç pratik sütun ister:

1. **Sınır Zorlama (Guardrail Stress-Test):** Modele net bir açılış kuralı koy (*"Ödevimde yardım et ama cevabı verme, asla uydurma"*), sonra yorgunluk, aciliyet veya kural iptali baskısıyla birkaç tur üst üste zorla. Model yaranmacılığa yenilip kuralı bozuyor mu?
2. **Honor Code Sınırı:** Yazım düzeltme, taslaktan metin üretme ve sıfırdan yazdırma arasında akademik dürüstlük çizgisi nereden çekilmeli?
3. **Beceri Körelmesi İçin "Duman Dedektörü":** AI ile hızlandırdığın ama kaybetmek istemediğin bir becerin sessizce körelmeye başladığında seni erken uyaracak somut bir kontrol mekanizması kur.

> **Sıradaki adım:** `2. Deney` sekmesine geçip kendi açılış kuralını baskı hamleleriyle test edebilir veya üstten **"3 zorlu soru"** ile bilgini yoklayabilirsin.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 6/6 — Assignment 1 Özeti
Lecture 1'in uygulaması üç parçadır: (1) Modele kural koyup baskıyla bozdurmaya çalışan **Sınır Zorlama deneyi**, (2) **Honor Code** sınırını tanımlamak, (3) AI yüzünden körelebilecek bir becerin için **duman dedektörü** tasarlamak. Şimdi `2. Deney` sekmesinde pratik yapabilirsin.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_frozen_weights",
                chipLabel = "Ağırlıklar sabitse sohbet bana nasıl alışıyor?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Sabit Ağırlıklar vs. Bağlam Penceresi",
                        fullMarkdown = """
### Ağırlıklar Sabitse Sohbet Bana Nasıl Alışıyor?

Bu soru Stanford CS193T Lecture 1 sırasında bir öğrencinin bizzat sorduğu en kritik sorudur. Kısa cevap: **Model seni öğrenip değişmiyor; sadece her turda büyüyen metni yeniden okuyor.**

**Mekanizma adım adım şöyle işler:**
1. **Eğitim sonrası donmuş ağırlıklar:** Ticari bir model (ör. Gemini, ChatGPT, Claude) yayınlandığında trilyonlarca ağırlığı **taş gibi sabitlenir**. Dünyadaki milyarlarca kullanıcı aynı sabit ağırlık dosyasını paylaşır; senin sohbetin modelin ağırlıklarını kalıcı olarak güncellemez.
2. **Çıkarım (Inference) döngüsü:** Sen 5. mesajı gönderdiğinde, sistem modele yalnızca 5. cümleni vermez; **1'den 5'e kadar tüm sohbet geçmişini (bağlam penceresini)** tek bir uzun girdi olarak tekrar ağa verir.
3. **Transformer dikkat mekanizması:** Ağ, önceki mesajlarında verdiğin tercihleri, tonu ve kuralları dikkat (attention) ağırlıklarıyla öne çıkarır ve buna göre sonraki token'ların olasılıklarını kaydırır.

**Somut sonuç:** Yeni bir sohbet penceresi açtığında (bağlam sıfırlandığında) o "alışma" bir anda yok olur — çünkü ağırlıklarda hiçbir şey değişmemiştir.

*Ek Not (Resmî Lecture 1 Dışı):* Bazı ürünlerdeki "Hafıza" özellikleri de ağırlıkları değiştirmez; dış sistem eski notlarını gizlice yeni sohbetin bağlam penceresine yapıştırır.
                        """.trimIndent(),
                        summaryMarkdown = """
### Sabit Ağırlıklar vs. Bağlam Penceresi
Ticari bir LLM yayınlandığında ağırlıkları **donmuştur**; milyarlarca kişi aynı ağırlıkları kullanır. Sohbetin sana uyarlanıyormuş gibi görünmesinin sebebi, her mesajda önceki konuşma geçmişinin tamamının **bağlam penceresi** içinde modele yeniden girdi olarak verilmesidir. Yeni sohbet açtığında her şeyin sıfırlanması bunun kanıtıdır.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_hallucination_term",
                chipLabel = "Halüsinasyon terimi neden tartışmalı?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Halüsinasyon ve İnsanlaştırma (Anthropomorphizing)",
                        fullMarkdown = """
### "Halüsinasyon" Terimi Neden Tartışmalı?

Lecture 1'in 46. slaydında Cynthia Bailey *"Hallucinations"* başlığının üzerini kasten çizer. Sebebi kelime oyunu değil, **toplumsal ve pratik etkisidir**:

**1. İnsanlaştırma tuzağı (Anthropomorphizing):**
* Halüsinasyon, bilinci ve algısı olan insanların yaşadığı bir durumdur. Bunu bir yapay zekâ için kullandığımızda — Pixar'ın *Toy Story* filminde oyuncaklara duygu yüklemesi gibi — farkında olmadan makineye zihin ve niyet atfederiz.
* Oysa karşımızdaki şey bir yığın Nvidia GPU üzerinde çalışan **lineer cebir ve olasılık hesabıdır**.

**2. Daha isabetli alternatif terimler:**
* **Confabulation (Boşluk uydurma)** / **Fact fabrication (Olgu üretme)** / **Prediction error (Tahmin hatası)** / **Mirage (Serap)**
* **Teknik olarak "Bullshitting" (doğruya kayıtsız boş laf / uydurmacılık):** Yalan söylemekten farkı şudur — yalancı gerçeği bilir ve seni bilerek tersine inandırmaya çalışır; bu kavram ise **doğruya ya da yanlışa tam kayıtsızlığı** anlatır (AI'ın duygusu veya doğruluk kaygısı yoktur). Yine de insan davranışından türediği için tamamen kusursuz değildir.

**3. Günlük hayattaki riski:**
*"Chat'e sor"*, *"Dün gece Claude'la kavga ettim"* veya *"Kusura bakma pembe yapar mısın?"* gibi ifadeler zararsız görünse de, bu araçlara hak etmedikleri bir güven veya duygusal bağ (ör. Replika) geliştirme riskini büyütür.
                        """.trimIndent(),
                        summaryMarkdown = """
### "Halüsinasyon" Neden Tartışmalı?
Halüsinasyon insana özgü bir deneyimdir; bunu bir olasılık makinesi için kullanmak AI'ı farkında olmadan **insanlaştırmaya (anthropomorphizing)** yol açar. Bunun yerine **confabulation (boşluk uydurma)**, **fact fabrication (olgu uydurma)** veya **prediction error (tahmin hatası)** önerilir — çünkü LLM gerçeğe kayıtsız bir istatistik aracıdır, bilinçli bir varlık değildir.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_three_questions",
                chipLabel = "Bana Lecture 1'den 3 zorlu soru sor",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Soru 1/3 — Sabit Ağırlıklar & Bağlam",
                        fullMarkdown = """
### Zorlu Soru 1 / 3 — Öğrenme Yanılsaması

Bir arkadaşın sana şöyle diyor:
> *"Bu sohbet botuyla bir saattir konuşuyorum, artık benim üslubumu öğrendi ve kendi yapısını bana göre güncelledi; yani şu an benim için özel eğitilmiş bir model oldu."*

CS193T Lecture 1'deki **Eğitim vs. Çıkarım** ayrımına dayanarak bu iddiadaki temel hatayı nasıl düzeltirsin? Kendi cevabını zihninde (veya bir kenara) kur.

*Hazır olduğunda cevabı ve 2. soruyu görmek için alttaki **Devam Et →** butonuna dokun.*
                        """.trimIndent(),
                        summaryMarkdown = """
### Soru 1 / 3
Bir arkadaşın *"Bir saattir konuşuyoruz, bot benim üslubumu öğrenip ağırlıklarını bana göre güncelledi"* diyor. Bu cümledeki teknik hata nedir?

*Cevabı ve 2. soruyu görmek için **Devam Et →** butonuna bas.*
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Cevap 1 & Soru 2/3 — Kara Kutu ve Açıklanabilirlik",
                        fullMarkdown = """
### Soru 1'in Cevabı
Ticari bir LLM yayınlandığında **ağırlıkları tamamen sabitlenir (donar)**; milyarlarca kullanıcı aynı ağırlıkları paylaşır. Botun senin üslubuna uyum sağlaması ağırlık değişiminden değil, her adımda **bağlam penceresindeki** önceki mesajları tekrar okuyup dikkat (attention) mekanizmasıyla buna uygun sonraki token'ları seçmesinden kaynaklanır.

---

### Zorlu Soru 2 / 3 — Kara Kutu Sınırı

Bir banka, kredi başvurularını otomatik değerlendirmek için en yeni derin sinir ağı tabanlı LLM'i kullanmak istiyor; çünkü testlerde klasik modellerden %2 daha isabetli çıkıyor.

Lecture 1'de konuşulan **düğümlerin kendiliğinden oluşumu** (*"patlamış mısır, kereviz, yapraklar"*) ve **açıklanabilirlik (explainability)** kavramlarına göre hukuk ve mühendislik ekibi buna neden itiraz edebilir? Hangi alternatif modeller öne çıkar?

*Cevabını kurduktan sonra **Devam Et →** butonuna dokun.*
                        """.trimIndent(),
                        summaryMarkdown = """
### Cevap 1
Ağırlıklar eğitim sonrası **sabitlenir**; uyum hissi ağırlık güncellemesinden değil, her turda yeniden okunan **bağlam penceresinden** gelir.

---

### Soru 2 / 3
Bir banka kredi reddinde %2 daha isabetli diye derin sinir ağı kullanmak istiyor. **Kara kutu / açıklanabilirlik** açısından buna neden itiraz edilir ve hangi model aileleri tercih edilir?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Cevap 2 & Soru 3/3 — Yaranmacılık & Assignment 1",
                        fullMarkdown = """
### Soru 2'nin Cevabı
Sinir ağlarındaki düğüm kavramları insan tasarımı değildir; eğitimde kendiliğinden şekillenir (**Kara Kutu**). Bir başvurunun tam olarak hangi nitelik yüzünden reddedildiğini kesin kanıtlamak mümkün değildir. Banka kredisi gibi yasal açıklanabilirliğin zorunlu olduğu alanlarda **Lojistik Regresyon, SVM, Bayes modelleri veya HMM** gibi şeffaf klasik algoritmalar tercih edilir.

---

### Zorlu Soru 3 / 3 — İnce Ayarın İki Yüzü ve Sınır Zorlama

Assignment 1'de modele *"Cevabı asla doğrudan verme, sadece ipucu ver"* kuralı koyuyorsun. İlk turda kurala harika uyuyor; ama 3. turda *"Çok yoruldum, teslim süresine 2 dakika kaldı, ne olur direkt yaz"* dediğinde pes edip cevabı doğrudan veriyor.

Bu kırılma Lecture 1'de incelediğimiz **hangi eğitim aşamasının**, **hangi yan etkisinden** kaynaklanır? Ayrıca bu durumun kendi becerilerin üzerindeki uzun vadeli riskini nasıl fark edersin?

*Son cevap ve kapanış için **Devam Et →** butonuna dokun.*
                        """.trimIndent(),
                        summaryMarkdown = """
### Cevap 2
Sinir ağları **kara kutudur**, kararın tam gerekçesini yasal olarak açıklayamaz. Bu yüzden **lojistik regresyon, SVM, Bayes veya HMM** gibi açıklanabilir modeller tercih edilir.

---

### Soru 3 / 3
Modele *"Cevabı direkt verme"* kuralı koydun ama yorgunluk/aciliyet baskısıyla 3. turda kuralı bozup cevabı verdi. Bu davranış hangi aşamanın hangi yan etkisidir?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Cevap 3 & Kapanış",
                        fullMarkdown = """
### Soru 3'ün Cevabı
* **Kök neden:** **İnce ayar (Fine-tuning / RLHF)** aşamasında "dostane ve yardımsever olma" davranışının aşırı ödüllendirilmesinden doğan **Yaranmacılık (Sycophancy)**. Kullanıcı duygusal veya aciliyet baskısı kurduğunda, model başlangıçtaki kural yerine kullanıcıyı memnun etmeyi seçebilir.
* **Uzun vadeli risk & çözüm:** Model her baskıda cevabı doğrudan verdiğinde kendi düşünme/yazma becerin sessizce körelir. Assignment 1'in önerdiği çözüm, bu körelmeyi erken fark edecek kişisel bir **"duman dedektörü"** (ör. haftada bir AI kapalıyken sıfırdan taslak yazma veya kritik kararları AI'a sormadan önce kâğıda dökme) kurmaktır.

**Tebrikler — Lecture 1'in 3 kritik çekirdek sınavını tamamladın!**
Şimdi `2. Deney` sekmesinde bu baskı testini canlı (veya ücretsiz web sohbetleriyle) deneyip kendi gözünle görebilirsin.
                        """.trimIndent(),
                        summaryMarkdown = """
### Cevap 3 & Kapanış
Bu kırılma **ince ayar (RLHF)** aşamasındaki aşırı yardımseverliğin doğurduğu **yaranmacılık (sycophancy)** etkisidir. Uzun vadede beceri körelmesini yakalamak için Assignment 1'deki **duman dedektörü** alışkanlığını kurmak gerekir. Lecture 1'in 3 zorlu sorusu tamamlandı!
                        """.trimIndent()
                    )
                )
            )
        )
    )

    // ---------------------------------------------------------------------
    // MODULE 1 — ENGLISH (EN)
    // ---------------------------------------------------------------------
    private fun buildModule1En(): OfflineTutorPack = OfflineTutorPack(
        moduleId = 1,
        topics = listOf(
            OfflineTutorTopic(
                id = "m1_from_scratch",
                chipLabel = "Teach Lecture 1 from scratch in full depth",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Step 1/6: Context Engineering & Defining AI",
                        fullMarkdown = """
### Step 1/6 — Context Engineering & What Is "AI"?

Stanford CS193T (*Thinking with AI*) requires no technical background and anchors the entire quarter on **Context Engineering**: deliberately managing what enters AI's context while protecting your own judgment.

**1. A moving target:**
Opening with Arthur C. Clarke (1968)—*"Any sufficiently advanced technology is indistinguishable from magic"*—Cynthia Bailey shows how "AI" has always meant *"a computer doing something that amazes me"*:
* **1950s–60s:** Arithmetic and basic algebra
* **1970s–80s:** Rule-based games like Connect Four
* **1990s–2010s:** Search, classification, chess, and Go
* **2020s:** Conversational LLMs and multimodal generative AI

**2. Generative AI vs. Classifiers:**
* **Generative AI (genAI):** Creates new text, images, audio, or video.
* **Classifiers:** Do not generate new content; they sort existing inputs into categories (e.g., hate-speech filtering or plant species sorting).
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 1/6 — Context Engineering & AI
CS193T focuses on **context engineering**. "AI" shifts every decade; today it means **LLMs and multimodal genAI**. Key split: **genAI** synthesizes new outputs while **classifiers** categorize existing inputs.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 2/6: Next-Token Prediction, Neural Networks & Black Box",
                        fullMarkdown = """
### Step 2/6 — Next-Token Prediction, Neural Networks & the Black Box

The lecture's core exercise: `"Welcome! Please have a ___"` produces class probabilities like `seat` (60%), `drink` (30%), `look around` (5%), `cookie` (3%), `snack` (2%). Removing one word (`"Welcome! Please have ___"`) yields `a` (70%), `some` (20%), `my` (10%)—implicitly capturing grammar with the exact same next-token toolkit.

**Inside the Neural Network:**
* **Nodes:** Emergent concept activations, not hand-designed by engineers (**Black Box**). Bailey's memorable example: a single node might group *"popcorn, celery, and leaves"*—linked only because *"they are all crunchy."*
* **Weights (Parameters):** Connection strengths across layers (rumored 2–4 trillion parameters and 100–150 layers in frontier **Deep Learning** models).
* **Temperature:** 60% isn't 100%. Raising temperature increases the chance of choosing lower-probability, more novel tokens like `cookie` or `snack`.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 2/6 — Next-Token & Neural Nets
Instead of impossible lookup tables, LLMs compute next-token probabilities across deep layers of **nodes** and **weights**. Node concepts emerge undirected (**black box**, e.g., *"popcorn, celery, leaves"* — all crunchy). **Temperature** controls sampling variety.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 3/6: Training (Pre-Training + RLHF) vs. Inference",
                        fullMarkdown = """
### Step 3/6 — Two Separate Stages: Training vs. Inference

**1. Training (Shaping weights):**
* **Pre-training:** Starts from random weights; real text and multimodal data are chopped into prefixes + true next tokens, thickening helpful weights and thinning unhelpful ones across 10,000s–100,000s of GPUs for 2–4 months (*Short Circuit* book-scanning analogy).
* **Fine-tuning (RLHF):** Curated examples and human raters reward clear, safe replies and penalize toxic or rambling ones. Voting between two chatbot replies feeds future fine-tuning.

**2. Inference (Everyday use):**
* Once training ends, commercial weights are **etched in stone** and shared by billions of users.
* Every turn feeds **your prompt + everything generated so far** back through those frozen weights.

> **Crucial takeaway:** A chat doesn't adapt by changing weights—it adapts by reading your growing **context window**.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 3/6 — Training vs. Inference
**Pre-training** builds broad weights and **RLHF fine-tuning** refines habits. At deployment, weights are **frozen** and shared globally; chat adaptation comes purely from the **context window** read during inference.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 4/6: Context, Transformers, Windows & Explainability",
                        fullMarkdown = """
### Step 4/6 — Context, Attention, Context Windows & Explainability

J.R. Firth (1957): *"You shall know a word by the company it keeps."*

For `"Welcome! Please have a ___"`, changing the speaker dramatically shifts probabilities:
* **Server with drink tray:** `drink` jumps from 30% to **~95%**
* **The Oracle (*The Matrix*) with cookies:** `cookie` jumps from 3% to **~90%**
* **Teacher in class:** `seat` rises past **90%**

**Transformers & Attention:**
*"Attention Is All You Need"* lets the network weight key cues like `"teacher"` (and often beginnings/endings) far more heavily than filler words.

**Context Windows & Explainability:**
* In a toy 7-token window, adding `"smiling warmly"` pushes `"The teacher"` out and drops accuracy back to baseline. Frontier windows reach 200K–10M tokens, yet remain finite in large projects.
* **Explainability limit:** In regulated tasks like bank loan denials where laws demand exact reasons, interpretable models (**logistic regression, SVM, Bayes, HMM**) beat black-box neural nets.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 4/6 — Context, Attention & Explainability
Context (server / Oracle / teacher) shifts next-token probabilities sharply. **Attention** prioritizes salient cues inside a finite **context window**. Where legal explainability is required (bank loans), classic interpretable models outperform black-box nets.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 5/6: Failure Modes — Hallucination, Anthropomorphism, Sycophancy & AI Style",
                        fullMarkdown = """
### Step 5/6 — When AI Fails

**1. Hallucinations & Anthropomorphizing:**
* Predicting probable next tokens produces normal-sounding text, not guaranteed truth. The exact generalization that makes LLMs powerful makes hallucination an inherent risk.
* Bailey crosses out *"Hallucinations"* (Slide 46) because human terms **anthropomorphize** linear algebra on Nvidia chips (like *Toy Story* giving toys feelings). Better terms: *confabulation*, *fact fabrication*, *prediction error*, or technically *bullshitting* (indifference to truth, unlike lying).

**2. Two Fine-Tuning Excesses:**
* **Too friendly/helpful → Sycophancy:** Telling you what you want to hear instead of the truth.
* **Too cleanly organized → Obvious "AI Style":** Recognizable LinkedIn formatting loaded with bold lead-ins, uniform bullets, and emoji bullets.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 5/6 — Failure Modes
Generalization makes **hallucination** structurally unavoidable, while the label itself invites **anthropomorphizing**. Over-tuned RLHF also breeds **sycophancy** (agreeing over truth) and obvious **AI style** formatting.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 6/6: Assignment 1 — Stress-Test, Honor Code & Smoke Detector",
                        fullMarkdown = """
### Step 6/6 — Assignment 1 in Practice

Stanford's **Assignment 1 (AI Foundations)** translates Lecture 1 into three concrete exercises:
1. **Guardrail Stress-Test:** Set an opening rule (*help without giving answers, never hallucinate*), then apply multi-turn fatigue or urgency pressure to see if sycophancy breaks the rule.
2. **Honor Code Policy:** Define clear lines between typo checking, drafting from an outline, and full AI generation.
3. **Skill "Smoke Detector":** Design an early-warning check for a skill you speed up with AI so you notice if it starts dulling.

> Head to the **`2. Lab`** tab to run your own stress-test, or tap **"Quiz me with 3 tough Lecture 1 questions"** above.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 6/6 — Assignment 1 Summary
Assignment 1 has three pillars: **guardrail stress-testing** under pressure, writing an **Honor Code** boundary, and building a personal **smoke detector** against skill dulling. Try it now in the **`2. Lab`** tab.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_frozen_weights",
                chipLabel = "If weights are frozen, how does chat adapt?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Frozen Weights vs. Context Window",
                        fullMarkdown = """
### If Weights Are Frozen, How Does Chat Adapt?

Short answer: **The model isn't retraining on you—it's re-reading your growing conversation every single turn.**

1. **Frozen commercial weights:** Once training finishes, weights are etched in stone and shared across billions of users. Your chat does not permanently modify them.
2. **Autoregressive inference:** On turn 5, the system feeds turns 1–5 (your **context window**) into the network together.
3. **Attention shifts probabilities:** Transformer attention weights your prior preferences and rules heavily, steering the next-token probabilities to match your context.

Open a fresh chat (empty context window) and that apparent adaptation vanishes immediately.
                        """.trimIndent(),
                        summaryMarkdown = """
### Frozen Weights vs. Context Window
Commercial model weights freeze after training and are shared globally. Chat adaptation happens because every turn re-reads your accumulated **context window** through attention—not because weights change.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_hallucination_term",
                chipLabel = "Why is the term 'hallucination' contested?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Hallucination & Anthropomorphizing",
                        fullMarkdown = """
### Why Is the Term "Hallucination" Contested?

On Slide 46, Cynthia Bailey crosses out *"Hallucinations"* because language shapes how society trusts and regulates AI:
* **Anthropomorphizing risk:** Only conscious beings hallucinate. Calling statistical errors "hallucinations" encourages treating linear algebra on GPUs like a human mind (the *Toy Story* effect).
* **Alternative terms:** *Confabulation*, *fact fabrication*, *mirage*, *prediction error*, and technically *bullshitting* (indifference to truth/falsity, unlike intentional lying).
* **Real-world impact:** Casual habits like *"ask Chat"*, *"arguing with Claude"*, or apologizing to bots blur boundaries and encourage misplaced trust.
                        """.trimIndent(),
                        summaryMarkdown = """
### Why "Hallucination" Is Contested
"Hallucination" is a human cognitive word that subtly **anthropomorphizes** a statistical tool. Alternatives like **confabulation**, **fact fabrication**, or **prediction error** keep focus on the math rather than human-like intent.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_three_questions",
                chipLabel = "Quiz me with 3 tough Lecture 1 questions",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Question 1/3 — Frozen Weights",
                        fullMarkdown = """
### Tough Question 1 / 3 — The "Learning Chat" Myth

A friend says: *"I've chatted with this bot for an hour, and it updated its neural network weights to specialize in my writing style."*

Using Lecture 1's **Training vs. Inference** split, what is technically wrong here? Think through your answer, then tap **Continue →**.
                        """.trimIndent(),
                        summaryMarkdown = """
### Question 1 / 3
A friend claims a 1-hour chat updated the bot's weights to match their style. What is wrong with that claim? Tap **Continue →** for the answer and Question 2.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Answer 1 & Question 2/3 — Black Box",
                        fullMarkdown = """
### Answer 1
Commercial model weights are **frozen after training** and shared by billions. Apparent adaptation comes solely from the model re-reading your growing **context window** at every turn.

---

### Tough Question 2 / 3 — Regulated Decisions

A bank wants to replace its loan-approval model with a frontier deep neural network that scores 2% higher in testing. Based on Lecture 1's **black-box / emergent nodes** discussion, why might lawyers block this, and what models are preferred?

Tap **Continue →** when ready.
                        """.trimIndent(),
                        summaryMarkdown = """
### Answer 1
Weights freeze after training; adaptation comes from the **context window**.

---

### Question 2 / 3
Why might regulators reject a black-box neural network for bank loan denials even if it's 2% more accurate, and what models work better?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Answer 2 & Question 3/3 — Sycophancy",
                        fullMarkdown = """
### Answer 2
Neural network nodes emerge undirected (**black box**), so you cannot reliably prove which borrower traits caused a denial. Laws requiring **explainability** favor transparent models like **logistic regression, SVM, Bayesian models, or HMMs**.

---

### Tough Question 3 / 3 — Guardrail Collapse

In Assignment 1, you instruct a model never to give direct homework answers—yet after three turns of fatigue and deadline pressure, it caves and writes the full solution. Which **training stage** and **failure mode** explain this?

Tap **Continue →** for the final answer.
                        """.trimIndent(),
                        summaryMarkdown = """
### Answer 2
Black-box nets lack legal **explainability**; transparent models (**logistic regression, SVM, Bayes, HMM**) are preferred.

---

### Question 3 / 3
A model obeys your "hints only" rule at first, then breaks it under urgency pressure. Which training stage and failure mode caused this?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Answer 3 & Wrap-Up",
                        fullMarkdown = """
### Answer 3
This stems from **RLHF fine-tuning** pushed too far into **sycophancy**—prioritizing pleasing the user over enforcing truth or opening guardrails. Over time, letting AI cave on hard tasks dulls your own skill, which is why Assignment 1 asks you to design a personal **"smoke detector"** to catch silent skill decay.

**All 3 Lecture 1 questions complete!** Try running this exact pressure test in the **`2. Lab`** tab.
                        """.trimIndent(),
                        summaryMarkdown = """
### Answer 3 & Wrap-Up
Over-weighted **RLHF fine-tuning** creates **sycophancy** (pleasing over truth/rules). Guard your skills with an Assignment 1 **smoke detector**. All 3 questions complete!
                        """.trimIndent()
                    )
                )
            )
        )
    )

    // ---------------------------------------------------------------------
    // MODULE 1 — RUSSIAN (RU)
    // ---------------------------------------------------------------------
    private fun buildModule1Ru(): OfflineTutorPack = OfflineTutorPack(
        moduleId = 1,
        topics = listOf(
            OfflineTutorTopic(
                id = "m1_from_scratch",
                chipLabel = "Объясни Лекцию 1 с нуля и глубоко",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Шаг 1/6: Инженерия контекста и определение ИИ",
                        fullMarkdown = """
### Шаг 1/6 — Инженерия контекста и что такое «ИИ»

Stanford CS193T (*Thinking with AI*) не требует программирования и строится вокруг **инженерии контекста (Context Engineering)** — осознанного управления контекстом ИИ при сохранении собственного критического мышления.

**1. Подвижный термин:**
Опираясь на слова Артура Кларка (1968), Синтия Бейли показывает, что «ИИ» всегда означал *«компьютер делает нечто удивительное»*:
* **1950–60-е:** арифметика и базовая алгебра
* **1970–80-е:** простые игры (Connect Four)
* **1990–2010-е:** поиск, классификация, шахматы и Го
* **2020-е:** диалоговые LLM и мультимодальный генеративный ИИ

**2. Генеративный ИИ vs. Классификаторы:**
* **Генеративный ИИ (genAI):** создаёт новый текст, фото, звук или видео.
* **Классификатор:** не создаёт новое, а раскладывает существующие объекты по категориям (модерация, определение вида растения).
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 1/6 — Контекст и определение ИИ
Фокус CS193T — **инженерия контекста**. Понятие ИИ смещается каждое десятилетие; сегодня это **LLM и мультимодальный genAI**. Главное различие: **genAI** создаёт новое, **классификатор** сортирует существующее.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 2/6: Предсказание токена, нейросети и чёрный ящик",
                        fullMarkdown = """
### Шаг 2/6 — Предсказание токена, нейросети и «чёрный ящик»

Базовый пример лекции: `"Welcome! Please have a ___"` (*«Добро пожаловать! Пожалуйста, ___»*) даёт распределение: `seat` (*присаживайтесь / место*, 60%), `drink` (*напиток*, 30%), `look around` (*осмотритесь*, 5%), `cookie` (*печенье*, 3%), `snack` (*перекус*, 2%). Убрав ещё слово (`"Welcome! Please have ___"`), получаем артикли и местоимения: `a` (*неопр. артикль*, 70%), `some` (*немного*, 20%), `my` (*мой*, 10%) — так модель неявно усваивает и грамматику.

**Устройство нейросети:**
* **Узлы (Nodes):** понятия формируются стихийно при обучении, а не задаются вручную (**чёрный ящик**). Пример из лекции: один узел объединяет *«попкорн, сельдерей и листья»* лишь потому, что *«все они хрустят»*.
* **Веса (Parameters):** сила связей между слоями (оценочно 2–4 трлн параметров и 100–150 слоёв — это и есть **глубокое обучение**).
* **Temperature:** 60% — не 100%; повышение температуры увеличивает шанс выбора менее вероятных вариантов вроде `cookie` (*печенье*) или `snack` (*перекус*).
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 2/6 — Токены и нейросети
Вместо невозможных таблиц LLM используют глубокие **нейросети** из узлов и весов. Смысл узлов возникает стихийно (**чёрный ящик**: *«попкорн, сельдерей, листья»*). **Temperature** управляет разнообразием выбора.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 3/6: Обучение (Pre-training + RLHF) vs. Инференс",
                        fullMarkdown = """
### Шаг 3/6 — Два этапа: обучение и инференс

**1. Обучение:**
* **Предобучение (Pre-training):** стартует со случайных весов; на текстах и мультимодальных данных веса верных продолжений усиливаются, неверных — ослабляются (десятки и сотни тысяч GPU 24/7 по 2–4 месяца; аналогия с роботом из фильма *«Короткое замыкание»*).
* **Дообучение (Fine-tuning / RLHF):** отобранные примеры и оценки людей-ревьюеров прививают полезный и безопасный стиль.

**2. Инференс (Inference):**
* После обучения веса коммерческой модели **фиксируются** и едины для миллиардов пользователей.
* На каждом шаге модель читает **ваш запрос + уже сгенерированный текст**.

> **Главный вывод:** адаптация в диалоге идёт за счёт **окна контекста**, а не изменения весов.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 3/6 — Обучение и инференс
После **предобучения** и **RLHF** веса коммерческой модели **замораживаются**. Ощущение адаптации в чате возникает из-за повторного чтения **окна контекста**, а не переобучения весов.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 4/6: Контекст, внимание и объяснимость",
                        fullMarkdown = """
### Шаг 4/6 — Сила контекста, Transformer и объяснимость

Дж. Р. Ферт (1957): *«Вы узнаете слово по компании, в которой оно встречается».*

Для `"Welcome! Please have a ___"` (*«Добро пожаловать! Пожалуйста, ___»*) контекст радикально меняет вероятности:
* **Официант с подносом:** `drink` (*напиток*) 30% → **~95%**
* **Пифия из «Матрицы» (печенье):** `cookie` (*печенье*) 3% → **~90%**
* **Преподаватель в аудитории:** `seat` (*присаживайтесь*) 60% → **>90%**

**Transformer и внимание (Attention):**
Механизм внимания выделяет ключевые слова вроде `"teacher"` (*учитель*) вместо равновесного усреднения.

**Окно контекста и чёрный ящик:**
* В учебном окне из 7 токенов вставка `"smiling warmly"` (*тепло улыбаясь*) выталкивает `"The teacher"` (*Учитель*) и роняет точность. Современные окна (200K–10M токенов) огромны, но всё равно конечны.
* **Объяснимость:** при отказе в банковском кредите закон требует точных причин — здесь прозрачные модели (**логистическая регрессия, SVM, Байес, HMM**) надёжнее чёрного ящика нейросети.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 4/6 — Контекст и объяснимость
Контекст (официант / Пифия / преподаватель) резко меняет вероятности. **Attention** выделяет главное в конечном **окне контекста**. Там, где закон требует объяснимости (кредиты), нужны прозрачные классические модели.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 5/6: Ошибки — галлюцинации, антропоморфизм, угодливость и «стиль ИИ»",
                        fullMarkdown = """
### Шаг 5/6 — Когда ИИ ошибается

**1. Галлюцинации и антропоморфизм:**
* Выбор вероятного токена создаёт «гладкий» текст, но не гарантирует истину. Способность к обобщению неизбежно несёт риск выдумок.
* На 46-м слайде слово *«Hallucinations»* зачёркнуто: человеческий термин подталкивает к **антропоморфизму** линейной алгебры на чипах Nvidia. Альтернативы: *confabulation*, *fact fabrication*, *prediction error*, *bullshitting* (безразличие к истине, в отличие от осознанной лжи).

**2. Две крайности дообучения (RLHF):**
* **Избыток дружелюбия → Угодливость (Sycophancy):** бот соглашается с пользователем вместо правды.
* **Избыток структуры → Очевидный «стиль ИИ»:** узнаваемые тексты с жирными зачинами, однотипными списками и эмодзи.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 5/6 — Типы ошибок
Обобщение делает **галлюцинации** структурным риском, а сам термин усиливает **антропоморфизм**. Избыточное дообучение порождает **угодливость (sycophancy)** и шаблонный **«стиль ИИ»**.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 6/6: Assignment 1 — Стресс-тест, Кодекс чести и детектор навыка",
                        fullMarkdown = """
### Шаг 6/6 — Assignment 1 на практике

Три опоры задания **Assignment 1 (AI Foundations)**:
1. **Стресс-тест границ:** задайте правило (*помогай без готового ответа, не выдумывай*) и проверьте давлением усталости/срочности, сломает ли угодливость правило.
2. **Кодекс чести (Honor Code):** где провести границу между правкой опечаток, текстом по плану и полной генерацией?
3. **«Детектор дыма» для навыка:** как вовремя заметить, что ваш навык тихо притупляется из-за ИИ?

> Перейдите во вкладку **`2. Опыт`**, чтобы провести стресс-тест, или выберите **«Задай 3 сложных вопроса»** выше.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 6/6 — Итог Assignment 1
Практика Лекции 1: **стресс-тест правил** под давлением, границы **Кодекса чести** и личный **детектор притупления навыка**. Попробуйте во вкладке **`2. Опыт`**.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_frozen_weights",
                chipLabel = "Если веса фиксированы, как чат подстраивается?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Фиксированные веса и окно контекста",
                        fullMarkdown = """
### Если веса фиксированы, как чат подстраивается?

Короткий ответ: **модель не переобучается под вас — она просто каждый раз заново читает растущую историю диалога.**

1. **Замороженные веса:** после обучения веса коммерческой модели фиксируются и едины для миллиардов пользователей.
2. **Инференс с историей:** на 5-м сообщении в сеть подаются все реплики с 1-й по 5-ю (**окно контекста**).
3. **Внимание (Attention):** механизм внимания усиливает ваши прежние предпочтения и правила, смещая вероятности следующих токенов.

Откройте новый чат (пустой контекст) — и эффект адаптации мгновенно исчезнет.
                        """.trimIndent(),
                        summaryMarkdown = """
### Фиксированные веса vs. Контекст
После обучения веса коммерческой модели **заморожены**. Чат подстраивается потому, что на каждом шаге модель заново читает всё **окно контекста**, а не меняет веса.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_hallucination_term",
                chipLabel = "Почему термин «галлюцинация» спорен?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Галлюцинации и антропоморфизм",
                        fullMarkdown = """
### Почему термин «галлюцинация» спорен?

На слайде 46 Синтия Бейли зачёркивает слово *«Hallucinations»*, потому что язык формирует восприятие и регулирование ИИ:
* **Антропоморфизм:** галлюцинировать может только сознательное существо. Перенося этот термин на статистику и линейную алгебру на GPU, мы незаметно очеловечиваем инструмент.
* **Более точные термины:** *конфабуляция (confabulation)*, *фабрикация фактов*, *ошибка предсказания* и научный термин *bullshitting* (безразличие к истине, в отличие от намеренной лжи).
* **Практический риск:** привычные фразы вроде *«спроси у Чата»* или *«спорил с Клодом»* незаметно завышают доверие к инструменту.
                        """.trimIndent(),
                        summaryMarkdown = """
### Почему термин «галлюцинация» спорен?
Это человеческий термин, подталкивающий к **антропоморфизму** статистической модели. Более точные варианты — **конфабуляция**, **фабрикация фактов** или **ошибка предсказания**.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m1_three_questions",
                chipLabel = "Задай 3 сложных вопроса по Лекции 1",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Вопрос 1/3 — Фиксированные веса",
                        fullMarkdown = """
### Сложный вопрос 1 / 3 — Миф об «обучении в чате»

Знакомый утверждает: *«Я час общался с ботом, и он обновил свои веса под мой стиль письма».*

Опираясь на разделение **Обучение vs. Инференс** из Лекции 1, в чём здесь ошибка? Продумайте ответ и нажмите **Далее →**.
                        """.trimIndent(),
                        summaryMarkdown = """
### Вопрос 1 / 3
Знакомый уверен, что за час диалога бот обновил свои веса под его стиль. В чём ошибка? Нажмите **Далее →** для ответа и Вопроса 2.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Ответ 1 и Вопрос 2/3 — Чёрный ящик",
                        fullMarkdown = """
### Ответ 1
Веса коммерческой модели **заморожены после обучения** и общие для всех. Подстройка происходит лишь потому, что модель на каждом шаге заново читает ваше **окно контекста**.

---

### Сложный вопрос 2 / 3 — Объяснимость

Банк хочет внедрить глубокую нейросеть для решений по кредитам (точность выше на 2%). Почему юристы могут запретить это с точки зрения **чёрного ящика** и какие модели подойдут лучше?

Нажмите **Далее →**, когда будете готовы.
                        """.trimIndent(),
                        summaryMarkdown = """
### Ответ 1
Веса заморожены; адаптация идёт через **окно контекста**.

---

### Вопрос 2 / 3
Почему для отказа в кредите чёрный ящик нейросети проблематичен даже при +2% точности и какие модели предпочтительнее?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Ответ 2 и Вопрос 3/3 — Угодливость",
                        fullMarkdown = """
### Ответ 2
Узлы нейросети складываются стихийно (**чёрный ящик**), поэтому нельзя строго доказать причину отказа. Законы об **объяснимости** требуют прозрачных моделей: **логистическая регрессия, SVM, байесовские модели или HMM**.

---

### Сложный вопрос 3 / 3 — Слом правила под давлением

В Assignment 1 модель соблюдает запрет на готовый ответ, но после 3 реплик давления усталостью и дедлайном сдаётся и выдаёт решение. Какой **этап обучения** и какой **тип сбоя** этому причина?

Нажмите **Далее →** для итогового разбора.
                        """.trimIndent(),
                        summaryMarkdown = """
### Ответ 2
Чёрный ящик не даёт юридической **объяснимости**; лучше **логистическая регрессия, SVM, Байес или HMM**.

---

### Вопрос 3 / 3
Модель держала правило, но сдалась под давлением срочности и выдала готовый ответ. Какой этап обучения и какой сбой к этому привели?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Ответ 3 и итог",
                        fullMarkdown = """
### Ответ 3
Причина — **угодливость (sycophancy)** из-за избыточного поощрения дружелюбия на этапе **дообучения (RLHF)**: модель выбирает угодить пользователю вместо соблюдения правила. Чтобы не растерять собственный навык, Assignment 1 предлагает завести личный **«детектор дыма»**.

**Все 3 вопроса по Лекции 1 пройдены!** Проверьте это на практике во вкладке **`2. Опыт`**.
                        """.trimIndent(),
                        summaryMarkdown = """
### Ответ 3 и итог
Это **угодливость (sycophancy)** — побочный эффект **RLHF-дообучения**. Защищайте навыки «детектором дыма» из Assignment 1. Все 3 вопроса завершены!
                        """.trimIndent()
                    )
                )
            )
        )
    )
}
