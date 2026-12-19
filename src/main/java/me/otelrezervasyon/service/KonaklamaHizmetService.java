package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.KonaklamaHizmet;
import me.otelrezervasyon.repository.KonaklamaHizmetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KonaklamaHizmetService {

    private final KonaklamaHizmetRepository konaklamaHizmetRepository;

    public KonaklamaHizmetService(KonaklamaHizmetRepository konaklamaHizmetRepository) {
        this.konaklamaHizmetRepository = konaklamaHizmetRepository;
    }

    public List<KonaklamaHizmet> tumunuGetir() {
        return konaklamaHizmetRepository.findAll();
    }

    public KonaklamaHizmet idIleGetir(Long id) {
        return konaklamaHizmetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Konaklama hizmet kaydı bulunamadı: " + id));
    }

    public KonaklamaHizmet ekle(KonaklamaHizmet konaklamaHizmet) {
        return konaklamaHizmetRepository.save(konaklamaHizmet);
    }

    public void sil(Long id) {
        if (!konaklamaHizmetRepository.existsById(id)) {
            throw new RuntimeException("Konaklama hizmet kaydı bulunamadı: " + id);
        }
        konaklamaHizmetRepository.deleteById(id);
    }
}
