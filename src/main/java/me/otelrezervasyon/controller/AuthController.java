package me.otelrezervasyon.controller;

import me.otelrezervasyon.entity.Kullanici;
import me.otelrezervasyon.repository.KullaniciRepository;
import me.otelrezervasyon.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final KullaniciRepository kullaniciRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(KullaniciRepository kullaniciRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.kullaniciRepository = kullaniciRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, String> istek) {
        String kullaniciAdi = istek.get("kullaniciAdi");
        String sifre = istek.get("sifre");
        String rol = istek.getOrDefault("rol", "MISAFIR").toUpperCase();

        if (kullaniciAdi == null || kullaniciAdi.isBlank() || sifre == null || sifre.isBlank()) {
            throw new RuntimeException("Kullanıcı adı ve şifre boş olamaz.");
        }

        if (kullaniciRepository.existsByKullaniciAdi(kullaniciAdi)) {
            throw new RuntimeException("Bu kullanıcı adı zaten alınmış: " + kullaniciAdi);
        }

        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(kullaniciAdi);
        kullanici.setSifre(passwordEncoder.encode(sifre));
        kullanici.setRol(rol);

        kullaniciRepository.save(kullanici);

        String token = jwtService.tokenUret(kullanici.getKullaniciAdi(), kullanici.getRol());
        Map<String, Object> yanit = new LinkedHashMap<>();
        yanit.put("mesaj", "Kayıt başarılı.");
        yanit.put("kullaniciAdi", kullanici.getKullaniciAdi());
        yanit.put("rol", kullanici.getRol());
        yanit.put("token", token);
        return ResponseEntity.status(HttpStatus.CREATED).body(yanit);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> istek) {
        String kullaniciAdi = istek.get("kullaniciAdi");
        String sifre = istek.get("sifre");

        Kullanici kullanici = kullaniciRepository.findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() -> new RuntimeException("Kullanıcı adı veya şifre hatalı."));

        if (!passwordEncoder.matches(sifre, kullanici.getSifre())) {
            throw new RuntimeException("Kullanıcı adı veya şifre hatalı.");
        }

        String token = jwtService.tokenUret(kullanici.getKullaniciAdi(), kullanici.getRol());
        Map<String, Object> yanit = new LinkedHashMap<>();
        yanit.put("mesaj", "Giriş başarılı.");
        yanit.put("kullaniciAdi", kullanici.getKullaniciAdi());
        yanit.put("rol", kullanici.getRol());
        yanit.put("token", token);
        return ResponseEntity.ok(yanit);
    }
}
