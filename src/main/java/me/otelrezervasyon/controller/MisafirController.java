package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Misafir;
import me.otelrezervasyon.service.MisafirService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/misafirler")
public class MisafirController {

    private final MisafirService misafirService;

    public MisafirController(MisafirService misafirService) {
        this.misafirService = misafirService;
    }

    @GetMapping
    public List<Misafir> tumMisafirleriGetir() {
        return misafirService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public Misafir misafirGetir(@PathVariable Long id) {
        return misafirService.idIleGetir(id);
    }

    @PostMapping
    public Misafir misafirEkle(@RequestBody Misafir misafir) {
        return misafirService.kaydet(misafir);
    }

    @PutMapping("/{id}")
    public Misafir misafirGuncelle(@PathVariable Long id, @RequestBody Misafir misafir) {
        return misafirService.guncelle(id, misafir);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> misafirSil(@PathVariable Long id) {
        misafirService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
