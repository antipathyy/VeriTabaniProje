package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Konaklama;
import me.otelrezervasyon.entity.Personel;
import me.otelrezervasyon.entity.Rezervasyon;
import me.otelrezervasyon.repository.KonaklamaRepository;
import me.otelrezervasyon.repository.PersonelRepository;
import me.otelrezervasyon.repository.RezervasyonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class KonaklamaService {

    private final KonaklamaRepository konaklamaRepository;
    private final RezervasyonRepository rezervasyonRepository;
    private final PersonelRepository personelRepository;

    public KonaklamaService(KonaklamaRepository konaklamaRepository,
                            RezervasyonRepository rezervasyonRepository,
                            PersonelRepository personelRepository) {
        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.personelRepository = personelRepository;
    }

    @Transactional(readOnly = true)
    public List<Konaklama> tumunuGetir() {
        List<Konaklama> liste = konaklamaRepository.findAll();
        // LAZY alanların JSON dönüşümünde hata vermemesi için başlatıyoruz
        liste.forEach(k -> {
            k.getRezervasyon().getDurum();
            k.getPersonel().getAd();
        });
        return liste;
    }

    @Transactional(readOnly = true)
    public Konaklama idIleGetir(Long id) {
        Konaklama k = konaklamaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Konaklama bulunamadı: " + id));
        k.getRezervasyon().getDurum();
        k.getPersonel().getAd();
        return k;
    }

    @Transactional
    public Konaklama checkInYap(Long rezervasyonId, Long personelId, Konaklama konaklama) {
        Rezervasyon rezervasyon = rezervasyonRepository.findById(rezervasyonId)
                .orElseThrow(() -> new RuntimeException("Rezervasyon bulunamadı: " + rezervasyonId));
        Personel personel = personelRepository.findById(personelId)
                .orElseThrow(() -> new RuntimeException("Personel bulunamadı: " + personelId));

        konaklama.setRezervasyon(rezervasyon);
        konaklama.setPersonel(personel);
        if (konaklama.getGercekGirisSaati() == null) {
            konaklama.setGercekGirisSaati(LocalDateTime.now());
        }
        return konaklamaRepository.save(konaklama);
    }

    @Transactional
    public void checkOutYap(Long konaklamaId, String odemeTuru) {
        // Veritabanındaki check_out_yap(IN p_konaklama_id, IN p_odeme_turu) prosedürünü çağırır
        konaklamaRepository.checkOutYap(konaklamaId, odemeTuru);
    }

    @Transactional
    public void sil(Long id) {
        Konaklama mevcut = idIleGetir(id);
        konaklamaRepository.delete(mevcut);
    }
}
