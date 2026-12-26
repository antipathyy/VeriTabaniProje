# 🏨 Otel Rezervasyon ve Konaklama Yönetim Sistemi

Bu proje, Karadeniz Teknik Üniversitesi Veritabanı Yönetim Sistemleri dersi için hazırlanmıştır. Temel amacı; otel odalarını, misafir bilgilerini, rezervasyonları, konaklamaları ve ödemeleri kolayca yönetmeyi sağlayan tam kapsamlı bir sistem sunmaktır.

> **Not:** Projede, geliştirme ve sunum ortamında kullanılan tüm misafir, rezervasyon, konaklama, ödeme ve temizlik kayıtları gerçek kişi/kurumlarla ilgisi olmayan tamamen **sentetik (örnek) test verileridir**.

---

## 🎯 Proje Hakkında

Sistem üzerinden oda bilgileri, misafir kayıtları, rezervasyonlar, check-in/check-out konaklama süreçleri, ek hizmetler, ödemeler ve temizlik kayıtlarının yönetilmesi sağlanmaktadır. Backend tarafı **Spring Boot** ile, veritabanı işlemleri **MySQL** ile, yönetim arayüzü ise kurumsal koyu temalı **HTML/CSS/JavaScript** ile geliştirilmiştir.

---

## 🖼️ Ekran Görüntüleri

### Oda Arama

![Oda Arama](docs/ana.png)

### Resepsiyon

![Resepsiyon](docs/resepsiyon.png)

### Yönetim

![Yönetim](docs/yonetim.png)

### Aylık Rapor

![Aylık Rapor](docs/rapor.png)


---

## 🛠️ Kullanılan Teknolojiler

- **Veritabanı:** MySQL 8.0
- **Backend:** Java 21 & Spring Boot 3.5.0
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (Inter font, koyu tema)
- **API & Dokümantasyon:** Spring Web, SpringDoc OpenAPI (Swagger UI)
- **Veritabanı İşlemleri:** Spring Data JPA (Hibernate) & JdbcTemplate (Stored Procedure çağrıları)
- **Güvenlik:** Spring Security & JWT
- **Bağımlılık Yönetimi:** Maven

---

## 🗄️ Veritabanı Tasarımı

Projede otel yönetimi için gerekli temel tablolar oluşturulmuştur.

- `OdaTipi` — Oda türleri ve fiyat bilgileri
- `Oda` — Oda numarası ve durum bilgileri
- `SezonFiyati` — Dönemsel oda fiyatlandırma bilgileri
- `Misafir` — Misafir kayıtları
- `Personel` & `Kullanici` — Personel ve sistem kullanıcı kayıtları
- `Rezervasyon` — Rezervasyon bilgileri ve tarihleri
- `Konaklama` — Giriş ve çıkış işlemleri
- `EkHizmet` & `KonaklamaHizmet` — Konaklama süresince alınan ek hizmet kayıtları
- `Odeme` — Ödeme kayıtları (`NAKIT` / `KART`, `TAMAMLANDI` / `BEKLEMEDE` / `IADE`)
- `TemizlikKaydi` — Oda temizlik ve bakım kayıtları

### 📐 SQL Dosyaları ve Sentetik Veri

Veritabanı yapısı, sentetik örnek veriler ve diyagram `database/` klasöründe bulunmaktadır.

- `schema.sql` — Tablo oluşturma komutları (DDL), CHECK kısıtlamaları, trigger'lar ve saklı yordamlar
- `seed.sql` — Test, geliştirme ve sunum ortamı için oluşturulmuş **sentetik veri** kayıtları
- `indeks_test.sql` — İndeksli ve indekssiz sorgu süresi karşılaştırması
- `schema.png` — Veritabanı ER diyagramı

![Otel Rezervasyon Sistemi ER Diyagramı](database/schema.png)

### ⚡ İndeks Karşılaştırması

200.000 satırlık test tablosunda bir odanın belli tarihlerdeki rezervasyonları arandı (`EXPLAIN ANALYZE`, MySQL 8.4):

| | Okuma şekli | Süre |
|---|---|---|
| İndekssiz | Tüm tablo tarandı (200.000 satır) | 30,5 ms |
| İndeksli (`oda_id, giris_tarihi, cikis_tarihi`) | İndeks aralık taraması | 0,05 ms |

---

## 🔗 Prosedür ve View Kullanan API Uçları

