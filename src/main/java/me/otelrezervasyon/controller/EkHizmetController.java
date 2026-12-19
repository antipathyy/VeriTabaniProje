package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.EkHizmet;
import me.otelrezervasyon.service.EkHizmetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ek-hizmetler")
public class EkHizmetController {

    private final EkHizmetService ekHizmetService;

    public EkHizmetController(EkHizmetService ekHizmetService) {
        this.ekHizmetService = ekHizmetService;
    }

    @GetMapping
    public List<EkHizmet> tumunuGetir() {
        return ekHizmetService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public EkHizmet idIleGetir(@PathVariable Long id) {
        return ekHizmetService.idIleGetir(id);
    }

    @PostMapping
    public ResponseEntity<EkHizmet> ekle(@RequestBody EkHizmet ekHizmet) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ekHizmetService.ekle(ekHizmet));
    }

    @PutMapping("/{id}")
    public EkHizmet guncelle(@PathVariable Long id, @RequestBody EkHizmet ekHizmet) {
        return ekHizmetService.guncelle(id, ekHizmet);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Long id) {
        ekHizmetService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
