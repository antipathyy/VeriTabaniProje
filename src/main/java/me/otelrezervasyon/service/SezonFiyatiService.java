package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.SezonFiyati;
import me.otelrezervasyon.repository.SezonFiyatiRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SezonFiyatiService {

    private final SezonFiyatiRepository sezonFiyatiRepository;

    public SezonFiyatiService(SezonFiyatiRepository sezonFiyatiRepository) {
        this.sezonFiyatiRepository = sezonFiyatiRepository;
    }

    public List<SezonFiyati> tumunuGetir() {
        return sezonFiyatiRepository.findAll();
    }

    public SezonFiyati idIleGetir(Long id) {
        return sezonFiyatiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Sezon fiyatı bulunamadı: " + id));
    }

    public SezonFiyati ekle(SezonFiyati sezonFiyati) {
        return sezonFiyatiRepository.save(sezonFiyati);
    }

    public SezonFiyati guncelle(Long id, SezonFiyati guncelFiyat) {
        SezonFiyati mevcut = idIleGetir(id);
        guncelFiyat.setId(mevcut.getId());
        return sezonFiyatiRepository.save(guncelFiyat);
    }

    public void sil(Long id) {
        if (!sezonFiyatiRepository.existsById(id)) {
            throw new RuntimeException("Sezon fiyatı bulunamadı: " + id);
        }
        sezonFiyatiRepository.deleteById(id);
    }
}
