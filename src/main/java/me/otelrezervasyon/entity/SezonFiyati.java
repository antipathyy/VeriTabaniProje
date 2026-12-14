package me.otelrezervasyon.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sezon_fiyati")
public class SezonFiyati {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "oda_tipi_id", nullable = false)
    private OdaTipi odaTipi;

    @Column(nullable = false)
    private LocalDate baslangic;

    @Column(nullable = false)
    private LocalDate bitis;

    @Column(name = "gecelik_fiyat", nullable = false, precision = 10, scale = 2)
    private BigDecimal gecelikFiyat;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public OdaTipi getOdaTipi() { return odaTipi; }
    public void setOdaTipi(OdaTipi odaTipi) { this.odaTipi = odaTipi; }
    public LocalDate getBaslangic() { return baslangic; }
    public void setBaslangic(LocalDate baslangic) { this.baslangic = baslangic; }
    public LocalDate getBitis() { return bitis; }
    public void setBitis(LocalDate bitis) { this.bitis = bitis; }
    public BigDecimal getGecelikFiyat() { return gecelikFiyat; }
    public void setGecelikFiyat(BigDecimal gecelikFiyat) { this.gecelikFiyat = gecelikFiyat; }
}
