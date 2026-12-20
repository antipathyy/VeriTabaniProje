package me.otelrezervasyon.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {

    @Value("${jwt.secret:OtelRezervasyonSistemiCokGizliAnahtar2026EnAz32Karakter!}")
    private String secretKey;

    @Value("${jwt.expiration:86400000}")
    private long expirationMs;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    public String tokenUret(String kullaniciAdi, String rol) {
        Date simdi = new Date();
        Date bitis = new Date(simdi.getTime() + expirationMs);

        return Jwts.builder()
                .subject(kullaniciAdi)
                .claim("rol", rol)
                .issuedAt(simdi)
                .expiration(bitis)
                .signWith(getSigningKey())
                .compact();
    }

    public Claims claimsCoz(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String kullaniciAdiAl(String token) {
        return claimsCoz(token).getSubject();
    }

    public String rolAl(String token) {
        return claimsCoz(token).get("rol", String.class);
    }

    public boolean tokenGecerliMi(String token) {
        try {
            Claims claims = claimsCoz(token);
            return claims.getExpiration().after(new Date());
        } catch (Exception e) {
            return false;
        }
    }
}
