package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Personel;
import me.otelrezervasyon.service.PersonelService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personeller")
public class PersonelController {

    private final PersonelService personelService;

    public PersonelController(PersonelService personelService) {
        this.personelService = personelService;
    }

    @GetMapping
    public List<Personel> tumPersonelleriGetir() {
        return personelService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public Personel personelGetir(@PathVariable Long id) {
        return personelService.idIleGetir(id);
    }

    @PostMapping
    public Personel personelEkle(@RequestBody Personel personel) {
        return personelService.kaydet(personel);
    }

    @PutMapping("/{id}")
    public Personel personelGuncelle(@PathVariable Long id, @RequestBody Personel personel) {
        return personelService.guncelle(id, personel);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> personelSil(@PathVariable Long id) {
        personelService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
