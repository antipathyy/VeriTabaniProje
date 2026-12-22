package me.otelrezervasyon.security;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/register",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/v3/api-docs/**",
                                "/",
                                "/index.html",
                                "/favicon.ico",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/odalar/durum-ozeti").hasAnyRole("RESEPSIYON", "YONETICI")
                        .requestMatchers(HttpMethod.GET,
                                "/api/odalar", "/api/odalar/**",
                                "/api/oda-tipleri", "/api/oda-tipleri/**"
                        ).permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/rezervasyonlar").hasAnyRole("RESEPSIYON", "YONETICI")
                        .requestMatchers("/api/rezervasyonlar/*/onayla").hasAnyRole("RESEPSIYON", "YONETICI")
                        .requestMatchers("/api/rezervasyonlar", "/api/rezervasyonlar/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/konaklamalar/benim").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/ek-hizmetler", "/api/ek-hizmetler/**").authenticated()
                        .requestMatchers(HttpMethod.PATCH, "/api/odalar/*/durum").hasAnyRole("RESEPSIYON", "YONETICI")
                        .requestMatchers(
                                "/api/auth/personel-hesabi",
                                "/api/odalar/**",
                                "/api/oda-tipleri/**",
                                "/api/sezon-fiyatlari/**",
                                "/api/ek-hizmetler/**",
                                "/api/raporlar/**"
                        ).hasRole("YONETICI")
                        .requestMatchers(HttpMethod.GET, "/api/personeller/**").hasAnyRole("RESEPSIYON", "YONETICI")
                        .requestMatchers("/api/personeller/**").hasRole("YONETICI")
                        .requestMatchers(HttpMethod.DELETE, "/api/konaklamalar/**", "/api/odemeler/**", "/api/misafirler/**").hasRole("YONETICI")
                        .anyRequest().hasAnyRole("RESEPSIYON", "YONETICI")
                )
                .exceptionHandling(hata -> hata
                        .authenticationEntryPoint((istek, yanit, ex) ->
                                hataYaz(yanit, 401, "Oturum bulunamadı, lütfen giriş yapın."))
                        .accessDeniedHandler((istek, yanit, ex) ->
                                hataYaz(yanit, 403, "Bu işlem için yetkiniz yok.")))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private void hataYaz(HttpServletResponse yanit, int durum, String mesaj) throws IOException {
        yanit.setStatus(durum);
        yanit.setContentType("application/json;charset=UTF-8");
        yanit.getWriter().write("{\"durum\":" + durum + ",\"mesaj\":\"" + mesaj + "\"}");
    }
}
