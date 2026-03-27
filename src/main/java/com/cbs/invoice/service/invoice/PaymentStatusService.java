package com.cbs.invoice.service.invoice;

import com.cbs.invoice.dto.PaymentStatusDTO;

import java.util.List;

/**
 * Service interface for managing PaymentStatus lookup operations.
 */
public interface PaymentStatusService {

    /**
     * Retrieves all payment statuses ordered by display order.
     * 
     * @return list of all payment statuses
     */
    List<PaymentStatusDTO> findAll();

    /**
     * Retrieves all active payment statuses ordered by display order.
     * 
     * @return list of active payment statuses
     */
    List<PaymentStatusDTO> findAllActive();

    /**
     * Retrieves a payment status by ID.
     * 
     * @param id the payment status ID
     * @return the payment status DTO
     */
    PaymentStatusDTO findById(String id);

    /**
     * Retrieves a payment status by code.
     * 
     * @param code the payment status code
     * @return the payment status DTO
     */
    PaymentStatusDTO findByCode(String code);
}
