package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.SezonFiyati;
import me.otelrezervasyon.service.SezonFiyatiService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sezon-fiyatlari")
public class SezonFiyatiController {

    private final SezonFiyatiService sezonFiyatiService;

    public SezonFiyatiController(SezonFiyatiService sezonFiyatiService) {
        this.sezonFiyatiService = sezonFiyatiService;
    }

    @GetMapping
    public List<SezonFiyati> tumunuGetir() {
        return sezonFiyatiService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public SezonFiyati idIleGetir(@PathVariable Long id) {
        return sezonFiyatiService.idIleGetir(id);
    }

    @PostMapping
    public ResponseEntity<SezonFiyati> ekle(@RequestBody SezonFiyati sezonFiyati) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sezonFiyatiService.ekle(sezonFiyati));
    }

    @PutMapping("/{id}")
    public SezonFiyati guncelle(@PathVariable Long id, @RequestBody SezonFiyati sezonFiyati) {
        return sezonFiyatiService.guncelle(id, sezonFiyati);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Long id) {
        sezonFiyatiService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
