package com.liuyuxi.attendance.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * 20250501  用户数据访问接口
 * 20250501  负责用户的增删改查
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 20250501  根据用户名查找用户
     * 20250501  用于登录认证和注册查重
     * 
     * @param username 20250501  用户名
     * @return         20250501  可能存在的用户对象
     */
    Optional<User> findByUsername(String username);
}