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
    CHECK (gercek_cikis_saati IS NULL OR gercek_cikis_saati >= gercek_giris_saati)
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

CREATE INDEX idx_rezervasyon_oda_tarih ON rezervasyon (oda_id, giris_tarihi, cikis_tarihi);
CREATE INDEX idx_rezervasyon_giris ON rezervasyon (giris_tarihi);
CREATE INDEX idx_rezervasyon_cikis ON rezervasyon (cikis_tarihi);
CREATE INDEX idx_sezon_fiyati_tip_tarih ON sezon_fiyati (oda_tipi_id, baslangic, bitis);
CREATE INDEX idx_odeme_tarih ON odeme (odeme_tarihi);
CREATE INDEX idx_temizlik_oda_tarih ON temizlik_kaydi (oda_id, tarih);



DELIMITER //
CREATE TRIGGER rezervasyon_cakisma_kontrol
BEFORE INSERT ON rezervasyon FOR EACH ROW
BEGIN
    DECLARE cakisma_sayisi INT;

    SELECT COUNT(*) INTO cakisma_sayisi FROM rezervasyon WHERE oda_id = NEW.oda_id AND durum <> 'IPTAL' AND NEW.giris_tarihi < cikis_tarihi AND NEW.cikis_tarihi > giris_tarihi FOR SHARE;

    IF NEW.durum <> 'IPTAL' AND cakisma_sayisi > 0 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Bu oda belirtilen tarihler arasında zaten rezerve edilmiş.';
    END IF;
END //
DELIMITER ;



DELIMITER //
CREATE TRIGGER rezervasyon_cakisma_kontrol_guncelleme
BEFORE UPDATE ON rezervasyon FOR EACH ROW
BEGIN
    DECLARE cakisma_sayisi INT;

    SELECT COUNT(*) INTO cakisma_sayisi FROM rezervasyon WHERE id <> NEW.id AND oda_id = NEW.oda_id AND durum <> 'IPTAL' AND NEW.giris_tarihi < cikis_tarihi AND NEW.cikis_tarihi > giris_tarihi FOR SHARE;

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



CREATE VIEW bugun_giris_cikis AS
SELECT 'GIRIS' AS hareket, r.id AS rezervasyon_id, k.id AS konaklama_id, m.ad, m.soyad, m.telefon, o.oda_no, ot.tip_adi, r.giris_tarihi, r.cikis_tarihi, r.kisi_sayisi, r.durum, k.gercek_giris_saati, k.gercek_cikis_saati
FROM rezervasyon r
JOIN misafir m ON m.id = r.misafir_id
JOIN oda o ON o.id = r.oda_id
JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
LEFT JOIN konaklama k ON k.rezervasyon_id = r.id
WHERE r.giris_tarihi = CURDATE() AND r.durum <> 'IPTAL'
UNION ALL
SELECT 'CIKIS' AS hareket, r.id AS rezervasyon_id, k.id AS konaklama_id, m.ad, m.soyad, m.telefon, o.oda_no, ot.tip_adi, r.giris_tarihi, r.cikis_tarihi, r.kisi_sayisi, r.durum, k.gercek_giris_saati, k.gercek_cikis_saati
FROM rezervasyon r
JOIN misafir m ON m.id = r.misafir_id
JOIN oda o ON o.id = r.oda_id
JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
LEFT JOIN konaklama k ON k.rezervasyon_id = r.id
WHERE r.cikis_tarihi = CURDATE() AND r.durum <> 'IPTAL';



CREATE VIEW oda_durum_ozeti AS
SELECT o.id AS oda_id, o.oda_no, o.kat, ot.tip_adi, o.durum, t.son_temizlik_tarihi
FROM oda o
JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
LEFT JOIN (SELECT oda_id, MAX(tarih) AS son_temizlik_tarihi FROM temizlik_kaydi WHERE durum = 'TAMAMLANDI' GROUP BY oda_id) t ON t.oda_id = o.id;



