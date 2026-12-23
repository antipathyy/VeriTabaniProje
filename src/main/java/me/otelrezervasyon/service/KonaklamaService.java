package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Kullanici;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.LocalDate;
import java.util.Map;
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
    private final AktifKullaniciService aktifKullaniciService;
    private final JdbcTemplate jdbcTemplate;

    public KonaklamaService(KonaklamaRepository konaklamaRepository,
                            RezervasyonRepository rezervasyonRepository,
                            PersonelRepository personelRepository,
                            AktifKullaniciService aktifKullaniciService,
                            JdbcTemplate jdbcTemplate) {
        this.konaklamaRepository = konaklamaRepository;
        this.rezervasyonRepository = rezervasyonRepository;
        this.personelRepository = personelRepository;
        this.aktifKullaniciService = aktifKullaniciService;
        this.jdbcTemplate = jdbcTemplate;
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
    public List<Konaklama> aktifleriGetir() {
        return konaklamaRepository.findByGercekCikisSaatiIsNullOrderByGercekGirisSaati();
    }

    @Transactional(readOnly = true)
    public List<Konaklama> benimKonaklamalarim() {
        Kullanici kullanici = aktifKullaniciService.getir();
        if (kullanici.getMisafir() == null) {
            return List.of();
        }
        return konaklamaRepository.findByRezervasyonMisafirIdOrderByGercekGirisSaatiDesc(kullanici.getMisafir().getId());
    }

    public List<Map<String, Object>> bugunGirisCikis() {
        return jdbcTemplate.queryForList("SELECT * FROM bugun_giris_cikis ORDER BY hareket DESC, oda_no");
    }

    @Transactional
    public Map<String, Object> tutarHesapla(Long id) {
        jdbcTemplate.update("CALL konaklama_tutar_hesapla(?, @oda_tutari, @hizmet_tutari, @toplam_tutar)", id);
        return jdbcTemplate.queryForMap("""
                SELECT @oda_tutari AS oda_tutari, @hizmet_tutari AS hizmet_tutari, @toplam_tutar AS toplam_tutar,
                       (SELECT COALESCE(SUM(tutar), 0) FROM odeme WHERE konaklama_id = ? AND durum = 'TAMAMLANDI') AS odenen
                """, id);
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
        Personel personel = personelId == null
                ? aktifKullaniciService.getir().getPersonel()
                : personelRepository.findById(personelId)
                        .orElseThrow(() -> new RuntimeException("Personel bulunamadı: " + personelId));

        if (personel == null) {
            throw new IllegalStateException("İşlemi yapan personel belirlenemedi.");
        }
        if (!"ONAYLI".equals(rezervasyon.getDurum())) {
            throw new IllegalStateException("Sadece onaylı rezervasyonlar için check-in yapılabilir.");
        }
        LocalDate bugun = LocalDate.now();
        if (bugun.isBefore(rezervasyon.getGirisTarihi()) || !bugun.isBefore(rezervasyon.getCikisTarihi())) {
            throw new IllegalStateException("Rezervasyon tarihi bugünü kapsamıyor.");
        }
        if (!"BOS".equals(rezervasyon.getOda().getDurum())) {
            throw new IllegalStateException("Oda şu an müsait değil: " + rezervasyon.getOda().getDurum());
        }
        if (konaklama == null) {
            konaklama = new Konaklama();
            konaklama.setYetiskinSayisi(rezervasyon.getKisiSayisi());
        }

        konaklama.setRezervasyon(rezervasyon);
        konaklama.setPersonel(personel);
        if (konaklama.getGercekGirisSaati() == null) {
            konaklama.setGercekGirisSaati(LocalDateTime.now().withNano(0));
        }
        return konaklamaRepository.save(konaklama);
    }

    @Transactional
    public Map<String, Object> checkOutYap(Long konaklamaId, String odemeTuru) {
        aktifKullaniciService.logIcinAyarla();
        return jdbcTemplate.queryForMap("CALL check_out_yap(?, ?)", konaklamaId, odemeTuru);
    }

    @Transactional
    public void sil(Long id) {
        Konaklama mevcut = idIleGetir(id);
        konaklamaRepository.delete(mevcut);
    }
}
