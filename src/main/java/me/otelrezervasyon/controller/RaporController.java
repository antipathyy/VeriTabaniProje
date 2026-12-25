package me.otelrezervasyon.controller;

import me.otelrezervasyon.service.RaporService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/raporlar")
public class RaporController {

    private final RaporService raporService;

    public RaporController(RaporService raporService) {
        this.raporService = raporService;
    }

    @GetMapping("/aylik")
    public List<Map<String, Object>> aylikDoluluk(@RequestParam int yil, @RequestParam int ay) {
        return raporService.aylikDoluluk(yil, ay);
    }

    @GetMapping("/islem-log")
    public List<Map<String, Object>> islemLog() {
        return raporService.islemLog();
    }
}
