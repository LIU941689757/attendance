package com.liuyuxi.attendance.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * 用户数据访问接口
 * 负责用户的增删改查
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查找用户
     * 用于登录认证和注册查重
     * 
     * @param username 用户名
     * @return 可能存在的用户对象
     */
    Optional<User> findByUsername(String username);
}