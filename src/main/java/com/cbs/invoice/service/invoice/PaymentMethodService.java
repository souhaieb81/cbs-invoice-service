package com.cbs.invoice.service.invoice;

import com.cbs.invoice.dto.PaymentMethodDTO;

import java.util.List;

/**
 * Service interface for managing PaymentMethod lookup operations.
 */
public interface PaymentMethodService {

    /**
     * Retrieves all payment methods ordered by display order.
     * 
     * @return list of all payment methods
     */
    List<PaymentMethodDTO> findAll();

    /**
     * Retrieves all active payment methods ordered by display order.
     * 
     * @return list of active payment methods
     */
    List<PaymentMethodDTO> findAllActive();

    /**
     * Retrieves a payment method by ID.
     * 
     * @param id the payment method ID
     * @return the payment method DTO
     */
    PaymentMethodDTO findById(String id);

    /**
     * Retrieves a payment method by code.
     * 
     * @param code the payment method code
     * @return the payment method DTO
     */
    PaymentMethodDTO findByCode(String code);
}
