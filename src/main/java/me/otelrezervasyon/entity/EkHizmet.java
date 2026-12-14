package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ek_hizmet")
public class EkHizmet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hizmet_adi", nullable = false, unique = true, length = 100)
    private String hizmetAdi;

    @Column(name = "birim_fiyat", nullable = false, precision = 10, scale = 2)
    private BigDecimal birimFiyat;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getHizmetAdi() { return hizmetAdi; }
    public void setHizmetAdi(String hizmetAdi) { this.hizmetAdi = hizmetAdi; }
    public BigDecimal getBirimFiyat() { return birimFiyat; }
    public void setBirimFiyat(BigDecimal birimFiyat) { this.birimFiyat = birimFiyat; }
}