| Uç | Veritabanı nesnesi | Yetki |
|---|---|---|
| `GET /api/odalar/bos` | `bos_oda_listele` | Herkes |
| `GET /api/konaklamalar/{id}/tutar` | `konaklama_tutar_hesapla` | Resepsiyon, yönetici |
| `POST /api/konaklamalar/{id}/check-out` | `check_out_yap` | Resepsiyon, yönetici |
| `GET /api/raporlar/aylik` | `aylik_doluluk_raporu` | Yönetici |
| `GET /api/konaklamalar/bugun` | `bugun_giris_cikis` | Resepsiyon, yönetici |
| `GET /api/odalar/durum-ozeti` | `oda_durum_ozeti` | Resepsiyon, yönetici |

Postman koleksiyonu `postman/` klasöründedir, istekler sırayla çalıştırılmalıdır.

---

## 🚀 Kurulum

**Gereksinimler:** Java 21, Maven, MySQL

1. Repoyu klonlayın:
   ```bash
   git clone [https://github.com/antipathyy/VeriTabaniProje.git](https://github.com/antipathyy/VeriTabaniProje.git)
   ```
2. MySQL'de `otel_db` veritabanını oluşturun, sırayla `database/schema.sql` ve `database/seed.sql` dosyalarını çalıştırın.
3. `src/main/resources/` altında `application-local.properties` adlı bir dosya oluşturun.
   Bu dosya şifre içerdiği için `.gitignore` içindedir ve repoya gönderilmez:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/otel_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=KENDI_SIFRENIZ
   ```
   Uygulama şemayı kendisi oluşturmaz, sadece doğrular.
4. IntelliJ IDEA'da projeyi açın, Maven'ı yenileyin ve `OtelApplication` sınıfını çalıştırın.
5. Uygulama ayağa kalktıktan sonra tarayıcıdan erişin:
   - **Web Yönetim Paneli:** `http://localhost:8080`
   - **Swagger API Dokümantasyonu:** `http://localhost:8080/swagger-ui/index.html`
6. Örnek hesaplar (şifre hepsinde `123456`): `admin` (yönetici), `deniz` (resepsiyon), `hakan1` (misafir)

---

## 📁 Proje Yapısı

```
VeriTabaniProje/
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   ├── indeks_test.sql
│   └── schema.png
├── docs/
│   ├── login.png
│   ├── dashboard.png
│   ├── foto.png
│   ├── ana.png
│   ├── resepsiyon.png
│   ├── yonetim.png
│   └── rapor.png
├── postman/
├── odev1/
├── src/main/
│   ├── java/me/otelrezervasyon/
│   │   ├── controller/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   ├── service/
│   │   └── OtelApplication.java
│   └── resources/
│       ├── static/
│       └── application.properties
├── pom.xml
└── README.md
```

---

## 📌 Proje Durumu

- [x] Proje iskeleti (Spring Boot + Maven)
- [x] Veritabanı şeması, trigger'lar ve sentetik örnek veriler (`schema.sql`, `seed.sql`)
- [x] ER diyagramı (`schema.png`)
- [x] Entity sınıfları (12 tablo için JPA eşleştirmeleri ve `ddl-auto=validate`)
- [x] Repository katmanı (12 tablo için `JpaRepository` arayüzleri)
- [x] Oda ve Oda Tipi CRUD servisleri ile `bos_oda_listele` stored procedure REST API uçları
- [x] Misafir, Personel ve Rezervasyon servis/controller uçları
- [x] Konaklama (check-in / `check_out_yap` prosedürü) ve Ödeme servis/controller uçları
- [x] Yardımcı tablo uçları (`SezonFiyati`, `TemizlikKaydi`, `EkHizmet`, `KonaklamaHizmet`)
- [x] Global hata yönetimi (`@RestControllerAdvice` / `GlobalExceptionHandler`)
- [x] Spring Security + JWT kimlik doğrulama, güncellenmiş kayıt formu ve kurumsal koyu temalı arayüz entegrasyonu
- [x] Rol bazlı yetkilendirme (misafir, resepsiyon, yönetici)
- [x] Resepsiyon, yönetim ve rapor ekranları
- [x] Postman koleksiyonu
- [ ] Rapor
- [ ] Tanıtım videosu

---

## 🧩 Güncelleme Kayıtları

