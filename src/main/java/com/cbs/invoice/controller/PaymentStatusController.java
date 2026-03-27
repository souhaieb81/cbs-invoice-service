package com.cbs.invoice.controller;

import com.cbs.invoice.dto.ApiResponse;
import com.cbs.invoice.dto.PaymentStatusDTO;
import com.cbs.invoice.service.invoice.PaymentStatusService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for PaymentStatus lookup operations.
 */
@RestController
@RequestMapping("/api/payment-statuses")
public class PaymentStatusController {

    private final PaymentStatusService paymentStatusService;

    public PaymentStatusController(PaymentStatusService paymentStatusService) {
        this.paymentStatusService = paymentStatusService;
    }

    /**
     * Get all payment statuses.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<PaymentStatusDTO>>> getAllPaymentStatuses() {
        return ResponseEntity.ok(ApiResponse.success(paymentStatusService.findAll()));
    }

    /**
     * Get all active payment statuses.
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<PaymentStatusDTO>>> getActivePaymentStatuses() {
        return ResponseEntity.ok(ApiResponse.success(paymentStatusService.findAllActive()));
    }

    /**
     * Get a payment status by ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<PaymentStatusDTO>> getPaymentStatusById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(paymentStatusService.findById(id)));
    }

    /**
     * Get a payment status by code.
     */
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<PaymentStatusDTO>> getPaymentStatusByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success(paymentStatusService.findByCode(code)));
    }
}
