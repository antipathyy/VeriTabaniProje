package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.TemizlikKaydi;
import me.otelrezervasyon.service.TemizlikKaydiService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/temizlik-kayitlari")
public class TemizlikKaydiController {

    private final TemizlikKaydiService temizlikKaydiService;

    public TemizlikKaydiController(TemizlikKaydiService temizlikKaydiService) {
        this.temizlikKaydiService = temizlikKaydiService;
    }

    @GetMapping
    public List<TemizlikKaydi> tumunuGetir() {
        return temizlikKaydiService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public TemizlikKaydi idIleGetir(@PathVariable Long id) {
        return temizlikKaydiService.idIleGetir(id);
    }

    @PostMapping
    public ResponseEntity<TemizlikKaydi> ekle(@RequestBody TemizlikKaydi temizlikKaydi) {
        return ResponseEntity.status(HttpStatus.CREATED).body(temizlikKaydiService.ekle(temizlikKaydi));
    }

    @PutMapping("/{id}")
    public TemizlikKaydi guncelle(@PathVariable Long id, @RequestBody TemizlikKaydi temizlikKaydi) {
        return temizlikKaydiService.guncelle(id, temizlikKaydi);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> sil(@PathVariable Long id) {
        temizlikKaydiService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
