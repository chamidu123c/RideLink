package com.ridelink.account_service.repository;

import com.ridelink.account_service.model.AccountStatus;
import com.ridelink.account_service.model.Role;
import com.ridelink.account_service.model.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {
    Optional<UserAccount> findByUsername(String username);
    Optional<UserAccount> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<UserAccount> findByRole(Role role);
    List<UserAccount> findByStatus(AccountStatus status);
}
