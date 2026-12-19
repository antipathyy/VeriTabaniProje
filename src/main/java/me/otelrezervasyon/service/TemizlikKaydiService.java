package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.TemizlikKaydi;
import me.otelrezervasyon.repository.TemizlikKaydiRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TemizlikKaydiService {

    private final TemizlikKaydiRepository temizlikKaydiRepository;

    public TemizlikKaydiService(TemizlikKaydiRepository temizlikKaydiRepository) {
        this.temizlikKaydiRepository = temizlikKaydiRepository;
    }

    public List<TemizlikKaydi> tumunuGetir() {
        return temizlikKaydiRepository.findAll();
    }

    public TemizlikKaydi idIleGetir(Long id) {
        return temizlikKaydiRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Temizlik kaydı bulunamadı: " + id));
    }

    public TemizlikKaydi ekle(TemizlikKaydi temizlikKaydi) {
        return temizlikKaydiRepository.save(temizlikKaydi);
    }

    public TemizlikKaydi guncelle(Long id, TemizlikKaydi guncelKayit) {
        TemizlikKaydi mevcut = idIleGetir(id);
        guncelKayit.setId(mevcut.getId());
        return temizlikKaydiRepository.save(guncelKayit);
    }

    public void sil(Long id) {
        if (!temizlikKaydiRepository.existsById(id)) {
            throw new RuntimeException("Temizlik kaydı bulunamadı: " + id);
        }
        temizlikKaydiRepository.deleteById(id);
    }
}
