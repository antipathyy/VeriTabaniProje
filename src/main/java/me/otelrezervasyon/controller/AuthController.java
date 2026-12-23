package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Kullanici;
import me.otelrezervasyon.security.JwtService;
import me.otelrezervasyon.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    public record GirisIstek(String kullaniciAdi, String sifre) {}

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody AuthService.KayitIstek istek) {
        Kullanici kullanici = authService.misafirKaydet(istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(yanit("Kayıt başarılı.", kullanici));
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody GirisIstek istek) {
        return yanit("Giriş başarılı.", authService.girisYap(istek.kullaniciAdi(), istek.sifre()));
    }

    @PostMapping("/personel-hesabi")
    public ResponseEntity<Map<String, Object>> personelHesabi(@RequestBody AuthService.PersonelHesapIstek istek) {
        Kullanici kullanici = authService.personelHesabiAc(istek);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "mesaj", "Hesap açıldı.",
                "kullaniciAdi", kullanici.getKullaniciAdi(),
                "rol", kullanici.getRol()));
    }

    private Map<String, Object> yanit(String mesaj, Kullanici kullanici) {
        Map<String, Object> yanit = new LinkedHashMap<>();
        yanit.put("mesaj", mesaj);
        yanit.put("kullaniciAdi", kullanici.getKullaniciAdi());
        yanit.put("rol", kullanici.getRol());
        yanit.put("token", jwtService.tokenUret(kullanici.getKullaniciAdi(), kullanici.getRol()));
        return yanit;
    }
}
