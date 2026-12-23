package me.otelrezervasyon.controller;

import java.util.Map;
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
    public List<Konaklama> tumKonaklamalariGetir(@RequestParam(defaultValue = "false") boolean aktif) {
        return aktif ? konaklamaService.aktifleriGetir() : konaklamaService.tumunuGetir();
    }

    @GetMapping("/benim")
    public List<Konaklama> benimKonaklamalarim() {
        return konaklamaService.benimKonaklamalarim();
    }

    @GetMapping("/bugun")
    public List<Map<String, Object>> bugunGirisCikis() {
        return konaklamaService.bugunGirisCikis();
    }

    @GetMapping("/{id}/tutar")
    public Map<String, Object> tutarHesapla(@PathVariable Long id) {
        return konaklamaService.tutarHesapla(id);
    }

    @GetMapping("/{id}")
    public Konaklama konaklamaGetir(@PathVariable Long id) {
        return konaklamaService.idIleGetir(id);
    }

    @PostMapping("/check-in")
    public Konaklama checkInYap(@RequestParam Long rezervasyonId,
                                @RequestParam(required = false) Long personelId,
                                @RequestBody(required = false) Konaklama konaklama) {
        return konaklamaService.checkInYap(rezervasyonId, personelId, konaklama);
    }

    @PostMapping("/{id}/check-out")
    public Map<String, Object> checkOutYap(@PathVariable Long id,
                                              @RequestParam String odemeTuru) {
        return konaklamaService.checkOutYap(id, odemeTuru);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> konaklamaSil(@PathVariable Long id) {
        konaklamaService.sil(id);
        return ResponseEntity.noContent().build();
    }
}
