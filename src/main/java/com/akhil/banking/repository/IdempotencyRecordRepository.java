package com.akhil.banking.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.akhil.banking.entity.IdempotencyRecord;

public interface IdempotencyRecordRepository
        extends JpaRepository<IdempotencyRecord, Long> {

    boolean existsByIdempotencyKey(String idempotencyKey);
    Optional<IdempotencyRecord> findByIdempotencyKey(String idempotencyKey);
}