package com.liuyuxi.attendance.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SysPageRepository extends JpaRepository<SysPage, Long> {
    Optional<SysPage> findByCode(String code);
}
