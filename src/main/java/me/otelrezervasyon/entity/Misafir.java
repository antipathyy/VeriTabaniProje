package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "misafir")
public class Misafir {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String ad;

    @Column(nullable = false, length = 80)
    private String soyad;

    @Column(name = "tc_pasaport_no", nullable = false, unique = true, length = 20)
    private String tcPasaportNo;

    @Column(unique = true, length = 150)
    private String eposta;

    @Column(length = 20)
    private String telefon;

    @Column(name = "dogum_tarihi", nullable = false)
    private LocalDate dogumTarihi;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }
    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }
    public String getTcPasaportNo() { return tcPasaportNo; }
    public void setTcPasaportNo(String tcPasaportNo) { this.tcPasaportNo = tcPasaportNo; }
    public String getEposta() { return eposta; }
    public void setEposta(String eposta) { this.eposta = eposta; }
    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }
    public LocalDate getDogumTarihi() { return dogumTarihi; }
    public void setDogumTarihi(LocalDate dogumTarihi) { this.dogumTarihi = dogumTarihi; }
}