DELIMITER //
CREATE FUNCTION oda_ucreti_hesapla(p_oda_tipi_id BIGINT, p_giris DATE, p_cikis DATE)
RETURNS DECIMAL(12,2)
READS SQL DATA
BEGIN
    DECLARE v_tarih DATE DEFAULT p_giris;
    DECLARE v_gecelik DECIMAL(10,2);
    DECLARE v_toplam DECIMAL(12,2) DEFAULT 0;

    WHILE v_tarih < p_cikis DO
        SELECT COALESCE(
            (SELECT gecelik_fiyat FROM sezon_fiyati WHERE oda_tipi_id = p_oda_tipi_id AND v_tarih BETWEEN baslangic AND bitis ORDER BY baslangic DESC LIMIT 1),
            (SELECT temel_fiyat FROM oda_tipi WHERE id = p_oda_tipi_id)
        ) INTO v_gecelik;

        SET v_toplam = v_toplam + v_gecelik;
        SET v_tarih = DATE_ADD(v_tarih, INTERVAL 1 DAY);
    END WHILE;

    RETURN v_toplam;
END //
DELIMITER ;



DELIMITER //
CREATE PROCEDURE bos_oda_listele(IN p_giris DATE, IN p_cikis DATE, IN p_oda_tipi_id BIGINT)
BEGIN
    IF p_giris >= p_cikis THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Giriş tarihi çıkış tarihinden önce olmalıdır.';
    END IF;

    SELECT o.id AS oda_id, o.oda_no, o.kat, ot.tip_adi, ot.kapasite, o.durum, oda_ucreti_hesapla(ot.id, p_giris, p_cikis) AS toplam_ucret
    FROM oda o
    JOIN oda_tipi ot ON ot.id = o.oda_tipi_id
    WHERE (p_oda_tipi_id IS NULL OR o.oda_tipi_id = p_oda_tipi_id)
      AND o.durum <> 'BAKIMDA'
      AND NOT EXISTS (SELECT 1 FROM rezervasyon r WHERE r.oda_id = o.id AND r.durum <> 'IPTAL' AND p_giris < r.cikis_tarihi AND p_cikis > r.giris_tarihi)
    ORDER BY o.oda_no;
END //
DELIMITER ;



DELIMITER //
CREATE PROCEDURE konaklama_tutar_hesapla(IN p_konaklama_id BIGINT, OUT p_oda_tutari DECIMAL(12,2), OUT p_hizmet_tutari DECIMAL(12,2), OUT p_toplam_tutar DECIMAL(12,2))
BEGIN
    DECLARE v_oda_tipi_id BIGINT;
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;

    SELECT o.oda_tipi_id, r.giris_tarihi, r.cikis_tarihi INTO v_oda_tipi_id, v_giris, v_cikis
    FROM konaklama k
    JOIN rezervasyon r ON r.id = k.rezervasyon_id
    JOIN oda o ON o.id = r.oda_id
    WHERE k.id = p_konaklama_id;

    IF v_oda_tipi_id IS NULL THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Konaklama bulunamadı.';
    END IF;

    SET p_oda_tutari = oda_ucreti_hesapla(v_oda_tipi_id, v_giris, v_cikis);

    SELECT COALESCE(SUM(toplam_tutar), 0) INTO p_hizmet_tutari FROM konaklama_hizmet WHERE konaklama_id = p_konaklama_id;

    SET p_toplam_tutar = p_oda_tutari + p_hizmet_tutari;
END //
DELIMITER ;



