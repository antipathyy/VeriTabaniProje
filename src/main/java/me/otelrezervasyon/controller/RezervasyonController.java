package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Kullanici;
import me.otelrezervasyon.entity.Oda;
import me.otelrezervasyon.entity.Rezervasyon;
import me.otelrezervasyon.repository.KullaniciRepository;
import me.otelrezervasyon.repository.OdaRepository;
import me.otelrezervasyon.repository.RezervasyonRepository;
import me.otelrezervasyon.service.RezervasyonService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rezervasyonlar")
public class RezervasyonController {

    private final RezervasyonService rezervasyonService;
    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final KullaniciRepository kullaniciRepository;

    public RezervasyonController(RezervasyonService rezervasyonService,
                                 RezervasyonRepository rezervasyonRepository,
                                 OdaRepository odaRepository,
                                 KullaniciRepository kullaniciRepository) {
        this.rezervasyonService = rezervasyonService;
        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    public record RezervasyonIstek(
            Long odaId,
            LocalDate girisTarihi,
            LocalDate cikisTarihi,
            Integer kisiSayisi,
            String kartNo
    ) {}

    @GetMapping("/benim")
    public ResponseEntity<?> benimRezervasyonlarim(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equalsIgnoreCase(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mesaj", "Oturum bulunamadı."));
        }

        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(authentication.getName())
                .orElse(null);
        if (kullanici == null || kullanici.getMisafir() == null) {
            return ResponseEntity.ok(List.of());
        }

        Long aktifMisafirId = kullanici.getMisafir().getId();
        List<Rezervasyon> kendisininki = rezervasyonRepository.findAll().stream()
                .filter(r -> r.getMisafir() != null && aktifMisafirId.equals(r.getMisafir().getId()))
                .toList();

        return ResponseEntity.ok(kendisininki);
    }

    @PostMapping
    public ResponseEntity<?> rezervasyonOlustur(@RequestBody RezervasyonIstek istek,
                                                Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equalsIgnoreCase(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mesaj", "Oturum bulunamadı."));
        }

        if (istek == null || istek.odaId() == null || istek.girisTarihi() == null || istek.cikisTarihi() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mesaj", "Oda ve tarih bilgileri zorunludur."));
        }

        if (!istek.cikisTarihi().isAfter(istek.girisTarihi())) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mesaj", "Çıkış tarihi giriş tarihinden sonra olmalıdır."));
        }

        Oda oda = odaRepository.findById(istek.odaId()).orElse(null);
        if (oda == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("mesaj", "Oda bulunamadı."));
        }

        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(authentication.getName())
                .orElse(null);
        if (kullanici == null || kullanici.getMisafir() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mesaj", "Bu kullanıcıya bağlı bir misafir kaydı bulunamadı."));
        }

        Rezervasyon rez = new Rezervasyon();
        rez.setOda(oda);
        rez.setMisafir(kullanici.getMisafir());
        rez.setGirisTarihi(istek.girisTarihi());
        rez.setCikisTarihi(istek.cikisTarihi());
        rez.setKisiSayisi(istek.kisiSayisi() != null ? istek.kisiSayisi() : 1);

        try {
            rez.getClass().getMethod("setOlusturmaTarihi", LocalDateTime.class)
                    .invoke(rez, LocalDateTime.now());
        } catch (Exception ignored) {
        }

        String kartTemiz = istek.kartNo() != null ? istek.kartNo().replaceAll("\\s+", "") : "";
        String durum = kartTemiz.matches("\\d{16}") ? "ONAYLI" : "BEKLEMEDE";
        try {
            rez.getClass().getMethod("setDurum", String.class).invoke(rez, durum);
        } catch (Exception ignored) {
        }

        Rezervasyon kaydedilen = rezervasyonRepository.save(rez);
        return ResponseEntity.status(HttpStatus.CREATED).body(kaydedilen);
    }

    @PatchMapping("/{id}/iptal")
    public ResponseEntity<?> rezervasyonIptalPatch(@PathVariable Long id, Authentication authentication) {
        return iptalIsle(id, authentication);
    }

    @PutMapping("/{id}/iptal")
    public ResponseEntity<?> rezervasyonIptalPut(@PathVariable Long id, Authentication authentication) {
        return iptalIsle(id, authentication);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> rezervasyonSil(@PathVariable Long id, Authentication authentication) {
        return iptalIsle(id, authentication);
    }

    private ResponseEntity<?> iptalIsle(Long id, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equalsIgnoreCase(authentication.getName())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("mesaj", "Oturum bulunamadı."));
        }

        try {
            Rezervasyon guncel = rezervasyonService.iptalEt(id, authentication.getName());
            return ResponseEntity.ok(guncel);
        } catch (SecurityException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("mesaj", ex.getMessage() != null ? ex.getMessage() : "Bu rezervasyonu iptal yetkiniz yok."));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest()
                    .body(Map.of("mesaj", ex.getMessage() != null ? ex.getMessage() : "İptal işlemi yapılamadı."));
        }
    }
}
