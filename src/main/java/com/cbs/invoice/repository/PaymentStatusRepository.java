package com.cbs.invoice.repository;

import com.cbs.invoice.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for PaymentStatus lookup entity operations.
 */
@Repository
public interface PaymentStatusRepository extends JpaRepository<PaymentStatus, String> {

    /**
     * Find a payment status by its unique code.
     * 
     * @param code the status code (e.g., "PAID", "UNPAID")
     * @return an Optional containing the status if found
     */
    Optional<PaymentStatus> findByCode(String code);

    /**
     * Find all active payment statuses ordered by display order.
     * 
     * @return list of active payment statuses
     */
    List<PaymentStatus> findByActiveTrueOrderByDisplayOrderAsc();

    /**
     * Find all payment statuses ordered by display order.
     * 
     * @return list of all payment statuses
     */
    List<PaymentStatus> findAllByOrderByDisplayOrderAsc();
}
