package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Misafir;
import me.otelrezervasyon.entity.Oda;
import me.otelrezervasyon.entity.Rezervasyon;
import me.otelrezervasyon.repository.MisafirRepository;
import me.otelrezervasyon.repository.OdaRepository;
import me.otelrezervasyon.repository.RezervasyonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final MisafirRepository misafirRepository;
    private final OdaRepository odaRepository;

    public RezervasyonService(RezervasyonRepository rezervasyonRepository,
                              MisafirRepository misafirRepository,
                              OdaRepository odaRepository) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.misafirRepository = misafirRepository;
        this.odaRepository = odaRepository;
    }

    @Transactional(readOnly = true)
    public List<Rezervasyon> tumunuGetir() {
        List<Rezervasyon> liste = rezervasyonRepository.findAll();
        // LAZY alanların JSON dönüşümünde hata vermemesi için başlatıyoruz
        liste.forEach(r -> {
            r.getMisafir().getAd();
            r.getOda().getOdaNo();
        });
        return liste;
    }

    @Transactional(readOnly = true)
    public Rezervasyon idIleGetir(Long id) {
        Rezervasyon r = rezervasyonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rezervasyon bulunamadı: " + id));
        r.getMisafir().getAd();
        r.getOda().getOdaNo();
        return r;
    }

    @Transactional
    public Rezervasyon olustur(Long misafirId, Long odaId, Rezervasyon rezervasyon) {
        Misafir misafir = misafirRepository.findById(misafirId)
                .orElseThrow(() -> new RuntimeException("Misafir bulunamadı: " + misafirId));
        Oda oda = odaRepository.findById(odaId)
                .orElseThrow(() -> new RuntimeException("Oda bulunamadı: " + odaId));

        rezervasyon.setMisafir(misafir);
        rezervasyon.setOda(oda);
        if (rezervasyon.getDurum() == null || rezervasyon.getDurum().isBlank()) {
            rezervasyon.setDurum("BEKLEMEDE");
        }
        if (rezervasyon.getOlusturmaTarihi() == null) {
            rezervasyon.setOlusturmaTarihi(LocalDateTime.now());
        }

        return rezervasyonRepository.save(rezervasyon);
    }

    @Transactional
    public Rezervasyon durumGuncelle(Long id, String yeniDurum) {
        Rezervasyon mevcut = idIleGetir(id);
        mevcut.setDurum(yeniDurum);
        return rezervasyonRepository.save(mevcut);
    }

    @Transactional
    public void sil(Long id) {
        Rezervasyon mevcut = idIleGetir(id);
        rezervasyonRepository.delete(mevcut);
    }
}
