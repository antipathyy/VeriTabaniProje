package me.otelrezervasyon.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class RaporService {

    private final JdbcTemplate jdbcTemplate;

    public RaporService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Map<String, Object>> aylikDoluluk(int yil, int ay) {
        return jdbcTemplate.queryForList("CALL aylik_doluluk_raporu(?, ?)", yil, ay);
    }

    public List<Map<String, Object>> islemLog() {
        return jdbcTemplate.queryForList("""
                SELECT l.id, l.islem_tarihi, k.kullanici_adi, l.tablo_adi, l.kayit_id, l.islem_turu, l.eski_deger, l.yeni_deger
                FROM islem_log l
                LEFT JOIN kullanici k ON k.id = l.kullanici_id
                ORDER BY l.id DESC LIMIT 100
                """);
    }
}
