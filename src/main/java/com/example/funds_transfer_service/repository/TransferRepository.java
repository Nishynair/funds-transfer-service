package com.example.funds_transfer_service.repository;

import com.example.funds_transfer_service.entity.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Page<Transfer> findBySourceAccountOrDestinationAccount(
            String sourceAccount,
            String destinationAccount,
            Pageable pageable
    );

    @Query("select coalesce(sum(t.amount), 0) from Transfer t " +
           "where t.initiatedBy = :user " +
           "  and t.currency = :currency " +
           "  and t.status = :status " +
           "  and t.timestamp >= :start " +
           "  and t.timestamp < :end")
    BigDecimal sumTransfersForUserAndDay(
            User user,
            Currency currency,
            TransferStatus status,
            OffsetDateTime start,
            OffsetDateTime end
    );
}