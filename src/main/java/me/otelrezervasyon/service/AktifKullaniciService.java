package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Kullanici;
import me.otelrezervasyon.repository.KullaniciRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AktifKullaniciService {

    private final KullaniciRepository kullaniciRepository;
    private final JdbcTemplate jdbcTemplate;

    public AktifKullaniciService(KullaniciRepository kullaniciRepository, JdbcTemplate jdbcTemplate) {
        this.kullaniciRepository = kullaniciRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public Kullanici getir() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return kullaniciRepository.findByKullaniciAdi(auth.getName())
                .orElseThrow(() -> new SecurityException("Oturum bulunamadı."));
    }

    public boolean personelMi() {
        return !"MISAFIR".equals(getir().getRol());
    }

    public void logIcinAyarla() {
        jdbcTemplate.update("SET @aktif_kullanici_id = ?", getir().getId());
    }
}
