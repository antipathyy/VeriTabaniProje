package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "personel")
public class Personel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String ad;

    @Column(nullable = false, length = 80)
    private String soyad;

    @Column(nullable = false, length = 50)
    private String gorev;

    @Column(length = 20)
    private String telefon;

    @Column(name = "ise_giris_tarihi", nullable = false)
    private LocalDate iseGirisTarihi;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public String getGorev() { return gorev; }
    public void setGorev(String gorev) { this.gorev = gorev; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public LocalDate getIseGirisTarihi() { return iseGirisTarihi; }
    public void setIseGirisTarihi(LocalDate iseGirisTarihi) { this.iseGirisTarihi = iseGirisTarihi; }
}