DELIMITER //
CREATE PROCEDURE aylik_doluluk_raporu(IN p_yil INT, IN p_ay INT)
BEGIN
    DECLARE v_ay_basi DATE;
    DECLARE v_ay_sonu DATE;
    DECLARE v_gun_sayisi INT;

    IF p_ay NOT BETWEEN 1 AND 12 THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ay değeri 1 ile 12 arasında olmalıdır.';
    END IF;

    SET v_ay_basi = MAKEDATE(p_yil, 1) + INTERVAL (p_ay - 1) MONTH;
    SET v_ay_sonu = v_ay_basi + INTERVAL 1 MONTH;
    SET v_gun_sayisi = DATEDIFF(v_ay_sonu, v_ay_basi);

    WITH tip_ozet AS (
        SELECT ot.tip_adi,
               COALESCE(od.oda_sayisi, 0) AS oda_sayisi,
               COALESCE(g.satilan_gece, 0) AS satilan_gece,
               COALESCE(gl.gelir, 0) AS gelir
        FROM oda_tipi ot
        LEFT JOIN (SELECT oda_tipi_id, COUNT(*) AS oda_sayisi FROM oda GROUP BY oda_tipi_id) od ON od.oda_tipi_id = ot.id
        LEFT JOIN (SELECT o.oda_tipi_id, SUM(DATEDIFF(LEAST(r.cikis_tarihi, v_ay_sonu), GREATEST(r.giris_tarihi, v_ay_basi))) AS satilan_gece
                   FROM rezervasyon r
                   JOIN oda o ON o.id = r.oda_id
                   WHERE r.durum IN ('ONAYLI', 'TAMAMLANDI') AND r.giris_tarihi < v_ay_sonu AND r.cikis_tarihi > v_ay_basi
                   GROUP BY o.oda_tipi_id) g ON g.oda_tipi_id = ot.id
        LEFT JOIN (SELECT o.oda_tipi_id, SUM(op.tutar) AS gelir
                   FROM odeme op
                   JOIN konaklama k ON k.id = op.konaklama_id
                   JOIN rezervasyon r ON r.id = k.rezervasyon_id
                   JOIN oda o ON o.id = r.oda_id
                   WHERE op.durum = 'TAMAMLANDI' AND op.odeme_tarihi >= v_ay_basi AND op.odeme_tarihi < v_ay_sonu
                   GROUP BY o.oda_tipi_id) gl ON gl.oda_tipi_id = ot.id
    )
    SELECT tip_adi, oda_sayisi, satilan_gece, ROUND(satilan_gece * 100 / NULLIF(oda_sayisi * v_gun_sayisi, 0), 2) AS doluluk_orani, gelir
    FROM tip_ozet
    UNION ALL
    SELECT 'TOPLAM', SUM(oda_sayisi), SUM(satilan_gece), ROUND(SUM(satilan_gece) * 100 / NULLIF(SUM(oda_sayisi) * v_gun_sayisi, 0), 2), SUM(gelir)
    FROM tip_ozet;
END //
DELIMITER ;



DELIMITER //
CREATE PROCEDURE check_out_yap(IN p_konaklama_id BIGINT, IN p_odeme_turu VARCHAR(30))
BEGIN
    DECLARE v_rezervasyon_id BIGINT;
    DECLARE v_cikis_saati DATETIME;
    DECLARE v_oda_tutari DECIMAL(12,2);
    DECLARE v_hizmet_tutari DECIMAL(12,2);
    DECLARE v_toplam_tutar DECIMAL(12,2);
    DECLARE v_odenen DECIMAL(12,2);
    DECLARE v_kalan DECIMAL(12,2);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rezervasyon_id, gercek_cikis_saati INTO v_rezervasyon_id, v_cikis_saati FROM konaklama WHERE id = p_konaklama_id FOR UPDATE;

    IF v_rezervasyon_id IS NULL THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Konaklama bulunamadı.';
    END IF;

    IF v_cikis_saati IS NOT NULL THEN SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Bu konaklama için çıkış işlemi zaten yapılmış.';
    END IF;

    CALL konaklama_tutar_hesapla(p_konaklama_id, v_oda_tutari, v_hizmet_tutari, v_toplam_tutar);

    SELECT COALESCE(SUM(tutar), 0) INTO v_odenen FROM odeme WHERE konaklama_id = p_konaklama_id AND durum = 'TAMAMLANDI';

    SET v_kalan = v_toplam_tutar - v_odenen;

    UPDATE konaklama SET gercek_cikis_saati = NOW() WHERE id = p_konaklama_id;

    IF v_kalan > 0 THEN
        INSERT INTO odeme (konaklama_id, tutar, odeme_turu) VALUES (p_konaklama_id, v_kalan, p_odeme_turu);
    END IF;

    UPDATE rezervasyon SET durum = 'TAMAMLANDI' WHERE id = v_rezervasyon_id;

    COMMIT;

    SELECT p_konaklama_id AS konaklama_id, v_oda_tutari AS oda_tutari, v_hizmet_tutari AS hizmet_tutari, v_toplam_tutar AS toplam_tutar, v_odenen AS onceden_odenen, GREATEST(v_kalan, 0) AS alinan_odeme;
END //
DELIMITER ;
