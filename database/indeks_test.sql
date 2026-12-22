SET SESSION cte_max_recursion_depth = 200000;

DROP TABLE IF EXISTS rezervasyon_indeksli;
DROP TABLE IF EXISTS rezervasyon_indekssiz;

CREATE TABLE rezervasyon_indekssiz (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    oda_id       BIGINT NOT NULL,
    giris_tarihi DATE NOT NULL,
    cikis_tarihi DATE NOT NULL,
    durum        VARCHAR(20) NOT NULL
);

INSERT INTO rezervasyon_indekssiz (oda_id, giris_tarihi, cikis_tarihi, durum)
WITH RECURSIVE sayilar AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM sayilar WHERE n < 200000
)
SELECT 1 + MOD(n, 500), '2020-01-01' + INTERVAL MOD(n * 7 + FLOOR(n / 500), 2500) DAY, '2020-01-01' + INTERVAL MOD(n * 7 + FLOOR(n / 500), 2500) + 3 DAY, 'ONAYLI'
FROM sayilar;

CREATE TABLE rezervasyon_indeksli LIKE rezervasyon_indekssiz;
CREATE INDEX idx_test_oda_tarih ON rezervasyon_indeksli (oda_id, giris_tarihi, cikis_tarihi);
INSERT INTO rezervasyon_indeksli SELECT * FROM rezervasyon_indekssiz;

ANALYZE TABLE rezervasyon_indekssiz, rezervasyon_indeksli;

EXPLAIN ANALYZE
SELECT * FROM rezervasyon_indekssiz WHERE oda_id = 42 AND giris_tarihi < '2024-07-01' AND cikis_tarihi > '2024-06-01';

EXPLAIN ANALYZE
SELECT * FROM rezervasyon_indeksli WHERE oda_id = 42 AND giris_tarihi < '2024-07-01' AND cikis_tarihi > '2024-06-01';

DROP TABLE rezervasyon_indeksli;
DROP TABLE rezervasyon_indekssiz;
