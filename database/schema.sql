CREATE TABLE oda_tipi (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tip_adi     VARCHAR(50) NOT NULL UNIQUE,
    kapasite    INT NOT NULL,
    aciklama    VARCHAR(255),
    temel_fiyat DECIMAL(10,2) NOT NULL,

    CHECK (kapasite > 0),
    CHECK (temel_fiyat > 0)
    );

CREATE TABLE oda (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    oda_no      VARCHAR(10) NOT NULL UNIQUE,
    kat         INT NOT NULL,
    oda_tipi_id BIGINT NOT NULL,
    durum       VARCHAR(20) NOT NULL DEFAULT 'BOS',

    FOREIGN KEY (oda_tipi_id) REFERENCES oda_tipi(id) ON DELETE RESTRICT,

    CHECK (durum IN ('BOS', 'DOLU', 'TEMIZLENIYOR', 'BAKIMDA'))
);

CREATE TABLE sezon_fiyati (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    oda_tipi_id     BIGINT NOT NULL,
    baslangic       DATE NOT NULL,
    bitis           DATE NOT NULL,
    gecelik_fiyat   DECIMAL (10, 2) NOT NULL,

    FOREIGN KEY (oda_tipi_id) REFERENCES oda_tipi(id) ON DELETE RESTRICT,
    CHECK (baslangic < bitis),
    CHECK (gecelik_fiyat > 0)
);

CREATE TABLE misafir (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    ad       VARCHAR(80) NOT NULL,
    soyad    VARCHAR(80) NOT NULL,
    tc_pasaport_no VARCHAR(20) NOT NULL UNIQUE,
    eposta   VARCHAR(150) UNIQUE,
    telefon  VARCHAR(20),
    dogum_tarihi DATE NOT NULL
);

CREATE TABLE personel (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    ad                  VARCHAR(80) NOT NULL,
    soyad               VARCHAR(80) NOT NULL,
    gorev               VARCHAR(50) NOT NULL,
    telefon             VARCHAR(20),
    ise_giris_tarihi    DATE NOT NULL,

    CHECK (gorev IN('RESEPSIYON', 'KAT_GOREVLISI', 'YONETICI'))
);

CREATE TABLE kullanici (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    kullanici_adi   VARCHAR(50) NOT NULL UNIQUE,
    sifre           VARCHAR(255) NOT NULL,
    rol             VARCHAR(20) NOT NULL,
    misafir_id      BIGINT UNIQUE,
    personel_id     BIGINT UNIQUE,

    FOREIGN KEY (misafir_id) REFERENCES misafir(id),
    FOREIGN KEY (personel_id) REFERENCES personel(id),

    CHECK (rol IN ('MISAFIR', 'RESEPSIYON', 'YONETICI'))
    );

CREATE TABLE islem_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    kullanici_id BIGINT,
    tablo_adi VARCHAR(50) NOT NULL,
    kayit_id BIGINT NOT NULL,
    islem_turu VARCHAR(20) NOT NULL,
    islem_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    eski_deger TEXT,
    yeni_deger TEXT,

    FOREIGN KEY (kullanici_id) REFERENCES kullanici(id) ON DELETE SET NULL,

    CHECK (islem_turu IN ('EKLEME', 'GUNCELLEME', 'SILME'))
);

CREATE TABLE ek_hizmet (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    hizmet_adi   VARCHAR(100) NOT NULL UNIQUE,
    birim_fiyat  DECIMAL(10,2) NOT NULL,

    CHECK (birim_fiyat >= 0)
);

CREATE TABLE rezervasyon (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    misafir_id    BIGINT NOT NULL,
    oda_id        BIGINT NOT NULL,
    giris_tarihi  DATE NOT NULL,
    cikis_tarihi  DATE NOT NULL,
    kisi_sayisi   INT NOT NULL,
    durum         VARCHAR(20) NOT NULL DEFAULT 'BEKLEMEDE',
    olusturma_tarihi DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (misafir_id) REFERENCES misafir(id),
    FOREIGN KEY (oda_id) REFERENCES oda(id),

    CHECK (giris_tarihi < cikis_tarihi),
    CHECK (kisi_sayisi > 0),
    CHECK (durum IN ('BEKLEMEDE', 'ONAYLI', 'IPTAL', 'TAMAMLANDI'))
);

CREATE TABLE konaklama (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    rezervasyon_id      BIGINT NOT NULL UNIQUE,
    personel_id         BIGINT NOT NULL,
    gercek_giris_saati  DATETIME NOT NULL,
    gercek_cikis_saati  DATETIME,
    yetiskin_sayisi     INT NOT NULL DEFAULT 1,
    cocuk_sayisi        INT NOT NULL DEFAULT 0,
    notlar              VARCHAR(255),

    FOREIGN KEY (rezervasyon_id) REFERENCES rezervasyon(id) ON DELETE RESTRICT,
    FOREIGN KEY (personel_id) REFERENCES personel(id) ON DELETE RESTRICT,

    CHECK (yetiskin_sayisi > 0),
    CHECK (cocuk_sayisi >= 0),
    CHECK (gercek_cikis_saati IS NULL OR gercek_cikis_saati > gercek_giris_saati)
);

