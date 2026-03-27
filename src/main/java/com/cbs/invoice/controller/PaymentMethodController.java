package com.cbs.invoice.controller;

import com.cbs.invoice.dto.ApiResponse;
import com.cbs.invoice.dto.PaymentMethodDTO;
import com.cbs.invoice.service.invoice.PaymentMethodService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for PaymentMethod lookup operations.
 */
@RestController
@RequestMapping("/api/payment-methods")
public class PaymentMethodController {

    private final PaymentMethodService paymentMethodService;

    public PaymentMethodController(PaymentMethodService paymentMethodService) {
        this.paymentMethodService = paymentMethodService;
    }

    /**
     * Get all payment methods.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<PaymentMethodDTO>>> getAllPaymentMethods() {
        return ResponseEntity.ok(ApiResponse.success(paymentMethodService.findAll()));
    }

    /**
     * Get all active payment methods.
     */
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<PaymentMethodDTO>>> getActivePaymentMethods() {
        return ResponseEntity.ok(ApiResponse.success(paymentMethodService.findAllActive()));
    }

    /**
     * Get a payment method by ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<PaymentMethodDTO>> getPaymentMethodById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(paymentMethodService.findById(id)));
    }

    /**
     * Get a payment method by code.
     */
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<PaymentMethodDTO>> getPaymentMethodByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success(paymentMethodService.findByCode(code)));
    }
}
