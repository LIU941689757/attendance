package com.liuyuxi.attendance.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/config")
@CrossOrigin(origins = "http://localhost:5173")
public class ConfigController {

    private final SystemConfigRepository configRepository;

    public ConfigController(SystemConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    @GetMapping("/version")
    public ResponseEntity<Map<String, String>> getVersion() {
        String version = configRepository.findById("app_version")
                .map(SystemConfig::getConfigValue)
                .orElse("1.0.0.0"); // Fallback
        
        Map<String, String> response = new HashMap<>();
        response.put("version", version);
        return ResponseEntity.ok(response);
    }
}