CREATE TABLE konaklama_hizmet (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    konaklama_id   BIGINT NOT NULL,
    ek_hizmet_id   BIGINT NOT NULL,
    adet           INT NOT NULL DEFAULT 1,
    toplam_tutar   DECIMAL(10,2) NOT NULL,
    islem_tarihi   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,


    FOREIGN KEY (konaklama_id) REFERENCES konaklama(id) ON DELETE RESTRICT,
    FOREIGN KEY (ek_hizmet_id) REFERENCES ek_hizmet(id) ON DELETE RESTRICT,

    CHECK (adet > 0),
    CHECK (toplam_tutar >= 0)
);

CREATE TABLE odeme (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    konaklama_id  BIGINT NOT NULL,
    tutar           DECIMAL(10,2) NOT NULL,
    odeme_turu      VARCHAR(30) NOT NULL,
    odeme_tarihi    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    durum           VARCHAR(20) NOT NULL DEFAULT 'TAMAMLANDI',

    FOREIGN KEY (konaklama_id) REFERENCES konaklama(id) ON DELETE RESTRICT,

    CHECK (tutar > 0),
    CHECK (odeme_turu IN ('NAKIT', 'KART')),
    CHECK (durum IN ('TAMAMLANDI', 'BEKLEMEDE', 'IADE'))
);

CREATE TABLE fatura (
    id             BIGINT AUTO_INCREMENT PRIMARY KEY,
    konaklama_id   BIGINT NOT NULL UNIQUE,
    fatura_no      VARCHAR(30) NOT NULL UNIQUE,
    kesim_tarihi   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    kdv_orani      DECIMAL(5,2) NOT NULL DEFAULT 10.00,
    genel_toplam   DECIMAL(10,2) NOT NULL,

    FOREIGN KEY (konaklama_id) REFERENCES konaklama(id) ON DELETE RESTRICT,

    CHECK (kdv_orani >= 0),
    CHECK (genel_toplam >= 0)
);

CREATE TABLE temizlik_kaydi (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    oda_id          BIGINT NOT NULL,
    personel_id     BIGINT NOT NULL,
    tarih           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    durum           VARCHAR(20) NOT NULL DEFAULT 'TAMAMLANDI',

    FOREIGN KEY (oda_id) REFERENCES oda(id) ON DELETE RESTRICT,
    FOREIGN KEY (personel_id) REFERENCES personel(id) ON DELETE RESTRICT,

    CHECK (durum IN ('BEKLIYOR', 'TEMIZLENIYOR', 'TAMAMLANDI'))
);

