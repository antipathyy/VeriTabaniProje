package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Oda;
import me.otelrezervasyon.service.OdaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/odalar")
public class OdaController {
    private final OdaService odaService;

    public OdaController(OdaService odaService) {
        this.odaService = odaService;
    }

    @GetMapping
    public List<Oda> tumunuGetir() {
        return odaService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public Oda idIleGetir(@PathVariable Long id) {
        return odaService.idIleGetir(id);
    }

    @PostMapping
    public Oda olustur(@RequestBody Oda oda) {
        return odaService.olustur(oda);
    }

    @PutMapping("/{id}")
    public Oda guncelle(@PathVariable Long id, @RequestBody Oda oda) {
        return odaService.guncelle(id, oda);
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        odaService.sil(id);
    }

    @GetMapping("/bos")
    public List<Map<String, Object>> bosOdalariListele(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate giris,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikis,
            @RequestParam Long odaTipiId) {
        return odaService.bosOdalariListele(giris, cikis, odaTipiId);
    }
}