package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.OdaTipi;
import me.otelrezervasyon.service.OdaTipiService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/oda-tipleri")
public class OdaTipiController {

    private final OdaTipiService odaTipiService;

    public OdaTipiController(OdaTipiService odaTipiService) {
        this.odaTipiService = odaTipiService;
    }

    @GetMapping
    public List<OdaTipi> tumunuGetir() {
        return odaTipiService.tumunuGetir();
    }

    @GetMapping("/{id}")
    public OdaTipi idIleGetir(@PathVariable Long id) {
        return odaTipiService.idIleGetir(id);
    }

    @PostMapping
    public OdaTipi olustur(@RequestBody OdaTipi odaTipi) {
        return odaTipiService.olustur(odaTipi);
    }

    @PutMapping("/{id}")
    public OdaTipi guncelle(@PathVariable Long id, @RequestBody OdaTipi odaTipi) {
        return odaTipiService.guncelle(id, odaTipi);
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        odaTipiService.sil(id);
    }
}