DELIMITER //
CREATE TRIGGER rezervasyon_cakisma_kontrol
BEFORE INSERT ON rezervasyon FOR EACH ROW
BEGIN
    DECLARE cakisma_sayisi INT;

    SELECT COUNT(*) INTO cakisma_sayisi FROM rezervasyon WHERE oda_id = NEW.oda_id AND durum <> 'IPTAL' AND NEW.giris_tarihi < cikis_tarihi AND NEW.cikis_tarihi > giris_tarihi;

    IF NEW.durum <> 'IPTAL' AND cakisma_sayisi > 0 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Bu oda belirtilen tarihler arasında zaten rezerve edilmiş.';
    END IF;
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER rezervasyon_cakisma_kontrol_guncelleme
BEFORE UPDATE ON rezervasyon FOR EACH ROW
BEGIN
    DECLARE cakisma_sayisi INT;

    SELECT COUNT(*) INTO cakisma_sayisi FROM rezervasyon WHERE id <> NEW.id AND oda_id = NEW.oda_id AND durum <> 'IPTAL' AND NEW.giris_tarihi < cikis_tarihi AND NEW.cikis_tarihi > giris_tarihi;

    IF NEW.durum <> 'IPTAL' AND cakisma_sayisi > 0 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Bu oda belirtilen tarihler arasında zaten rezerve edilmiş.';
    END IF;
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER oda_durum_kontrol
AFTER INSERT ON konaklama FOR EACH ROW
BEGIN
    UPDATE oda SET durum = 'DOLU' WHERE id = (SELECT oda_id FROM rezervasyon WHERE id = NEW.rezervasyon_id);
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER oda_durum_cikis_kontrol
AFTER UPDATE ON konaklama FOR EACH ROW
BEGIN
    IF OLD.gercek_cikis_saati IS NULL AND NEW.gercek_cikis_saati IS NOT NULL THEN
        UPDATE oda SET durum = 'TEMIZLENIYOR' WHERE id = (SELECT oda_id FROM rezervasyon WHERE id = NEW.rezervasyon_id);
    END IF;
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER oda_temizlik_kontrol
AFTER INSERT ON temizlik_kaydi FOR EACH ROW
BEGIN
    IF NEW.durum = 'TAMAMLANDI' THEN
        UPDATE oda SET durum = 'BOS' WHERE id = NEW.oda_id AND durum = 'TEMIZLENIYOR';
    END IF;
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER konaklama_hizmet_tutar_kontrol
BEFORE INSERT ON konaklama_hizmet FOR EACH ROW
BEGIN
    SET NEW.toplam_tutar = NEW.adet * (SELECT birim_fiyat FROM ek_hizmet WHERE id = NEW.ek_hizmet_id);
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER konaklama_hizmet_tutar_guncelleme
BEFORE UPDATE ON konaklama_hizmet FOR EACH ROW
BEGIN
    IF NEW.adet <> OLD.adet OR NEW.ek_hizmet_id <> OLD.ek_hizmet_id THEN
        SET NEW.toplam_tutar = NEW.adet * (SELECT birim_fiyat FROM ek_hizmet WHERE id = NEW.ek_hizmet_id);
    END IF;
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER rezervasyon_log_ekleme
AFTER INSERT ON rezervasyon FOR EACH ROW
BEGIN
    INSERT INTO islem_log (kullanici_id, tablo_adi, kayit_id, islem_turu, yeni_deger)
    VALUES (@aktif_kullanici_id, 'rezervasyon', NEW.id, 'EKLEME',
            JSON_OBJECT('misafir_id', NEW.misafir_id, 'oda_id', NEW.oda_id, 'giris_tarihi', NEW.giris_tarihi, 'cikis_tarihi', NEW.cikis_tarihi, 'kisi_sayisi', NEW.kisi_sayisi, 'durum', NEW.durum));
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER rezervasyon_log_guncelleme
AFTER UPDATE ON rezervasyon FOR EACH ROW
BEGIN
    INSERT INTO islem_log (kullanici_id, tablo_adi, kayit_id, islem_turu, eski_deger, yeni_deger)
    VALUES (@aktif_kullanici_id, 'rezervasyon', NEW.id, 'GUNCELLEME',
            JSON_OBJECT('misafir_id', OLD.misafir_id, 'oda_id', OLD.oda_id, 'giris_tarihi', OLD.giris_tarihi, 'cikis_tarihi', OLD.cikis_tarihi, 'kisi_sayisi', OLD.kisi_sayisi, 'durum', OLD.durum),
            JSON_OBJECT('misafir_id', NEW.misafir_id, 'oda_id', NEW.oda_id, 'giris_tarihi', NEW.giris_tarihi, 'cikis_tarihi', NEW.cikis_tarihi, 'kisi_sayisi', NEW.kisi_sayisi, 'durum', NEW.durum));
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER rezervasyon_log_silme
AFTER DELETE ON rezervasyon FOR EACH ROW
BEGIN
    INSERT INTO islem_log (kullanici_id, tablo_adi, kayit_id, islem_turu, eski_deger)
    VALUES (@aktif_kullanici_id, 'rezervasyon', OLD.id, 'SILME',
            JSON_OBJECT('misafir_id', OLD.misafir_id, 'oda_id', OLD.oda_id, 'giris_tarihi', OLD.giris_tarihi, 'cikis_tarihi', OLD.cikis_tarihi, 'kisi_sayisi', OLD.kisi_sayisi, 'durum', OLD.durum));
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER odeme_log_ekleme
AFTER INSERT ON odeme FOR EACH ROW
BEGIN
    INSERT INTO islem_log (kullanici_id, tablo_adi, kayit_id, islem_turu, yeni_deger)
    VALUES (@aktif_kullanici_id, 'odeme', NEW.id, 'EKLEME',
            JSON_OBJECT('konaklama_id', NEW.konaklama_id, 'tutar', NEW.tutar, 'odeme_turu', NEW.odeme_turu, 'odeme_tarihi', NEW.odeme_tarihi, 'durum', NEW.durum));
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER odeme_log_guncelleme
AFTER UPDATE ON odeme FOR EACH ROW
BEGIN
    INSERT INTO islem_log (kullanici_id, tablo_adi, kayit_id, islem_turu, eski_deger, yeni_deger)
    VALUES (@aktif_kullanici_id, 'odeme', NEW.id, 'GUNCELLEME',
            JSON_OBJECT('konaklama_id', OLD.konaklama_id, 'tutar', OLD.tutar, 'odeme_turu', OLD.odeme_turu, 'odeme_tarihi', OLD.odeme_tarihi, 'durum', OLD.durum),
            JSON_OBJECT('konaklama_id', NEW.konaklama_id, 'tutar', NEW.tutar, 'odeme_turu', NEW.odeme_turu, 'odeme_tarihi', NEW.odeme_tarihi, 'durum', NEW.durum));
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER odeme_log_silme
AFTER DELETE ON odeme FOR EACH ROW
BEGIN
    INSERT INTO islem_log (kullanici_id, tablo_adi, kayit_id, islem_turu, eski_deger)
    VALUES (@aktif_kullanici_id, 'odeme', OLD.id, 'SILME',
            JSON_OBJECT('konaklama_id', OLD.konaklama_id, 'tutar', OLD.tutar, 'odeme_turu', OLD.odeme_turu, 'odeme_tarihi', OLD.odeme_tarihi, 'durum', OLD.durum));
END //
DELIMITER ;



