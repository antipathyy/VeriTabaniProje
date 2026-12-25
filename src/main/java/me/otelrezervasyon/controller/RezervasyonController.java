package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Rezervasyon;
import me.otelrezervasyon.service.RezervasyonService;
import org.springframework.http.HttpStatus;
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
    public List<Rezervasyon> tumunuGetir(@RequestParam(required = false) String durum) {
        return rezervasyonService.tumunuGetir(durum);
    }

    @GetMapping("/benim")
    public List<Rezervasyon> benimRezervasyonlarim() {
        return rezervasyonService.benimRezervasyonlarim();
    }

    @PostMapping
    public ResponseEntity<Rezervasyon> rezervasyonOlustur(@RequestBody RezervasyonService.RezervasyonIstek istek) {
        return ResponseEntity.status(HttpStatus.CREATED).body(rezervasyonService.olustur(istek));
    }

    @PatchMapping("/{id}/onayla")
    public Rezervasyon rezervasyonOnayla(@PathVariable Long id) {
        return rezervasyonService.onayla(id);
    }

    @RequestMapping(value = "/{id}/iptal", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public Rezervasyon rezervasyonIptal(@PathVariable Long id) {
        return rezervasyonService.iptalEt(id);
    }

    @DeleteMapping("/{id}")
    public Rezervasyon rezervasyonSil(@PathVariable Long id) {
        return rezervasyonService.iptalEt(id);
    }
}
