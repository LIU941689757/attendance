package com.liuyuxi.attendance.config;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 20250502  系统配置实体
 * 20250502  存储简单的键值对配置，如系统版本号、公告信息等
 */
@Entity
@Table(name = "system_config")
public class SystemConfig {
    
    /**
     * 20250502  配置键 (如 app_version)
     */
    @Id
    private String configKey;
    
    /**
     * 20250502  配置值 (如 1.0.26.0)
     */
    private String configValue;

    public SystemConfig() {}

    public SystemConfig(String configKey, String configValue) {
        this.configKey = configKey;
        this.configValue = configValue;
    }

    // --- Getter 和 Setter 方法 ---

    public String getConfigKey() {
        return configKey;
    }

    public void setConfigKey(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigValue() {
        return configValue;
    }

    public void setConfigValue(String configValue) {
        this.configValue = configValue;
    }
}
