package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Odeme;
import me.otelrezervasyon.service.OdemeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/odemeler")
public class OdemeController {

    private final OdemeService odemeService;

    public OdemeController(OdemeService odemeService) {
        this.odemeService = odemeService;
    }

    @GetMapping
    public List<Odeme> tumOdemeleriGetir() {
        return odemeService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public Odeme odemeGetir(@PathVariable Long id) {
        return odemeService.idIleGetir(id);
    }

    @PostMapping
    public Odeme odemeOlustur(@RequestParam Long konaklamaId, @RequestBody Odeme odeme) {
        return odemeService.olustur(konaklamaId, odeme);
    }

    @PatchMapping("/{id}/durum")
    public Odeme durumGuncelle(@PathVariable Long id, @RequestParam String durum) {
        return odemeService.durumGuncelle(id, durum);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> odemeSil(@PathVariable Long id) {
        odemeService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
