package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "odeme")
public class Odeme {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal tutar;

    @Column(name = "odeme_turu", nullable = false, length = 30)
    private String odemeTuru;

    @Column(name = "odeme_tarihi", nullable = false)
    private LocalDateTime odemeTarihi = LocalDateTime.now();

    @Column(nullable = false, length = 20)
    private String durum = "TAMAMLANDI";

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Konaklama getKonaklama() { return konaklama; }
    public void setKonaklama(Konaklama konaklama) { this.konaklama = konaklama; }
    public BigDecimal getTutar() { return tutar; }
    public void setTutar(BigDecimal tutar) { this.tutar = tutar; }
    public String getOdemeTuru() { return odemeTuru; }
    public void setOdemeTuru(String odemeTuru) { this.odemeTuru = odemeTuru; }
    public LocalDateTime getOdemeTarihi() { return odemeTarihi; }
    public void setOdemeTarihi(LocalDateTime odemeTarihi) { this.odemeTarihi = odemeTarihi; }
    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}
