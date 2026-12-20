package com.qinghe.mall.repo;

import com.qinghe.mall.domain.Role;
import com.qinghe.mall.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByAccount(String account);

    boolean existsByAccount(String account);

    List<UserAccount> findByRoleOrderByCreatedAtDesc(Role role);

    long countByRole(Role role);
}
