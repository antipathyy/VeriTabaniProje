package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Konaklama;
import me.otelrezervasyon.service.KonaklamaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/konaklamalar")
public class KonaklamaController {

    private final KonaklamaService konaklamaService;

    public KonaklamaController(KonaklamaService konaklamaService) {
        this.konaklamaService = konaklamaService;
    }

    @GetMapping
    public List<Konaklama> tumKonaklamalariGetir() {
        return konaklamaService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public Konaklama konaklamaGetir(@PathVariable Long id) {
        return konaklamaService.idIleGetir(id);
    }

    @PostMapping("/check-in")
    public Konaklama checkInYap(@RequestParam Long rezervasyonId,
                                @RequestParam Long personelId,
                                @RequestBody Konaklama konaklama) {
        return konaklamaService.checkInYap(rezervasyonId, personelId, konaklama);
    }

    @PostMapping("/{id}/check-out")
    public ResponseEntity<String> checkOutYap(@PathVariable Long id,
                                              @RequestParam String odemeTuru) {
        konaklamaService.checkOutYap(id, odemeTuru);
        return ResponseEntity.ok("Check-out işlemi başarıyla tamamlandı.");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> konaklamaSil(@PathVariable Long id) {
        konaklamaService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
