# 🏨 Otel Rezervasyon ve Konaklama Yönetim Sistemi

Bu proje, Karadeniz Teknik Üniversitesi Veritabanı Yönetim Sistemleri dersi için hazırlanmıştır. Temel amacı; otel odalarını, misafir bilgilerini ve rezervasyonları kolayca yönetmeyi sağlayan bir sistem sunmaktır.

---

## 🎯 Proje Hakkında

Sistem üzerinden oda bilgileri, misafir kayıtları ve rezervasyon işlemlerinin yönetilmesi hedeflenmektedir. Projenin backend kısmı Spring Boot ile, veritabanı işlemleri ise MySQL ile gerçekleştirilecektir.

---

## 🛠️ Kullanılan Teknolojiler

- **Veritabanı:** MySQL 8.0
- **Backend:** Java 21 & Spring Boot 3.5.0
- **API & Dokümantasyon:** Spring Web, SpringDoc OpenAPI (Swagger UI)
- **Veritabanı İşlemleri:** Spring Data JPA & JdbcTemplate (Stored Procedure çağrıları)
- **Güvenlik:** Spring Security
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
- `Odeme` — Ödeme kayıtları
- `TemizlikKaydi` — Oda temizlik ve bakım kayıtları


### 📐 SQL Dosyaları

Veritabanı yapısı, örnek veriler ve diyagram `database/` klasöründe bulunmaktadır.

- `schema.sql` — Tablo oluşturma komutları (DDL), trigger'lar ve saklı yordamlar
- `seed.sql` — Test ve geliştirme ortamı için örnek kayıtlar
- `schema.png` — Veritabanı ER diyagramı

![Otel Rezervasyon Sistemi ER Diyagramı](database/schema.png)

---

## 🚀 Kurulum

**Gereksinimler:** Java 21, Maven, MySQL

1. Repoyu klonlayın:
   ```bash
   git clone [https://github.com/antipathyy/VeriTabaniProje.git](https://github.com/antipathyy/VeriTabaniProje.git)
   ```
2. Bilgisayarınızda MySQL'in kurulu ve çalışır durumda olduğundan emin olun.
3. `src/main/resources/` altında `application-local.properties` adlı bir dosya oluşturun.
   Bu dosya şifre içerdiği için `.gitignore` içindedir ve repoya gönderilmez:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/otel_db?createDatabaseIfNotExist=true
   spring.datasource.username=root
   spring.datasource.password=KENDI_SIFRENIZ
   ```
4. IntelliJ IDEA'da projeyi açın, Maven'ı yenileyin ve `OtelApplication` sınıfını çalıştırın.
5. Uygulama ayağa kalktıktan sonra REST API uçlarını test etmek için tarayıcıdan Swagger UI arayüzünü açın:
   ```
   http://localhost:8080/swagger-ui/index.html
   ```

---

## 📁 Proje Yapısı

```
VeriTabaniProje/
├── database/
│   ├── schema.sql
│   ├── seed.sql
│   └── schema.png
├── odev1/
├── src/main/
│   ├── java/me/otelrezervasyon/
│   │   ├── controller/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── service/
│   │   └── OtelApplication.java
│   └── resources/
│       └── application.properties
├── pom.xml
└── README.md
```

---

## 📌 Proje Durumu

- [x] Proje iskeleti (Spring Boot + Maven)
- [x] Veritabanı şeması, trigger'lar ve örnek veriler (`schema.sql`, `seed.sql`)
- [x] ER diyagramı (`schema.png`)
- [x] Entity sınıfları (12 tablo için JPA eşleştirmeleri ve `ddl-auto=validate`)
- [x] Repository katmanı (12 tablo için `JpaRepository` arayüzleri)
- [x] Oda ve Oda Tipi CRUD servisleri ile `bos_oda_listele` stored procedure REST API uçları
- [x] Misafir, Personel ve Rezervasyon servis/controller uçları
- [x] Konaklama (check-in / `check_out_yap` prosedürü) ve Ödeme servis/controller uçları
- [x] Global hata yönetimi (`@RestControllerAdvice` / `GlobalExceptionHandler`)
- [ ] Yardımcı tablo uçları (`EkHizmet`, `SezonFiyati` vb.)
- [ ] Spring Security + JWT kimlik doğrulama ve arayüz entegrasyonu

---

## 🧩 Güncelleme Kayıtları

- **Veritabanı (SQL):** Temel varlıkları kapsayan `oda`, `musteri` ve `rezervasyon` tabloları DDL şemasına eklendi. (12.11.2026)
- **Backend (Entity):** JPA/Hibernate eşleştirmeleri için `Oda` ve `Musteri` entity sınıfları oluşturuldu. (12.11.2026)
- **Dokümantasyon (ER Diyagramı):** 9 tablolu veritabanı mimarisini ve ilişkilerini gösteren `schema.png` diyagramı `database/` dizinine ve `README.md` dosyasına eklendi. (21.11.2026)
- **Veritabanı (SQL):** Veritabanı şeması yeniden düzenlendi. `OdaTipi`, `SezonFiyati`, `Misafir`, `Kullanici`, `Personel`, `Rezervasyon`, `Konaklama`, `EkHizmet`, `KonaklamaHizmeti`, `Odeme`, `TemizlikKaydi` ve `IslemLog` tabloları oluşturuldu. Foreign Key ilişkileri, veri bütünlüğü kısıtlamaları ve CHECK kontrolleri eklendi. (29.11.2026)
- **Dokümantasyon (ER Diyagramı):** Güncellenen veritabanı şemasına uygun ER diyagramı oluşturuldu ve proje dosyalarına eklendi. (29.11.2026)
- **Veritabanı (SQL):** Rezervasyon tarih çakışma kontrolü ve oda durum güncelleme trigger'ları ile örnek verileri içeren `seed.sql` dosyası eklendi. (12.12.2026)
- **Backend (Entity & Repository):** Güncel veritabanı şemasındaki 12 tablonun tamamı için JPA Entity sınıfları ve `JpaRepository` arayüzleri oluşturuldu; `ddl-auto=validate` şema doğrulaması ve Swagger UI aktif edildi. (14.12.2026)
- **Backend (Service & Controller):** `OdaTipi` ve `Oda` modülleri için CRUD servisleri ve REST uçları yazıldı; `JdbcTemplate` ile `bos_oda_listele` saklı yordamını çağıran `/api/odalar/bos` endpoint'i eklendi. (14.12.2026)
- **Backend (Service & Controller):** `Misafir`, `Personel` ve `Rezervasyon` modülleri için servis katmanı ve REST API endpoint'leri oluşturuldu; `@ManyToOne(fetch = FetchType.LAZY)` ilişkileri için güvenli JSON dönüşümü sağlandı. (16.12.2026)
- **Backend (Service & Controller):** `Konaklama` modülü ve `check_out_yap` transaction prosedürünü çağıran check-in / check-out uçları ile `Odeme` servis ve REST API endpoint'leri eklendi. (17.12.2026)
- **Backend (Exception Handling):** `GlobalExceptionHandler` (`@RestControllerAdvice`) sınıfı eklenerek veritabanı trigger/kısıtlama hataları ve bulunamadı (`404`) yanıtları standart JSON formatına alındı. (17.12.2026)

---

## 👥 Grup Üyeleri

- **ALİHAN BABAYİĞİT** — 455084
- **ENES HOŞ** — 455086
