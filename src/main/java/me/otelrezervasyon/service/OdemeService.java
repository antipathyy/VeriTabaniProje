package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Konaklama;
import me.otelrezervasyon.entity.Odeme;
import me.otelrezervasyon.repository.KonaklamaRepository;
import me.otelrezervasyon.repository.OdemeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OdemeService {

    private final OdemeRepository odemeRepository;
    private final KonaklamaRepository konaklamaRepository;
    private final AktifKullaniciService aktifKullaniciService;

    public OdemeService(OdemeRepository odemeRepository,
                        KonaklamaRepository konaklamaRepository,
                        AktifKullaniciService aktifKullaniciService) {
        this.odemeRepository = odemeRepository;
        this.konaklamaRepository = konaklamaRepository;
        this.aktifKullaniciService = aktifKullaniciService;
    }

    @Transactional(readOnly = true)
    public List<Odeme> tumunuGetir() {
        List<Odeme> liste = odemeRepository.findAll();
        // LAZY konaklama alanının JSON dönüşümünde hata vermemesi için başlatıyoruz
        liste.forEach(o -> o.getKonaklama().getId());
        return liste;
    }

    @Transactional(readOnly = true)
    public Odeme idIleGetir(Long id) {
        Odeme o = odemeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ödeme bulunamadı: " + id));
        o.getKonaklama().getId();
        return o;
    }

    @Transactional
    public Odeme olustur(Long konaklamaId, Odeme odeme) {
        Konaklama konaklama = konaklamaRepository.findById(konaklamaId)
                .orElseThrow(() -> new RuntimeException("Konaklama bulunamadı: " + konaklamaId));

        aktifKullaniciService.logIcinAyarla();
        odeme.setKonaklama(konaklama);
        if (odeme.getOdemeTarihi() == null) {
            odeme.setOdemeTarihi(LocalDateTime.now());
        }
        if (odeme.getDurum() == null || odeme.getDurum().isBlank()) {
            odeme.setDurum("TAMAMLANDI");
        }
        return odemeRepository.save(odeme);
    }

    @Transactional
    public Odeme durumGuncelle(Long id, String yeniDurum) {
        Odeme mevcut = idIleGetir(id);
        aktifKullaniciService.logIcinAyarla();
        mevcut.setDurum(yeniDurum);
        return odemeRepository.save(mevcut);
    }

    @Transactional
    public void sil(Long id) {
        Odeme mevcut = idIleGetir(id);
        aktifKullaniciService.logIcinAyarla();
        odemeRepository.delete(mevcut);
    }
}
