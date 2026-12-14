package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "oda_tipi")
public class OdaTipi {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tip_adi", nullable = false, unique = true, length = 50)
    private String tipAdi;

    @Column(nullable = false)
    private Integer kapasite;

    @Column(length = 255)
    private String aciklama;

    @Column(name = "temel_fiyat", nullable = false, precision = 10, scale = 2)
    private BigDecimal temelFiyat;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTipAdi() { return tipAdi; }
    public void setTipAdi(String tipAdi) { this.tipAdi = tipAdi; }
    public Integer getKapasite() { return kapasite; }
    public void setKapasite(Integer kapasite) { this.kapasite = kapasite; }
    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklama; }
    public BigDecimal getTemelFiyat() { return temelFiyat; }
    public void setTemelFiyat(BigDecimal temelFiyat) { this.temelFiyat = temelFiyat; }
}
