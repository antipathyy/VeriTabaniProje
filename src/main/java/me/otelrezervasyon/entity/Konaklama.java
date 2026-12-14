package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "konaklama")
public class Konaklama {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rezervasyon_id", nullable = false, unique = true)
    private Rezervasyon rezervasyon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(name = "gercek_giris_saati", nullable = false)
    private LocalDateTime gercekGirisSaati;

    @Column(name = "gercek_cikis_saati")
    private LocalDateTime gercekCikisSaati;

    @Column(name = "yetiskin_sayisi", nullable = false)
    private Integer yetiskinSayisi = 1;

    @Column(name = "cocuk_sayisi", nullable = false)
    private Integer cocukSayisi = 0;

    @Column(length = 255)
    private String notlar;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Rezervasyon getRezervasyon() { return rezervasyon; }
    public void setRezervasyon(Rezervasyon rezervasyon) { this.rezervasyon = rezervasyon; }
    public Personel getPersonel() { return personel; }
    public void setPersonel(Personel personel) { this.personel = personel; }
    public LocalDateTime getGercekGirisSaati() { return gercekGirisSaati; }
    public void setGercekGirisSaati(LocalDateTime gercekGirisSaati) { this.gercekGirisSaati = gercekGirisSaati; }
    public LocalDateTime getGercekCikisSaati() { return gercekCikisSaati; }
    public void setGercekCikisSaati(LocalDateTime gercekCikisSaati) { this.gercekCikisSaati = gercekCikisSaati; }
    public Integer getYetiskinSayisi() { return yetiskinSayisi; }
    public void setYetiskinSayisi(Integer yetiskinSayisi) { this.yetiskinSayisi = yetiskinSayisi; }
    public Integer getCocukSayisi() { return cocukSayisi; }
    public void setCocukSayisi(Integer cocukSayisi) { this.cocukSayisi = cocukSayisi; }
    public String getNotlar() { return notlar; }
    public void setNotlar(String notlar) { this.notlar = notlar; }
}
