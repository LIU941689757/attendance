package com.liuyuxi.attendance.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * 用户仓库接口 (User Repository)
 * <p>
 * 该接口继承自 Spring Data JPA 的 {@link JpaRepository}，
 * 自动提供了针对 {@link User} 实体的标准 CRUD（增删改查）操作，无需手动编写 SQL。
 * </p>
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * 根据用户名查询用户
     * <p>
     * Spring Data JPA 会自动根据方法名生成 SQL 查询：
     * <code>SELECT * FROM users WHERE username = ?</code>
     * </p>
     *
     * @param username 要查找的用户名
     * @return 包含用户的 Optional 对象，如果找不到则为空
     */
    Optional<User> findByUsername(String username);
}