- **Veritabanı (SQL):** Temel varlıkları kapsayan `oda`, `musteri` ve `rezervasyon` tabloları DDL şemasına eklendi. (12.11.2026)
- **Backend (Entity):** JPA/Hibernate eşleştirmeleri için `Oda` ve `Musteri` entity sınıfları oluşturuldu. (12.11.2026)
- **Dokümantasyon (ER Diyagramı):** 9 tablolu veritabanı mimarisini ve ilişkilerini gösteren `schema.png` diyagramı `database/` dizinine ve `README.md` dosyasına eklendi. (21.11.2026)
- **Veritabanı (SQL):** Veritabanı şeması yeniden düzenlendi. `OdaTipi`, `SezonFiyati`, `Misafir`, `Kullanici`, `Personel`, `Rezervasyon`, `Konaklama`, `EkHizmet`, `KonaklamaHizmeti`, `Odeme`, `TemizlikKaydi` ve `IslemLog` tabloları oluşturuldu. Foreign Key ilişkileri, veri bütünlüğü kısıtlamaları ve CHECK kontrolleri eklendi. (29.11.2026)
- **Dokümantasyon (ER Diyagramı):** Güncellenen veritabanı şemasına uygun ER diyagramı oluşturuldu ve proje dosyalarına eklendi. (29.11.2026)
- **Veritabanı (SQL):** Rezervasyon tarih çakışma kontrolü ve oda durum güncelleme trigger'ları ile sentetik örnek verileri içeren `seed.sql` dosyası eklendi. (12.12.2026)
- **Backend (Entity & Repository):** Güncel veritabanı şemasındaki 12 tablonun tamamı için JPA Entity sınıfları ve `JpaRepository` arayüzleri oluşturuldu; `ddl-auto=validate` şema doğrulaması ve Swagger UI aktif edildi. (14.12.2026)
- **Backend (Service & Controller):** `OdaTipi` ve `Oda` modülleri için CRUD servisleri ve REST uçları yazıldı; `JdbcTemplate` ile `bos_oda_listele` saklı yordamını çağıran `/api/odalar/bos` endpoint'i eklendi. (14.12.2026)
- **Backend (Service & Controller):** `Misafir`, `Personel` ve `Rezervasyon` modülleri için servis katmanı ve REST API endpoint'leri oluşturuldu; `@ManyToOne(fetch = FetchType.LAZY)` ilişkileri için güvenli JSON dönüşümü sağlandı. (16.12.2026)
- **Backend (Service & Controller):** `Konaklama` modülü ve `check_out_yap` transaction prosedürünü çağıran check-in / check-out uçları ile `Odeme` servis ve REST API endpoint'leri eklendi. (17.12.2026)
- **Backend (Exception Handling):** `GlobalExceptionHandler` (`@RestControllerAdvice`) sınıfı eklenerek veritabanı trigger/kısıtlama hataları ve bulunamadı (`404`) yanıtları standart JSON formatına alındı. (17.12.2026)
- **Frontend & Güvenlik (UI/UX & Dokümantasyon):** Kurumsal koyu temalı web yönetim paneli (`static/`), canlı tablo filtreleme ve metrik kartları entegre edildi. Hibernate proxy serileştirme sorunu (`fail-on-empty-beans=false`) giderildi; `ek_hizmet`, `konaklama`, `odeme` ve `temizlik_kaydi` tabloları sunum için sentetik verilerle dolduruldu ve ekran görüntüleri `README.md` dosyasına eklendi. (20.12.2026)
- **Backend & Dokümantasyon:** Rezervasyon `misafir_id` eşleştirmesi, iptal yetkisi ve oda güncelleme endpoint'leri düzeltildi; `README.md` ve ekran görüntüleri güncellendi. (21.12.2026)
- **Frontend & Backend (Kimlik Doğrulama):** Kayıt (`Üye Ol`) formuna `Ad`, `Soyad`, `TC / Pasaport No`, `Telefon (Opsiyonel)` ve `Doğum Tarihi` alanları eklendi; eski DOM ID (`uye-adsoyad`) kaynaklı `TypeError` hatası giderildi ve kayıt doğrulaması `AuthService` ile senkronize edildi. Giriş/kayıt modalındaki taşma sorunu kaydırılabilir (`overflow-y: auto`) düzenle çözüldü. (23.12.2026)
- **Backend & Frontend:** Rol yetkileri, rapor/view uçları, resepsiyon ve yönetici ekranları eklendi; örnek veri 200 rezervasyona tamamlandı. (22.12.2026)

---

## 👥 Grup Üyeleri

- **ALİHAN BABAYİĞİT** — 455084
- **ENES HOŞ** — 455086
