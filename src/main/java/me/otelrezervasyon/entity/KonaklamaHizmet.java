package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "konaklama_hizmet")
public class KonaklamaHizmet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ek_hizmet_id", nullable = false)
    private EkHizmet ekHizmet;

    @Column(nullable = false)
    private Integer adet = 1;

    @Column(name = "toplam_tutar", nullable = false, precision = 10, scale = 2)
    private BigDecimal toplamTutar;

    @Column(name = "islem_tarihi", nullable = false)
    private LocalDateTime islemTarihi = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Konaklama getKonaklama() { return konaklama; }
    public void setKonaklama(Konaklama konaklama) { this.konaklama = konaklama; }
    public EkHizmet getEkHizmet() { return ekHizmet; }
    public void setEkHizmet(EkHizmet ekHizmet) { this.ekHizmet = ekHizmet; }
    public Integer getAdet() { return adet; }
    public void setAdet(Integer adet) { this.adet = adet; }
    public BigDecimal getToplamTutar() { return toplamTutar; }
    public void setToplamTutar(BigDecimal toplamTutar) { this.toplamTutar = toplamTutar; }
    public LocalDateTime getIslemTarihi() { return islemTarihi; }
    public void setIslemTarihi(LocalDateTime islemTarihi) { this.islemTarihi = islemTarihi; }
}
