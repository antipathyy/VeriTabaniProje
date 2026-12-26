package me.otelrezervasyon.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity handleRuntimeException(RuntimeException ex) {
        String mesaj = ex.getMessage() != null ? ex.getMessage() : "Beklenmeyen bir hata oluştu.";
        HttpStatus status = mesaj.toLowerCase().contains("bulunamadı")
                ? HttpStatus.NOT_FOUND
                : HttpStatus.BAD_REQUEST;
        return hataYaniti(status, mesaj);
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity handleSecurityException(SecurityException ex) {
        return hataYaniti(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler({DataIntegrityViolationException.class, DataAccessException.class})
    public ResponseEntity handleDatabaseException(Exception ex) {
        Throwable root = ex.getCause();
        while (root != null && root.getCause() != null) {
            root = root.getCause();
        }
        String mesaj = (root != null && root.getMessage() != null)
                ? root.getMessage()
                : "Veritabanı kısıtlaması veya trigger hatası oluştu.";
        if (mesaj.startsWith("Cannot delete or update a parent row")) {
            mesaj = "Bu kayıt başka kayıtlarda kullanıldığı için silinemez.";
        } else if (mesaj.startsWith("Duplicate entry")) {
            mesaj = "Bu bilgilerle kayıtlı başka bir kayıt var.";
        } else if (mesaj.startsWith("Deadlock found")) {
            mesaj = "Aynı anda başka bir işlem yapıldı, lütfen tekrar deneyin.";
        }
        return hataYaniti(HttpStatus.BAD_REQUEST, mesaj);
    }

    private ResponseEntity<Map<String, Object>> hataYaniti(HttpStatus status, String mesaj) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("zaman", LocalDateTime.now());
        body.put("durum", status.value());
        body.put("hata", status.getReasonPhrase());
        body.put("mesaj", mesaj);
        return ResponseEntity.status(status).body(body);
    }
}