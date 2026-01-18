package com.liuyuxi.attendance.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 全局配置控制器
 * 提供系统级公共信息，如版本号、系统公告等
 */
@RestController
@RequestMapping("/api/config")
@CrossOrigin(origins = "http://localhost:5173")
public class ConfigController {

    private final SystemConfigRepository configRepository;

    public ConfigController(SystemConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    /**
     * 获取系统版本号
     * 从数据库加载版本配置，确保前后端显示一致
     */
    @GetMapping("/version")
    public ResponseEntity<Map<String, String>> getVersion() {
        String version = configRepository.findById("app_version")
                .map(SystemConfig::getConfigValue)
                .orElse("1.0.0.0"); // 默认回退版本
        
        Map<String, String> response = new HashMap<>();
        response.put("version", version);
        return ResponseEntity.ok(response);
    }
}
