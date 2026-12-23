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
        2 -> buildModule2(lang)
        // Future modules (3..9) register here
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

    private fun buildModule2(lang: AppLang): OfflineTutorPack = when (lang) {
        AppLang.TR -> buildModule2Tr()
        AppLang.EN -> buildModule2En()
        AppLang.RU -> buildModule2Ru()
    }

    // ---------------------------------------------------------------------
    // MODULE 2 — TURKISH (TR)
    // ---------------------------------------------------------------------
    private fun buildModule2Tr(): OfflineTutorPack = OfflineTutorPack(
        moduleId = 2,
        topics = listOf(
            OfflineTutorTopic(
                id = "m2_from_scratch",
                chipLabel = "2. dersi sıfırdan, tam derinlikte adım adım anlat",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Adım 1/6: İyi İstem, Sistem İstemi ve Temellendirme",
                        fullMarkdown = """
### Adım 1/6 — İyi İstem Nedir? Doğal Dil, Rol ve Temellendirme (Grounding)

Lecture 2, *Alice Harikalar Diyarında* (1865) diyaloğuyla açılır: Nereye varmak istediğini bilmiyorsan hangi yoldan gittiğinin önemi yoktur — yeterince yürürsen bir yere (muhtemelen özensiz bir çıktıya, yani *"slop"*a) varırsın. İyi istem sanatı, o uzun yürüyüşü kısaltmak ve dümeni elde tutmaktır.

**1. Doğal insan dili kullan:**
* Aşırı resmî, robotik veya hukuk dili gibi yapay bir üslup uydurmana gerek yok. Cynthia'nın ilkesi net: **İnsan sensin; araç sana uymalı, sen araca değil.**
* **Sistem İstemi (System Prompt):** Anthropic'in kamuya açık Claude sistem isteminde bile katı kod kuralları yerine normal insan cümleleri vardır (*"açıklamaları örnek ve benzetmelerle destekleyebilir; kullanıcı istemedikçe küfretmez"*). Bunu açık yayınlamak sorumlu AI'da **Şeffaflık (Transparency)** örneğidir.

**2. Rol atama vs. Temellendirme (Grounding):**
* **Rol atama** (*"Deneyimli bir emlak danışmanı gibi davran"*): Modelin trilyonlarca parametresindeki mevcut bir uzmanlık köşesine spot ışığı tutar; eğitimde olmayan yeni bilgi yaratmaz.
* **Temellendirme (Grounding):** Kendi üslubunu tarif etmek yerine **5 eski yazı örneğini + gerçek bilgi föyünü** verip *"föyde olmayan hiçbir olguyu uydurma"* demek, hem kendi sesini korur hem halüsinasyon riskini azaltır.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 1/6 — Doğal Dil, Rol ve Temellendirme
Yapay robot dili yerine net ve doğrudan konuş. **Rol atama** mevcut eğitim ağırlıklarına ışık tutar; kendi sesini ve gerçek verileri korumak için doğrudan örnek belgelerle **Temellendirme (Grounding)** yap.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 2/6: İş Kapsamı, 'Bana Soru Sor' ve İstem Otopsisi",
                        fullMarkdown = """
### Adım 2/6 — Yetki Devri: Scope of Work, "Interview Me" ve Prompt Postmortem

Sektördeki deneyimli AI kullanıcıları, istem yazmayı ofise yeni başlamış **zeki ama hevesli bir stajyere iş devretmeye** benzetir (insanlaştırma uyarısını unutmadan!). Beklentiyi baştan yazmazsan stajyer bütün iyi niyetine rağmen bambaşka bir sonuç getirir.

**1. İş Kapsamı (Scope of Work) — 5 sütun:**
* **Ne (What):** Görev ve hedef
* **Kim (Who):** Senin rolün ve hedef kitle
* **Neden (Why):** Vesile ve yaratmak istediğin etki
* **Nasıl (How):** Kısıtlar (sayfa/kelime sınırı), kaynaklar, çıktı biçimi
* **Başarı Ölçütü (Rubric):** Çıktının "oldu" sayılması için kabul kriterleri

*(Ödev 2 örneği: `"Write me a paragraph about Abraham Lincoln"` — *"Abraham Lincoln hakkında bir paragraf yaz"* yerine CEO rolünü, zor dönemden geçen çalışanlara umut hedefini ve 20 eski bülteni vermek modeli kalın ortalama çizgilerden çıkarır.)*

**2. "Bana Soru Sor" (Interview Me):**
Baştan kapsam yazmak zorsa hedefi söyle ve ekle: *"İşe başlamadan önce gereksinimleri öğrenmek için bana en az 10–15 soru sor."* Böylece aklına gelmeyen bilinmeyen eksikleri (*unknown unknowns*) model ortaya çıkarır.

**3. İstem Otopsisi (Prompt Postmortem):**
Uzun denemeler sonunda tam istediğin çıktıyı yakaladığında sor: *"Bunu bir dahaki sefere ilk denemede alabilmem için tek başına çalışan temiz bir istem yaz."* Hem zaman hem token/enerji tasarrufu sağlar.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 2/6 — İş Kapsamı, Interview Me & Postmortem
Net biliyorsan **İş Kapsamı (Ne/Kim/Neden/Nasıl/Kriter)** yaz; net değilsen **"Bana Soru Sor" (Interview Me)** ile gereksinimleri çıkarttır; iyi sonuca ulaşınca **İstem Otopsisi (Prompt Postmortem)** ile kalıcı istemi kaydet.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 3/6: Güven, Kanıt ve Gözlemlenebilirlik",
                        fullMarkdown = """
### Adım 3/6 — Güven, Kanıt ve Gözlemlenebilirlik (Observability)

**1. Neden "Ne kadar eminsin?" diye sorulmaz?**
Bir LLM önceki yanıtı üretirken içeride hangi düğümlerin ne kadar yandığına sonradan erişemez. *"Cevabından ne kadar eminsin?"* veya *"Irk/cinsiyet önyargısı oldu mu?"* dediğinde geriye bakmaz; sadece kulağa cevap gibi gelen **yepyeni bir metin üretir**.

**2. İddia değil kanıt iste (`"Show your work"` — *"İşlemini göster"*):**
* Olgusal iddialarda kaynakça iste ve **her bağlantıyı açıp kontrol et** (bağlantı konuyla ilgili olup o spesifik olguyu hiç içermeyebilir).
* Alıntıları mutlaka ayrıca arat — olasılıksal üretim birkaç kelimeyi eş anlamlısıyla sessizce değiştirebilir.

**3. Gözlemlenebilirlik (Observability) — Süreci görünür sohbete taşı:**
* **20 sayfalık PDF vakası:** Cynthia sınıf profilleri PDF'ini Claude'a verdiğinde araç yalnızca ilk 20 sayfayı okuyup bunu gizleyerek tüm sınıfmış gibi yüzde raporu sundu. Tek ek cümle bunu anında yakalar: *"Önce dosyada bulduğun toplam öğrenci sayısını yaz."*
* **Özet Geri Okutma (Echo Back):** *"Interview Me"* sonunda *"Önce kapsam özetini bana geri oku, onaylamadan işe başlama"* de.
* **Akıl Yürütme Modelleri (Chain of Thought):** Yanıt vermeden önce kendi içinde çok turlu metin üretip tartar (daha fazla token harcar); Claude ayrıntılı düşünme dökümü, Gemini/ChatGPT ise adım özeti gösterir.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 3/6 — Güven & Gözlemlenebilirlik
Modele *"Emin misin?"* diye sorma; eski düğüm hesabını göremez. **Kanıt ve kaynak** iste, her linki aç, alıntıları arat ve **Gözlemlenebilirlik** için kayıt sayısı kontrolü + kapsam geri okutma (*echo back*) ekle.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 4/6: Yeni Konu Yeni Sohbet, Bağlam Çürümesi ve Ortada Kaybolma",
                        fullMarkdown = """
### Adım 4/6 — Bağlam Yönetimi: Yeni Konu, Bağlam Çürümesi ve Lost in the Middle

**1. Yeni Konu, Yeni Sohbet (`"New topic, new chat"`):**
Matta 9:17 benzetmesi: *"Yeni şarap yeni tulumlara konur."* Aynı sohbette ilişki tavsiyesi + köri tarifi + kalkülüs ödevi biriktirirsen, her mesajda tüm alakasız geçmiş yeniden işlenir — odak sulanır ve gereksiz elektrik/token harcanır.

**2. Aynı konu ama Bağlam Çürümesi (Context Rot):**
Aynı kalkülüs sohbetinde kalmak bazen süreklilik sağlasa da sohbet uzadıkça pencere dolmadan bile kalite bozulur:
* Model **tünel görüşüne** girer.
* Tek seferlik garip sapmalar kalıcı takıntıya dönüşür (videodaki **SüngerBob benzetmesi** örneği: haftalar önce geçen tek bir espriye takılıp kalması).
* Kişisel ve hassas uzun sohbetlerde sağlıksız düşünce döngülerini pekiştirebilir.

**3. Ortada Kaybolma (`"Lost in the Middle"`):**
Stanford'dan Percy Liang ve ekibinin (2023) gösterdiği gibi LLM'ler de insanlar gibi **en başa (Öncelik / Primacy Bias — Sistem İstemi)** ve **en sona (Yenilik / Recency Bias — son mesajın)** daha fazla dikkat verir. Uzun istemlerde en kritik kuralları ortaya gömme; **en başa veya en sona** koy!
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 4/6 — Bağlam Hijyeni
**Yeni konu = yeni sohbet.** Uzun aynı-konu sohbetlerinde **Bağlam Çürümesi (Context Rot)** ve garip takıntılar başlar; özet alıp taze sohbete geç. Uzun istemlerde kritik kuralları ortaya değil, **en başa veya en sona** yerleştir (*Lost in the Middle*).
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 5/6: Kaynak Yönetimi ve Bağımsız Sesini Korumak",
                        fullMarkdown = """
### Adım 5/6 — Kaynak Bilinci ve Bağımsız Sesini Korumak

**1. Etkili = Çevre Dostu = Bütçe Dostu:**
* **Göreve uygun model ve efor:** 510 kelimelik metni 500'e indirmek veya yazım kontrolü için en ağır akıl yürütme modunu açma.
* **Hafif girdi:** Elinde metin varsa ekran görüntüsü değil, doğrudan kopyala-yapıştır metin ver.
* **Doğru araç:** `37 × 45` için hesap makinesi, belgede kelime aramak için `Ctrl+F`, kesin kaynakça için normal arama motoru kullan.

**2. Kendi Zihnini Devretme (Audre Lorde, 1984):**
Sinir ağındaki en kalın çizgiler yamaçtan aşağı akan dere gibidir — direksiyonu sen çevirmezsen model hep en az dirençli ortalama yola (*"başkalarının fantezilerinin ortalamasına"*) akar.

**3. Bildiğini Koru (Andor & Mini-Ders Defteri):**
Stajyerlerinin işi kendisinden iyi bildiği o patrona dönüşme. AI senin için bir sorunu çözdüğünde durup *"Bunu bir dahaki sefere kendim nasıl yaparım, adım adım yaz"* de ve küçük bir **mini-ders belgesi** biriktir. Unutma: Becerin sessizce körelirken bunu kendi hissinle fark edemezsin — dışsal bir **duman dedektörü** şarttır.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 5/6 — Kaynak & Bağımsız Ses
Göreve uygun model/efor seç, ekran görüntüsü yerine düz metin ver, hesap makinesi/Ctrl+F yetiyorsa LLM kullanma. Kalın ortalama çizgilere kapılmamak için kendi fikrini koy ve AI'dan **mini-ders notları** isteyerek becerini koru.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Adım 6/6: Assignment 2 Uygulaması — Modeller, Ayna Testi & Interview Me",
                        fullMarkdown = """
### Adım 6/6 — Assignment 2 (Models + Prompting) Pratiği

2. haftanın ödevi üç somut uygulamadan oluşur (hepsi **`2. Deney`** sekmesinde hazır):
1. **Aynı Görev, Farklı Modeller:** Stanford sürdürülebilirlik komitesi tablosu (`$10.000` bütçe, en fazla `8 saat/hafta`, A–D projeleri) için üretilmiş 3 gerçek yanıtı başarı kriterlerinle körlemesine değerlendir.
2. **"Ben Nasıl Algılanıyorum?" (Ayna Testi) ve "Bana Soru Sor" (Interview Me):** Anonimleştirilmiş bir yazı örneğini modele analiz ettirip tonu %10 kaydır; ardından karmaşık bir işin için modele en az 15 soru sordurup *Echo-Back* ile kapsam özeti çıkarttır.
3. **Refleksiyon (Duman Dedektörü):** Keskin tutmak istediğin bir becerini ve körelmeye başladığında seni uyaracak somut alarm mekanizmanı yaz.

> Şimdi **`2. Deney`** sekmesine geçip bu alıştırmaları deneyebilir veya üstten **"Lecture 2'den 3 zorlu soru"** ile kendini sınayabilirsin.
                        """.trimIndent(),
                        summaryMarkdown = """
### Adım 6/6 — Assignment 2 Özeti
Pratik 3 adım: (1) Sürdürülebilirlik bütçesi tablosunda 3 yanıtı kör kıyasla, (2) **Ayna Testi** ve **Interview Me** uygula, (3) **Duman Dedektörü** refleksiyonunu yaz. Hepsi **`2. Deney`** sekmesinde!
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_confidence_trap",
                chipLabel = "Modele 'Ne kadar eminsin?' diye neden sorulmaz?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Kendini Değerlendirme Yanılsaması",
                        fullMarkdown = """
### Modele "Ne Kadar Eminsin?" veya "Önyargı Oldu mu?" Diye Neden Sorulmaz?

Lecture 2'nin en önemli teknik uyarısı budur: **Bir LLM önceki yanıtı üretirken içeride ne olduğunu sonradan göremez.**

**Mekanizma neden çalışmaz?**
1. **Eski aktivasyonlar kaybolur:** İlk cevabı üretirken katmanlardaki milyonlarca düğümün hangi değerlerle yandığı saklanıp modele verilmez.
2. **Yeni bir ileri geçiş (forward pass):** Sen *"Bu cevaptan % kaç eminsin?"* dediğinde model geriye dönüp kendi beynini incelemez; sadece bu yeni soruyu bağlam penceresine alıp kulağa mantıklı gelen yepyeni kelimeler tahmin eder.
3. **Önyargı sorusunda güvenli yalan:** *"İşe alım tavsiyende cinsiyet/ırk önyargısı oldu mu?"* diye sorduğunda model doğru cevabın *"Hayır"* olması gerektiğini bilir ve öyle der — oysa internet ve kitaplardan öğrenilen ağırlıklarda insan dünyasının önyargıları yapısal olarak gömülüdür.

**Bunun yerine ne yapmalısın?**
* `"Are you sure?"` (*Emin misin?*) yerine **`"Show your work"` (*İşlemini / dayanağını göster*)** de.
* Olgular için kaynakça iste, her bağlantıyı bizzat açıp iddia gerçekten orada mı kontrol et.
* Alıntıları ayrı bir arama motorunda teyit et ve dosyaları işlerken **kayıt sayısı kontrolü** (*"kaç öğrenci buldun?"*) gibi gözlemlenebilirlik adımları ekle.
                        """.trimIndent(),
                        summaryMarkdown = """
### "Ne Kadar Eminsin?" Tuzağı
LLM önceki yanıtında hangi düğümlerin yandığına erişemez; *"Emin misin?"* demek sadece yeni bir metin tahmini başlatır. Bunun yerine **kanıt ve kaynak** iste, her linki aç ve **gözlemlenebilirlik** kontrolleri (ör. toplam kayıt sayısı) ekle.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_context_rot",
                chipLabel = "Bağlam çürümesi ve 'ortada kaybolma' nasıl önlenir?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Bağlam Hijyeni, Context Rot ve Lost in the Middle",
                        fullMarkdown = """
### Bağlam Çürümesi (Context Rot) ve "Ortada Kaybolma" (Lost in the Middle) Nasıl Önlenir?

Bağlam penceresi çok büyük olsa bile (200K–10M token), her turda **tüm geçmiş tekrar okunduğu için** dağınık geçmiş kaliteyi hızla düşürür.

**1. Bağlam Çürümesi (Context Rot) nedir?**
* **Alakasız konular karışınca:** İlişki tavsiyesi + köri tarifi + kalkülüs ödevi aynı sohbetteyken odak sulanır ve gereksiz token yanar → Kural: **Yeni Konu, Yeni Sohbet.**
* **Aynı konuda bile aşırı uzayınca:** Model tünel görüşüne girer, eski ve tek seferlik bir benzetmeye (dersteki *SüngerBob* örneği gibi) garip biçimde takılıp kalır. Çözüm: Sohbet hantallaştığında *"Şu ana kadar vardığımız kararları 10 maddede özetle"* deyip o temiz özetle **yeni bir sohbet** aç.

**2. "Ortada Kaybolma" (Lost in the Middle) nedir?**
* Stanford'dan Percy Liang ve ekibinin (2023) belgelediği üzere LLM'ler **en baştaki** bilgilere (**Öncelik / Primacy Bias**) ve **en sondaki** bilgilere (**Yenilik / Recency Bias**) daha güçlü dikkat verir.
* **Pratik çözüm:** Uzun bir İş Kapsamı veya belge verirken *"Asla uydurma, 100 kelimeyi geçme, şu formatta ver"* gibi en kritik kuralları metnin ortasına değil, mutlaka **en başına veya en sonuna** yerleştir.
                        """.trimIndent(),
                        summaryMarkdown = """
### Context Rot & Lost in the Middle Çözümü
Yeni konuda mutlaka **yeni sohbet** aç. Aynı konuda sohbet uzayıp takıntı üretmeye başlarsa kısa bir özet alıp temiz sohbete geç. Uzun istemlerde en önemli kuralları ortaya gömme — **en başa veya en sona** koy.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_three_questions",
                chipLabel = "Bana Lecture 2'den 3 zorlu soru sor",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Soru 1/3 — 20 Sayfalık PDF & Gözlemlenebilirlik",
                        fullMarkdown = """
### Zorlu Soru 1 / 3 — Sessiz Kesinti Tuzağı

Bir arkadaşın 150 kişilik müşteri anketi PDF'ini yapay zekâya yüklüyor, güzel bir yüzde tablosu alıyor ve güvenmek için sohbetin altına *"Bu raporun doğruluğundan 10 üzerinden kaç eminsin?"* diye soruyor. Model *"10 üzerinden 9,5 eminim"* diyor.

Lecture 2'deki **Güven** ve **Gözlemlenebilirlik (Observability)** ilkelerine göre bu yaklaşımda iki ayrı hata var. İkisini de tespit edip yerine hangi somut kontrolü koyardın?

*Cevabını zihninde kur, hazır olunca **Devam Et →** butonuna dokun.*
                        """.trimIndent(),
                        summaryMarkdown = """
### Soru 1 / 3
150 kişilik PDF'i özetlettikten sonra modele *"Ne kadar eminsin?"* diye sormak neden yanlış? Bunun yerine hangi **gözlemlenebilirlik** kontrolünü eklerdin?

*Cevap ve 2. soru için **Devam Et →**.*
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Cevap 1 & Soru 2/3 — Rol Atama vs. Temellendirme",
                        fullMarkdown = """
### Soru 1'in Cevabı
1. **Hata 1:** Modele güven puanı sormak anlamsızdır; model kendi eski düğüm aktivasyonlarını göremez, sadece kulağa ikna edici gelen yeni metin üretir.
2. **Hata 2:** Arka plandaki PDF okuyucu dosyanın sadece ilk 20 sayfasını okumuş olabilir (Cynthia'nın sınıf profilleri vakası).
* **Doğru çözüm:** İstemin başına *"Önce dosyada bulduğun toplam kişi sayısını ve son sayfadaki kaydın adını yaz, sonra yüzdeleri hesapla"* gibi dışarıdan doğrulanabilir bir **gözlemlenebilirlik kontrolü** eklemek.

---

### Zorlu Soru 2 / 3 — Rol Atamanın Sınırı

Bir şirketin özel iç mevzuatı hakkında yeni işe giren bir uzman, modele şu istemi veriyor:
> *"20 yıllık kıdemli şirket hukuk müşavirimiz gibi davran ve şirketimizin 2026 uzaktan çalışma ödeneği kurallarına göre bana kesin yanıt ver."*

Model son derece kendinden emin bir yanıt veriyor ama kurallar şirketin gerçek politikasıyla uyuşmuyor. Lecture 2'deki **Rol Atama** ile **Temellendirme (Grounding)** ayrımına göre sorun nerede?

*Hazır olunca **Devam Et →** butonuna dokun.*
                        """.trimIndent(),
                        summaryMarkdown = """
### Cevap 1
Model kendi kesinliğini ölçemez; ayrıca PDF kısmen okunmuş olabilir. *"Toplam kaç kayıt buldun?"* gibi dışarıdan doğrulanabilir bir **gözlemlenebilirlik** kontrolü eklenmelidir.

---

### Soru 2 / 3
Modele *"20 yıllık hukuk müşavirimiz gibi davran"* deyip şirket içi özel politikayı sormak neden yanlış sonuç verir? **Rol atama** ile **Temellendirme (Grounding)** farkı nedir?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Cevap 2 & Soru 3/3 — Bağlam Çürümesi ve Kalın Çizgiler",
                        fullMarkdown = """
### Soru 2'nin Cevabı
**Rol atama** yalnızca modelin eğitim verisinde zaten var olan genel hukuk üslubuna ve bilgisine spot ışığı tutar; şirketin gizli/yeni 2026 iç mevzuatını yoktan var edemez. Doğru çözüm **Temellendirme (Grounding)** yapmaktır: şirketin gerçek 2026 yönetmelik belgesini isteme ekleyip *"yalnızca bu belgedeki kurallara dayan, belgede yoksa bilmediğini söyle"* kuralını koymak.

---

### Zorlu Soru 3 / 3 — Ortada Kaybolma & Bağımsız Ses

Çok uzun bir proje planı sohbetinde, kullanıcının 12 paragraflık isteminin 6. paragrafına gömdüğü *"Asla İngilizce jargon kullanma ve 100 kelimeyi geçme"* kuralını model sürekli çiğniyor; üstelik her cevap birbirinin kopyası sıkıcı ve klişe ifadelerle dolu.

Bu iki sorunu Lecture 2'deki **(a) Lost in the Middle** ve **(b) kalın olasılık çizgileri / Audre Lorde uyarısı** kavramlarıyla nasıl açıklar ve nasıl çözersin?

*Son cevap ve kapanış için **Devam Et →** butonuna dokun.*
                        """.trimIndent(),
                        summaryMarkdown = """
### Cevap 2
Rol atama eğitimde olmayan iç bilgiyi getiremez; gerçek şirket belgesini bağlama koyarak **Temellendirme (Grounding)** yapmak gerekir.

---

### Soru 3 / 3
12 paragraflık istemin 6. paragrafındaki kısıt neden unutuluyor ve çıktılar neden hep aynı klişe ortalamaya kayıyor? Nasıl düzeltirsin?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Cevap 3 & Kapanış",
                        fullMarkdown = """
### Soru 3'ün Cevabı
* **6. paragraftaki kuralın unutulması (`Lost in the Middle`):** LLM'ler en başa (Öncelik) ve en sona (Yenilik) çok daha yüksek dikkat verir; ortadaki kurallar kolayca gözden kaçar. Çözüm: En kritik kısıtları istemin **en başına veya en sonuna** taşımak (ve gereksiz eski geçmiş varsa yeni sohbet açmak).
* **Klişe ortalama çıktılar (Kalın çizgiler & Audre Lorde):** Kendi net bakış açını, hedef kitleni ve kendi yazı örneklerini vermezsen model yamaçtan aşağı akan dere gibi en kalın olasılık çizgilerine — yani *"başkalarının ortalamasına"* — sürüklenir. Çözüm: Net bir **İş Kapsamı (Scope of Work)** + kendi üslup örneklerinle (**Grounding**) modeli o kalın çizgilerden dışarı çekmek.

**Tebrikler — Lecture 2'nin 3 çekirdek sorusunu tamamladın!**
Şimdi **`2. Deney`** sekmesinde Stanford sürdürülebilirlik tablosunu ve *"Bana Soru Sor" (Interview Me)* kalıbını canlı deneyebilirsin.
                        """.trimIndent(),
                        summaryMarkdown = """
### Cevap 3 & Kapanış
Ortadaki kural **Lost in the Middle** yüzünden kaçar — kritik kısıtları en başa veya en sona al. Klişeden çıkmak için kendi fikrini, **İş Kapsamını** ve kendi yazı örneklerini (**Grounding**) vererek modeli kalın ortalama çizgilerden çek. Tebrikler!
                        """.trimIndent()
                    )
                )
            )
        )
    )

    // ---------------------------------------------------------------------
    // MODULE 2 — ENGLISH (EN)
    // ---------------------------------------------------------------------
    private fun buildModule2En(): OfflineTutorPack = OfflineTutorPack(
        moduleId = 2,
        topics = listOf(
            OfflineTutorTopic(
                id = "m2_from_scratch",
                chipLabel = "Teach Lecture 2 from scratch in full depth",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Step 1/6: Good Prompting, System Prompts & Grounding",
                        fullMarkdown = """
### Step 1/6 — Good Prompting, System Prompts & Grounding

Opening with *Alice in Wonderland* (1865), Cynthia Bailey shows why clear intent matters: without direction, you either settle for generic *slop* or burn 30 turns getting there.

* **Natural voice:** Don't contort your writing into robotic or legalistic prompt-speak—technology should adapt to the human. Even Anthropic's public Claude **System Prompt** (prepended invisibly at the top of your context window—an example of AI **Transparency**) uses direct, plain human prose.
* **Role prompting** (*"seasoned real estate agent"*): Spotlights an existing corner of trained weights; it cannot conjure knowledge absent from training.
* **Grounding:** Provide your own writing samples and concrete fact sheets rather than describing your style abstractly—preserving your voice while reducing (never eliminating) hallucinations.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 1/6 — Voice, Roles & Grounding
Write naturally and directly. **Role assignment** spotlights existing training weights, while **Grounding** with concrete samples and fact sheets preserves your voice and reduces hallucinations.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 2/6: Scope of Work, 'Interview Me' & Postmortem",
                        fullMarkdown = """
### Step 2/6 — Delegation: Scope of Work, "Interview Me" & Prompt Postmortem

Industry AI super-users compare prompting to delegating to a **smart, eager new intern** who doesn't yet know your norms:
1. **Scope of Work:** Spell out **What** (goal), **Who** (your role + audience), **Why** (occasion/impact), **How** (constraints, grounding sources, format), and **Rubric** (acceptance criteria).
2. **"Interview Me" pattern:** When requirements feel fuzzy, state a high-level goal and ask the AI to ask **at least 10–15 questions** first to uncover *unknown unknowns* (or draft a spec and ask for 3 clarifying questions).
3. **Prompt Postmortem:** Once a long iterative exchange hits the mark, ask for a standalone reusable prompt that achieves the same output on the first try—saving time, tokens, and data-center energy.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 2/6 — Scope of Work, Interview Me & Postmortem
Give a 5-part **Scope of Work** when clear, use **Interview Me** to uncover missing requirements, and distill winning runs into a reusable **Prompt Postmortem**.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 3/6: Trust, Evidence & Observability",
                        fullMarkdown = """
### Step 3/6 — Trust, Evidence & Observability

* **Never ask an LLM to self-audit:** Asking *"Rate your confidence"* or *"Did bias sway your advice?"* starts a brand-new text generation pass with zero access to prior node activations.
* **Demand evidence, not assertions:** Prefer *"Show your work"* over *"Are you sure?"*. Open every citation yourself and search exact quotes separately.
* **Observability:** Move intermediate checks out of the black box into visible chat—like adding *"Tell me the total number of students you found"* (catching Claude's silent 20-page PDF cutoff) or **echoing back** a Scope of Work summary for approval before execution.
* **Reasoning models (Chain of Thought):** Iterate internally before replying (higher token cost); Claude exposes near-transcript reasoning while Gemini/ChatGPT show structured outlines.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 3/6 — Trust & Observability
Skip self-reported confidence scores. Ask for evidence, verify citations/quotes, and add **observability** checks (record counts, echo-back summaries, and inspecting reasoning traces).
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 4/6: New Topic New Chat, Context Rot & Lost in the Middle",
                        fullMarkdown = """
### Step 4/6 — Context Hygiene: New Topic, Context Rot & Lost in the Middle

* **New Topic, New Chat:** Quoting Matthew 9:17 (*"new wine into new bottles"*), never keep relationship advice, curry recipes, and calculus in one thread—all prior tokens are re-sent every turn.
* **Context Rot:** Even on the same topic, marathon threads cause tunnel vision, strange lingering fixations (like a one-off SpongeBob analogy returning weeks later), and unnecessary compute.
* **Lost in the Middle (Percy Liang / Stanford 2023):** Models exhibit **primacy bias** (strong attention at the top) and **recency bias** (strong attention at the end). Put your highest-priority constraints at the very beginning or very end of long prompts.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 4/6 — Context Management
Start a **new chat** for every new topic. Refresh long same-topic threads to prevent **Context Rot**, and place critical rules at the top or bottom to avoid **Lost in the Middle**.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 5/6: Resource Management & Independent Voice",
                        fullMarkdown = """
### Step 5/6 — Resources & Protecting Your Independent Voice

* **Effective = Environmentally friendly = Budget-friendly:** Match model size/effort to task complexity, paste raw text instead of text screenshots, and use calculators or `Ctrl+F` when LLMs add nothing.
* **Know what you want (Audre Lorde, 1984):** Undirected AI flows downhill along the thickest probability lines—giving you the average of *"other people's fantasies."*
* **Guard what you know (Andor & Mini-Lesson Log):** After AI solves something for you, ask it to explain step-by-step how you can do it yourself next time, keep a mini-lesson doc, and set up a personal **smoke detector** against silent skill atrophy.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 5/6 — Resources & Independent Voice
Match effort to task, avoid heavy screenshots, skip LLMs for basic tools. Keep steering with your own point of view and build mini-lesson logs + a skill smoke detector.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Step 6/6: Assignment 2 Lab Overview",
                        fullMarkdown = """
### Step 6/6 — Putting Lecture 2 to Work (Assignment 2)

Open the **`2. Lab`** tab to practice all three parts of **Assignment 2 (Models + Prompting)**:
1. Blind comparison of 3 authentic responses on the Stanford sustainability pilot budget (`$10,000`, `≤ 8 hrs/wk`).
2. **"How am I perceived?"** (anonymized writing sample) + **"Interview Me"** multi-turn lab with echo-back.
3. **Smoke Detector Reflection** on keeping one skill sharp.
                        """.trimIndent(),
                        summaryMarkdown = """
### Step 6/6 — Assignment 2 Practice
Try the sustainability budget comparison, **How am I perceived?**, **Interview Me**, and **Smoke Detector** reflection in the **`2. Lab`** tab.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_confidence_trap",
                chipLabel = "Why shouldn't you ask 'How confident are you?'",
                steps = listOf(
                    OfflineTutorStep(
                        title = "The Self-Reflection Illusion",
                        fullMarkdown = """
### Why You Shouldn't Ask an LLM "How Confident Are You?"

An LLM has **zero mechanical access** to the node activations from its previous answer. Asking *"Rate your confidence"* or *"Did bias influence your advice?"* merely starts a brand-new forward pass that predicts plausible-sounding reassurance.

**What to do instead:**
* Ask for **evidence, not assertions** (*"Show your work"* over *"Are you sure?"*).
* Open and verify every citation; search quotes separately.
* Add **observability checks** (like reporting total records read in a PDF or echoing back a Scope of Work before starting).
                        """.trimIndent(),
                        summaryMarkdown = """
### Why Self-Confidence Prompts Fail
LLMs cannot inspect past node activations—they just generate a fresh plausible-sounding answer. Demand citations, verify quotes, and add **observability** checks instead.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_context_rot",
                chipLabel = "How do I prevent Context Rot & Lost in the Middle?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Context Hygiene & Attention Placement",
                        fullMarkdown = """
### Preventing Context Rot & Lost in the Middle

1. **New topic = new chat:** Every turn re-sends the whole thread. Don't mix unrelated tasks in one window.
2. **Defeat Context Rot on long single-topic threads:** When answers get tunnel-visioned or fixate on old side remarks (like a stray SpongeBob analogy), distill key state into a short summary and start a clean chat.
3. **Defeat Lost in the Middle:** Because LLMs favor the beginning (**primacy bias**) and end (**recency bias**), put non-negotiable rules and rubrics at the very top or very bottom of long prompts.
                        """.trimIndent(),
                        summaryMarkdown = """
### Defeating Context Rot & Lost in the Middle
Open a new chat for new topics, periodically summarize and reset long threads, and place critical constraints at the very start or end of long prompts.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_three_questions",
                chipLabel = "Quiz me with 3 tough Lecture 2 questions",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Question 1/3 — Silent PDF Truncation",
                        fullMarkdown = """
### Tough Question 1 / 3 — Observability Check

A colleague uploads a 150-row survey PDF, gets clean percentages, and asks the bot *"How confident are you (1–10)?"* It answers *"9.5/10."* Identify the two flaws here and propose one concrete observability check.

Tap **Continue →** when ready.
                        """.trimIndent(),
                        summaryMarkdown = """
### Question 1 / 3
Why is asking *"How confident are you?"* on a 150-row PDF summary flawed, and what observability check fixes it? Tap **Continue →**.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Answer 1 & Question 2/3 — Role vs. Grounding",
                        fullMarkdown = """
### Answer 1
(1) Self-rated confidence is just a fresh text generation with no access to past calculations. (2) Like Cynthia's 20-page Claude PDF incident, the tool may have silently truncated the file. Fix: require *"First state the total number of respondents found in the file."*

---

### Tough Question 2 / 3 — Role Assignment Limit

Prompting *"Act as our 20-year General Counsel and explain our new 2026 remote stipend policy"* returns a confident—but wrong—answer. Using **Role Prompting vs. Grounding**, why did this fail?

Tap **Continue →**.
                        """.trimIndent(),
                        summaryMarkdown = """
### Answer 1
Self-confidence scores are meaningless and files can truncate silently; ask for total records parsed first.

---

### Question 2 / 3
Why can't *"Act as our General Counsel"* answer a private 2026 company policy accurately?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Answer 2 & Question 3/3 — Lost in the Middle & Voice",
                        fullMarkdown = """
### Answer 2
Role prompting only spotlights existing trained patterns—it cannot summon private facts not in training data. You must **ground** the model by supplying the actual policy document with a strict *"use only this document"* rule.

---

### Tough Question 3 / 3 — Buried Constraints & Generic Prose

In a 12-paragraph prompt, a strict 100-word limit buried in paragraph 6 is repeatedly ignored, and the output feels bland and cliché. Diagnose both issues using Lecture 2 concepts.

Tap **Continue →** for the final answer.
                        """.trimIndent(),
                        summaryMarkdown = """
### Answer 2
Roles spotlight training data, not private facts—use **Grounding** with the actual document.

---

### Question 3 / 3
Why is a rule buried in paragraph 6 ignored and why does the prose sound cliché?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Answer 3 & Wrap-Up",
                        fullMarkdown = """
### Answer 3
* **Ignored middle rule (`Lost in the Middle`):** Primacy and recency bias starve the middle of long prompts—move critical constraints to the top or bottom.
* **Cliché output (Thickest lines / Audre Lorde):** Without your own point of view, Scope of Work, and voice samples (**Grounding**), the model drifts down the path of least resistance into generic averages.

**All 3 Lecture 2 questions complete!** Test these techniques live in the **`2. Lab`** tab.
                        """.trimIndent(),
                        summaryMarkdown = """
### Answer 3 & Wrap-Up
Move buried rules to the top/bottom (**Lost in the Middle**), and supply your own **Scope of Work** + **Grounding** samples to pull off generic thick lines. All 3 questions complete!
                        """.trimIndent()
                    )
                )
            )
        )
    )

    // ---------------------------------------------------------------------
    // MODULE 2 — RUSSIAN (RU)
    // ---------------------------------------------------------------------
    private fun buildModule2Ru(): OfflineTutorPack = OfflineTutorPack(
        moduleId = 2,
        topics = listOf(
            OfflineTutorTopic(
                id = "m2_from_scratch",
                chipLabel = "Объясни Лекцию 2 с нуля и глубоко",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Шаг 1/6: Хороший промпт, системный промпт и заземление",
                        fullMarkdown = """
### Шаг 1/6 — Что такое хороший промпт? Живой язык, роли и заземление (Grounding)

Лекция 2 открывается сценой из *«Алисы в Стране чудес»* (1865): без ясной цели вы либо получите шаблонный текст (*slop*), либо потратите 30 попыток.

* **Естественный язык:** Не ломайте свой голос под «машинный» стиль — инструмент должен подстраиваться под человека. Даже публичный **System Prompt** Claude от Anthropic написан простым человеческим языком (и его публикация — пример **прозрачности**).
* **Роль** (*«опытный риелтор»*): направляет свет на уже обученную часть весов, но не создаёт новых фактов.
* **Заземление (Grounding):** дайте 5 образцов своих текстов и лист фактов с запретом выдумывать — это сохранит ваш стиль и снизит риск галлюцинаций.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 1/6 — Язык, роли и заземление
Пишите просто и прямо. **Роль** подсвечивает нужную область обучения, а **заземление (Grounding)** на ваших примерах и фактах сохраняет голос и точность.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 2/6: Объём работ, 'Interview Me' и разбор промпта",
                        fullMarkdown = """
### Шаг 2/6 — Делегирование: Scope of Work, «Interview Me» и Prompt Postmortem

Продвинутые пользователи сравнивают работу с ИИ с постановкой задачи **умному новому стажёру**:
1. **Объём работ (Scope of Work):** **Что** (цель), **Кто** (ваша роль и аудитория), **Зачем** (эффект), **Как** (ограничения, источники, формат) и **Критерии качества (Rubric)**.
2. **«Проинтервьюируй меня» (Interview Me):** если требования ещё туманны, попросите ИИ задать **минимум 10–15 вопросов** до старта, чтобы выявить скрытые пробелы.
3. **Разбор промпта (Prompt Postmortem):** после долгой серии правок попросите сжать всю переписку в один чистый промпт для получения такого результата с первой попытки — экономия времени, токенов и энергии.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 2/6 — Scope of Work, Interview Me и Postmortem
Пишите **Объём работ** из 5 пунктов; при неясности включайте **Interview Me**; удачный итог закрепляйте через **Prompt Postmortem**.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 3/6: Доверие, доказательства и наблюдаемость",
                        fullMarkdown = """
### Шаг 3/6 — Доверие, доказательства и наблюдаемость (Observability)

* **Не спрашивайте «Насколько ты уверен?»:** модель не видит активации узлов из прошлого ответа — она просто генерирует новый правдоподобный текст.
* **Доказательства вместо заверений:** просите *"Покажи ход работы"*, открывайте каждую ссылку и проверяйте цитаты отдельным поиском.
* **Наблюдаемость (Observability):** выносите промежуточные проверки в чат — например, *"Сначала назови общее число студентов в файле"* (после реального случая, когда PDF-ридер Claude молча обрезал файл на 20-й странице) и пересказ требований (*Echo Back*) до старта.
* **Рассуждающие модели (Chain of Thought):** итерируют внутренне перед ответом; Claude показывает подробный ход мыслей, а Gemini и ChatGPT — краткий план шагов.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 3/6 — Доверие и наблюдаемость
Не просите оценки уверенности. Требуйте ссылки, проверяйте цитаты и добавляйте проверки **наблюдаемости** (число записей, пересказ требований до старта).
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 4/6: Новая тема — новый чат, гниение контекста и потеря середины",
                        fullMarkdown = """
### Шаг 4/6 — Управление контекстом

* **Новая тема — новый чат** (*«новое вино в новые мехи»*): не смешивайте советы по отношениям, рецепт карри и матанализ — вся старая история пересылается заново на каждом шаге.
* **Гниение контекста (Context Rot):** даже в одной теме слишком длинный чат ведёт к туннельному зрению и странным фиксациям (пример с Губкой Бобом из лекции).
* **Потеря середины (Lost in the Middle, Перси Лян / Стэнфорд 2023):** модели сильнее реагируют на **начало** (эффект первичности) и **конец** (эффект недавности). Главные правила ставьте в самое начало или в самый конец длинного промпта.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 4/6 — Гигиена контекста
Новая тема = новый чат. В длинных темах обновляйте чат с краткой выжимкой (**Context Rot**), а ключевые правила ставьте в начало или конец (**Lost in the Middle**).
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 5/6: Ресурсы и сохранение собственного голоса",
                        fullMarkdown = """
### Шаг 5/6 — Ресурсы и независимый голос

* **Эффективно = Экологично = Экономно:** подбирайте размер модели и уровень усилий под задачу, вставляйте текст вместо скриншотов и используйте калькулятор / `Ctrl+F` там, где LLM не нужен.
* **Знайте, чего хотите (Одри Лорд, 1984):** без вашего направления ИИ течёт по самым «толстым» линиям обучения к усреднённому шаблону.
* **Берегите навыки (Андор и мини-уроки):** после сложной задачи просите ИИ расписать, как сделать это самостоятельно, ведите документ мини-уроков и заведите «детектор дыма» от тихого притупления навыков.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 5/6 — Ресурсы и свой голос
Подбирайте модель под задачу, вставляйте текст вместо скриншотов. Сохраняйте собственную позицию, ведите журнал мини-уроков и настройте детектор утраты навыков.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Шаг 6/6: Практика Assignment 2",
                        fullMarkdown = """
### Шаг 6/6 — Практика Assignment 2 (Models + Prompting)

Во вкладке **`2. Опыт`** вас ждут все 3 части задания:
1. Слепое сравнение 3 реальных ответов по бюджету Стэнфорда (`$10,000`, `≤ 8 ч/нед`).
2. **«Как меня воспринимают?»** (с обезличенным текстом) и интерактивный режим **«Interview Me»**.
3. Рефлексия **«Детектор дыма»** для сохранения ключевого навыка.
                        """.trimIndent(),
                        summaryMarkdown = """
### Шаг 6/6 — Практика Assignment 2
Переходите во вкладку **`2. Опыт`**: сравнение 3 ответов по бюджету, зеркало стиля, **Interview Me** и рефлексия.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_confidence_trap",
                chipLabel = "Почему нельзя спрашивать «Насколько ты уверен?»",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Иллюзия самооценки модели",
                        fullMarkdown = """
### Почему бесполезно спрашивать «Насколько ты уверен?»

LLM физически не имеет доступа к активациям узлов из прошлого ответа. Вопрос про уверенность или предвзятость лишь запускает **новый проход генерации** правдоподобных слов.

**Что делать вместо этого:**
* Требуйте доказательств (*«Покажи ход работы»*), открывайте все ссылки и проверяйте цитаты поиском.
* Добавляйте проверки **наблюдаемости**: контрольное число записей в PDF и пересказ требований (*Echo Back*) до начала работы.
                        """.trimIndent(),
                        summaryMarkdown = """
### Ловушка самооценки
Модель не видит свои прошлые вычисления и просто генерирует новый убедительный текст. Просите ссылки, проверяйте цитаты и добавляйте проверки **наблюдаемости**.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_context_rot",
                chipLabel = "Как избежать гниения контекста и потери середины?",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Гигиена контекста",
                        fullMarkdown = """
### Защита от Context Rot и Lost in the Middle

1. **Новая тема — новый чат:** вся старая переписка отправляется на каждом шаге.
2. **Обновляйте длинные чаты:** когда в одной теме появляются туннельное зрение и навязчивые аналогии, сожмите итоги в короткое резюме и начните чистый чат.
3. **Учитывайте Lost in the Middle:** самые важные правила и ограничения ставьте в **самое начало** или **самый конец** длинного промпта.
                        """.trimIndent(),
                        summaryMarkdown = """
### Защита от Context Rot и Lost in the Middle
Открывайте новый чат для новой темы, периодически переносите краткую выжимку в свежий чат и ставьте главные правила в начало или конец промпта.
                        """.trimIndent()
                    )
                )
            ),
            OfflineTutorTopic(
                id = "m2_three_questions",
                chipLabel = "Задай 3 сложных вопроса по Лекции 2",
                steps = listOf(
                    OfflineTutorStep(
                        title = "Вопрос 1/3 — Тихая обрезка PDF",
                        fullMarkdown = """
### Сложный вопрос 1 / 3 — Наблюдаемость

Коллега загрузил PDF на 150 анкет, получил проценты и спросил ИИ: *«Насколько ты уверен (из 10)?»* — бот ответил *«9,5 из 10»*. Назовите две ошибки в этом подходе и предложите одну проверку наблюдаемости.

Нажмите **Далее →**, когда будете готовы.
                        """.trimIndent(),
                        summaryMarkdown = """
### Вопрос 1 / 3
Почему вопрос про уверенность по отчёту из PDF на 150 анкет ошибочен и какая проверка наблюдаемости поможет? Нажмите **Далее →**.
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Ответ 1 и Вопрос 2/3 — Роль vs. Заземление",
                        fullMarkdown = """
### Ответ 1
(1) Модель не видит прошлых вычислений и не умеет честно оценивать уверенность. (2) PDF-ридер мог молча обрезать файл (как в случае с 20 страницами у Синтии). Решение: попросить сначала назвать **общее число анкет**, найденных в файле.

---

### Сложный вопрос 2 / 3 — Предел ролей

Промпт *«Представь, что ты наш главный юрист со стажем 20 лет, и расскажи наши новые внутренние правила 2026 года»* даёт уверенный, но неверный ответ. В чём причина с точки зрения **роли и заземления (Grounding)**?

Нажмите **Далее →**.
                        """.trimIndent(),
                        summaryMarkdown = """
### Ответ 1
Оценка уверенности бессмысленна, а файл мог обрезаться; нужно запросить число найденных записей.

---

### Вопрос 2 / 3
Почему роль «главного юриста» не поможет точно ответить про закрытые внутренние правила 2026 года?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Ответ 2 и Вопрос 3/3 — Середина и шаблоны",
                        fullMarkdown = """
### Ответ 2
Роль подсвечивает только то, что уже было в обучающих данных, но не знает внутренних документов компании. Нужно **заземление (Grounding)** — приложить реальный регламент и запретить домыслы.

---

### Сложный вопрос 3 / 3 — Забытое правило и клише

В промпте на 12 абзацев правило «не более 100 слов» в 6-м абзаце постоянно нарушается, а тексты выходят безликими и шаблонными. Как объяснить обе проблемы по Лекции 2?

Нажмите **Далее →** для итогового ответа.
                        """.trimIndent(),
                        summaryMarkdown = """
### Ответ 2
Роль не создаёт закрытых фактов — нужно **заземление** реальным документом.

---

### Вопрос 3 / 3
Почему правило в 6-м абзаце теряется, а текст выходит шаблонным?
                        """.trimIndent()
                    ),
                    OfflineTutorStep(
                        title = "Ответ 3 и итог",
                        fullMarkdown = """
### Ответ 3
* **Забытое правило (`Lost in the Middle`):** внимание сильнее в начале и в конце — перенесите критические ограничения в начало или конец.
* **Шаблонный текст (толстые линии / Одри Лорд):** без чёткого **Объёма работ** и образцов вашего стиля (**Grounding**) модель скатывается к усреднённому шаблону.

**Все 3 вопроса по Лекции 2 пройдены!** Попробуйте эти приёмы во вкладке **`2. Опыт`**.
                        """.trimIndent(),
                        summaryMarkdown = """
### Ответ 3 и итог
Перенесите правило в начало/конец (**Lost in the Middle**) и дайте чёткий **Объём работ** + образцы стиля (**Grounding**). Все 3 вопроса завершены!
                        """.trimIndent()
                    )
                )
            )
        )
    )

}
