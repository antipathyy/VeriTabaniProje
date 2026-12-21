package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Kullanici;
import me.otelrezervasyon.entity.Oda;
import me.otelrezervasyon.entity.Rezervasyon;
import me.otelrezervasyon.repository.KullaniciRepository;
import me.otelrezervasyon.repository.OdaRepository;
import me.otelrezervasyon.repository.RezervasyonRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final KullaniciRepository kullaniciRepository;

    public RezervasyonService(RezervasyonRepository rezervasyonRepository,
                              OdaRepository odaRepository,
                              KullaniciRepository kullaniciRepository) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    @Transactional
    public Rezervasyon iptalEt(Long rezervasyonId, String principalName) {
        Rezervasyon rezervasyon = rezervasyonRepository.findById(rezervasyonId)
                .orElseThrow(() -> new IllegalArgumentException("Rezervasyon bulunamadı."));

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean yetkiliRol = auth != null && auth.getAuthorities().stream()
                .map(a -> a.getAuthority().toUpperCase())
                .anyMatch(r -> r.contains("ADMIN") || r.contains("YONETICI") || r.contains("PERSONEL"));

        Optional<Kullanici> aktifKullanici = kullaniciRepository.findByKullaniciAdi(principalName);

        boolean sahibiMi = false;
        if (aktifKullanici.isPresent()
                && aktifKullanici.get().getMisafir() != null
                && rezervasyon.getMisafir() != null) {
            sahibiMi = aktifKullanici.get().getMisafir().getId()
                    .equals(rezervasyon.getMisafir().getId());
        }

        if (!yetkiliRol && !sahibiMi) {
            throw new SecurityException("Bu rezervasyonu iptal etme yetkiniz yok.");
        }

        try {
            rezervasyon.getClass().getMethod("setDurum", String.class).invoke(rezervasyon, "IPTAL");
        } catch (Exception ignored) {
        }

        Oda oda = rezervasyon.getOda();
        if (oda != null) {
            try {
                oda.getClass().getMethod("setDurum", String.class).invoke(oda, "BOS");
                odaRepository.save(oda);
            } catch (Exception ignored) {
            }
        }

        return rezervasyonRepository.save(rezervasyon);
    }
}
