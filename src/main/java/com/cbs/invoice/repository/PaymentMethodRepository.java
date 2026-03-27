package com.cbs.invoice.repository;

import com.cbs.invoice.model.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for PaymentMethod lookup entity operations.
 */
@Repository
public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, String> {

    /**
     * Find a payment method by its unique code.
     * 
     * @param code the method code (e.g., "CASH", "CHECK")
     * @return an Optional containing the method if found
     */
    Optional<PaymentMethod> findByCode(String code);

    /**
     * Find all active payment methods ordered by display order.
     * 
     * @return list of active payment methods
     */
    List<PaymentMethod> findByActiveTrueOrderByDisplayOrderAsc();

    /**
     * Find all payment methods ordered by display order.
     * 
     * @return list of all payment methods
     */
    List<PaymentMethod> findAllByOrderByDisplayOrderAsc();
}
