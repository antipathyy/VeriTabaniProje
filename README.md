# Otel Rezervasyon ve Konaklama Yönetim Sistemi

**Spring Boot ve MySQL ile yazılmış otel yönetim uygulaması.** Boş oda arama, rezervasyon, check-in/check-out, ödeme ve aylık rapor tek yerde.

[![Java 21](https://img.shields.io/badge/Java-21-orange)](pom.xml)
[![Spring Boot 3.5.0](https://img.shields.io/badge/Spring_Boot-3.5.0-brightgreen)](pom.xml)
[![MySQL 8.4](https://img.shields.io/badge/MySQL-8.4-blue)](database/schema.sql)
[![API: Swagger](https://img.shields.io/badge/API-Swagger-85EA2D)](#api)
[![Postman koleksiyonu](https://img.shields.io/badge/Postman-Koleksiyon-FF6C37)](postman/otel-rezervasyon.postman_collection.json)

![Oda arama ekranı](docs/ana.png)

## Genel Bakış

Bu proje, Karadeniz Teknik Üniversitesi Veritabanı Yönetim Sistemleri dersi için hazırlandı. Misafir tarih seçip boş oda bulur ve rezervasyon yapar, resepsiyon giriş çıkışları yürütür, yönetici de odaları, fiyatları ve raporları yönetir.

Oda çakışması, ücret hesabı ve check-out gibi işler veritabanında trigger, prosedür ve transaction ile yapılır.

> **Not:** Projedeki misafir, rezervasyon, konaklama, ödeme ve temizlik kayıtları gerçek kişi veya kurumlarla ilgisi olmayan sentetik verilerdir.

## Belgeler

- **[Veritabanı şeması](database/schema.sql)**: Tablolar, kısıtlamalar, indeksler, trigger'lar, view'lar ve prosedürler
- **[Örnek veri](database/seed.sql)**: Geliştirme ve sunum için sentetik kayıtlar
- **[ER diyagramı](database/schema.png)**: Tablolar ve aralarındaki ilişkiler
- **[İndeks testi](database/indeks_test.sql)**: İndeksli ve indekssiz sorgu karşılaştırması
- **[Postman koleksiyonu](postman/otel-rezervasyon.postman_collection.json)**: Sırayla çalıştırılacak API istekleri
- **[Ödev 1](odev1/README.md)**: Aynı ders için yapılan hastane otomasyonu ödevi

## Özellikler

- **Boş oda arama**: Tarih, oda tipi ve kişi sayısına göre arama, sezon fiyatına göre toplam ücret
- **Çakışma kontrolü**: Aynı oda aynı tarihlerde iki kez rezerve edilemez, istekler aynı anda gelse bile
- **Rezervasyon onayı**: Kart numarası girilmezse rezervasyon `BEKLEMEDE` açılır, resepsiyon onaylar
- **Check-in ve check-out**: Oda durumu kendiliğinden güncellenir, hesap oda ücreti ve ek hizmetlerden çıkarılır
- **Rol bazlı yetki**: Misafir, resepsiyon ve yönetici için ayrı ekranlar ve ayrı API yetkileri
- **Aylık rapor**: Oda tipine göre satılan gece, doluluk oranı ve gelir
- **İşlem geçmişi**: Rezervasyon ve ödeme değişiklikleri trigger ile `islem_log` tablosuna yazılır

## Hızlı Başlangıç

### Gereksinimler

- Java 21
- Maven (IntelliJ IDEA içinde hazır gelir)
- MySQL 8

### Kurulum

**1. Repoyu klonlayın:**

```bash
git clone https://github.com/antipathyy/VeriTabaniProje.git
cd VeriTabaniProje
```

**2. Veritabanını kurun.** Proje klasöründeyken MySQL'e bağlanın:

```bash
mysql -u root -p --default-character-set=utf8mb4
```

Açılan ekranda sırayla çalıştırın:

```sql
CREATE DATABASE otel_db CHARACTER SET utf8mb4;
USE otel_db;
SOURCE database/schema.sql
SOURCE database/seed.sql
```

**3. Bağlantı ayarını yazın.** `src/main/resources/application-local.properties` dosyasını oluşturun. Şifre içerdiği için bu dosya `.gitignore` içindedir.

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/otel_db
spring.datasource.username=root
spring.datasource.password=KENDI_SIFRENIZ
```

**4. Uygulamayı başlatın.** IntelliJ IDEA'da `OtelApplication` sınıfını ya da terminalde şu komutu çalıştırın:

```bash
mvn spring-boot:run
```

Uygulama tabloları kendisi oluşturmaz, sadece şemayı doğrular. Tablolar eksikse açılmaz.

### Kullanım

| Adres | Açıklama |
|---|---|
| `http://localhost:8080` | Web arayüzü |
| `http://localhost:8080/swagger-ui/index.html` | Swagger API dokümantasyonu |

Örnek hesapların hepsinde şifre `123456`:

| Kullanıcı | Rol | Görebildiği bölümler |
|---|---|---|
| `hakan1` | Misafir | Oda arama, kendi rezervasyonları ve konaklamaları |
| `deniz` | Resepsiyon | Oda arama, bugünkü giriş ve çıkışlar, rezervasyonlar, oda durumu |
| `admin` | Yönetici | Resepsiyon ekranları, yönetim, aylık rapor ve işlem geçmişi |

## Ekran Görüntüleri

**Resepsiyon**

![Resepsiyon ekranı](docs/resepsiyon.png)

**Yönetim**

![Yönetim ekranı](docs/yonetim.png)

**Aylık rapor**

![Aylık rapor ekranı](docs/rapor.png)

## Veritabanı

Şemada 14 tablo, 13 trigger, 4 prosedür, 1 fonksiyon, 2 view ve 6 indeks var.

![Otel Rezervasyon Sistemi ER Diyagramı](database/schema.png)

### Tablolar

| Tablo | İçeriği |
|---|---|
| `oda_tipi` | Oda türü, kapasite ve temel fiyat |
| `oda` | Oda numarası, kat ve durum |
| `sezon_fiyati` | Tarih aralığına göre gecelik fiyat |
| `misafir` | Misafir bilgileri |
| `personel` | Personel bilgileri |
| `kullanici` | Giriş hesapları ve roller |
| `rezervasyon` | Rezervasyon tarihleri ve durumu |
| `konaklama` | Gerçekleşen giriş ve çıkışlar |
| `ek_hizmet` | Satılan hizmetler ve fiyatları |
| `konaklama_hizmet` | Konaklamada alınan hizmetler |
| `odeme` | Ödeme tutarı, türü ve durumu |
| `fatura` | Fatura kayıtları |
| `temizlik_kaydi` | Oda temizlik kayıtları |
| `islem_log` | Değişiklik geçmişi |

### Trigger'lar

| Görev | Bağlı olduğu tablo |
|---|---|
| Tarih çakışmasını engelleme | `rezervasyon` |
| Oda durumunu güncelleme | `konaklama`, `temizlik_kaydi` |
| Ek hizmet tutarını hesaplama | `konaklama_hizmet` |
| Ekleme, güncelleme ve silmeyi kaydetme | `rezervasyon`, `odeme` |

### İndeks karşılaştırması

200.000 satırlık test tablosunda bir odanın belli tarihlerdeki rezervasyonları arandı (`EXPLAIN ANALYZE`, MySQL 8.4):

| Durum | Okuma şekli | Süre |
|---|---|---|
| İndekssiz | Tüm tablo tarandı | 30,5 ms |
| İndeksli (`oda_id, giris_tarihi, cikis_tarihi`) | İndeks aralık taraması | 0,05 ms |

## API

Giriş `POST /api/auth/login` ile yapılır. Dönen token sonraki isteklerde `Authorization: Bearer <token>` başlığıyla gönderilir. Tüm uçlar Swagger'da listelenir.

Prosedür ve view kullanan uçlar:

| Uç | Veritabanı nesnesi | Yetki |
|---|---|---|
| `GET /api/odalar/bos` | `bos_oda_listele` | Herkes |
| `GET /api/konaklamalar/{id}/tutar` | `konaklama_tutar_hesapla` | Resepsiyon, yönetici |
| `POST /api/konaklamalar/{id}/check-out` | `check_out_yap` | Resepsiyon, yönetici |
| `GET /api/raporlar/aylik` | `aylik_doluluk_raporu` | Yönetici |
| `GET /api/konaklamalar/bugun` | `bugun_giris_cikis` | Resepsiyon, yönetici |
| `GET /api/odalar/durum-ozeti` | `oda_durum_ozeti` | Resepsiyon, yönetici |

## Proje Yapısı

```text
VeriTabaniProje/
├── database/                 SQL dosyaları ve ER diyagramı
├── docs/                     Ekran görüntüleri
├── odev1/                    Hastane otomasyonu ödevi
├── postman/                  API istekleri
├── src/main/
│   ├── java/me/otelrezervasyon/
│   │   ├── controller/       REST uçları
│   │   ├── service/          İş kuralları
│   │   ├── repository/       Veritabanı erişimi
│   │   ├── entity/           Tablo eşleştirmeleri
│   │   ├── security/         JWT ve yetkiler
│   │   ├── exception/        Hata mesajları
│   │   └── OtelApplication.java
│   └── resources/
│       ├── static/           Web arayüzü
│       └── application.properties
└── pom.xml
```

### Kullanılan teknolojiler

| Katman | Teknoloji |
|---|---|
| Veritabanı | MySQL |
| Backend | Java 21, Spring Boot 3.5.0 |
| Veri erişimi | Spring Data JPA (Hibernate), JdbcTemplate |
| Güvenlik | Spring Security, JWT, BCrypt |
| Arayüz | HTML, CSS, JavaScript |
| Dokümantasyon | springdoc-openapi (Swagger UI) |

## Proje Durumu

Veritabanı, backend, web arayüzü ve Postman koleksiyonu tamamlandı. Kalanlar:

- [ ] Rapor
- [ ] Tanıtım videosu

## Güncelleme Kayıtları

<details>
<summary>Tüm kayıtları göster</summary>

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

</details>

## Grup Üyeleri

| Ad Soyad | Öğrenci No |
|---|---|
| Alihan Babayiğit | 455084 |
| Enes Hoş | 455086 |
