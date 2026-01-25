package com.liuyuxi.attendance.config;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * 系统配置实体 (System Configuration Entity)
 * <p>
 * 映射 "system_config" 表。
 * 这是一个简单的 Key-Value (键值对) 存储表，用于保存全局系统设置。
 * 例如：系统版本号、全局公告开关、默认考勤规则等。
 * </p>
 */
@Entity
@Table(name = "system_config")
public class SystemConfig {
    
    /**
     * 配置键 (Config Key)
     * <p>
     * 配置项的唯一标识符，作为主键。
     * 例如："app_version", "maintenance_mode"。
     * </p>
     */
    @Id
    private String configKey;
    
    /**
     * 配置值 (Config Value)
     * <p>
     * 配置项对应的值。
     * 例如："1.0.0", "true"。
     * </p>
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
