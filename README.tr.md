# dbeaver-mm

🇬🇧 **[English README](README.md)**

![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)
![Version](https://img.shields.io/badge/version-0.3.0-green.svg)
![Java](https://img.shields.io/badge/Java-21-orange.svg)
![Based on](https://img.shields.io/badge/based%20on-DBeaver%20Community-lightgrey.svg)

> **dbeaver-mm: her ID'nin anlamını gör, değeri yazmak yerine seç.**

---

## 📖 Nasıl çalışır? Kullanım rehberi

ID'nin anlamı ID'nin yanında görünür; değer yazman gereken her yerde adıyla arayıp seçersin:

![Tabloda FK açıklamaları: status_id ve channel_id'nin yanında adlar](docs/rehber/02-fk-etiketleri.png)

![Hücre içi seçici: "kullan" yazınca Kullanımdan kalktı bulunuyor](docs/rehber/04-hucre-secici.png)

Her özelliğin adım adım, ekran görüntülü anlatımı: **[Kullanım Rehberi → docs/KULLANIM.md](docs/KULLANIM.md)**

| Ne yapmak istiyorsun? | Rehberde |
| --- | --- |
| Windows'a kurmak | [Başlarken](docs/KULLANIM.md#başlarken) |
| ID'lerin ne anlama geldiğini görmek | [Tabloda FK açıklamaları](docs/KULLANIM.md#tabloda-fk-açıklamaları) |
| Hücreye değeri adıyla seçmek | [Hücreden değer seçme](docs/KULLANIM.md#hücreden-değer-seçme) |
| Sonucu adla filtrelemek | [Filtre kutusu](docs/KULLANIM.md#filtre-kutusunda-adla-filtreleme) |
| SQL'de değer seçmek, parametre formu | [SQL editörü araçları](docs/KULLANIM.md#sql-editörü-araçları) |
| Yeni satırlara API'den ID almak | [ID getirme](docs/KULLANIM.md#yeni-satırlara-id-getirme) |
| Değişiklikleri task betiğinde toplamak | [Conf paketleri](docs/KULLANIM.md#conf-paketleri) |
| Hata bildirmek | [Oturum kaydı ve sorun raporu](docs/KULLANIM.md#oturum-kaydı-ve-sorun-raporu) |

## 📌 Proje Hakkında ve Problem

Normalize bir veritabanında kolonların çoğu ID taşır: `order_type_id = 2`, `service_id = 14`. Bir ID'nin ne anlama
geldiğini öğrenmek için analistin ya join yazması ya da sözlük tablosunu başka bir sekmede açması gerekir. Bir değere
göre filtrelemek ya da sorgu yazmak için ID'yi başka bir yerde bulup elle yazar. Veri birden fazla bağlantıya
dağılmışsa (örneğin test verisi bir veritabanında, konfigürasyon başka birinde) iş daha da zorlaşır. Standart DBeaver
referans verilen değeri yalnızca ayrı editörlerde gösterebilir ve SQL editörü aynı anda tek bir bağlantıya bağlıdır.

dbeaver-mm, [DBeaver Community](https://github.com/dbeaver/dbeaver)'nin bir fork'udur. ID'nin anlamını ID'nin
göründüğü yerde (tablo, filtre kutusu, SQL editörü) gösterir ve ID yazılması gereken her yerde aranabilir bir seçici
açar. Bunların hepsi bağlantılar arasında da çalışır. Her şey istemci tarafında, DBeaver'ın kendi modeli üzerine
kuruludur: fiziksel FK'lar, sanal (virtual) FK'lar ve sanal modeldeki açıklama kolonu. Sunucu bileşeni, PRO özelliği
ya da ayrı bir kural motoru gerekmez. Böylece fork, upstream DBeaver'ın üzerinde ince bir katman olarak kalır.

## ✨ Temel Özellikler

* **Tabloda FK açıklamaları:** FK hücresinde ID'nin yanında referans tablodaki açıklama görünür (`2 | Aktif`).
  Kolon başlığındaki buton hangi kolonun açıklama olacağını seçer, seçim sanal modele kaydedilir. *Başka bir
  bağlantıya* giden sanal FK üzerinden gelen açıklamalar turkuaz renktedir.
* **Her yerde değer seçici:** Sözlük FK hücrelerinde, boş (`[NULL]`) olanlar dahil, aranabilir bir Değer / Açıklama
  penceresi açılır. Filtre kutusuna `kolon =`, SQL editörüne `fk_kolon =` ya da `kolon IN (` yazınca değerler
  açıklamalarıyla listelenir. Aramalar veritabanında yapılır, büyük/küçük harf ve Türkçe karakter farkı
  gözetilmez (`müşteri` araması `Musteri` kaydını bulur).
* **Çok bağlantılı SQL editörü:** Bağlantı çubuğu, betiğin hangi bağlantılarda çalışabileceğini seçer. Editör,
  sorgudaki tabloların bulunduğu bağlantıya kendisi geçer. Tablo adları bağlantılar arasında tamamlanır
  (`Tablo | Bağlantı`). Bağlantı kısa kodları (`<kod>.`) listeyi tek bir bağlantıyla sınırlar.
* **Bağlantılar arası JOIN:** Farklı bağlantılardaki tabloları birleştiren SELECT tek sorgu gibi çalışır: her tablo kendi
  bağlantısından okunur, anahtarlar `IN (...)` ile öbür tarafa iletilir, sonuç bellekte birleştirilir (salt okunur).
* **Betik araçları:** Son SQL betikleri paneli son 10 betiği WHERE koşullarıyla birlikte kartlar halinde gösterir,
  favoriler en üstte durur. Parametre formu (`Ctrl+Alt+P`) betikteki tüm `kolon = değer` koşullarını tek yerden
  düzenletir.
* **Yeni satırlara ID:** *Edit › Fetch IDs for new rows*, anahtarı boş yeni satırlar kadar ID'yi ID API'sinden
  alır ve kaydetmeden tabloya yazar. Domain her bağlantı için bir kez seçilir.
* **Conf paketleri:** *Edit › Add changes to conf package ...*, tablodaki kaydedilmemiş değişiklikleri SQL'e
  çevirir (*Generate SQL* ile aynı betik) ve ilk satırı task açıklaması olan `Scripts/conf/<task id>.sql`
  dosyasının sonuna ekler. Değişiklikler hemen atılabilir, böylece sekme veritabanına bir şey kaydetmeden
  kapanır. Hücre içi FK seçicisi, yalnızca conf paketlerinde olan satırları `[conf <task id>]` işaretiyle en
  üstte gösterir. *Window › Conf Packages* alt paneli açar: paketler en yeni üstte; seçilenin INSERT'leri
  tablo başına satır ızgarası, tüm SQL'i ikinci sekmede. Paket değişince kendini yeniler. FK kolonları
  grid'deki gibi `değer | etiket` gösterir; sağ tık ya da Ctrl+C hücre değerini, *Copy row* tüm satırı kopyalar.
  Bir satırın FK değeri ile aynı paketteki gösterdiği satır aynı arka plan rengini alır. Sağ tık ›
  *Delete row ...* satırı, altındaki satırları (seçilen seviyeye kadar işaretli) ve üstündeki satırları (işaretsiz)
  tabloda gösterir; pencere açıkken panel silinecekleri kırmızı, onlara bağlı kalanları turuncu gösterir. Birden
  fazla şema varsa panel bunları çizgi ve başlıkla ayırır (ör. *PCM confs*). Kopyala butonları paketin betiğini panoya alır: yazdığı her
  şema için bir buton (ör. *Copy pcm*, *Copy domain_config*) ve *Copy all*; açıklama satırı hariç.
  Kopyalanan betik FK hatası vermeden çalışır: DELETE'ler önce alt tablolar, INSERT'ler önce üst satırlar, sonra UPDATE'ler. Gönderim adresleri ayar dosyasında doluysa *Send...* de görünür: her şema için bir pencere
  (Jira ID, repository, açıklama ve SQL dolu gelir) ve Send, Skip, Cancel düğmeleri. Pencerede yapılan SQL değişikliği
  yalnızca o gönderime gider, pakete yazılmaz.
* **Daha kolay okuma:** Satırlar bir kolona göre iki renkle gruplanabilir. Gezgin tabloları doğrudan gösterir;
  view, index ve diğer nesneler tek bir *Other objects* düğümünde toplanır.
* **Donma kaydedici:** Pencere bir saniye ya da daha uzun cevap vermezse ne kadar ve nerede takıldığı `~/.dbeaver-mm/donma.log` dosyasına yazılır; 2 sn ve üstü donmalar ardından bildirim de gösterir (*Preferences › User Interface › Notifications › UI freeze* ile kapanır). Bir saniyeden uzun süren arka plan işi sağ altta küçük bir *Working: …* etiketiyle görünür; bekleme artık donma sanılmaz. *Plus › Create Problem Report* sürüm bilgisini, donma kaydını ve son oturumların hata log'larını masaüstüne zip olarak koyar; sorunu inceleyecek kişiye gönderilir, hiçbir şey kendiliğinden gönderilmez. Debug log'da gizli değerler yerine takma adlar görünür (`connection#1`, `host#1`, `user#1`, `db#1`, `ip#1`; şifreler `***`), her eklenti açılışı için yazılan `> Start` satırları artık yok. Eclipse hata log'u iletileri ve oturum kayıtları da aynı takma adları kullanır; sorun raporu her dosyayı zipe koymadan önce maskeler.
* **Oturum kaydı:** Tablo açma, tablo içinde arama/filtre, DML/DDL, conf paketi değişiklikleri ve ID getirme `~/.dbeaver-mm/kayit/surekli.jsonl` dosyasına yazılır (2 MB'ta döner). *Plus › Start session...* bir isim sorar ve durdurulana kadar her adımı (komutlar, sekmeler, navigator, Ctrl+F, SQL) ayrı bir dosyaya kaydeder; kayıt sürerken kırmızı *REC* etiketi görünür. Yazma arka plan iş parçacığında yapılır, arayüzde asla; hiçbir şey dışarı gönderilmez. Yalnızca onayla ve rumuzla: ilk açılışta sorulur, *Plus Settings › Automatic recording...* ile değiştirilir. Kayıtlardaki bağlantı adı, host, kullanıcı ve şifreler takma adla yazılır (`connection#1`, `***`).
* **Geri alma betiği:** Tablo grid'inde her Save'den sonra onu tersine çeviren SQL betiği (silinen satırları geri ekler, eski değerleri geri yazar, eklenen satırları siler) 30 gün `~/.dbeaver-mm/geri-al/` altında tutulur; oturum kaydı onayından bağımsızdır, hiçbir yere gönderilmez. Bir bildirim çıkar; tıklanınca betik gözden geçirip çalıştırmak için SQL editöründe açılır. *Plus › Change history...* geçmiş betikleri önizlemeyle listeler, açar ya da kopyalar ve özelliği kapatır. Cascade ile silinen satırlar ve LOB değerleri betikte yoktur (bir uyarı satırı bunu belirtir).

## 🛠 Teknolojik Altyapı

* **Dil / platform:** Java 21 (`JavaSE-21`), Eclipse RCP / OSGi bundle'ları
* **Arayüz:** SWT ve JFace. Veri tablosu DBeaver'ın `LightGrid` bileşenidir (`SpreadsheetPresentation`). SQL
  düzenleme Eclipse metin altyapısını kullanır.
* **Veri erişimi:** DBeaver modeli üzerinden JDBC (`DBSEntityAssociation`, sanal model `DBVEntity`, sözlük sorguları)
* **Derleme:** Apache Maven + Eclipse Tycho. OSGi bağımlılıkları Eclipse P2 depolarından gelir.
* **Temel:** DBeaver Community (`devel`) ve `project.deps` dosyasındaki repolar (`dbeaver-common`, `datadam-api`)
* **AI / ML:** Fork'un özelliklerinde yok (upstream DBeaver'ın kendi AI özellikleri değişmeden duruyor)

## 🏗 Sistem Mimarisi ve Çalışma Mantığı

Fork, upstream'deki birkaç bundle'ı değiştirir ve iki yeni bundle ekler:

| Bundle | Fork'taki rolü |
|---|---|
| `org.jkiss.dbeaver.ui.editors.data` | Tablodaki FK açıklamaları, başlık butonu, hücre içi seçici, filtre kutusu değerleri, satır gruplama |
| `org.jkiss.dbeaver.ui.inlinefkpicker` (yeni) | SQL FK seçicisi, bağlantı çubuğu mantığı, otomatik bağlantı, tablo tamamlama, kısa kodlar, parametre formu |
| `org.jkiss.dbeaver.ui.recentscripts` (yeni) | Son SQL betikleri paneli |
| `org.jkiss.dbeaver.ui.editors.sql` | SQL editörünün üstündeki bağlantı çubuğu |
| `org.jkiss.dbeaver.ui.navigator` | *Other objects* düğümü |

Upstream kodundaki fork değişiklikleri `// dbeaver-mm` yorumuyla işaretlidir.

Bir FK açıklamasının hücreden ekrana yolu:

```mermaid
flowchart LR
    A[Hücre değeri] --> B{Kolonun fiziksel ya da<br/>sanal FK'sı var mı?}
    B -- hayır --> Z[Düz değer]
    B -- evet --> C[Referans tablo<br/>başka bağlantıda olabilir]
    C --> D[Sanal modeldeki<br/>açıklama kolonu]
    D --> E[O tablonun bağlantısında<br/>sözlük sorgusu]
    E --> F[(Açıklama önbelleği)]
    F --> G["2 | Aktif"<br/>bağlantılar arasıysa turkuaz]
```

Seçiciler aynı yolu kullanır. Filtre kutusu, hücre içi pencere ve SQL seçicisi, "referans tablonun bu metne uyan
değerleri, açıklamalarıyla" isteğini ortak bir yardımcı üzerinden yapar (`FkDictionaryLabels`). Arama doğru
bağlantıda bir veritabanı sorgusu olarak çalışır, sonuçlar harf ve aksan farkı gözetmeden eşleştirilir. SQL
editöründe imleç çözümleyici (`SqlCaretAnalyzer`), kolonun tablosunu bulmak için sorgunun `FROM` listesini ve
alias'larını okur. Bağlantı seçici sonra bu tabloyu aday bağlantılarda arar. Bunu yaparken yalnızca önbellekteki tablo
listelerini okur, veriye dokunmaz.

Bulunamayan açıklama önbelleğe alınmaz. Metadata henüz yüklenmemişse hücre düz değeri gösterir, metadata gelince
açıklama kendiliğinden görünür.

## 🚀 Hızlı Başlangıç ve Kurulum

**Windows, derlemeden:** [Releases](https://github.com/miracmenekse/dbeaver-mm/releases) sayfasından `dbeaver-mm-windows-x64.zip` dosyasını indir, çıkar ve `dbeaver\dbeaver.exe` dosyasına çift tıkla. Java içinde gelir. SmartScreen uyarırsa *Ek bilgi → Yine de çalıştır* de. Adım adım kurulum (var olan bağlantıları taşıma, Fetch IDs dosyası, güncelleme): [docs/KURULUM.md](docs/KURULUM.md).

**Kaynaktan derleme:**

**Gereksinimler:** JDK 21, Apache Maven 3.9+, Git, yaklaşık 4 GB boş disk. Derlemeden önce açık olan DBeaver'ı kapat.

```bash
# Tüm repolar aynı üst klasörde olmalı
mkdir -p ~/dbeaver-dev && cd ~/dbeaver-dev
git clone https://github.com/dbeaver/dbeaver-common.git
git clone https://github.com/dbeaver/datadam-api.git
git clone https://github.com/miracmenekse/dbeaver-mm.git

# Ürünün tamamını derle (Community sürümü)
cd dbeaver-mm
mvn package -f product/aggregate/pom.xml -T1C -Pproduct-dbeaver-ce

# Derlenen ürün (her platform için ayrı klasör) burada:
ls product/community/target/products/
```

Ortam değişkeni gerekmez. Linux'ta koyu GTK teması kullanıyorsan ve tablo bozuk görünüyorsa
`GTK_THEME=Adwaita:light` ile başlat.

**Demo verisi:** Repo kökünde iki SQLite betiği var. DBeaver'da `Alt+X` ile çalıştır, sonra bağlantıda `F5`'e bas.
- `bsn_flow_spec_setup.sql`: üç sözlük tablosuna FK ile bağlı bir tablo kurar.
- `cross_connection_fk_setup.sql`: bağlantılar arası sanal FK'yı denemek için ikinci bağlantının verisini kurar.

## 💡 Kullanım Senaryoları

**1. Sonuç tablosunu okumak** (`bsn_flow_spec_setup.sql` demo verisi)

```sql
SELECT id, label, status_id, priority_id FROM bsn_flow_spec;
```
```text
id  | label  | status_id      | priority_id
----+--------+----------------+-------------
100 | akis A | 2 | Aktif      | 3 | Yuksek
101 | akis B | 1 | Yeni       | 1 | Dusuk
102 | akis C | 3 | Tamamlandi | 2 | Orta
```

**2. ID yerine açıklamayla filtrelemek**

```text
Filtre kutusuna yazılan:  status_id = tamam
Öneri:                    3 | Tamamlandi
Seçince:                  status_id = 3
```

**3. Bağlantılar arası SQL yazmak** (`cross_connection_fk_setup.sql` demo verisi;
`cfg`, `mm_config_db` bağlantısına verilen kısa kod)

```text
Yazılan:   select * from cfg.serv
Öneri:     service_spec | mm_config_db
Seçince:   select * from service_spec      (editör mm_config_db'ye geçer)

Yazılan:   select * from bsn_flow_spec where service_id =
Öneriler:  10 | Faturalama
           20 | Musteri Yonetimi
           30 | Siparis Yonetimi
Seçince:   ... where service_id = 20       (açıklamalar mm_config_db'den okunur)
```

## 🗺 Yol Haritası

- [x] v0.1: FK açıklamaları, son SQL betikleri paneli, satır içi FK seçici, parametre formu
- [x] Bağlantılar arası FK açıklamaları ve seçiciler (K1–K14)
- [x] Filtre kutusunda veritabanı tarafında, aksan duyarsız değer araması (K15–K20)
- [ ] Her FK kolonu için bağımsız açıklama kolonu (şu an seçim referans tablo başına ortak)
- [ ] `INSERT` / `UPDATE ... SET` konumlarında değer seçici
- [ ] Ekran görüntüleri ve kısa bir demo videosu
- [ ] Hazır derlenmiş sürümler

## 📄 Lisans ve Katkıda Bulunma

dbeaver-mm, DBeaver Community gibi [Apache License 2.0](LICENSE.md) ile lisanslıdır. Her Java dosyası
`docs/license_header.txt` içindeki Apache 2.0 başlığıyla başlar.

Issue ve pull request'ler açıktır. Lütfen:
- Upstream dosyalardaki fork değişikliklerini `// dbeaver-mm` yorumuyla işaretle.
- Paralel mekanizma eklemek yerine DBeaver'ın mevcut modelinin (FK'lar, sanal model) üzerine kur.
- Commit'leri `K<n>: <ne değişti>` biçiminde numarala ve aşağıdaki gelişim geçmişine bir satır ekle.

Upstream DBeaver dokümantasyonu, sürücüler ve indirmeler için: [dbeaver/dbeaver](https://github.com/dbeaver/dbeaver).

---

## Gelişim geçmişi

Fork'un her adımı eskiden yeniye sıralanmıştır. Commit mesajlarında adımlar `K<n>` diye numaralanır.

| Adım | Tarih | Değişiklik |
|---|---|---|
| [PR #1](https://github.com/miracmenekse/dbeaver-mm/pull/1) v0.1 | 2026-08-15 | İlk sürüm. Tabloda **FK açıklamaları** ve açıklama kolonu seçen başlık butonu. **Son SQL betikleri** paneli (favorilerle). SQL editöründe `=` / `IN (` sonrası **satır içi FK seçici** ve **parametre formu** (`Ctrl+Alt+P`). |
| K1–K2 | 2026-09-19 | **Bağlantılar arası sanal FK** üzerinden çözülen açıklamalar (turkuaz). Filtre kutusunda `kolon =` sözlük değerlerini etiketleriyle listeler. SQL seçicisi etiket kolonunu seçebilir, seçim tabloyla ortaktır. |
| K3–K6 | 2026-09-19 | İki renkli **satır gruplama**. *Other objects* düğümlü **sade gezgin**. Seçimi hücre düzenlemesi olarak yazan **hücre içi FK açılır listesi**. SQL editörü, sorgudaki tablolara bakarak **bağlantıyı kendisi seçer**. |
| K7–K10 | 2026-09-20 | Filtre kutusu düz kolonların değerlerini de listeler. Hücre seçici **aranabilir pencereye** dönüşür. **WHERE / AND / OR sonrası kolon tamamlama** bağlantılar arası çalışır. SQL editörünün üstüne **bağlantı çubuğu** eklenir. |
| K11 | 2026-09-20 | `from` / `join` / `into` / `update` sonrası **bağlantılar arası tablo adı tamamlama**. Seçilen tablo bağlantıyı da değiştirir. |
| K12–K13 | 2026-09-20 | **Aksan ve harf duyarsız arama** (Türkçe harfler katlanır). Kolonun etiketi kendisiyse etiket tekrar edilmez. **Bağlantı kısa kodları** eklenir (`<kod>.` yalnızca o bağlantının tablolarını listeler). |
| K14 | 2026-09-22 | SQL FK seçicisi fiziksel ya da sanal FK'yı başka bağlantıya kadar izler. Hücre seçici ekranın alt kenarında taşmaz. |
| K15 | 2026-09-28 | Filtre kutusunda seçilen değer, yazılan arama metninin yerine geçer. |
| K16 | 2026-09-28 | Filtre kutusundaki değer araması ilk 50 satırda değil, **veritabanında** yapılır. |
| K17 | 2026-09-28 | Sözlük etiketlerinde `[NULL]` gösterilmez. Aksan duyarsız sözlük araması veritabanında yapılır. |
| K18 | 2026-09-28 | Açık tırnak içinde boşluk yazıldıktan sonra da değer araması sürer. |
| K19 | 2026-09-28 | Bağlantı çubuğu her bağlantının kısa kodunu gösterir. |
| K20 | 2026-09-30 | Filtre kutusunda listeyi **yalnızca sonuçta geçen değerlerle** sınırlama seçeneği (etiketleriyle). |
| K23 | 2026-10-07 | Hücre içi FK açılır listesi **boş (`[NULL]`) hücrelerde** de çalışır; eksik değer, *Can't navigate to NULL value* hatası yerine referans tablodan seçilebilir. |
| K24 | 2026-10-08 | *Fetch IDs for new rows*, tablodaki yeni satırların anahtarını ID API'sinden doldurur; ID domain'i her bağlantı için bir kez sorulur. |
| K25 | 2026-10-08 | *Add changes to conf package ...*, tablodaki kaydedilmemiş değişiklikleri SQL olarak `Scripts/conf/<task id>.sql` dosyasına ekler ve istenirse tablodan atar. |
| K26 | 2026-10-08 | Hücre içi FK seçicisi conf paketlerine eklenen satırları en üstte gösterir; yeni üst kayıt veritabanında yokken seçilebilir. |
| K27 | 2026-10-10 | *Conf Packages* alt paneli paketleri listeler; seçilenin eklenen satırlarını tablo başına ve SQL'ini gösterir, paketler değiştikçe yenilenir. |
| K28 | 2026-10-10 | Conf Packages paneli değerlerin yanında FK etiketlerini gösterir (fiziksel ya da sanal FK, yalnızca pakette olan satırlar dahil); sağ tık / Ctrl+C ile hücre ya da satır kopyalanır. |
| K29 | 2026-10-10 | Conf Packages paneli ilişkili satırları renklendirir: FK değeri ile aynı paketteki gösterdiği anahtar, ilişki başına tek renk paylaşır. |
| K30 | 2026-10-10 | Conf Packages panelinde *Delete row ...* satırı paketten tek başına ya da seçilen seviyeye kadar bağlı satırlarıyla siler, ona bağlı kalan satırlar için uyarır. |
| K31 | 2026-10-10 | Conf Packages paneline kopyala butonları: tüm betik ya da tek bir şemanın (pcm, domain_config, ...) ifadeleri; her şema ayrı gönderildiği için. |
| K32 | 2026-10-10 | Kopyalanan conf betikleri FK'ya uygun sırada: DELETE'ler önce alt tablolar, INSERT'ler önce gösterilen satırlar (aynı tablo içinde de), sonra diğerleri; üst satırları tutan şema önce gelir. |
| K33 | 2026-10-10 | Conf paketinden silme pencere yerine panelde yapılır: silinecek satırlar kırmızı, geride kalanlar turuncu boyanır, seviye satırların üstündeki çubuktan seçilir. |
| K34 | 2026-10-10 | Silme yeniden sade, tablolu pencerede; üstteki satırlar da (işaretsiz) listelenir. Conf paketi penceresi son 2 task id'yi buton olarak sunar; panel şemaları çizgi ve başlıkla ayırır. |
| K35 | 2026-10-10 | Conf Packages panelinde tek seçim kalır: bir tablodaki satıra tıklamak diğer tablolardaki seçimi kaldırır. |
| K36 | 2026-10-10 | Conf Packages panelinde hücreye çift tıklayınca yerinde düzenlenir; Enter değeri paketteki INSERT'e yazar (`NULL` = null), Esc vazgeçer. |
| K37 | 2026-10-10 | Window ile Help arasında **Plus** ana menüsü (Conf Packages, Recent SQL Scripts, Focus Mode); tablo editöründe Properties / Data / Diagram sekmelerinin yanında *Fetch IDs* ve *Add to conf package* butonları. |
| K38 | 2026-10-12 | **Windows indirmesi**: her `v*` etiketi, Java'sı içinde hazır bir Windows zip'ini GitHub Releases'e koyar. |
| K39 | 2026-10-12 | **Windows'ta ID'leri getir**, herkes kendi girişiyle. |
| K40 | 2026-10-12 | **Betiksiz ID'leri getir**: DBeaver ID API'sini kendisi çağırır, bash ya da PowerShell gerekmez. K39'un yerini alır. |
| K41 | 2026-10-12 | İlk Windows indirmesi yayında: [v0.2.3](https://github.com/miracmenekse/dbeaver-mm/releases/tag/v0.2.3) (sürüm derlemesi ürün klasörünü paketler, yan repoları fork'un upstream tabanına sabitler). |
| K43 | 2026-10-12 | **Donma kaydedici**: 1 sn ve üstü arayüz donmaları nedeniyle birlikte `~/.dbeaver-mm/donma.log`'a yazılır, 2 sn ve üstü bildirim de verir; yavaş arka plan işleri *Working: …* etiketiyle görünür. Donma test düzeni `test/perf/` altında (1 GB PostgreSQL test verisi, SSH benzeri gecikme aracı, JFR özeti, rapor `RAPOR.md`). |
| K44 | 2026-10-12 | **Yavaş bağlantıda FK etiketleri yüzünden donma bitti**: çizim anında eksik olan etiketler (ör. karşılıksız FK değerleri) artık arayüzde hücre hücre sorgulanmıyor, arka planda toplu çekiliyor; "etiket yok" sonucu da hatırlanıyor. 30 ms gecikmede karşılıksız değerli tabloda fare gezdirmek 4,2 sn arayüz beklemesinden 0'a indi. |
| K45 | 2026-10-12 | **Sorun raporu**: *Plus › Create Problem Report* sürüm bilgisi, donma kaydı ve hata log'larını içeren bir zip'i hata bildirimiyle gönderilmek üzere masaüstüne koyar. |
| K46 | 2026-10-12 | **Conf Packages tabloları her şemada buluyor**: paket tabloları yalnızca bağlantının varsayılan şemasında aranıyordu; başka şemanın paketleri (ör. varsayılan `public` iken `pcm`) FK etiketi ve renk almıyor, FK sırası yerine dosya sırasıyla kopyalanıyordu. Artık INSERT'in kendi şeması kullanılıyor, şemasız tablolar tüm şemalarda aranıyor. |
| K47 | 2026-10-12 | **Oturum kaydı**: tablo açma, arama, DML ve conf paketi değişiklikleri her zaman hafifçe kaydedilir; isimli oturumlar (*Plus › Start session...*) her adımı kaydeder. Amaç her iş türünün hangi konfigürasyon adımlarını gerektirdiğini öğrenmek. Ölçüm: arayüz iş parçacığında 0 dosya yazması. |
| K48 | 2026-10-13 | **Kullanım rehberi** `docs/KULLANIM.md`: her özellik adım adım, 17 ekran görüntüsüyle; README'nin başında *Nasıl çalışır?* bölümü. |
| K49 | 2026-10-13 | **Kayıt yalnızca onayla ve anonim**: ilk açılışta dbeaver-mm neden kayıt aldığını (veri biriktirip bu sistemleri ileride otomasyonla yönetmek) anlatır ve bir rumuz sorar (Yüzüklerin Efendisi: Yüzük Kardeşliği'nden 20 karakter ya da kendi rumuzun). Evet denmeden hiçbir şey kaydedilmez; kayıtlarda yalnızca rumuz bulunur. *Plus Settings › Automatic recording...* kaydı açıp kapatır ve rumuzu değiştirir. |
| K50 | 2026-10-13 | **Oturum dışa aktarma**: oturum durdurulunca kaydı ve aynı adlı conf paketi (`conf/<görev>.sql`) masaüstüne zip olarak konabilir. Yazma arayüz iş parçacığında yapılmaz. |
| K51 | 2026-10-13 | **Oturum analizi**: `tools/session-analysis/analiz.py` (yalnızca stdlib) oturum kayıtlarını ya da K50 zip'lerini okur; her oturumun adımlarını rumuza göre ve oturumların çoğunda ortak adımları süreç iskeleti olarak yazar. |
| K52 | 2026-10-13 | **ID API hesap penceresi**: kullanıcı adı ve şifre elle dosya düzenlemek yerine bir pencereden girilir. |
| K53 | 2026-10-13 | **Plus Settings menüsü**: ikinci bir üst menü tüm Plus ayarlarını toplar (ID API hesabı, otomatik kayıt, donma bildirimleri); *Plus*'ta yalnızca özellikler kalır. Fetch IDs ayrıca verilen bir dosyayla kurulur; kullanıcı yalnızca kullanıcı adını ve şifresini girer. |
| K56 | 2026-10-14 | ID'leri getir, Java'nın kendi koyduğu başlıkları (`Connection`, `Host` ...) atlar; tarayıcıdan kopyalanan başlıklar `id-api.properties` içinde artık hata vermez. |
| K57 | 2026-10-14 | **Daha güvenli kaydetme uyarısı**: kaydedilmemiş değişiklikle nesne editörü kapatılınca "Write to database?" penceresi bağlantıyı (veri değişikliği onayı isteyen bağlantı tipinde kırmızı), nesneyi ve değişiklikleri, ayrıca conf paketi bilgi notunu gösterir. Varsayılan düğme *Keep editing*; nesne adı yazılmadan *Write to DB* etkinleşmez. |
| K58 | 2026-10-15 | ID'leri getir, `id-api.properties` içinde `token.field` gibi kısa bir anahtar varken "Range [13, 11) out of bounds" hatası vermez; başlık anahtarlarının öneki kesilmeden önce kontrol edilir. |
| K61 | 2026-10-19 | Filtre penceresindeki değer seçici artık varsayılan olarak büyük/küçük harfe duyarsız arar ("case insensitive" seçeneği elle açılana kadar kapalıydı); `b2b` yazınca `B2B` bulunur. |
| K62 | 2026-10-19 | `kolon =` değer önerileri artık açıklama kolonunun yanında anahtar kolonunda da arar; `shrt_code =` sonrası `b2b` yazınca içinde geçen tüm `shrt_code` değerleri gelir (önceden yalnızca açıklama kolonunda, örn. `cuser_name`, arıyordu). |
| K67 | 2026-10-22 | Conf paketleri: yalnızca DELETE edilen (INSERT olmayan) tabloların FK'ları da okunur; bu tabloların DELETE'leri de önce alt tablo olacak şekilde sıralanır. |
| K68 | 2026-10-23 | `data_tp` / `row_id` etiketleri için altyapı: sütun çifti tanınır, tablo → bağlantı eşlemesi `~/.dbeaver-mm/data-tp.properties` dosyasında tutulur (henüz görünür değişiklik yok). |
| K69 | 2026-10-23 | `data_tp` hücresi id'nin yanında `etiya_type_value`'dan gelen hedef tablo adını gösterir (`14 \| CUST_CONTR`); bağlantı başına bir kez okunur, FK etiketleriyle aynı soluk biçimde. |
| K70 | 2026-10-23 | `row_id` hücresi gösterdiği satırın açıklamasını yazar: tabloyu `data_tp` verir, tablo açık bağlantılarda aranır (yalnız birinde varsa kendiliğinden eşlenip hatırlanır), etiket anahtar kolonundan gelir; başka bağlantıdan gelen etiket dış veri rengindedir. |
| K71 | 2026-10-23 | `row_id` sütun başlığındaki `…` düğmesi, sonuçtaki tüm hedef tablolar için tek pencere açar: eşlenmemiş tablonun bağlantısı seçilir, tablo başına bir ya da birden çok etiket kolonu seçilir, canlı önizleme görünür; etiketler sorgu yeniden çalışmadan yenilenir. |
| K72 | 2026-10-23 | Tenant başına `data_tp` eşlemesi için altyapı: tenant = bağlantı adının ilk kelimesi, eşleme `~/.dbeaver-mm/data-tp/<TENANT>.properties` dosyasında (henüz görünür değişiklik yok). |
| K73 | 2026-10-23 | **Plus Settings › data_tp mapping...**: tenant başına `etiya_type_value`'nun bağlantısı ve şeması seçilir; *Build mapping* onu bir kez okur ve her hedef tabloyu tenant'ın açık bağlantılarında bulur (✓ tek yer, ⚠ birden çok – biri seçilir, ✕ yok); *Save* tenant'ın eşleme dosyasını yazar. |
| K74 | 2026-10-23 | `data_tp` / `row_id` etiketleri yalnızca tenant'ın data_tp eşlemesinden (K73) gelir: gezinirken `etiya_type_value` ya da bağlantılar arası tablo araması yapılmaz; iki tenant'taki aynı tablo kendi etiketlerini alır; `…` penceresi eşlenmiş bağlantıyı salt okunur gösterir, eşlenmemiş tipte Plus Settings'e yönlendirir. |
| K75 | 2026-10-26 | Grid değişiklikleri için geri alma betiği altyapısı: ters SQL'i üretir (silinen satırları geri ekler, eski değerleri geri yazar, eklenen satırları siler) ve betikleri 30 gün `~/.dbeaver-mm/geri-al/` altında tutar (henüz görünür değişiklik yok). |
| K76 | 2026-10-26 | **Save sonrası geri alma betiği:** tablo grid'indeki her Save onu tersine çeviren bir betik tutar ve bildirim gösterir; tıklanınca betik SQL editöründe açılır (kendiliğinden çalışmaz). |
| K77 | 2026-10-26 | **Plus › Change history...**: geri alma betiklerini (zaman, bağlantı, tablo, değişiklik) önizlemeyle listeler; kaydedilen bağlantıda *Open in SQL editor*, *Copy* ve geri alma betiklerini kapatan onay kutusu. |
| K78 | 2026-10-27 | data_tp eşleme düzeltmesi için altyapı: en yakın tablo adları ve aynı veritabanı/şema/tabloyu bir kez sayan anahtar (henüz görünür değişiklik yok). |
| K79 | 2026-10-27 | **data_tp mapping Build** tenant'ın kapalı bağlantılarını açar (açılamayanlar sonuçta adıyla yazılır), her bağlantıyı bir kez okur ve aynı veritabanı/şema/tabloyu bir kez sayar; tablo artık onlarca yer gibi görünmez. |
| K80 | 2026-10-27 | **data_tp mapping:** adıyla bulunamayan tabloda en yakın 10 tablo adı ve *Choose a table...* (Build'in bulduğu tüm tabloların filtreli listesi) çıkar; seçim diğer eşlemeler gibi kaydedilir (✎ picked). |
| K81 | 2026-10-27 | **data_tp mapping:** Build hangi bağlantıyı açtığını ya da okuduğunu gösterir (*Opening T3 X (3/9)...*); düğme *Stop* olur, pencere kapanınca Build durur. |
| K82 | 2026-10-27 | **data_tp mapping:** Build her bağlantının tablolarını şemaları tek tek açmak yerine tek bir `information_schema` sorgusuyla okur; SSH üzerinden arama saatlerden saniyelere iner. |
| K83 | 2026-10-27 | Log gizliliği için altyapı: `LogMask` log metnindeki bağlantı adlarını, kullanıcıları, host, veritabanı, şifre, IP ve e-postaları kararlı takma adlarla (`user#1`, `ip#1`, `***`) değiştirir; henüz log yazımına bağlanmadı (görünür değişiklik yok). |
| K84 | 2026-10-27 | **Log gizliliği:** debug log (`dbeaver-debug.log`) bağlantı adı, kullanıcı, host, veritabanı ve şifreleri takma adla yazar (`connection#1`, `user#1`, `***`); aynı bağlantı oturum boyunca aynı takma adı taşır. Eklentilerin `> Start` satırları kalktı. |
| K85 | 2026-10-27 | **Log gizliliği:** Eclipse hata log'u iletileri (`.metadata/.log`) ve oturum kayıtları da maskelenir; *Create Problem Report* tüm projelerin bağlantılarını yükler ve zipe koyduğu her dosyayı satır satır maskeler; bağlantı adı, kullanıcı, host, IP ya da şifre makineden çıkmaz. |
| K86 | 2026-10-28 | Tek bağlantılı data_tp eşlemesi için altyapı: tenant eşleme dosyası hangi şemalarda aranacağını hatırlar (`search.schemas`, boş = hepsi); henüz görünür değişiklik yok. |
| K87 | 2026-10-28 | **data_tp eşlemesi, tenant başına tek bağlantı:** tenant'ın bağlantısı seçilir, şemaları işaretli liste olarak gelir (ilk seferde hepsi işaretli; yedek/test şemaları kaldırılır, seçim hatırlanır). Build yalnız o bağlantıyı açar, `etiya_type_value`'yu ve tabloları işaretli şemalarla sınırlı tek katalog sorgusuyla bulur: her bağlantıyı açmak yerine saniyeler. |
| K88 | 2026-10-28 | K86-K87 geri alındı: tenant'ın tüm şemalarına erişen tek bir bağlantı yok, data_tp Build yine tenant'ın tüm bağlantılarında arıyor (K82 davranışı). |
| K89 | 2026-10-28 | data_tp Build bağlantı seçimi için altyapı: tenant eşleme dosyası hangi bağlantılarda aranacağını hatırlar (`search.connections`, boş = hepsi); henüz görünür değişiklik yok. |
| K90 | 2026-10-28 | **data_tp eşlemesi, bağlantı seçimi:** tenant'ın altında bağlantıları işaretli liste olarak gelir ("N of M connections", All/None; ilk seferde hepsi işaretli, seçim hatırlanır). Build yalnız işaretlileri açar, 6'şar paralel; tablo listelerini de paralel okur: bağlantıları sırayla açmak yerine en yavaş bağlantı kadar sürer. |
| K91 | 2026-10-28 | Satırlar gruplanmışken sütun sıralaması çalışır: grup sütununa göre sıralama (K3'ten beri varsayılan açık) kullanıcının sütun başlığından seçtiği sıralamayı artık ezmez. |
| K92 | 2026-10-28 | `data_tp` / `row_id` etiketleri tip sütununun adı `data_tp_id` olduğunda da çalışır. |
| K93 | 2026-11-02 | `data_tp` / `row_id` etiketleri sayısal sütunlarda da görünür: grid etiketleri yalnız sola hizalı hücrelerde çizdiği için çift, FK sütunları gibi sola hizalanır. Tabloda hem `data_tp` hem `data_tp_id` varsa ilki kullanılır. |
| K94 | 2026-11-02 | Başka bir tablo açılınca ya da yenilenince `data_tp` / `row_id` etiketleri kaybolmaz; yenileme, açık tüm sekmelerin etiketlerini silmek yerine yalnız kendi satırlarını yeniden okur. |
| K95 | 2026-11-02 | **data_tp eşlemesi, tenant'lar birbirinin seçimini kullanır:** eşlemesi olmayan tenant, en son Build alınan tenant'ın tip bağlantısı, şeması ve işaretli bağlantılarıyla başlar (adla eşleşir, `T3 PCM` → `T1 PCM`); Build çözülemeyen tabloları tablo adıyla ondan doldurur, `↻ from T3` yazar ve değiştirilebilir. Emin olunamayan eşleşmeler seçilmeden kalır. |
| K97 | 2026-11-02 | Conf paketini servise göndermek için altyapı: saf istek yardımcıları (URL doldurma, sürüm çözme, repository seçimi, dosya adı, DDL/DML denetimi, multipart gövde); görünür değişiklik yok. |
| K98 | 2026-11-02 | Servis gönderimi için altyapı: ID API token işi (giriş, 401/403 sonrası yeniden deneme) ortak bir sınıfa taşındı; ID API aynı davranır; görünür değişiklik yok. |
| K99 | 2026-11-02 | Servis gönderimi için altyapı: sürüm sorgusu ve gönderim çağrısı ortak kodda hazır; görünür değişiklik yok. |
| K100 | 2026-11-02 | Servis gönderimi için altyapı: gönderilen paketlerin yerel kaydı (task, repository, SQL parmak izi, sürüm, zaman); tekrar gönderim uyarısı için; görünür değişiklik yok. |
| K101 | 2026-11-02 | Servis gönderimi için altyapı: tek repository grubunun gönderim penceresi (alanlar paketten, sürüm, uyarılar, SQL yalnız bu gönderim için düzenlenebilir); panelden henüz açılmıyor, görünür değişiklik yok. |
| K102 | 2026-11-02 | Conf Packages panelinde *Send...*: ayar dosyasında gönderim servisi kuruluysa paketin her şemasını repository'sine, şema başına bir pencereyle (Send, Skip, Cancel) gönderir; kopyala düğmeleri aynen kalır. |
| K103 | 2026-11-02 | Repository eşlemesinde anahtar şemanın tamamı ya da `_` ile biten bir ön eki olabilir; böylece aynı şema ailesindeki her tenant için ayrı satır gerekmez. |
| K104 | 2026-11-02 | Paketin repository'si bağlantı adından okunur (tenant ön ekinden sonraki kısım); ad repository'den farklıysa tek satır `deploy.repo.<ad>` yeter. |
| K105 | 2026-11-02 | *Send...* repository'yi şemayı içeren açık bağlantının adından alır; bağlantılar açılmaz. Açık bağlantı yoksa ya da farklı sonuç veriyorsa şema eşlemesine düşer. |
| K106 | 2026-11-02 | Repository yalnız bağlantı adı kayıtlı repository listesindeyse (ya da doğrudan bir repository adıysa) gelir; listede olmayan bağlantı için tahmin yapılmaz. |
| K107 | 2026-11-02 | *Plus Settings › Send repositories...* her bağlantıyı (tenant adından sonraki kısım) repository'siyle listeler; liste elle doldurulur, kendi ayar dosyanda tutulur ve *Send...* içindeki Repository kutusu buradan seçilir. |
| K108 | 2026-11-12 | *Add changes to conf package* pakette zaten olan ifadeleri atlar; önceki bir değişikliği de içeren set eklenince aynı ifade iki kez yazılmaz, durum satırı kaçının zaten olduğunu söyler. |
| K109 | 2026-11-10 | **Windows'ta Fetch IDs** `id-api.sh`'yi hiç çalıştırmaz: `generate.url` olmayan bir `id-api.properties` artık `/bin/bash` yol hatası yerine eksik olanı söyler. Dağıtılan dosyayı hazırlamak (ya da eski bir `id-api.sh`'yi ona taşımak) için yeni şablon `docs/id-api.properties.example`. |
| K110 | 2026-11-10 | **Release paylaşımı için kurulum notları**: yeni `docs/KURULUM.md` (indirme, var olan DBeaver bağlantılarını taşıma, Fetch IDs dosyası, güncelleme, kaldırma, sorun giderme ve dağıtan kişinin vereceği dosyalar). Her release sayfası artık `.github/release-notes.md`'deki kısa kurulum adımlarını gösterir. |
| K112 | 2026-11-17 | Tek şemalı bir bağlantı, tablolarını arada veritabanı / şemalar / şema klasörleri olmadan doğrudan bağlantının altında gösterir. |
| K113 | 2026-11-17 | Gezgin arama kutusuna yazınca bağlı ama kapalı bağlantılar da açılır ve eşleşen tablo görünür; bağlantı kurmaz, en az 2 karakter ister ve metin silinince hiçbir şeyi kapatmaz. |
| K114 | 2026-11-17 | **Windows zip'i için tek tıkla güncelleme**: zip artık `dbeaver.exe`'nin yanında `DBeaver-mm guncelle.cmd` içerir. DBeaver kapalıyken çift tıkla: son sürümü indirir, eski klasörü `dbeaver.eski` olarak saklar ve `id-api.properties`'i taşır. `docs/KURULUM.md` ve release notları anlatır. |
| K115 | 2026-11-17 | Güncelleme betiği (`DBeaver-mm guncelle.cmd`) her klasörden çalışır: `dbeaver.exe` yanında değilse DBeaver klasörünü bir kez sorar ve `%USERPROFILE%\.dbeaver-mm\dbeaver-yolu.txt` içinde hatırlar. |
| K116 | 2026-11-17 | Düzeltme: güncelleme betiği DBeaver klasöründen çift tıklayarak başlatılınca "başka bir işlem kullanıyor" hatası vermez (klasörü taşımadan önce o klasörden çıkar). |
| K118–K129 | 2026-11-18 | **Bağlantılar arası JOIN**: tabloları 2+ bağlantıda olan SELECT (`cfg.service_spec s JOIN bsn.orders o ON ...`) Ctrl+Enter ile kendiliğinden çalışır. Her tablo kendi bağlantısından okunur (önce filtreli ya da küçük taraf, anahtarları öbür tarafa `IN (...)` parçalarıyla gider), bellekte birleştirilir ve salt okunur gösterilir (`federated: cfg, bsn`); F5'te de federe kalır. 2+ bağlantılı INNER JOIN zincirleri, `tablo.kolon [AS ad]` seçimleri, ORDER BY, LIMIT/OFFSET, DISTINCT, COUNT/SUM/MIN/MAX/AVG ile GROUP BY ve 100000 satırlık güvenlik sınırı desteklenir. Federe SAYILMAYANLAR (eskisi gibi çalışır): LEFT JOIN, `SELECT *`, alt sorgu, HAVING, tablolar arası OR. |
| K130–K136 | 2026-11-18 | **Bağlantılar arası JOIN, tamamlandı**: `SELECT *` / `alias.*`, LEFT ve RIGHT JOIN, çok anahtarlı ON, HAVING, OR ve çok tablolu WHERE (bellekte), gerçek kolon tipleri (sayılar sayısal sıralanır), ızgara filtresi federe sonuca da uygulanır ve sorgu federe edilemediğinde nedeni gösterilir (alt sorgu, UNION, CTE, FULL JOIN, satır sınırı). Kalan sınırlar kılavuzda. |
| K137–K140 | 2026-11-18 | **Navigation Pane**: Window menüsünden ya da `Ctrl+Alt+T` ile açılan ayrı görünüm; bağlı tüm bağlantıların tablolarını tek düz listede, anında bulanık aramayla gösterir (`ordsp` → `order_spec`), eşleşen harfler vurgulu, şema küçük etiket, en çok 500 satır. Enter ya da çift tık tabloyu açar; sağ tık menüsü `SELECT` şablonu ekler ya da Database Navigator'da gösterir. Kapalı bağlantıyı asla bağlamaz. |
| K141–K142 | 2026-11-18 | **Navigation Pane ağaç olarak**: tüm bağlantılar sürücü simgeleriyle listelenir, açılıp kapanır; kapalı bağlantıyı açmak onu bağlar ve tablolarını listeler; bulanık arama yüklü tabloları süzer, eşleşen bağlantıları açar. Gerçek ağaç bileşeni olduğundan tema renklerini izler. |
| K143–K145 | 2026-11-19 | **Navigation Pane tenant bannerları**: arama kutusunun altında banner şeridi (T1, T3, ...: bağlantı adının ilk kelimesi). Bir ya da birkaç banner seçince yalnız o bağlantılar listelenir; banner'a basmak bağlantılara paralel bağlanır ama ağacı kapalı tutar. Bağlantıya tıklayınca tabloları açılır (tek şemalı bağlantıda şema katmanı atlanır), filtreye yazınca listelenen bağlantılarda arama yapılır ve eşleşenler açılır. Banner seçili değilken liste boştur ve en az bir ortam seçmeni ister; bir nokta bağlantı durumunu gösterir. |
| K146 | 2026-11-19 | **Navigation Pane simge boyutu**: bağlantı satırları büyük simge yerine Database Navigator'daki gibi küçük (16 px) sürücü simgesini kullanır. |
| K147 | 2026-11-19 | **Navigation Pane tabloyu açar**: görünüm kendini seçim sağlayıcı olarak kaydeder; tablo satırında çift tık ya da Enter tabloyu açar (open komutu seçili tabloyu göremiyordu). |
| K148–K149 | 2026-11-20 | **Navigation Pane ve data_tp düzeltmeleri**: navigation pane tabloyu açmadan önce navigator düğümünü yükler; `data_tp` / `row_id` sütunları tablo önekiyle de (`pcm_data_tp`, `pcm_row_id`) tanınır. |
| K150–K152 | 2026-11-23 | **Audit alanları (`cdate`, `sdate`, `cuser`)**: tablo gridinde `+` ile eklenen ya da duplike edilen satırlarda `cdate` / `sdate` alanına `now()`, `cuser` alanına audit kullanıcısı yazılır (SQL editörü sonuçlarında değil; duplike satırda kopyalanan eski değer değil yeni değer yazılır). Kullanıcı *Plus Settings › Audit user (cuser)...* altından girilir. Fetch IDs'in yanındaki iki yeni buton, **Now** ve **cuser**, değeri seçili hücre(ler)e yazar. |
| K153 | 2026-11-23 | **Grid sağ tık menüsünde Plus bloğu**: hücre menüsü artık Advanced Copy, Set to Null, Add Virtual Foreign Key, Now ve cuser ile başlar (her biri `+` ile işaretli), sonra Copy / Paste gelir. Set to Null ve Add Virtual Foreign Key gizlenmez, uygun değilse pasif görünür. Eski yerleri (Edit, Logical structure) çalışmaya devam eder. |
| K154–K157 | 2026-11-23 | **Translate by lang**: `lang`, `name` ve `descr` sütunları olan gridde sağ tık menüsü *Translate by lang (N satır)* sunar. Seçili satırlar (ve aynı kaydın diğer dil satırları) için `name` / `descr`, kaydın `en` satırından satırın `lang` diline çevrilir, önizleme gösterilir ve yalnız onaydan sonra yazılır. Google'ın herkese açık web çeviri ucunu kullanır; hücre metinleri makineden çıktığı için ilk kullanımda onay sorulur (`~/.dbeaver-mm/translate.properties`). |
| K158 | 2026-11-23 | **Translate by lang düzeltmesi**: istekte `User-Agent` olmadığı ve sistem proxy'si kullanılmadığı için Google "rate-limited" (HTTP 429) dönüyordu. İstek artık dbeaver-mm olarak kendini tanıtıyor, sistem proxy ayarlarını izliyor ve 429/503'te vazgeçmeden önce iki kez (1 sn, 2 sn sonra) yeniden deniyor. Çeviri başarısız olursa yine hiçbir şey yazılmaz. |
| K159 | 2026-11-24 | **Translate by lang anahtarla gruplar**: bir kaydın satırları gridteki sırasına değil tablo anahtarına (örn. `media_id`) göre bulunur. Seçili her satır aynı anahtarlı `en` satırından çevrilir; anahtarının `en` satırı yoksa satır başka kaydın metniyle ezilmez, atlanır. Tablo anahtarı yoksa eski ardışık gruplama kalır. |
| K160–K161 | 2026-11-26 | **Navigation Pane statik tablo listesi (hız düzeltmesi)**: panel artık her DBeaver olayında bağlı tüm bağlantıların tüm şemalarını yeniden okumuyor (uygulamayı yavaşlatıyordu). Tablo listeleri diskte (`~/.dbeaver-mm/navpane/`) tutulur, kapalı bağlantılarda da görünür; veritabanından yalnız ⟳ düğmesi (seçili ortamlar), bağlantıda *Tabloları yenile* ya da listesi olmayan bağlantı ilk açıldığında okunur. Ortam seçimi artık bağlantı açmaz. Tablo açarken önce bağlanılır; bağlantı ya da tablo yoksa hata gösterilir. |
| K162–K163 | 2026-12-03 | **Now artık `now()` yazar**: *Now* düğmesi, sağ tık menüsü ve yeni/kopyalanan satırlar `cdate`/`sdate` alanına o anın tarihi yerine `now()` yazar. Hücrede `now()` görünür; kaydederken, conf paketinde ve geri alma betiğinde SQL’e tırnaksız gider (`cdate=now()`), zamanı veritabanı basar. |
| K164 | 2026-12-04 | **Düzeltme: INSERT betiğinde `now()` sonrası değerler kayıyordu**: *Add to conf package*, *Preview Changes* ve üretilen INSERT betiklerinde satır içi `now()`’dan sonraki her sütun bir önceki sütunun değerini alıyordu (`cuser` yerine `now()`). Doğrudan Save etkilenmiyordu. |
| K166 | 2026-12-15 | **Düzeltme: tekil anahtarlı tabloda Translate by lang**: `gnl_char_lang` gibi her satırın kendi id’si olan tablolarda menü öğesi hiç çıkmıyordu. Satırlar artık en satırlarıyla daha çok eşleşen sütuna göre gruplanır: tablo anahtarı ya da `lang`’ın solundaki sütun (ör. `char_id`). |
| K167 | 2026-12-23 | **Düzeltme: aynı adlı tabloların FK etiketleri karışmıyor**: aynı tablo iki bağlantıdan ya da şemadan açıkken FK değerlerinin yanındaki açıklamalar kaybolabiliyor ya da diğer ortamdan gelebiliyordu. Etiketler artık tablo sütunu başına tutulur; bir sekmeyi yenilemek diğerlerinin etiketlerini silmez. |
