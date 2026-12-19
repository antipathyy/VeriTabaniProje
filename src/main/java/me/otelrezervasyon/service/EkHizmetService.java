package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.EkHizmet;
import me.otelrezervasyon.repository.EkHizmetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EkHizmetService {

    private final EkHizmetRepository ekHizmetRepository;

    public EkHizmetService(EkHizmetRepository ekHizmetRepository) {
        this.ekHizmetRepository = ekHizmetRepository;
    }

    public List<EkHizmet> tumunuGetir() {
        return ekHizmetRepository.findAll();
    }

    public EkHizmet idIleGetir(Long id) {
        return ekHizmetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ek hizmet bulunamadı: " + id));
    }

    public EkHizmet ekle(EkHizmet ekHizmet) {
        return ekHizmetRepository.save(ekHizmet);
    }

    public EkHizmet guncelle(Long id, EkHizmet guncelHizmet) {
        EkHizmet mevcut = idIleGetir(id);
        guncelHizmet.setId(mevcut.getId());
        return ekHizmetRepository.save(guncelHizmet);
    }

    public void sil(Long id) {
        if (!ekHizmetRepository.existsById(id)) {
            throw new RuntimeException("Ek hizmet bulunamadı: " + id);
        }
        ekHizmetRepository.deleteById(id);
    }
}
