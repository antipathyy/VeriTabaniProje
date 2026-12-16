package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Misafir;
import me.otelrezervasyon.repository.MisafirRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MisafirService {

    private final MisafirRepository misafirRepository;

    public MisafirService(MisafirRepository misafirRepository) {
        this.misafirRepository = misafirRepository;
    }

    public List<Misafir> tumunuGetir() {
        return misafirRepository.findAll();
    }

    public Misafir idIleGetir(Long id) {
        return misafirRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Misafir bulunamadı: " + id));
    }

    public Misafir kaydet(Misafir misafir) {
        return misafirRepository.save(misafir);
    }

    public Misafir guncelle(Long id, Misafir guncelMisafir) {
        Misafir mevcut = idIleGetir(id);
        mevcut.setAd(guncelMisafir.getAd());
        mevcut.setSoyad(guncelMisafir.getSoyad());
        mevcut.setTcPasaportNo(guncelMisafir.getTcPasaportNo());
        mevcut.setEposta(guncelMisafir.getEposta());
        mevcut.setTelefon(guncelMisafir.getTelefon());
        mevcut.setDogumTarihi(guncelMisafir.getDogumTarihi());
        return misafirRepository.save(mevcut);
    }

    public void sil(Long id) {
        Misafir mevcut = idIleGetir(id);
        misafirRepository.delete(mevcut);
    }
}
