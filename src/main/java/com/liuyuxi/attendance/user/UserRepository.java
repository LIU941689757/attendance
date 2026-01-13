package com.liuyuxi.attendance.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository  // 标记为 Spring Bean，Spring 会自动实现它
public interface UserRepository extends JpaRepository<User, Long> {

    // 根据 username 查找用户（后面登录会用到）
    // Spring Data JPA 会自动根据方法名生成 SQL
    Optional<User> findByUsername(String username);
}