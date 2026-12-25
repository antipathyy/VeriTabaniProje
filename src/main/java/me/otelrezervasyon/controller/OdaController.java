package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Oda;
import me.otelrezervasyon.service.OdaService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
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

    public record OdaDurumIstek(String durum) {}

    public record OdaGuncelleIstek(
            String durum,
            String odaNo,
            Integer kat,
            Long odaTipiId
    ) {}

    @GetMapping
    public List<Oda> tumunuGetir(@RequestParam(required = false) Long tipId,
                                 @RequestParam(required = false) String durum) {
        return odaService.tumunuGetir().stream()
                .filter(oda -> {
                    if (tipId == null) return true;
                    return oda.getOdaTipi() != null && tipId.equals(oda.getOdaTipi().getId());
                })
                .filter(oda -> {
                    if (durum == null || durum.isBlank() || "TUMU".equalsIgnoreCase(durum)) return true;
                    return oda.getDurum() != null && durum.equalsIgnoreCase(oda.getDurum());
                })
                .toList();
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
        Oda mevcut = odaService.idIleGetir(id);
        if (oda.getOdaNo() == null || oda.getOdaNo().isBlank()) {
            oda.setOdaNo(mevcut.getOdaNo());
        }
        if (oda.getKat() == null) {
            oda.setKat(mevcut.getKat());
        }
        if (oda.getDurum() == null || oda.getDurum().isBlank()) {
            oda.setDurum(mevcut.getDurum());
        }
        if (oda.getOdaTipi() == null) {
            oda.setOdaTipi(mevcut.getOdaTipi());
        }
        return odaService.guncelle(id, oda);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Oda> kismiGuncelle(@PathVariable Long id,
                                             @RequestBody OdaGuncelleIstek istek) {
        Oda mevcut = odaService.idIleGetir(id);
        if (istek.durum() != null && !istek.durum().isBlank()) {
            mevcut.setDurum(istek.durum().trim().toUpperCase());
        }
        if (istek.odaNo() != null && !istek.odaNo().isBlank()) {
            mevcut.setOdaNo(istek.odaNo().trim());
        }
        if (istek.kat() != null) {
            mevcut.setKat(istek.kat());
        }
        return ResponseEntity.ok(odaService.guncelle(id, mevcut));
    }

    @PatchMapping("/{id}/durum")
    public ResponseEntity<Oda> durumGuncelle(@PathVariable Long id,
                                             @RequestBody OdaDurumIstek istek) {
        Oda mevcut = odaService.idIleGetir(id);
        if (istek != null && istek.durum() != null && !istek.durum().isBlank()) {
            mevcut.setDurum(istek.durum().trim().toUpperCase());
        }
        return ResponseEntity.ok(odaService.guncelle(id, mevcut));
    }

    @DeleteMapping("/{id}")
    public void sil(@PathVariable Long id) {
        odaService.sil(id);
    }

    @GetMapping("/durum-ozeti")
    public List<Map<String, Object>> durumOzeti() {
        return odaService.durumOzeti();
    }

    @GetMapping("/bos")
    public List<Map<String, Object>> bosOdalariListele(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate giris,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikis,
            @RequestParam(required = false) Long odaTipiId) {
        return odaService.bosOdalariListele(giris, cikis, odaTipiId);
    }
}
