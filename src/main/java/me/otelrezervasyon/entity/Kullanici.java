package me.otelrezervasyon.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "kullanici")
public class Kullanici {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kullanici_adi", nullable = false, unique = true, length = 50)
    private String kullaniciAdi;

    @Column(nullable = false, length = 255)
    private String sifre;

    @Column(nullable = false, length = 20)
    private String rol;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "misafir_id", unique = true)
    private Misafir misafir;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "personel_id", unique = true)
    private Personel personel;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public void setKullaniciAdi(String kullaniciAdi) { this.kullaniciAdi = kullaniciAdi; }
    public String getSifre() { return sifre; }
    public void setSifre(String sifre) { this.sifre = sifre; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public Misafir getMisafir() { return misafir; }
    public void setMisafir(Misafir misafir) { this.misafir = misafir; }
    public Personel getPersonel() { return personel; }
    public void setPersonel(Personel personel) { this.personel = personel; }
}
