package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Rezervasyon;
import me.otelrezervasyon.service.RezervasyonService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rezervasyonlar")
public class RezervasyonController {

    private final RezervasyonService rezervasyonService;

    public RezervasyonController(RezervasyonService rezervasyonService) {
        this.rezervasyonService = rezervasyonService;
    }

    @GetMapping
    public List<Rezervasyon> tumRezervasyonlariGetir() {
        return rezervasyonService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public Rezervasyon rezervasyonGetir(@PathVariable Long id) {
        return rezervasyonService.idIleGetir(id);
    }

    @PostMapping
    public Rezervasyon rezervasyonOlustur(@RequestParam Long misafirId,
                                          @RequestParam Long odaId,
                                          @RequestBody Rezervasyon rezervasyon) {
        return rezervasyonService.olustur(misafirId, odaId, rezervasyon);
    }

    @PatchMapping("/{id}/durum")
    public Rezervasyon durumGuncelle(@PathVariable Long id, @RequestParam String durum) {
        return rezervasyonService.durumGuncelle(id, durum);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> rezervasyonSil(@PathVariable Long id) {
        rezervasyonService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
