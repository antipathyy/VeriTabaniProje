package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Oda;
import me.otelrezervasyon.entity.OdaTipi;
import me.otelrezervasyon.repository.OdaRepository;
import me.otelrezervasyon.repository.OdaTipiRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class OdaService {
    private final OdaRepository odaRepository;
    private final OdaTipiRepository odaTipiRepository;
    private final JdbcTemplate jdbcTemplate;

    public OdaService(OdaRepository odaRepository, OdaTipiRepository odaTipiRepository, JdbcTemplate jdbcTemplate) {
        this.odaRepository = odaRepository;
        this.odaTipiRepository = odaTipiRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Oda> tumunuGetir() {
        return odaRepository.findAll();
    }

    public Oda idIleGetir(Long id) {
        return odaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oda bulunamadı: " + id));
    }

    public Oda olustur(Oda oda) {
        if (oda.getOdaTipi() != null && oda.getOdaTipi().getId() != null) {
            OdaTipi tip = odaTipiRepository.findById(oda.getOdaTipi().getId())
                    .orElseThrow(() -> new RuntimeException("Oda tipi bulunamadı"));
            oda.setOdaTipi(tip);
        }
        return odaRepository.save(oda);
    }

    public Oda guncelle(Long id, Oda yeni) {
        Oda mevcut = idIleGetir(id);
        mevcut.setOdaNo(yeni.getOdaNo());
        mevcut.setKat(yeni.getKat());
        mevcut.setDurum(yeni.getDurum());
        if (yeni.getOdaTipi() != null && yeni.getOdaTipi().getId() != null) {
            OdaTipi tip = odaTipiRepository.findById(yeni.getOdaTipi().getId())
                    .orElseThrow(() -> new RuntimeException("Oda tipi bulunamadı"));
            mevcut.setOdaTipi(tip);
        }
        return odaRepository.save(mevcut);
    }

    public void sil(Long id) {
        odaRepository.deleteById(id);
    }

    public List<Map<String, Object>> durumOzeti() {
        return jdbcTemplate.queryForList("SELECT * FROM oda_durum_ozeti ORDER BY oda_no");
    }

    public List<Map<String, Object>> bosOdalariListele(LocalDate giris, LocalDate cikis, Long odaTipiId) {
        return jdbcTemplate.queryForList(
                "CALL bos_oda_listele(?, ?, ?)",
                Date.valueOf(giris),
                Date.valueOf(cikis),
                odaTipiId
        );
    }
}