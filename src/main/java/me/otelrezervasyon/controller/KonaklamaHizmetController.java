package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.KonaklamaHizmet;
import me.otelrezervasyon.service.KonaklamaHizmetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/konaklama-hizmetleri")
public class KonaklamaHizmetController {

    private final KonaklamaHizmetService konaklamaHizmetService;

    public KonaklamaHizmetController(KonaklamaHizmetService konaklamaHizmetService) {
        this.konaklamaHizmetService = konaklamaHizmetService;
    }

    @GetMapping
    public List<KonaklamaHizmet> tumunuGetir(@RequestParam(required = false) Long konaklamaId) {
        return konaklamaHizmetService.tumunuGetir(konaklamaId);
    }

    @GetMapping("/{id}")
    public KonaklamaHizmet idIleGetir(@PathVariable Long id) {
        return konaklamaHizmetService.idIleGetir(id);
    }

    @PostMapping
    public ResponseEntity<KonaklamaHizmet> ekle(@RequestBody KonaklamaHizmet konaklamaHizmet) {
        return ResponseEntity.status(HttpStatus.CREATED).body(konaklamaHizmetService.ekle(konaklamaHizmet));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Long id) {
        konaklamaHizmetService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
