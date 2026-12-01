package com.akhil.banking.repository;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.akhil.banking.entity.Account;
import java.util.List;
public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByAccountNumber(String accountNumber);
    List<Account> findByCustomerId(Long customerId);
    boolean existsByIdAndCustomerId(Long id, Long customerId);
    Optional<Account> findByAccountNumber(String accountNumber);
}