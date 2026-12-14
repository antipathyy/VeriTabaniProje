package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.OdaTipi;
import me.otelrezervasyon.repository.OdaTipiRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OdaTipiService {
    private final OdaTipiRepository odaTipiRepository;

    public OdaTipiService(OdaTipiRepository odaTipiRepository) {
        this.odaTipiRepository = odaTipiRepository;
    }

    public List<OdaTipi> tumunuGetir() {
        return odaTipiRepository.findAll();
    }

    public OdaTipi idIleGetir(Long id) {
        return odaTipiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oda tipi bulunamadı: " + id));
    }

    public OdaTipi olustur(OdaTipi odaTipi) {
        return odaTipiRepository.save(odaTipi);
    }

    public OdaTipi guncelle(Long id, OdaTipi yeni) {
        OdaTipi mevcut = idIleGetir(id);
        mevcut.setTipAdi(yeni.getTipAdi());
        mevcut.setKapasite(yeni.getKapasite());
        mevcut.setAciklama(yeni.getAciklama());
        mevcut.setTemelFiyat(yeni.getTemelFiyat());
        return odaTipiRepository.save(mevcut);
    }

    public void sil(Long id) {
        odaTipiRepository.deleteById(id);
    }
}