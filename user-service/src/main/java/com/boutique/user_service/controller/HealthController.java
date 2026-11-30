package com.boutique.user_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    // GET /health (pour vérifier que le service répond)
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }
}