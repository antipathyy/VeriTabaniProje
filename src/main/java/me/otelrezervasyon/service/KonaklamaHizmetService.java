package me.otelrezervasyon.service;

import jakarta.persistence.EntityManager;
import me.otelrezervasyon.entity.EkHizmet;
import me.otelrezervasyon.entity.Konaklama;
import me.otelrezervasyon.entity.KonaklamaHizmet;
import me.otelrezervasyon.repository.EkHizmetRepository;
import me.otelrezervasyon.repository.KonaklamaHizmetRepository;
import me.otelrezervasyon.repository.KonaklamaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class KonaklamaHizmetService {

    private final KonaklamaHizmetRepository konaklamaHizmetRepository;
    private final KonaklamaRepository konaklamaRepository;
    private final EkHizmetRepository ekHizmetRepository;
    private final EntityManager entityManager;

    public KonaklamaHizmetService(KonaklamaHizmetRepository konaklamaHizmetRepository,
                                  KonaklamaRepository konaklamaRepository,
                                  EkHizmetRepository ekHizmetRepository,
                                  EntityManager entityManager) {
        this.konaklamaHizmetRepository = konaklamaHizmetRepository;
        this.konaklamaRepository = konaklamaRepository;
        this.ekHizmetRepository = ekHizmetRepository;
        this.entityManager = entityManager;
    }

    public List<KonaklamaHizmet> tumunuGetir(Long konaklamaId) {
        return konaklamaId == null
                ? konaklamaHizmetRepository.findAll()
                : konaklamaHizmetRepository.findByKonaklamaId(konaklamaId);
    }

    public KonaklamaHizmet idIleGetir(Long id) {
        return konaklamaHizmetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Konaklama hizmet kaydı bulunamadı: " + id));
    }

    @Transactional
    public KonaklamaHizmet ekle(KonaklamaHizmet konaklamaHizmet) {
        if (konaklamaHizmet.getKonaklama() == null || konaklamaHizmet.getKonaklama().getId() == null
                || konaklamaHizmet.getEkHizmet() == null || konaklamaHizmet.getEkHizmet().getId() == null) {
            throw new IllegalArgumentException("Konaklama ve ek hizmet seçilmelidir.");
        }
        Konaklama konaklama = konaklamaRepository.findById(konaklamaHizmet.getKonaklama().getId())
                .orElseThrow(() -> new RuntimeException("Konaklama bulunamadı."));
        EkHizmet ekHizmet = ekHizmetRepository.findById(konaklamaHizmet.getEkHizmet().getId())
                .orElseThrow(() -> new RuntimeException("Ek hizmet bulunamadı."));
        cikisKontrol(konaklama);

        konaklamaHizmet.setKonaklama(konaklama);
        konaklamaHizmet.setEkHizmet(ekHizmet);
        konaklamaHizmet.setToplamTutar(BigDecimal.ZERO);
        KonaklamaHizmet kaydedilen = konaklamaHizmetRepository.saveAndFlush(konaklamaHizmet);
        entityManager.refresh(kaydedilen);
        return kaydedilen;
    }

    @Transactional
    public void sil(Long id) {
        KonaklamaHizmet mevcut = idIleGetir(id);
        cikisKontrol(mevcut.getKonaklama());
        konaklamaHizmetRepository.delete(mevcut);
    }

    private void cikisKontrol(Konaklama konaklama) {
        if (konaklama.getGercekCikisSaati() != null) {
            throw new IllegalStateException("Çıkışı yapılmış konaklamanın hizmetleri değiştirilemez.");
        }
    }
}
