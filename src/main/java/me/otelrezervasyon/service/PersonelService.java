package me.otelrezervasyon.service;

import me.otelrezervasyon.entity.Personel;
import me.otelrezervasyon.repository.PersonelRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonelService {

    private final PersonelRepository personelRepository;

    public PersonelService(PersonelRepository personelRepository) {
        this.personelRepository = personelRepository;
    }

    public List<Personel> tumunuGetir() {
        return personelRepository.findAll();
    }

    public Personel idIleGetir(Long id) {
        return personelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Personel bulunamadı: " + id));
    }

    public Personel kaydet(Personel personel) {
        return personelRepository.save(personel);
    }

    public Personel guncelle(Long id, Personel guncelPersonel) {
        Personel mevcut = idIleGetir(id);
        mevcut.setAd(guncelPersonel.getAd());
        mevcut.setSoyad(guncelPersonel.getSoyad());
        mevcut.setGorev(guncelPersonel.getGorev());
        mevcut.setTelefon(guncelPersonel.getTelefon());
        mevcut.setIseGirisTarihi(guncelPersonel.getIseGirisTarihi());
        return personelRepository.save(mevcut);
    }

    public void sil(Long id) {
        Personel mevcut = idIleGetir(id);
        personelRepository.delete(mevcut);
    }
}
