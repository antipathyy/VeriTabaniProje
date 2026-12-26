package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Kullanici;
import me.otelrezervasyon.entity.Misafir;
import me.otelrezervasyon.entity.Oda;
import me.otelrezervasyon.entity.Rezervasyon;
import me.otelrezervasyon.repository.KonaklamaRepository;
import me.otelrezervasyon.repository.MisafirRepository;
import me.otelrezervasyon.repository.OdaRepository;
import me.otelrezervasyon.repository.RezervasyonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final MisafirRepository misafirRepository;
    private final KonaklamaRepository konaklamaRepository;
    private final AktifKullaniciService aktifKullaniciService;

    public RezervasyonService(RezervasyonRepository rezervasyonRepository,
                              OdaRepository odaRepository,
                              MisafirRepository misafirRepository,
                              KonaklamaRepository konaklamaRepository,
                              AktifKullaniciService aktifKullaniciService) {
        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.misafirRepository = misafirRepository;
        this.konaklamaRepository = konaklamaRepository;
        this.aktifKullaniciService = aktifKullaniciService;
    }

    public record RezervasyonIstek(
            Long odaId,
            Long misafirId,
            LocalDate girisTarihi,
            LocalDate cikisTarihi,
            Integer kisiSayisi,
            String kartNo
    ) {}

    public List<Rezervasyon> tumunuGetir(String durum) {
        return durum == null || durum.isBlank()
                ? rezervasyonRepository.findAllByOrderByGirisTarihiDesc()
                : rezervasyonRepository.findByDurumOrderByGirisTarihiDesc(durum);
    }

    @Transactional(readOnly = true)
    public List<Rezervasyon> benimRezervasyonlarim() {
        Kullanici kullanici = aktifKullaniciService.getir();
        return kullanici.getMisafir() == null
                ? List.of()
                : rezervasyonRepository.findByMisafirIdOrderByGirisTarihiDesc(kullanici.getMisafir().getId());
    }

    @Transactional
    public Rezervasyon olustur(RezervasyonIstek istek) {
        if (istek.odaId() == null || istek.girisTarihi() == null || istek.cikisTarihi() == null) {
            throw new IllegalArgumentException("Oda ve tarih bilgileri zorunludur.");
        }
        if (!istek.cikisTarihi().isAfter(istek.girisTarihi())) {
            throw new IllegalArgumentException("Çıkış tarihi giriş tarihinden sonra olmalıdır.");
        }
        if (istek.girisTarihi().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Geçmiş bir tarihe rezervasyon yapılamaz.");
        }

        Oda oda = odaRepository.kilitleyerekGetir(istek.odaId())
                .orElseThrow(() -> new RuntimeException("Oda bulunamadı."));
        if ("BAKIMDA".equals(oda.getDurum())) {
            throw new IllegalStateException("Bu oda bakımda olduğu için rezerve edilemez.");
        }
        int kisiSayisi = istek.kisiSayisi() != null ? istek.kisiSayisi() : 1;
        if (kisiSayisi < 1 || kisiSayisi > oda.getOdaTipi().getKapasite()) {
            throw new IllegalArgumentException("Kişi sayısı 1 ile " + oda.getOdaTipi().getKapasite() + " arasında olmalıdır.");
        }

        boolean personel = aktifKullaniciService.personelMi();
        Rezervasyon rezervasyon = new Rezervasyon();
        rezervasyon.setOda(oda);
        rezervasyon.setMisafir(misafirBelirle(istek, personel));
        rezervasyon.setGirisTarihi(istek.girisTarihi());
        rezervasyon.setCikisTarihi(istek.cikisTarihi());
        rezervasyon.setKisiSayisi(kisiSayisi);

        String kart = istek.kartNo() != null ? istek.kartNo().replaceAll("\\s+", "") : "";
        rezervasyon.setDurum(personel || kart.matches("\\d{16}") ? "ONAYLI" : "BEKLEMEDE");

        aktifKullaniciService.logIcinAyarla();
        return rezervasyonRepository.save(rezervasyon);
    }

    @Transactional
    public Rezervasyon onayla(Long id) {
        Rezervasyon rezervasyon = idIleGetir(id);
        if (!"BEKLEMEDE".equals(rezervasyon.getDurum())) {
            throw new IllegalStateException("Sadece bekleyen rezervasyonlar onaylanabilir.");
        }
        return durumDegistir(rezervasyon, "ONAYLI");
    }

    @Transactional
    public Rezervasyon iptalEt(Long id) {
        Rezervasyon rezervasyon = idIleGetir(id);
        Misafir misafir = aktifKullaniciService.getir().getMisafir();
        boolean sahibiMi = misafir != null && misafir.getId().equals(rezervasyon.getMisafir().getId());

        if (!sahibiMi && !aktifKullaniciService.personelMi()) {
            throw new SecurityException("Bu rezervasyonu iptal etme yetkiniz yok.");
        }
        if (!List.of("BEKLEMEDE", "ONAYLI").contains(rezervasyon.getDurum())) {
            throw new IllegalStateException("Bu rezervasyon iptal edilemez: " + rezervasyon.getDurum());
        }
        if (konaklamaRepository.existsByRezervasyonId(id)) {
            throw new IllegalStateException("Girişi yapılmış rezervasyon iptal edilemez.");
        }
        return durumDegistir(rezervasyon, "IPTAL");
    }

    private Rezervasyon idIleGetir(Long id) {
        return rezervasyonRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rezervasyon bulunamadı: " + id));
    }

    private Rezervasyon durumDegistir(Rezervasyon rezervasyon, String durum) {
        aktifKullaniciService.logIcinAyarla();
        rezervasyon.setDurum(durum);
        return rezervasyonRepository.save(rezervasyon);
    }

    private Misafir misafirBelirle(RezervasyonIstek istek, boolean personel) {
        if (personel) {
            if (istek.misafirId() == null) {
                throw new IllegalArgumentException("Misafir seçilmelidir.");
            }
            return misafirRepository.findById(istek.misafirId())
                    .orElseThrow(() -> new RuntimeException("Misafir bulunamadı."));
        }
        Misafir misafir = aktifKullaniciService.getir().getMisafir();
        if (misafir == null) {
            throw new IllegalStateException("Bu kullanıcıya bağlı bir misafir kaydı bulunamadı.");
        }
        return misafir;
    }
}
