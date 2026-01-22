package com.liuyuxi.attendance.user;

import jakarta.persistence.*;

@Entity
@Table(name = "sys_pages")
public class SysPage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String code; // e.g., "dashboard", "settings"

    @Column(nullable = false)
    private String name; // e.g., "Dashboard"

    private String description;

    public SysPage() {}

    public SysPage(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
