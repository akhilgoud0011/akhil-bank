package com.akhil.banking.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.akhil.banking.entity.Transaction;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {
	List<Transaction> findByAccount_IdOrderByTransactionDateDesc(Long accountId);
	Optional<Transaction> findByReferenceNumberAndTransactionType(
 	        String referenceNumber, String transactionType);
	Optional<Transaction> findByReferenceNumberAndAccount_IdAndTransactionType(
	        String referenceNumber,
	        Long accountId,
	        String transactionType);
	Optional<Transaction> findByReferenceNumberAndAccount_Id(
	        String referenceNumber,
	        Long accountId);
	Optional<Transaction> findByReferenceNumber(String referenceNumber);
}
