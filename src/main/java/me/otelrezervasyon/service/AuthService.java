package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Kullanici;
import me.otelrezervasyon.entity.Misafir;
import me.otelrezervasyon.entity.Personel;
import me.otelrezervasyon.repository.KullaniciRepository;
import me.otelrezervasyon.repository.MisafirRepository;
import me.otelrezervasyon.repository.PersonelRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;

@Service
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PersonelRepository personelRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(KullaniciRepository kullaniciRepository,
                       MisafirRepository misafirRepository,
                       PersonelRepository personelRepository,
                       PasswordEncoder passwordEncoder) {
        this.kullaniciRepository = kullaniciRepository;
        this.misafirRepository = misafirRepository;
        this.personelRepository = personelRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public record KayitIstek(String kullaniciAdi, String sifre, String ad, String soyad,
                             String tcPasaportNo, String eposta, String telefon, LocalDate dogumTarihi) {}

    public record PersonelHesapIstek(Long personelId, String kullaniciAdi, String sifre) {}

    @Transactional
    public Kullanici misafirKaydet(KayitIstek istek) {
        if (istek == null || bosMu(istek.ad()) || bosMu(istek.soyad()) || bosMu(istek.tcPasaportNo())
                || bosMu(istek.eposta()) || istek.dogumTarihi() == null) {
            throw new IllegalArgumentException("Ad, soyad, TC/pasaport no, e-posta ve doğum tarihi zorunludur.");
        }

        String tcTemiz = istek.tcPasaportNo().trim();
        String epostaTemiz = istek.eposta().trim().toLowerCase(Locale.ROOT);

        if (misafirRepository.existsByTcPasaportNo(tcTemiz)
                || misafirRepository.findByEpostaIgnoreCase(epostaTemiz).isPresent()) {
            throw new IllegalArgumentException("Bu TC/pasaport no veya e-posta ile kayıtlı bir misafir var.");
        }

        Kullanici kullanici = kullaniciHazirla(istek.kullaniciAdi(), istek.sifre());

        Misafir misafir = new Misafir();
        misafir.setAd(istek.ad().trim());
        misafir.setSoyad(istek.soyad().trim());
        misafir.setTcPasaportNo(tcTemiz);
        misafir.setEposta(epostaTemiz);
        misafir.setTelefon(bosMu(istek.telefon()) ? null : istek.telefon().trim());
        misafir.setDogumTarihi(istek.dogumTarihi());

        kullanici.setRol("MISAFIR");
        kullanici.setMisafir(misafirRepository.save(misafir));
        return kullaniciRepository.save(kullanici);
    }

    @Transactional
    public Kullanici personelHesabiAc(PersonelHesapIstek istek) {
        if (istek == null || istek.personelId() == null) {
            throw new IllegalArgumentException("Personel seçilmelidir.");
        }
        Personel personel = personelRepository.findById(istek.personelId())
                .orElseThrow(() -> new RuntimeException("Personel bulunamadı: " + istek.personelId()));
        if ("KAT_GOREVLISI".equals(personel.getGorev())) {
            throw new IllegalArgumentException("Kat görevlisi için sistem hesabı açılamaz.");
        }
        Kullanici kullanici = kullaniciHazirla(istek.kullaniciAdi(), istek.sifre());
        kullanici.setRol(personel.getGorev());
        kullanici.setPersonel(personel);
        return kullaniciRepository.save(kullanici);
    }

    public Kullanici girisYap(String kullaniciAdi, String sifre) {
        String arananKullaniciAdi = kullaniciAdi == null ? "" : kullaniciAdi.trim();
        return kullaniciRepository.findByKullaniciAdi(arananKullaniciAdi)
                .filter(k -> sifre != null && passwordEncoder.matches(sifre, k.getSifre()))
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı adı veya şifre hatalı."));
    }

    private Kullanici kullaniciHazirla(String kullaniciAdi, String sifre) {
        if (bosMu(kullaniciAdi) || bosMu(sifre)) {
            throw new IllegalArgumentException("Kullanıcı adı ve şifre boş olamaz.");
        }
        String temizKullaniciAdi = kullaniciAdi.trim();
        if (kullaniciRepository.existsByKullaniciAdi(temizKullaniciAdi)) {
            throw new IllegalArgumentException("Bu kullanıcı adı zaten alınmış: " + temizKullaniciAdi);
        }
        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(temizKullaniciAdi);
        kullanici.setSifre(passwordEncoder.encode(sifre));
        return kullanici;
    }

    private boolean bosMu(String deger) {
        return deger == null || deger.isBlank();
    }
}
