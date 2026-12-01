package com.akhil.banking.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.akhil.banking.repository.AccountRepository;
import com.akhil.banking.entity.Customer;
import java.math.BigDecimal;
import com.akhil.banking.entity.Account;
import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;
  
    private String generateAccountNumber() {

        String accountNumber;

        do {
            accountNumber = String.valueOf(
                java.util.concurrent.ThreadLocalRandom.current()
                    .nextLong(100000000000L, 1000000000000L)
            );

        } while (accountRepository.existsByAccountNumber(accountNumber));

        return accountNumber;
    }
    public Account createAccount(Customer customer) {

        Account account = new Account();

        account.setAccountNumber(generateAccountNumber());
        account.setAccountType("SAVINGS");
        account.setBalance(BigDecimal.ZERO);
        account.setCustomer(customer);
        account.setCreatedAt(new java.util.Date());

        return accountRepository.save(account);
    }
    public List<Account> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }
    public Account getAccountByAccountNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() ->
                        new RuntimeException("Receiver account not found"));
    }

}